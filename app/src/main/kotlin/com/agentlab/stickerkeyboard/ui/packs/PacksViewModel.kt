package com.agentlab.stickerkeyboard.ui.packs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agentlab.stickerkeyboard.data.db.StickerDatabase
import com.agentlab.stickerkeyboard.data.model.StickerPack
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class PacksViewModel(application: Application) : AndroidViewModel(application) {
    private val db = StickerDatabase.getInstance(application)
    private val packDao = db.stickerPackDao()
    private val stickerDao = db.stickerDao()

    val packs = packDao.getAllPacks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createPack(name: String, category: String) {
        viewModelScope.launch {
            val pack = StickerPack(
                id = UUID.randomUUID().toString().replace("-", ""),
                name = name,
                category = category
            )
            packDao.insertPack(pack)
        }
    }

    fun deletePack(pack: StickerPack) {
        viewModelScope.launch {
            // Delete sticker files
            val stickers = stickerDao.getStickersForPackOnce(pack.id)
            stickers.forEach { java.io.File(it.filePath).delete() }
            // Delete pack dir
            val packDir = java.io.File(
                getApplication<Application>().filesDir,
                "sticker_packs/${pack.id}"
            )
            packDir.deleteRecursively()
            // Delete from DB
            packDao.deletePack(pack)
        }
    }
}
