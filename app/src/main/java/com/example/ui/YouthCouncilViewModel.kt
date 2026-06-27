package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BookmarkOpportunity
import com.example.data.CouncilRegistration
import com.example.data.ConstructiveIdea
import com.example.data.GeminiContent
import com.example.data.GeminiPart
import com.example.data.NewsArticle
import com.example.data.PeacePledge
import com.example.data.YouthCouncilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    DASHBOARD,
    OPPORTUNITIES,
    REGISTRY,
    PEACE_FORUM,
    AI_ADVISOR
}

// Simple local Opportunity UI model
data class Opportunity(
    val id: String,
    val title: String,
    val category: String, // "JOBS", "TRAINING", "GRANTS", "SCHOLARSHIPS"
    val location: String, // Assosa, Metekel, Kamashi, Mao-Komo
    val description: String,
    val requirements: String,
    val organization: String
)

class YouthCouncilViewModel(private val repository: YouthCouncilRepository) : ViewModel() {

    // --- Navigation ---
    private val _currentScreen = MutableStateFlow(Screen.DASHBOARD)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // --- Static Opportunities List ---
    private val defaultOpportunities = listOf(
        Opportunity(
            id = "opp_1",
            title = "Sesame & Mango Cooperative Seed Grant",
            category = "GRANTS",
            location = "Assosa Zone (Bambasi)",
            description = "Capital grant and high-yield crop seeds for youth groups starting agricultural cooperatives.",
            requirements = "Group of 5+ young farmers (18-35), basic land availability proof, and a 2-page project proposal.",
            organization = "BGR Bureau of Agriculture & Youth Council"
        ),
        Opportunity(
            id = "opp_2",
            title = "TVET Metalwork & Masonry Scholarship",
            category = "TRAINING",
            location = "Kamashi Zone (Kamashi)",
            description = "Fully funded 6-month certification program in modern fabrication, carpentry, and masonry.",
            requirements = "Kamashi resident, aged 18-29, minimum 10th-grade completion certificate.",
            organization = "Benishangul-Gumuz Technical Vocational Bureau"
        ),
        Opportunity(
            id = "opp_3",
            title = "GERD Eco-Development Officer",
            category = "JOBS",
            location = "Metekel Zone (Guba Woreda)",
            description = "Job placements around the Grand Ethiopian Renaissance Dam reservoir focusing on eco-tourism and resource management.",
            requirements = "Fluency in local languages, Social Science or Environmental degree, aged 21-35.",
            organization = "Ministry of Tourism & BGR Youth Council"
        ),
        Opportunity(
            id = "opp_4",
            title = "Assosa University Tech Incubator Grant",
            category = "SCHOLARSHIPS",
            location = "Assosa Zone (Assosa)",
            description = "Startup mentorship program providing modern co-working space, high-speed internet, and 150,000 Birr equity-free seed funding.",
            requirements = "Youth founders with dynamic solutions in agriculture-tech, solar power, or mobile-first services.",
            organization = "Assosa University & Ministry of Innovation"
        ),
        Opportunity(
            id = "opp_5",
            title = "Advanced Bamboo Craftsmanship Course",
            category = "TRAINING",
            location = "Mao-Komo Special Woreda",
            description = "Specialized training in sustainable bamboo processing, modern furniture design, and commercial market distribution.",
            requirements = "Youth resident of Mao-Komo Special Woreda, passion for craftsmanship, age 18-35.",
            organization = "BGR Small & Medium Enterprises Development Agency"
        ),
        Opportunity(
            id = "opp_6",
            title = "Gilgel Beles Youth Association Leader",
            category = "JOBS",
            location = "Metekel Zone (Gilgel Beles)",
            description = "Coordinate woreda-level youth councils, organize leadership dialogues, and monitor development schemes.",
            requirements = "Excellent community organizing skills, fluent in regional dialects, Bachelor's in Management/Sociology.",
            organization = "BGR Youth & Sports Bureau"
        )
    )

    private val _opportunities = MutableStateFlow(defaultOpportunities)
    val opportunities = _opportunities.asStateFlow()

    // --- Search & Filters ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    // --- Room Bookmarks Stream ---
    val bookmarkedIds: StateFlow<Set<String>> = repository.allBookmarks
        .combine(MutableStateFlow(emptySet<String>())) { bookmarks, _ ->
            bookmarks.map { it.id }.toSet()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val bookmarkedOpportunities: StateFlow<List<BookmarkOpportunity>> = repository.allBookmarks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleBookmark(opportunity: Opportunity) {
        viewModelScope.launch {
            val isCurrentlyBookmarked = bookmarkedIds.value.contains(opportunity.id)
            if (isCurrentlyBookmarked) {
                repository.removeBookmarkById(opportunity.id)
            } else {
                repository.addBookmark(
                    BookmarkOpportunity(
                        id = opportunity.id,
                        title = opportunity.title,
                        category = opportunity.category,
                        location = opportunity.location,
                        description = opportunity.description,
                        requirements = opportunity.requirements,
                        organization = opportunity.organization
                    )
                )
            }
        }
    }

    // --- Profile/Registration Stream ---
    val userRegistration: StateFlow<CouncilRegistration?> = repository.userRegistration
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun registerMember(name: String, age: Int, gender: String, zone: String, woreda: String, education: String, skills: String) {
        viewModelScope.launch {
            val reg = CouncilRegistration(
                fullName = name,
                age = age,
                gender = gender,
                zone = zone,
                woreda = woreda,
                education = education,
                skills = skills
            )
            repository.registerUser(reg)
        }
    }

    fun deleteMember() {
        viewModelScope.launch {
            repository.unregisterUser()
        }
    }

    // --- Peace Pledge Stream ---
    val peacePledge: StateFlow<PeacePledge?> = repository.peacePledge
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun signPledge(fullName: String) {
        viewModelScope.launch {
            repository.signPeacePledge(fullName)
        }
    }

    // --- Constructive Ideas Board ---
    val constructiveIdeas: StateFlow<List<ConstructiveIdea>> = repository.constructiveIdeas
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun postIdea(userName: String, userZone: String, title: String, description: String) {
        viewModelScope.launch {
            repository.submitIdea(userName, userZone, title, description)
        }
    }

    fun likeIdea(id: Int) {
        viewModelScope.launch {
            repository.likeIdea(id)
        }
    }

    // --- Dynamic News Articles ---
    val allNews: StateFlow<List<NewsArticle>> = repository.allNews
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun postNews(title: String, tag: String, description: String, date: String) {
        viewModelScope.launch {
            repository.addNews(title, tag, description, date)
        }
    }

    fun deleteNews(id: Int) {
        viewModelScope.launch {
            repository.deleteNews(id)
        }
    }

    // --- Gemini AI Chat Advisor ---
    private val _chatHistory = MutableStateFlow<List<GeminiContent>>(emptyList())
    val chatHistory = _chatHistory.asStateFlow()

    private val _isAdvisorTyping = MutableStateFlow(false)
    val isAdvisorTyping = _isAdvisorTyping.asStateFlow()

    fun askAdvisor(message: String) {
        if (message.isBlank()) return

        // Add user query to history
        val userTurn = GeminiContent(parts = listOf(GeminiPart(text = message)), role = "user")
        val currentHistory = _chatHistory.value
        _chatHistory.value = currentHistory + userTurn
        _isAdvisorTyping.value = true

        viewModelScope.launch {
            val reply = repository.askYouthAdvisor(currentHistory, message)
            val modelTurn = GeminiContent(parts = listOf(GeminiPart(text = reply)), role = "model")
            _chatHistory.value = _chatHistory.value + modelTurn
            _isAdvisorTyping.value = false
        }
    }

    fun clearChat() {
        _chatHistory.value = emptyList()
    }
}

class ViewModelFactory(private val repository: YouthCouncilRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(YouthCouncilViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return YouthCouncilViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
