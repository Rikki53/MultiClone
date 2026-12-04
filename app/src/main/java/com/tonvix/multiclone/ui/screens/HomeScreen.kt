package com.tonvix.multiclone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tonvix.multiclone.data.Clone
import com.tonvix.multiclone.ui.CloneViewModel
import com.tonvix.multiclone.virtual.VirtualSpaceManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CloneViewModel,
    onAddClone: () -> Unit,
    onHelp: () -> Unit,
) {
    val clones by viewModel.clones.collectAsState()
    val sizes by viewModel.cloneSizes.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var cloneToDelete by remember { mutableStateOf<Clone?>(null) }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeStatusMessage()
        }
    }
    LaunchedEffect(clones) { viewModel.refreshCloneSizes() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MultiClone") },
                actions = {
                    IconButton(onClick = onHelp) {
                        Icon(Icons.Filled.Help, contentDescription = "Bantuan")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClone) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah clone")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                "Gandakan aplikasi, akun tetap terpisah",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Engine: ${viewModel.engineName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))

            if (clones.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Belum ada clone", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Ketuk + untuk menggandakan WhatsApp, Muse, atau aplikasi lain.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onAddClone) { Text("Buat Clone Pertama") }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(clones, key = { it.id }) { clone ->
                        CloneCard(
                            clone = clone,
                            sizeText = VirtualSpaceManager.formatSize(sizes[clone.id] ?: 0L),
                            onOpen = { viewModel.openClone(clone) },
                            onDelete = { cloneToDelete = clone },
                            onClearData = { viewModel.clearCloneData(clone) },
                            onClearCache = { viewModel.clearCloneCache(clone) },
                        )
                    }
                }
            }
        }
    }

    cloneToDelete?.let { clone ->
        AlertDialog(
            onDismissRequest = { cloneToDelete = null },
            title = { Text("Hapus ${clone.displayName}?") },
            text = { Text("Clone dan semua datanya di dalam virtual space akan dihapus. Aplikasi asli tidak tersentuh.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteClone(clone)
                    cloneToDelete = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { cloneToDelete = null }) { Text("Batal") }
            },
        )
    }
}

@Composable
private fun CloneCard(
    clone: Clone,
    sizeText: String,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onClearData: () -> Unit,
    onClearCache: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        clone.number.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(clone.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(clone.packageName, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Ukuran virtual: $sizeText",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus clone")
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpen) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Buka")
                }
                OutlinedButton(onClick = onClearData) { Text("Hapus Data") }
                OutlinedButton(onClick = onClearCache) { Text("Hapus Cache") }
            }
        }
    }
}
