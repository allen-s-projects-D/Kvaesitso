package io.github.allen_s_projects_d.milauncher.database.migrations

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import io.github.allen_s_projects_d.milauncher.ktx.toBytes
import io.github.allen_s_projects_d.milauncher.preferences.WidgetScreenTarget

class Migration_30_31 : Migration(30, 31) {

    override suspend fun migrate(connection: SQLiteConnection) {

        connection.prepare(
            """
            UPDATE Widget 
            SET parentId = ? 
            WHERE parentId IS NULL    
            """.trimIndent()
        ).use {
            it.bindBlob(1, WidgetScreenTarget.Default.id.toBytes())
            it.step()
        }
    }
}
