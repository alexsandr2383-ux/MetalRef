package com.metalref.app.data.db.dao


import androidx.room.*
import com.metalref.app.data.db.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY sortOrder ASC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Delete
    suspend fun delete(favorite: FavoriteEntity)

    @Query("UPDATE favorites SET sortOrder = :order WHERE id = :id")
    suspend fun updateOrder(id: Int, order: Int)

    @Query("UPDATE favorites SET customLabel = :label WHERE id = :id")
    suspend fun updateLabel(id: Int, label: String)

    @Query("SELECT * FROM favorites WHERE itemType = :type AND itemId = :itemId LIMIT 1")
    suspend fun findFavorite(type: String, itemId: String): FavoriteEntity?
}