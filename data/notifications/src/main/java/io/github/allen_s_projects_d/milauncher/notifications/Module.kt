package io.github.allen_s_projects_d.milauncher.notifications

import org.koin.dsl.module

val notificationsModule = module {
    single<NotificationRepository> { NotificationRepository() }
}