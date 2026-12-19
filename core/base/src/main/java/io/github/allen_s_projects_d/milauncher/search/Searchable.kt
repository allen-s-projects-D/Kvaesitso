package io.github.allen_s_projects_d.milauncher.search

interface Searchable {
    val score: ResultScore
        get() = ResultScore.Unspecified
}