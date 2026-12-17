package de.mm20.launcher2.backup

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert
import org.junit.Test
import java.io.File
import java.io.IOException

class BackupComponentRunnerTest {

    @Test
    fun componentFailuresAreIsolatedAndLaterComponentsStillRun() = runBlocking {
        val completed = mutableListOf<String>()
        val failures = mutableListOf<String>()
        val components = listOf(
            NamedBackupable("first"),
            NamedBackupable("broken"),
            NamedBackupable("last"),
        )

        runBackupableComponents(
            components = components,
            action = { component ->
                if (component.name == "broken") throw IOException("component failure")
                completed += component.name
            },
            onFailure = { component, _ -> failures += component.name },
        )

        Assert.assertEquals(listOf("first", "last"), completed)
        Assert.assertEquals(listOf("broken"), failures)
    }

    @Test
    fun cancellationIsPropagatedInsteadOfBeingTreatedAsAComponentFailure() = runBlocking {
        val failures = mutableListOf<String>()
        val cancellation = CancellationException("restore cancelled")

        val thrown = Assert.assertThrows(CancellationException::class.java) {
            runBlocking {
                runBackupableComponents(
                    components = listOf(NamedBackupable("cancel")),
                    action = { throw cancellation },
                    onFailure = { component, _ -> failures += component.name },
                )
            }
        }

        Assert.assertSame(cancellation, thrown)
        Assert.assertTrue(failures.isEmpty())
    }

    private class NamedBackupable(val name: String) : Backupable {
        override suspend fun backup(toDir: File) = Unit
        override suspend fun restore(fromDir: File) = Unit
    }
}
