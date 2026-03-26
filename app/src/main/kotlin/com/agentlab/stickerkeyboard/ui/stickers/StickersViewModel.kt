package com.agentlab.stickerkeyboard.ui.stickers

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.agentlab.stickerkeyboard.data.db.StickerDatabase
import com.agentlab.stickerkeyboard.data.model.Sticker
import com.agentlab.stickerkeyboard.util.ImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class StickersViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val db = StickerDatabase.getInstance(application)
    private val stickerDao = db.stickerDao()
    val packId: String = savedStateHandle["packId"] ?: ""

    val stickers = stickerDao.getStickersForPack(packId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addStickers(uris: List<Uri>) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val context = getApplication<Application>()
                val packDir = File(context.filesDir, "sticker_packs/$packId")
                packDir.mkdirs()

                uris.forEach { uri ->
                    val filename = "${UUID.randomUUID().toString().replace("-", "")}.webp"
                    val destFile = File(packDir, filename)
                    val success = ImageProcessor.processAndSave(context, uri, destFile)
                    if (success) {
                        val sticker = Sticker(
                            id = UUID.randomUUID().toString().replace("-", ""),
                            packId = packId,
                            filename = filename,
                            filePath = destFile.absolutePath
                        )
                        stickerDao.insertSticker(sticker)
                    }
                }
            }
        }
    }

    fun deleteSticker(sticker: Sticker) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                File(sticker.filePath).delete()
                stickerDao.deleteSticker(sticker)
            }
        }
    }
}
