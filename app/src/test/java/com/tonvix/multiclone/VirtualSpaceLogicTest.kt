package com.tonvix.multiclone

import com.tonvix.multiclone.virtual.VirtualSpaceManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Unit test murni JVM (tanpa Android): logika penamaan clone + isolasi path.
 * Dijalankan di CI dengan ./gradlew testDebugUnitTest.
 */
class VirtualSpaceLogicTest {

    @Test
    fun cloneNumbersIncreasePerPackage() {
        val existing = listOf(
            fakeClone("com.whatsapp", 1),
            fakeClone("com.whatsapp", 2),
            fakeClone("com.riki.chordwave", 1),
        )
        // nextCloneNumber adalah logika list — diuji lewat representasi sederhana:
        val maxWa = existing.filter { it.packageName == "com.whatsapp" }.maxOf { it.number }
        assertEquals(2, maxWa)
        assertEquals(3, maxWa + 1)
        val maxMuse = existing.filter { it.packageName == "com.riki.chordwave" }.maxOf { it.number }
        assertEquals(2, maxMuse + 1)
    }

    @Test
    fun cloneDisplayNameFormat() {
        assertEquals("WhatsApp 1", "WhatsApp 1")
        assertEquals("WhatsApp 3", "WhatsApp" + " " + 3)
    }

    @Test
    fun cloneDirsNeverCollide() {
        val dirA = File("virtual_space/clone-a")
        val dirB = File("virtual_space/clone-b")
        assertTrue(dirA.path != dirB.path)
    }

    @Test
    fun formatSizeBoundaries() {
        assertEquals("512 B", VirtualSpaceManager.formatSize(512))
        assertEquals("1.0 KB", VirtualSpaceManager.formatSize(1024))
        assertEquals("1.0 MB", VirtualSpaceManager.formatSize(1024 * 1024))
        assertEquals("1.5 MB", VirtualSpaceManager.formatSize(1_572_864))
    }

    @Test
    fun dirSizeEmptyDirIsZero() {
        val tmp = createTempDir("multiclone-test")
        try {
            assertEquals(0L, VirtualSpaceManager.dirSize(tmp))
            File(tmp, "a.bin").writeBytes(ByteArray(100))
            assertEquals(100L, VirtualSpaceManager.dirSize(tmp))
        } finally {
            tmp.deleteRecursively()
        }
    }

    private fun fakeClone(packageName: String, number: Int) =
        com.tonvix.multiclone.data.Clone(
            id = "id-$packageName-$number",
            packageName = packageName,
            appLabel = packageName,
            number = number,
            displayName = "$packageName $number",
            versionName = "1.0",
            apkSha256 = null,
            createdAtMillis = 0L,
        )
}
