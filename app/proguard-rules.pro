# Add project specific ProGuard rules here.
# R8/minify belum diaktifkan di build release v1.0.0 (isMinifyEnabled=false),
# file ini disiapkan untuk rilis berikutnya.
-keep class com.tonvix.multiclone.** { *; }
# BlackBox engine memakai reflection — jangan strip kalau AAR dipasang.
-keep class top.niunaijun.blackbox.** { *; }
-keepclassmembers class top.niunaijun.blackbox.** { *; }
-keep class top.niunaijun.blackbox.BlackBoxCore { *; }
-keep class top.niunaijun.blackbox.entity.pm.InstallResult { *; }
-keep class top.niunaijun.blackbox.app.configuration.ClientConfiguration { *; }
-keep class top.niunaijun.blackbox.core.env.BEnvironment { *; }
# v1.0.2: R8 melaporkan R class library ini sebagai hilang saat minify —
# AAR modern tidak membawa R class terkompilasi (hanya R.txt); resource-nya
# tetap masuk APK, jadi aman diabaikan.
-dontwarn androidx.appcompat.resources.R$*
-dontwarn androidx.constraintlayout.widget.R$*
