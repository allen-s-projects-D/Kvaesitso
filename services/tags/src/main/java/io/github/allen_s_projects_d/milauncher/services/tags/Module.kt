package io.github.allen_s_projects_d.milauncher.services.tags

import io.github.allen_s_projects_d.milauncher.services.tags.impl.TagsServiceImpl
import org.koin.dsl.module

val servicesTagsModule = module {
    single<TagsService> { TagsServiceImpl(get(), get()) }
}