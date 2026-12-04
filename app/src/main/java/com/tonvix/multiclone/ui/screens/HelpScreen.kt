package com.tonvix.multiclone.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tonvix.multiclone.ui.CloneViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    viewModel: CloneViewModel,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bantuan & Batasan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
        ) {
            HelpSection(
                "Cara kerja virtual space",
                "MultiClone menyalin APK aplikasi yang kamu pilih ke ruang " +
                    "virtual privat di dalam penyimpanan MultiClone " +
                    "(filesDir/virtual_space/<id-clone>/). Tiap clone punya " +
                    "direktori data dan cache sendiri, jadi akun dan data " +
                    "tiap clone terpisah. Tidak pakai Work Profile, tidak " +
                    "pakai root, tidak butuh ADB.",
            )
            HelpSection(
                "Status engine di build ini",
                "Engine: ${viewModel.engineName}\n\n" +
                    "Build ini memakai Container Lokal: APK clone bisa " +
                    "disalin, diperiksa, dan DEX-nya bisa dimuat di dalam " +
                    "proses MultiClone. Menjalankan aplikasi sampai tampil " +
                    "penuh butuh engine BlackBox (native hooks) — lihat " +
                    "bagian di bawah.",
            )
            HelpSection(
                "Batasan jujur — baca dulu",
                "• WhatsApp: di dalam virtual space, WhatsApp bisa " +
                    "mendeteksi lingkungan virtual dan meminta verifikasi " +
                    "ulang. Nomor tiap clone harus berbeda (satu nomor = " +
                    "satu akun). Cadangan (backup) chat dari aplikasi asli " +
                    "tidak terbawa otomatis.\n" +
                    "• Muse / aplikasi AI: login akun terpisah per clone, " +
                    "tapi layanan Google (Play Services) di dalam virtual " +
                    "space hanya tiruan — login Google bisa gagal.\n" +
                    "• Notifikasi: clone tidak selalu dapat notifikasi " +
                    "tepat waktu karena prosesnya hidup di dalam host.\n" +
                    "• Aplikasi bank dan aplikasi yang memakai Play " +
                    "Integrity / deteksi root / lingkungan aman kemungkinan " +
                    "besar TIDAK BISA jalan di virtual space mana pun — " +
                    "bukan cuma di MultiClone.\n" +
                    "• Tidak ada jaminan 100% untuk aplikasi apa pun. " +
                    "Itu berlaku juga untuk Parallel Space dan aplikasi " +
                    "sejenis.",
            )
            HelpSection(
                "Mengaktifkan engine BlackBox (opsional, lanjutan)",
                "1. Clone repo ALEX5402/NewBlackbox (Apache-2.0).\n" +
                    "2. Build modul Bcore jadi AAR (butuh NDK 29.0.13846066).\n" +
                    "3. Taruh AAR di app/libs/ lalu build ulang MultiClone.\n" +
                    "4. MultiClone otomatis mendeteksi BlackBox lewat " +
                    "reflection dan memakai installPackageAsUser + " +
                    "launchApk untuk peluncuran penuh.\n\n" +
                    "Detail lengkap: docs/engine/BLACKBOX_INTEGRATION.md " +
                    "di dalam repo. Catatan: upstream sendiri menulis " +
                    "stabilitas belum teruji ekstensif dan menyarankan " +
                    "targetSdk 28 untuk kompatibilitas terbaik — itu " +
                    "bertabrakan dengan targetSdk 34 MultiClone, jadi " +
                    "integrasi ini harus diuji per aplikasi.",
            )
            HelpSection(
                "Gratis, tanpa apa-apa",
                "MultiClone 100% gratis: tanpa paywall, tanpa langganan, " +
                    "tanpa pembelian dalam aplikasi, tanpa iklan, tanpa " +
                    "akun, tanpa server. Semua proses cloning berjalan " +
                    "lokal di HP kamu.",
            )
        }
    }
}

@Composable
private fun HelpSection(title: String, body: String) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(6.dp))
    Text(body, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(20.dp))
}
