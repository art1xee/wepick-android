package com.example.wepick.data.repository

import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import com.example.wepick.data.model.ContentItem
import com.example.wepick.data.model.Friend
import com.example.wepick.data.model.FriendRequest
import com.example.wepick.data.model.UserProfile
import com.example.wepick.domain.repository.UserRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Для удаления аккаунта нужен свежий вход: ViewModel по этому типу покажет понятный текст
class RecentLoginRequiredException(cause: Throwable) : Exception(cause)

// Firebase считает вход "свежим" около 5 минут; берём 4 минуты с запасом
private const val RECENT_LOGIN_LIMIT_MS = 4 * 60 * 1000L

class FirebaseUserRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance(),
) : UserRepository {

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override val isGoogleAuth: Boolean
        get() = auth.currentUser?.providerData?.any { it.providerId == "google.com" } == true

    override val authStateFlow: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser != null)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun getUserProfile(): Result<UserProfile?> = runCatching {
        val uid = currentUserId ?: return@runCatching null
        val snapshot = db.collection("users").document(uid).get().await()
        if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java)
        } else {
            // if document don't created in the db, taking default values from AUTH
            val user = auth.currentUser
            UserProfile(
                uid = uid,
                email = user?.email ?: "",
                name = if (isGoogleAuth) user?.displayName ?: "" else "",
                photoUrl = user?.photoUrl?.toString(),
                userName = ""
            )
        }
    }

    override suspend fun saveUserProfile(profile: UserProfile): Result<Unit> = try {
        val user = auth.currentUser ?: throw IllegalStateException("User not logged in")

        db.collection("users").document(user.uid).set(profile).await()

        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(profile.name)
            .apply {
                if (!profile.photoUrl.isNullOrEmpty()) {
                    photoUri = profile.photoUrl.toUri()
                }
            }.build()

        user.updateProfile(profileUpdates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        // Отмену (в т.ч. таймаут) не глотаем
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("User not logged in")
        db.collection("users").document(uid).update(fields).await()
    }

    override suspend fun uploadAvatar(imageUri: Uri): Result<String> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("User not logged in")
        val storageRef = storage.reference.child("profile_images/$uid.jpg")

        storageRef.putFile(imageUri).await()
        val downloadUrl = storageRef.downloadUrl.await().toString()

        db.collection("users").document(uid).update("photoUrl", downloadUrl).await()
        downloadUrl
    }

    override suspend fun isUsernameAvailable(username: String): Result<Boolean> = runCatching {
        val snapshot = db.collection("users").whereEqualTo("userName", username).get().await()
        val uid = currentUserId
        snapshot.documents.none { it.id != uid }
    }

    override suspend fun isEmailAvailable(email: String): Result<Boolean> = runCatching {
        val snapshot = db.collection("users").whereEqualTo("email", email).get().await()
        val uid = currentUserId
        snapshot.documents.none { it.id != uid }
    }

    override suspend fun signOut(): Result<Unit> {
        return runCatching {
            auth.signOut()
        }
    }

    // Порядок: проверка свежести входа -> подколлекции -> фото -> профиль -> аккаунт Auth.
    // Если вход старый, Firebase откажет в user.delete(), а данные к тому моменту уже
    // были бы стёрты. Поэтому свежесть проверяем ДО удаления любых данных.
    override suspend fun deleteAccount(): Result<Unit> = try {
        val user = auth.currentUser ?: throw IllegalStateException("User don`t exist")

        // Время последнего входа; нет данных -> считаем вход старым
        val lastSignIn = user.metadata?.lastSignInTimestamp ?: 0L
        if (System.currentTimeMillis() - lastSignIn > RECENT_LOGIN_LIMIT_MS) {
            throw RecentLoginRequiredException(IllegalStateException("Last sign-in is too old"))
        }

        val userDoc = db.collection("users").document(user.uid)

        // Права на friends / friendRequests могут не пускать: логируем и идём дальше
        for (name in listOf("favorites", "friends", "friendRequests")) {
            try {
                deleteCollection(userDoc.collection(name))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w("DELETE_ACC", "Не удалось очистить $name", e)
            }
        }

        // Фото могло не загружаться: "файла нет" - не ошибка
        try {
            storage.reference.child("profile_images/${user.uid}.jpg").delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: StorageException) {
            if (e.errorCode != StorageException.ERROR_OBJECT_NOT_FOUND) throw e
        }

        userDoc.delete().await()
        user.delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: RecentLoginRequiredException) {
        // Наша проверка свежести входа: ничего не удалено
        Result.failure(e)
    } catch (e: FirebaseAuthRecentLoginRequiredException) {
        // Запасной случай: Firebase сам попросил войти заново
        Result.failure(RecentLoginRequiredException(e))
    } catch (e: Exception) {
        Result.failure(e)
    }

    // Удаляет все документы коллекции пачками: в одном batch не больше 500 операций
    private suspend fun deleteCollection(collection: CollectionReference) {
        val docs = collection.get().await().documents
        docs.chunked(500).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    override suspend fun setPrivacy(isPrivacy: Boolean): Result<Unit> {
        return updateProfileFields(
            fields = mapOf("isPrivate" to isPrivacy)
        )
    }

    override suspend fun setEmailEnabled(emailEnabled: Boolean): Result<Unit> {
        return updateProfileFields(
            fields = mapOf("emailEnabled" to emailEnabled)
        )
    }

    override suspend fun setPushEnabled(pushEnabled: Boolean): Result<Unit> {
        return updateProfileFields(
            fields = mapOf("pushEnabled" to pushEnabled)
        )
    }

    override suspend fun updateFcmToken(token: String): Result<Unit> {
        return updateProfileFields(fields = mapOf("fcmToken" to token))
    }

    override suspend fun sendPasswordResetEmail(): Result<Unit> = runCatching {
        val email = auth.currentUser?.email ?: throw IllegalStateException("User don`t logged in")
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun searchUserByUsername(query: String): Result<List<UserProfile>> =
        runCatching {
            val snapshot = db.collection("users").whereGreaterThanOrEqualTo("userName", query)
                .whereLessThanOrEqualTo("userName", query + "\uf8ff").get().await()

            snapshot.toObjects(UserProfile::class.java)
        }

    override suspend fun sendFriendRequest(toUid: String): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("User don`t logged in")
        val profile = getUserProfile().getOrThrow() ?: throw IllegalStateException("Error")
        val friendRequest =
            FriendRequest(
                fromUid = uid,
                fromName = profile.name,
                fromUserName = profile.userName,
                fromPhotoUrl = profile.photoUrl
            )

        db.collection("users").document(toUid).collection("friendRequests").document(uid)
            .set(friendRequest).await()
    }

    override val incomingFriendRequests: Flow<List<FriendRequest>> = callbackFlow {
        val uid = currentUserId
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration =
            db.collection("users").document(uid).collection("friendRequests")
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        close(error)
                    } else {
                        val friendList = snapshots?.toObjects(FriendRequest::class.java)
                        trySend(friendList ?: emptyList())
                    }
                }
        awaitClose { registration.remove() }
    }

    override val friends: Flow<List<Friend>> = callbackFlow {
        val uid = currentUserId
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration =
            db.collection("users").document(uid).collection("friends")
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        close(error)
                    } else {
                        val friendList = snapshots?.toObjects(Friend::class.java)
                        trySend(friendList ?: emptyList())
                    }
                }
        awaitClose { registration.remove() }
    }


    override suspend fun acceptFriendRequest(fromUid: String): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException()
        val snapshot =
            db.collection("users").document(uid).collection("friendRequests").document(fromUid)
                .get().await()

        val friendProfile = snapshot.toObject(FriendRequest::class.java)
            ?: throw IllegalStateException("Friend request not found")
        val profile = getUserProfile().getOrThrow() ?: throw IllegalStateException("Error")
        val batch = db.batch()

        val userRequest = Friend(
            friendUid = fromUid,
            fromName = friendProfile.fromName,
            fromUserName = friendProfile.fromUserName,
            fromPhotoUrl = friendProfile.fromPhotoUrl,
        )
        val friendRequest = Friend(
            friendUid = uid,
            fromName = profile.name,
            fromUserName = profile.userName,
            fromPhotoUrl = profile.photoUrl
        )

        val myFriendRef =
            db.collection("users").document(uid).collection("friends").document(fromUid)
        val theirFriendRef =
            db.collection("users").document(fromUid).collection("friends").document(uid)
        val requestRef =
            db.collection("users").document(uid).collection("friendRequests").document(fromUid)

        batch.set(myFriendRef, userRequest)
        batch.set(theirFriendRef, friendRequest)
        batch.delete(requestRef)
        batch.commit().await()
    }

    override suspend fun declineFriendRequest(fromUid: String): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("Error")
        db.collection("users").document(uid).collection("friendRequests").document(fromUid).delete()
            .await()
    }


    override suspend fun removeFriend(friendUid: String): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("Error")
        val batch = db.batch()
        val userDelete =
            db.collection("users").document(uid).collection("friends").document(friendUid)
        batch.delete(userDelete)
        val friendDelete =
            db.collection("users").document(friendUid).collection("friends").document(uid)
        batch.delete(friendDelete)
        batch.commit().await()
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile?> = runCatching {
        val snapshot = db.collection("users").document(uid).get().await()
        if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java)
        } else {
            null
        }
    }

    // Добавляет тайтл в избранное: документ users/{uid}/favorites/movie-550
    override suspend fun addFavorite(item: ContentItem): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("User not logged in!")
        db.collection("users").document(uid).collection("favorites").document(item.favoriteDocId())
            .set(item.toFavoriteMap()).await()
    }

    // Удаляет тайтл из избранного по тому же имени документа
    override suspend fun removeFavorite(item: ContentItem): Result<Unit> = runCatching {
        val uid = currentUserId ?: throw IllegalStateException("User not logged in!")
        db.collection("users").document(uid).collection("favorites").document(item.favoriteDocId())
            .delete().await()
    }

    // Загружает всё избранное, старые тайтлы первыми
    override suspend fun getFavorites(): Result<List<ContentItem>> = runCatching {
        val uid = currentUserId ?: return@runCatching emptyList()
        val snapshot =
            db.collection("users").document(uid).collection("favorites").orderBy("addedAt").get()
                .await()

        snapshot.documents.mapNotNull {
            it.toContentItem()
        }
    }

}