package com.agentlab.stickerkeyboard.data.db

import androidx.room.*
import com.agentlab.stickerkeyboard.data.model.Sticker
import com.agentlab.stickerkeyboard.data.model.StickerPack
import kotlinx.coroutines.flow.Flow

@Dao
interface StickerPackDao {
    @Query("SELECT * FROM sticker_packs ORDER BY createdAt DESC")
    fun getAllPacks(): Flow<List<StickerPack>>

    @Query("SELECT * FROM sticker_packs ORDER BY createdAt DESC")
    suspend fun getAllPacksOnce(): List<StickerPack>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPack(pack: StickerPack)

    @Delete
    suspend fun deletePack(pack: StickerPack)
}

@Dao
interface StickerDao {
    @Query("SELECT * FROM stickers WHERE packId = :packId ORDER BY addedAt DESC")
    fun getStickersForPack(packId: String): Flow<List<Sticker>>

    @Query("SELECT * FROM stickers WHERE packId = :packId ORDER BY addedAt DESC")
    suspend fun getStickersForPackOnce(packId: String): List<Sticker>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSticker(sticker: Sticker)

    @Delete
    suspend fun deleteSticker(sticker: Sticker)

    @Query("DELETE FROM stickers WHERE packId = :packId")
    suspend fun deleteStickersForPack(packId: String)
}
