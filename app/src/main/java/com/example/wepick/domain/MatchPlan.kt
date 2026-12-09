package com.example.wepick.domain

// Что ищем: общие лайки, все дизлайки и диапазон лет
data class MatchPlan(
    val commonLikes: List<Int>,
    val allDislikes: List<Int>,
    val yearFrom: Int,
    val yearTo: Int,
)

// Правило подбора в одном месте: его используют processMatches() и экран Summary.
// Пример: лайки [0, 3, 5] и [3, 5, 7], дизлайки [5] и [8], десятилетия 2010 и 1990
// -> commonLikes [3, 5], allDislikes [5, 8], годы 1990 - 2019
fun buildMatchPlan(
    likes: List<Int>,
    likesFriend: List<Int>,
    dislikes: List<Int>,
    dislikesFriend: List<Int>,
    decade: Int,
    decadeFriend: Int
): MatchPlan {
    return MatchPlan(
        commonLikes = likes.filter { it in likesFriend },
        allDislikes = (dislikes + dislikesFriend).distinct(),
        yearFrom = minOf(decade, decadeFriend),
        yearTo = maxOf(decade, decadeFriend) + 9
    )
}