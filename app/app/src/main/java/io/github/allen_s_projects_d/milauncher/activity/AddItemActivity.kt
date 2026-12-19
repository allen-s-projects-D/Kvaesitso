package io.github.allen_s_projects_d.milauncher.activity

import android.app.Activity
import android.os.Bundle
import android.util.Log
import io.github.allen_s_projects_d.milauncher.appshortcuts.AppShortcut
import io.github.allen_s_projects_d.milauncher.services.favorites.FavoritesService
import org.koin.android.ext.android.inject

class AddItemActivity : Activity() {

    private val favoritesService: FavoritesService by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val shortcut = AppShortcut(this, intent)
        if (shortcut != null) {
            favoritesService.pinItem(shortcut)
        } else {
            Log.w("miLauncher", "Shortcut could not be added")
        }
        finish()
    }
}
