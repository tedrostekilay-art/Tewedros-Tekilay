package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class YouthCouncilRepository(private val dao: YouthCouncilDao) {

    // --- Bookmarks ---
    val allBookmarks: Flow<List<BookmarkOpportunity>> = dao.getAllBookmarks()

    suspend fun addBookmark(opportunity: BookmarkOpportunity) = withContext(Dispatchers.IO) {
        dao.insertBookmark(opportunity)
    }

    suspend fun removeBookmarkById(id: String) = withContext(Dispatchers.IO) {
        dao.deleteBookmarkById(id)
    }

    fun isBookmarked(id: String): Flow<Boolean> {
        return dao.isOpportunityBookmarked(id)
    }

    // --- Profile/Registration ---
    val userRegistration: Flow<CouncilRegistration?> = dao.getRegistration()

    suspend fun registerUser(registration: CouncilRegistration) = withContext(Dispatchers.IO) {
        dao.insertRegistration(registration)
    }

    suspend fun unregisterUser() = withContext(Dispatchers.IO) {
        dao.deleteRegistration()
    }

    // --- Peace Pledge ---
    val peacePledge: Flow<PeacePledge?> = dao.getPeacePledge()

    suspend fun signPeacePledge(signedName: String) = withContext(Dispatchers.IO) {
        val pledge = PeacePledge(signedName = signedName, isSigned = true)
        dao.insertPeacePledge(pledge)
    }

    // --- Constructive Ideas ---
    val constructiveIdeas: Flow<List<ConstructiveIdea>> = dao.getAllIdeas()

    suspend fun submitIdea(userName: String, userZone: String, title: String, description: String) = withContext(Dispatchers.IO) {
        val idea = ConstructiveIdea(
            userName = userName,
            userZone = userZone,
            ideaTitle = title,
            ideaDescription = description
        )
        dao.insertIdea(idea)
    }

    suspend fun likeIdea(id: Int) = withContext(Dispatchers.IO) {
        dao.likeIdea(id)
    }

    // --- News Articles ---
    val allNews: Flow<List<NewsArticle>> = dao.getAllNews()

    suspend fun addNews(title: String, tag: String, description: String, date: String) = withContext(Dispatchers.IO) {
        val article = NewsArticle(
            title = title,
            tag = tag,
            description = description,
            date = date
        )
        dao.insertNews(article)
    }

    suspend fun deleteNews(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteNewsById(id)
    }

    // --- Gemini Youth Advisor ---
    suspend fun askYouthAdvisor(history: List<GeminiContent>, newMessage: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Error: Gemini API Key is not configured. Please enter your GEMINI_API_KEY in the AI Studio Secrets panel."
        }

        val systemInstruction = GeminiContent(
            parts = listOf(
                GeminiPart(
                    text = "You are the official Youth Advisor AI for the Benishangul-Gumuz Region Youth Council in Ethiopia. " +
                            "Your goal is to guide, inspire, and empower local youth in Assosa Zone, Metekel Zone, Kamashi Zone, and Mao-Komo Special Woreda. " +
                            "Provide actionable advice on agriculture (cooperatives, sesame, bamboo, mango, maize), entrepreneurship (microfinance, regional grants), " +
                            "vocational training (TVET colleges, skills development), higher education (Assosa University), civic leadership, and peace-building. " +
                            "Maintain an encouraging, professional, localized, and highly constructive tone. Keep answers structured and clear."
                )
            )
        )

        val contents = history + GeminiContent(parts = listOf(GeminiPart(text = newMessage)), role = "user")
        val request = GeminiRequest(
            contents = contents,
            systemInstruction = systemInstruction
        )

        try {
            val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
            val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            replyText ?: "The council advisor is currently reflecting. Please try asking again shortly."
        } catch (e: Exception) {
            "Connection issue: Could not reach the Youth Advisor. Details: ${e.localizedMessage ?: e.message}"
        }
    }
}
