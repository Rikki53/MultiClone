package com.tonvix.multiclone.virtual

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.tonvix.multiclone.ui.theme.MultiCloneTheme

/**
 * Layar status peluncuran clone. Ini BUKAN aplikasi asli — ini layar
 * MultiClone yang menjelaskan hasil percobaan container secara jujur.
 */
class VirtualHostActivity : ComponentActivity() {

    companion object {
        const val EXTRA_CLONE_ID = "clone_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_MESSAGE = "message"
        const val EXTRA_DETAIL = "detail"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val message = intent.getStringExtra(EXTRA_MESSAGE).orEmpty()
        val detail = intent.getStringExtra(EXTRA_DETAIL).orEmpty()
        setContent {
            MultiCloneTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HostStatusScreen(
                        title = title,
                        message = message,
                        detail = detail,
                        onClose = { finish() },
                    )
                }
            }
        }
    }
}

@Composable
private fun HostStatusScreen(
    title: String,
    message: String,
    detail: String,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            "Detail pemeriksaan container:",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "Langkah berikutnya: pasang engine BlackBox (lihat Bantuan > " +
                "Engine Virtual di aplikasi) lalu coba lagi. Clone dan datanya " +
                "tetap tersimpan dan tidak hilang.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onClose) { Text("Kembali") }
    }
}
