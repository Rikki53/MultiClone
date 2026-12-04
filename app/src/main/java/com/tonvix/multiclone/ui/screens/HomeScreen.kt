package com.tonvix.multiclone.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tonvix.multiclone.data.Clone
import com.tonvix.multiclone.ui.CloneViewModel
import com.tonvix.multiclone.ui.components.AppIconDrawable

/**
 * Beranda ala Parallel Space: grid ikon clone saja.
 * Tap ikon = Buka. Tekan lama ikon = menu (Hapus Data / Hapus Cache / Hapus Clone).
 * Tidak ada lagi tombol teks di kartu — itulah yang bikin tampilan menumpuk.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CloneViewModel,
    onAddClone: () -> Unit,
    onHelp: () -> Unit,
) {
    val clones by viewModel.clones.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var cloneToDelete by remember { mutableStateOf<Clone?>(null) }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeStatusMessage()
        }
    }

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
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onAddClone) { Text("Buat Clone Pertama") }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    items(clones, key = { it.id }) { clone ->
                        CloneTile(
                            clone = clone,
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

/** Satu tile ikon: ikon asli aplikasi + nama + badge nomor. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CloneTile(
    clone: Clone,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    onClearData: () -> Unit,
    onClearCache: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Box {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.combinedClickable(
                onClick = onOpen,
                onLongClick = { showMenu = true },
            ),
        ) {
            Box(modifier = Modifier.size(72.dp)) {
                CloneAppIcon(
                    clone = clone,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp)),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        clone.number.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                clone.displayName,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
        ) {
            DropdownMenuItem(
                text = { Text("Hapus Data") },
                onClick = { showMenu = false; onClearData() },
            )
            DropdownMenuItem(
                text = { Text("Hapus Cache") },
                onClick = { showMenu = false; onClearCache() },
            )
            DropdownMenuItem(
                text = { Text("Hapus Clone") },
                onClick = { showMenu = false; onDelete() },
            )
        }
    }
}

/** Ikon asli aplikasi yang digandakan; fallback lingkaran nomor kalau ikon tak ada. */
@Composable
private fun CloneAppIcon(clone: Clone, modifier: Modifier) {
    val context = LocalContext.current
    val icon = remember(clone.packageName) {
        runCatching { context.packageManager.getApplicationIcon(clone.packageName) }.getOrNull()
    }
    if (icon != null) {
        AppIconDrawable(
            icon = icon,
            modifier = modifier,
            contentDescription = clone.displayName,
        )
    } else {
        Box(
            modifier = modifier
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
    }
}
