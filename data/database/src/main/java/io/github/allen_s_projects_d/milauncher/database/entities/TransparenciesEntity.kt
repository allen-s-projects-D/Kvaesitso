package io.github.allen_s_projects_d.milauncher.database.entities

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import io.github.allen_s_projects_d.milauncher.serialization.UUIDSerializer
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "Transparencies")
data class TransparenciesEntity(
    @Serializable(with = UUIDSerializer::class) @PrimaryKey val id: UUID,
    val name: String,

    val background: Float?,
    val surface: Float?,
    val elevatedSurface: Float?,
)