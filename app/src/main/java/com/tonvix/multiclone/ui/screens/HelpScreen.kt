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
                "MultiClone menginstall aplikasi yang kamu pilih ke dalam " +
                    "virtual space engine BlackBox — base APK beserta " +
                    "semua split APK-nya disalin engine, jadi aplikasi " +
                    "App Bundle (WhatsApp, Muse, dsb.) terinstall utuh. " +
                    "Tiap clone berjalan di bawah user virtual sendiri " +
                    "(userId 0, 1, 2, ...), jadi akun dan data tiap clone " +
                    "terpisah. Tidak pakai Work Profile, tidak pakai root, " +
                    "tidak butuh ADB.",
            )
            HelpSection(
                "Status engine di build ini",
                "Engine: ${viewModel.engineName}\n\n" +
                    "Build ini memakai engine BlackBox penuh (NewBlackbox, " +
                    "ALEX5402, pin 89b59836 + patch split-APK MaxCloner). " +
                    "Clone diinstall ke dalam virtual space engine dan " +
                    "diluncurkan langsung dari sana — ketuk ikon clone " +
                    "untuk membuka aplikasinya.\n\n" +
                    "Kalau engine gagal start saat aplikasi dibuka, " +
                    "MultiClone jalan dalam mode terbatas: membuat dan " +
                    "membuka clone ditolak dengan pesan yang jelas. " +
                    "Tutup total aplikasi lalu buka lagi.",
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
                "Clone lama (dibuat sebelum v1.0.2)",
                "Clone yang dibuat di v1.0.1/v1.0.2 hanya berupa salinan " +
                    "file APK di penyimpanan privat, bukan install engine — " +
                    "jadi TIDAK BISA dibuka lewat engine BlackBox. Kalau " +
                    "kamu mengetuknya, aplikasi akan menjelaskan bahwa " +
                    "clone itu perlu dibuat ulang. Hapus clone lama itu " +
                    "lalu buat baru; clone baru langsung bisa dibuka.",
            )
            HelpSection(
                "Atribusi (open source)",
                "Engine virtual: NewBlackbox oleh ALEX5402 " +
                    "(github.com/ALEX5402/NewBlackbox), Apache License 2.0.\n" +
                    "Patch split-APK: MaxCloner " +
                    "(github.com/ashiquesheriefofficial-max/MaxCloner), " +
                    "Apache License 2.0.\n" +
                    "FreeReflection (tiann/FreeReflection), Apache License 2.0.\n" +
                    "Atribusi lengkap: file NOTICE di dalam repo MultiClone.",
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
