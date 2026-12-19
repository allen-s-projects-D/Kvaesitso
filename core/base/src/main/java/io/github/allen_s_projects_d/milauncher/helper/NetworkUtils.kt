package io.github.allen_s_projects_d.milauncher.helper

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object NetworkUtils {

    fun isOffline(context: Context, allowMobile: Boolean = true): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork ?: return true
        val capabilities =
            connectivityManager.getNetworkCapabilities(activeNetwork) ?: return true

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> false
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) && allowMobile -> false
            else -> true
        }
    }
}
