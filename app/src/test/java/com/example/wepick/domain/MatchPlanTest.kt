package com.example.wepick.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class MatchPlanTest {

    @Test
    fun commonLikes_onlyGenresBothLiked() {
        // Arrange
        val likes = listOf(0, 3, 5)
        val likesFriend = listOf(3, 5, 7)
        // Act
        val plan = buildMatchPlan(
            likes = likes,
            likesFriend = likesFriend,
            dislikes = emptyList(),
            dislikesFriend = emptyList(),
            decade = 2010,
            decadeFriend = 2010
        )
        // Assert
        assertEquals(listOf(3, 5), plan.commonLikes)
    }

    @Test
    fun allDislikes_unionWithoutDuplicates() {
        // Arrange
        val dislikes = listOf(5, 8)
        val dislikesFriend = listOf(8, 2)
        // Act
        val plan = buildMatchPlan(
            likes = emptyList(),
            likesFriend = emptyList(),
            dislikes = dislikes,
            dislikesFriend = dislikesFriend,
            decade = 2010,
            decadeFriend = 2010
        )
        // Assert
        assertEquals(listOf(5, 8, 2), plan.allDislikes)
    }

    @Test
    fun years_fromEarliestToEndLatestDecade() {
        // Arrange
        val decade = 2010
        val decadeFriend = 1990
        // Act
        val plan = buildMatchPlan(
            likes = emptyList(),
            likesFriend = emptyList(),
            dislikes = emptyList(),
            dislikesFriend = emptyList(),
            decade = decade,
            decadeFriend = decadeFriend
        )
        // Assert
        assertEquals(1990, plan.yearFrom)
        assertEquals(2019, plan.yearTo)
    }

    @Test
    fun groupGenres_dislikeBeatsCommonLike() {
        // Arrange: оба любят 3 и 5, но я ещё и не люблю 5
        val likes = listOf(3, 5)
        val likesFriend = listOf(3, 5)
        val dislikes = listOf(5)
        // Act: сначала план, потом группы для экрана Summary
        val plan = buildMatchPlan(
            likes = likes,
            likesFriend = likesFriend,
            dislikes = dislikes,
            dislikesFriend = emptyList(),
            decade = 2010,
            decadeFriend = 2010,
        )
        val groups = groupGenres(plan, likes, likesFriend)
        // Assert: 5 не ищем, а исключаем
        assertEquals(listOf(3), groups.search)
        assertEquals(listOf(5), groups.exclude)
    }
}