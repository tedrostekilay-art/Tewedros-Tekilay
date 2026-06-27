package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface YouthCouncilDao {

    // --- Bookmarks Queries ---
    @Query("SELECT * FROM bookmarked_opportunities ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<BookmarkOpportunity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkOpportunity)

    @Query("DELETE FROM bookmarked_opportunities WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    @Query("SELECT EXISTS(SELECT * FROM bookmarked_opportunities WHERE id = :id)")
    fun isOpportunityBookmarked(id: String): Flow<Boolean>

    // --- Registration Queries ---
    @Query("SELECT * FROM council_registration WHERE id = 1 LIMIT 1")
    fun getRegistration(): Flow<CouncilRegistration?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: CouncilRegistration)

    @Query("DELETE FROM council_registration WHERE id = 1")
    suspend fun deleteRegistration()

    // --- Peace Pledge Queries ---
    @Query("SELECT * FROM peace_pledges WHERE id = 1 LIMIT 1")
    fun getPeacePledge(): Flow<PeacePledge?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeacePledge(pledge: PeacePledge)

    // --- Constructive Ideas Queries ---
    @Query("SELECT * FROM constructive_ideas ORDER BY timestamp DESC")
    fun getAllIdeas(): Flow<List<ConstructiveIdea>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: ConstructiveIdea)

    @Query("UPDATE constructive_ideas SET likesCount = likesCount + 1 WHERE id = :id")
    suspend fun likeIdea(id: Int)

    // --- News Articles Queries ---
    @Query("SELECT * FROM news_articles ORDER BY timestamp DESC")
    fun getAllNews(): Flow<List<NewsArticle>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(news: NewsArticle)

    @Query("DELETE FROM news_articles WHERE id = :id")
    suspend fun deleteNewsById(id: Int)
}
