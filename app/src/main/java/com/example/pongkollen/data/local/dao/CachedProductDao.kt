package com.example.pongkollen.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import com.example.pongkollen.data.local.entity.CachedProductEntity

@Dao
interface CachedProductDao {

    @Query("SELECT * FROM cached_products WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): CachedProductEntity?

    @Upsert
    suspend fun upsert(product: CachedProductEntity)

    @Query("SELECT * FROM cached_products ORDER BY lastUpdatedMillis DESC")
    fun observeAll(): Flow<List<CachedProductEntity>>

    @Query("SELECT * FROM cached_products WHERE nameSv LIKE '%' || :query || '%' ORDER BY nameSv ASC")
    fun searchByName(query: String): Flow<List<CachedProductEntity>>
}
