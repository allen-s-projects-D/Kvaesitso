package io.github.allen_s_projects_d.milauncher.accounts

import android.app.Activity
import android.content.Context
import io.github.allen_s_projects_d.milauncher.nextcloud.NextcloudApiHelper
import io.github.allen_s_projects_d.milauncher.owncloud.OwncloudClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

interface AccountsRepository {
    fun signin(context: Activity, accountType: AccountType)
    fun signout(accountType: AccountType)

    /**
     * Whether support for this account type is enabled in this build
     */
    fun isSupported(accountType: AccountType): Boolean

    suspend fun getCurrentlySignedInAccount(accountType: AccountType): Account?
}

internal class AccountsRepositoryImpl(
    context: Context
) : AccountsRepository {
    private val scope = CoroutineScope(Job() + Dispatchers.Default)

    private val nextcloudApiHelper = NextcloudApiHelper(context)
    private val owncloudApiHelper = OwncloudClient(context)

    override fun signin(context: Activity, accountType: AccountType) {
        when (accountType) {
            AccountType.Nextcloud ->
                scope.launch {
                    nextcloudApiHelper.login(context)
                }
            AccountType.Owncloud ->
                scope.launch {
                    owncloudApiHelper.login(context, 0)
                }
        }
    }

    override fun signout(accountType: AccountType) {
        when (accountType) {
            AccountType.Nextcloud -> {
                scope.launch {
                    nextcloudApiHelper.logout()
                }
            }
            AccountType.Owncloud -> {
                owncloudApiHelper.logout()
            }
        }
    }

    override fun isSupported(accountType: AccountType): Boolean {
        return when (accountType) {
            AccountType.Nextcloud -> true
            AccountType.Owncloud -> true
        }
    }

    override suspend fun getCurrentlySignedInAccount(accountType: AccountType): Account? {
        // The credentials are kept in encrypted preferences, which take a key from the Android
        // keystore when they are first opened. That can block for long enough to freeze the
        // settings screen that asks.
        return withContext(Dispatchers.IO) {
            when (accountType) {
                AccountType.Nextcloud -> {
                    getNextcloudAccount()
                }
                AccountType.Owncloud -> {
                    getOwncloudAccount()
                }
            }
        }
    }

    private suspend fun getNextcloudAccount(): Account? {
        return nextcloudApiHelper.getLoggedInUser()?.let {
            Account(it.displayName, AccountType.Nextcloud)
        }
    }

    private suspend fun getOwncloudAccount(): Account? {
        return owncloudApiHelper.getLoggedInUser()?.let {
            Account(it.displayName, AccountType.Owncloud)
        }
    }

}