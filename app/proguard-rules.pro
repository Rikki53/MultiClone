# Add project specific ProGuard rules here.
# R8/minify belum diaktifkan di build release v1.0.0 (isMinifyEnabled=false),
# file ini disiapkan untuk rilis berikutnya.
-keep class com.tonvix.multiclone.** { *; }
# BlackBox engine memakai reflection — jangan strip kalau AAR dipasang.
-keep class top.niunaijun.blackbox.** { *; }
