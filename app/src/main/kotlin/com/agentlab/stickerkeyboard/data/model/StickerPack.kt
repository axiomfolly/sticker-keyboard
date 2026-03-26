package com.agentlab.stickerkeyboard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sticker_packs")
data class StickerPack(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val createdAt: Long = System.currentTimeMillis()
)
