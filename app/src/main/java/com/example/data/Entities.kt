package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "bookmarked_opportunities")
data class BookmarkOpportunity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val location: String,
    val description: String,
    val requirements: String,
    val organization: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "council_registration")
data class CouncilRegistration(
    @PrimaryKey val id: Int = 1, // Only 1 local user profile is supported
    val fullName: String,
    val age: Int,
    val gender: String,
    val zone: String,
    val woreda: String,
    val education: String,
    val skills: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "peace_pledges")
data class PeacePledge(
    @PrimaryKey val id: Int = 1, // Only 1 status
    val signedName: String,
    val isSigned: Boolean,
    val signedTimestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "constructive_ideas")
data class ConstructiveIdea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName: String,
    val userZone: String,
    val ideaTitle: String,
    val ideaDescription: String,
    val likesCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "news_articles")
data class NewsArticle(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val tag: String,
    val description: String,
    val date: String,
    val timestamp: Long = System.currentTimeMillis()
) : Serializable
