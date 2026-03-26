package com.agentlab.stickerkeyboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.agentlab.stickerkeyboard.data.db.StickerDatabase
import com.agentlab.stickerkeyboard.data.model.StickerPack
import com.agentlab.stickerkeyboard.util.ImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ShareActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val imageUri: Uri? = if (intent?.action == Intent.ACTION_SEND) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        } else null

        if (imageUri == null) {
            Toast.makeText(this, "No image received", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val db = StickerDatabase.getInstance(applicationContext)

        setContent {
            var packs by remember { mutableStateOf<List<StickerPack>>(emptyList()) }
            var isProcessing by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                packs = withContext(Dispatchers.IO) {
                    db.stickerPackDao().getAllPacksOnce()
                }
            }

            MaterialTheme {
                Surface(color = Color(0xFF0D0D0D)) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            "Add to Pack",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(Modifier.height(16.dp))

                        if (isProcessing) {
                            CircularProgressIndicator(color = Color(0xFFFF6B00))
                        } else if (packs.isEmpty()) {
                            Text("No packs yet. Create one in the app first.", color = Color.Gray)
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(packs) { pack ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                isProcessing = true
                                                lifecycleScope.launch {
                                                    addTopack(db, imageUri, pack.id)
                                                    finish()
                                                }
                                            },
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFF1A1A1A)
                                        )
                                    ) {
                                        Text(
                                            text = pack.name,
                                            color = Color.White,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun addTopack(db: StickerDatabase, uri: Uri, packId: String) {
        withContext(Dispatchers.IO) {
            val packDir = File(filesDir, "sticker_packs/$packId")
            packDir.mkdirs()
            val filename = "${UUID.randomUUID().toString().replace("-", "")}.webp"
            val destFile = File(packDir, filename)
            val success = ImageProcessor.processAndSave(applicationContext, uri, destFile)
            if (success) {
                val sticker = com.agentlab.stickerkeyboard.data.model.Sticker(
                    id = UUID.randomUUID().toString().replace("-", ""),
                    packId = packId,
                    filename = filename,
                    filePath = destFile.absolutePath
                )
                db.stickerDao().insertSticker(sticker)
            }
        }
    }
}
