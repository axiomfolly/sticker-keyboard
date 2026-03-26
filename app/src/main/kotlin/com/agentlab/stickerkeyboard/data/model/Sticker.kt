package com.agentlab.stickerkeyboard.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stickers",
    foreignKeys = [
        ForeignKey(
            entity = StickerPack::class,
            parentColumns = ["id"],
            childColumns = ["packId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("packId")]
)
data class Sticker(
    @PrimaryKey val id: String,
    val packId: String,
    val filename: String,
    val filePath: String,
    val addedAt: Long = System.currentTimeMillis()
)
