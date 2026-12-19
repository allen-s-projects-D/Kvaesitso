package io.github.allen_s_projects_d.milauncher.debug

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DebugInformationDumper {

    suspend fun dump(context: Context): String {
        val df = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US)
        val file = File(
            context.getExternalFilesDir(null),
            "kvaesitso-log-${df.format(Date(System.currentTimeMillis()))}"
        )
        withContext(Dispatchers.IO) {
            file.outputStream().writer().use { fos ->
                fos.write("Device: ${Build.DEVICE}\n")
                fos.write("SDK version: ${Build.VERSION.SDK_INT}\n")
                fos.write("====================================\n")
                Runtime.getRuntime().exec("/system/bin/logcat -d").inputStream.bufferedReader()
                    .use { input ->
                        var line = input.readLine()
                        while (line != null) {
                            fos.write("${line}\n")
                            line = input.readLine()
                        }
                    }
            }
        }
        return file.absolutePath
    }

    suspend fun exportDatabases(context: Context): String {
        val df = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.US)
        val exportFile = File(
            context.getExternalFilesDir(null),
            "room-${df.format(Date(System.currentTimeMillis()))}.db"
        )
        withContext(Dispatchers.IO) {
            context.getDatabasePath("room").copyTo(exportFile)
        }
        return exportFile.absolutePath
    }

}
