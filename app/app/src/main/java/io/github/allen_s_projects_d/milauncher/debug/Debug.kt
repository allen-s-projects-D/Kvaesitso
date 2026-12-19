package io.github.allen_s_projects_d.milauncher.debug

import android.os.StrictMode
import android.util.Log

// This class does nothing in release builds
fun initDebugMode() {
    Log.d("miLauncher", "MM20Launcher2 is running in debug mode.")
    StrictMode.setThreadPolicy(
        StrictMode.ThreadPolicy.Builder()
            .detectAll()
            .penaltyLog()
            .build()
    )
    StrictMode.setVmPolicy(
        StrictMode.VmPolicy.Builder()
            .detectAll()
            .penaltyLog()
            .build()
    )
}
