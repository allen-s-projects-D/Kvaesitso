package io.github.allen_s_projects_d.milauncher.plugin.data

import android.os.Bundle
import io.github.allen_s_projects_d.milauncher.plugin.contracts.Column

operator fun <T> Bundle.get(column: Column<T>): T? {
    return with(column) {
        if (!containsKey(column.name)) return null
        get()
    }
}

operator fun <T> Bundle.set(column: Column<T>, value: T?) {
    with(column) {
        put(value)
    }
}