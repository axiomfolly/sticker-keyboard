package com.agentlab.stickerkeyboard.keyboard

import android.content.ClipDescription
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.agentlab.stickerkeyboard.R
import com.agentlab.stickerkeyboard.data.db.StickerDatabase
import com.agentlab.stickerkeyboard.data.model.Sticker
import com.agentlab.stickerkeyboard.data.model.StickerPack
import kotlinx.coroutines.*
import java.io.File
import androidx.core.content.FileProvider
import android.inputmethodservice.InputMethodService

class ImageKeyboardService : InputMethodService() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var db: StickerDatabase
    private lateinit var stickerAdapter: StickerAdapter
    private lateinit var packTabsContainer: LinearLayout

    private var packs: List<StickerPack> = emptyList()
    private var selectedPackId: String? = null

    override fun onCreate() {
        super.onCreate()
        db = StickerDatabase.getInstance(applicationContext)
    }

    override fun onCreateInputView(): View {
        val view = LayoutInflater.from(this).inflate(R.layout.keyboard_view, null)

        packTabsContainer = view.findViewById(R.id.pack_tabs_container)

        val recyclerView = view.findViewById<RecyclerView>(R.id.stickers_grid)
        stickerAdapter = StickerAdapter { sticker -> sendSticker(File(sticker.filePath)) }
        recyclerView.apply {
            layoutManager = GridLayoutManager(this@ImageKeyboardService, 4)
            adapter = stickerAdapter
        }

        val closeButton = view.findViewById<Button>(R.id.close_keyboard_button)
        closeButton.setOnClickListener { requestHideSelf(0) }

        loadPacks()

        return view
    }

    private fun loadPacks() {
        serviceScope.launch {
            packs = withContext(Dispatchers.IO) {
                db.stickerPackDao().getAllPacksOnce()
            }
            refreshPackTabs()
            if (packs.isNotEmpty()) {
                selectPack(packs[0].id)
            }
        }
    }

    private fun refreshPackTabs() {
        packTabsContainer.removeAllViews()
        packs.forEach { pack ->
            val tab = TextView(this).apply {
                text = pack.name
                setPadding(32, 16, 32, 16)
                setTextColor(0xFFFFFFFF.toInt())
                setBackgroundColor(0xFF1A1A1A.toInt())
                setOnClickListener { selectPack(pack.id) }
            }
            packTabsContainer.addView(tab)
        }
    }

    private fun selectPack(packId: String) {
        selectedPackId = packId
        // Update tab appearance
        for (i in 0 until packTabsContainer.childCount) {
            val tab = packTabsContainer.getChildAt(i) as? TextView ?: continue
            val pack = packs.getOrNull(i) ?: continue
            tab.setBackgroundColor(
                if (pack.id == packId) 0xFFFF6B00.toInt() else 0xFF1A1A1A.toInt()
            )
        }
        loadStickersForPack(packId)
    }

    private fun loadStickersForPack(packId: String) {
        serviceScope.launch {
            val stickers = withContext(Dispatchers.IO) {
                db.stickerDao().getStickersForPackOnce(packId)
            }
            stickerAdapter.submitList(stickers)
        }
    }

    private fun sendSticker(file: File) {
        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo ?: return

        val uri = FileProvider.getUriForFile(
            applicationContext,
            "${packageName}.fileprovider",
            file
        )

        val mimeType = "image/webp"
        val inputContentInfo = InputContentInfoCompat(
            uri,
            ClipDescription("sticker", arrayOf(mimeType)),
            null
        )

        InputConnectionCompat.commitContent(
            ic,
            editorInfo,
            inputContentInfo,
            InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION,
            null
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
