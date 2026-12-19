package io.github.allen_s_projects_d.milauncher.backup

import org.junit.Assert
import org.junit.Test

class BackupCompatibilityTest {

    @Test
    fun currentFormatIsFullyCompatible() {
        Assert.assertEquals(BackupCompatibility.Compatible, checkBackupCompatibility("1.9", "1.9"))
    }

    @Test
    fun differentMinorVersionIsPartiallyCompatible() {
        Assert.assertEquals(BackupCompatibility.PartiallyCompatible, checkBackupCompatibility("1.8", "1.9"))
        Assert.assertEquals(BackupCompatibility.PartiallyCompatible, checkBackupCompatibility("1.10", "1.9"))
    }

    @Test
    fun differentMajorVersionIsIncompatible() {
        Assert.assertEquals(BackupCompatibility.Incompatible, checkBackupCompatibility("2.0", "1.9"))
    }

    @Test
    fun malformedVersionsAreIncompatible() {
        listOf("", "1", "1.9.2", "one.two", "-1.2", "1.-2", " 1.9").forEach { version ->
            Assert.assertEquals(
                "Unexpected compatibility for '$version'",
                BackupCompatibility.Incompatible,
                checkBackupCompatibility(version, "1.9"),
            )
        }
    }
}
