package com.metalref.app.data.db.entity


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemType: String,
    val itemId: String,
    val customLabel: String?,
    val sortOrder: Int,
    val groupName: String?,
    val createdAt: Long = System.currentTimeMillis()
)