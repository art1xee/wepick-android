package com.example.wepick.data.model

data class Friend(
    val friendUid: String = "",
    val fromName: String = "",
    val fromUserName: String = "",
    val fromPhotoUrl: String? = null,
    val since: Long = System.currentTimeMillis(),
)
