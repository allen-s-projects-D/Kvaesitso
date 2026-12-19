package io.github.allen_s_projects_d.milauncher.contacts.providers

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import coil.imageLoader
import coil.request.ImageRequest
import io.github.allen_s_projects_d.milauncher.contacts.PluginContactSerializer
import io.github.allen_s_projects_d.milauncher.icons.ColorLayer
import io.github.allen_s_projects_d.milauncher.icons.LauncherIcon
import io.github.allen_s_projects_d.milauncher.icons.StaticIconLayer
import io.github.allen_s_projects_d.milauncher.icons.StaticLauncherIcon
import io.github.allen_s_projects_d.milauncher.ktx.tryStartActivity
import io.github.allen_s_projects_d.milauncher.plugin.config.StorageStrategy
import io.github.allen_s_projects_d.milauncher.search.Contact
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.SearchableSerializer
import io.github.allen_s_projects_d.milauncher.search.UpdatableSearchable
import io.github.allen_s_projects_d.milauncher.search.UpdateResult
import io.github.allen_s_projects_d.milauncher.search.contact.CustomContactAction
import io.github.allen_s_projects_d.milauncher.search.contact.EmailAddress
import io.github.allen_s_projects_d.milauncher.search.contact.PhoneNumber
import io.github.allen_s_projects_d.milauncher.search.contact.PostalAddress

internal data class PluginContact(
    val id: String,
    val uri: Uri,
    override val name: String,
    override val phoneNumbers: List<PhoneNumber>,
    override val emailAddresses: List<EmailAddress>,
    override val postalAddresses: List<PostalAddress>,
    override val customActions: List<CustomContactAction>,
    val photoUri: Uri?,
    override val labelOverride: String? = null,
    val authority: String,
    val storageStrategy: StorageStrategy,
    override val timestamp: Long,
    override val updatedSelf: (suspend (SavableSearchable) -> UpdateResult<Contact>)?
) : Contact, UpdatableSearchable<Contact> {
    override val domain: String = Domain
    override fun getSerializer(): SearchableSerializer {
        return PluginContactSerializer()
    }

    override val key: String = "$domain://$authority:$id"
    override fun overrideLabel(label: String): SavableSearchable {
        return copy(labelOverride = label)
    }

    override fun launch(
        context: Context,
        options: Bundle?
    ): Boolean {
        return context.tryStartActivity(
            Intent(
                Intent.ACTION_VIEW
            ).apply {
                data = uri
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }, options
        )
    }

    override suspend fun loadIcon(context: Context, size: Int, themed: Boolean): LauncherIcon? {
        if (photoUri != null) {
            val request = ImageRequest.Builder(context)
                .data(photoUri)
                .size(size)
                .build()
            val result = context.imageLoader.execute(request)
            val drawable = result.drawable ?: return null
            return StaticLauncherIcon(
                foregroundLayer = StaticIconLayer(icon = drawable),
                backgroundLayer = ColorLayer(),
            )
        }
        return super.loadIcon(context, size, themed)
    }

    companion object {
        const val Domain = "plugin.contact"
    }
}