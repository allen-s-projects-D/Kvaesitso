package io.github.allen_s_projects_d.milauncher.ui.settings.log

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation3.runtime.NavKey
import io.github.allen_s_projects_d.milauncher.debug.DebugInformationDumper
import io.github.allen_s_projects_d.milauncher.ktx.tryStartActivity
import io.github.allen_s_projects_d.milauncher.ui.R
import io.github.allen_s_projects_d.milauncher.ui.component.preferences.PreferenceScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.File
import java.io.IOException
import java.util.regex.Pattern

@Serializable
data object LogRoute : NavKey

private const val MAX_LOG_LINES = 2_000

@Composable
fun LogScreen() {
    val lines = remember { mutableStateListOf<LogcatLine>() }
    val listState = rememberLazyListState()
    var paused by remember { mutableStateOf(false) }
    var lineVersion by remember { mutableIntStateOf(0) }
    var autoScroll by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }
    var selectedSeverity by remember { mutableStateOf(LogSeverity.All) }

    val visibleLines by remember(query, selectedSeverity) {
        derivedStateOf {
            val normalizedQuery = query.trim().lowercase()
            lines.filter { line ->
                val matchesQuery = normalizedQuery.isBlank() || when (line) {
                    is FormattedLogcatLine -> listOf(line.message, line.tag, line.level, line.timestamp)
                        .any { it.lowercase().contains(normalizedQuery) }
                    is RawLogcatLine -> line.line.lowercase().contains(normalizedQuery)
                }
                val matchesSeverity = when (line) {
                    is RawLogcatLine -> selectedSeverity == LogSeverity.All
                    is FormattedLogcatLine -> line.level.toLogRank() >= selectedSeverity.minimumRank
                }
                matchesQuery && matchesSeverity
            }
        }
    }

    LaunchedEffect(Unit) {
        val process = try {
            withContext(Dispatchers.IO) {
                Runtime.getRuntime().exec(arrayOf("/system/bin/logcat", "-v", "time"))
            }
        } catch (e: IOException) {
            lines.add(RawLogcatLine("Unable to start logcat: ${e.message ?: "unknown error"}"))
            return@LaunchedEffect
        }

        val channel = Channel<String>(capacity = 256)
        val reader = launch(Dispatchers.IO) {
            try {
                process.inputStream.bufferedReader().use { input ->
                    while (isActive) {
                        val line = input.readLine() ?: break
                        channel.send(line)
                    }
                }
            } catch (e: IOException) {
                if (isActive) channel.send("Log stream closed: ${e.message ?: "I/O error"}")
            } finally {
                channel.close()
            }
        }

        val pattern = Pattern.compile(
            """^(\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3})\s+(\w)/(.+?)\(\s*(\d+)\): (.*)$"""
        )

        try {
            for (rawLine in channel) {
                if (paused) continue
                val matcher = pattern.matcher(rawLine)
                val parsed = if (matcher.matches()) {
                    FormattedLogcatLine(
                        message = matcher.group(5) ?: "",
                        tag = matcher.group(3) ?: "",
                        level = matcher.group(2) ?: "",
                        timestamp = matcher.group(1) ?: "<no date>",
                    )
                } else {
                    RawLogcatLine(rawLine)
                }
                lines.add(parsed)
                lineVersion++
                if (lines.size > MAX_LOG_LINES) {
                    lines.removeAt(0)
                }
            }
        } finally {
            reader.cancelAndJoin()
            withContext(Dispatchers.IO) {
                process.destroy()
            }
        }
    }

    LaunchedEffect(lineVersion, autoScroll) {
        if (autoScroll && visibleLines.isNotEmpty()) {
            kotlinx.coroutines.yield()
            val lastVisibleItem = listState.layoutInfo.totalItemsCount - 1
            if (lastVisibleItem >= 0) listState.animateScrollToItem(lastVisibleItem)
        }
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    PreferenceScreen(
        title = stringResource(id = R.string.preference_logs),
        topBarActions = {
            IconButton(onClick = { paused = !paused }) {
                Icon(
                    painterResource(if (paused) R.drawable.play_arrow_24px else R.drawable.pause_24px),
                    contentDescription = stringResource(
                        if (paused) R.string.preference_logs_resume else R.string.preference_logs_pause
                    ),
                )
            }
            IconButton(onClick = { lines.clear() }) {
                Icon(
                    painterResource(R.drawable.delete_24px),
                    contentDescription = stringResource(R.string.preference_logs_clear),
                )
            }
            IconButton(onClick = {
                scope.launch {
                    val path = DebugInformationDumper().dump(context)
                    context.tryStartActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_STREAM,
                                    FileProvider.getUriForFile(
                                        context,
                                        context.applicationContext.packageName + ".fileprovider",
                                        File(path)
                                    )
                                )
                            },
                            null
                        )
                    )
                }
            }) {
                Icon(painterResource(R.drawable.share_24px), contentDescription = null)
            }
        },
        verticalArrangement = Arrangement.spacedBy(2.dp),
        lazyColumnState = listState,
    ) {
        item(key = "log-filters") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.preference_logs_search)) },
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LogSeverity.entries.forEach { severity ->
                        FilterChip(
                            selected = selectedSeverity == severity,
                            onClick = { selectedSeverity = severity },
                            label = { Text(stringResource(severity.label)) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        stringResource(R.string.preference_logs_count, visibleLines.size, lines.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.preference_logs_auto_scroll),
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Switch(
                            checked = autoScroll,
                            onCheckedChange = { autoScroll = it },
                        )
                    }
                }
                if (paused) {
                    Text(
                        stringResource(R.string.preference_logs_paused),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }

        if (visibleLines.isEmpty()) {
            item(key = "log-empty") {
                Text(
                    text = stringResource(R.string.preference_logs_no_matches),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        itemsIndexed(visibleLines) { _, line ->
            when (line) {
                is RawLogcatLine -> {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                            .padding(12.dp),
                        text = line.line,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                is FormattedLogcatLine -> {
                    val contentColor = when (line.level) {
                        "E", "F", "A" -> MaterialTheme.colorScheme.error
                        "W" -> MaterialTheme.colorScheme.tertiary
                        "D", "V" -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = line.level,
                                color = contentColor,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                modifier = Modifier.padding(start = 8.dp),
                                text = "${line.timestamp} • ${line.tag}",
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                            )
                        }
                        Text(
                            modifier = Modifier.padding(top = 6.dp),
                            text = line.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

private enum class LogSeverity(val label: Int, val minimumRank: Int) {
    All(R.string.preference_logs_level_all, 0),
    Verbose(R.string.preference_logs_level_verbose, 0),
    Debug(R.string.preference_logs_level_debug, 1),
    Info(R.string.preference_logs_level_info, 2),
    Warning(R.string.preference_logs_level_warning, 3),
    Error(R.string.preference_logs_level_error, 4),
}

private fun String.toLogRank(): Int = when (uppercase()) {
    "V" -> 0
    "D" -> 1
    "I" -> 2
    "W" -> 3
    "E" -> 4
    "F", "A" -> 5
    else -> 0
}

sealed interface LogcatLine

data class FormattedLogcatLine(
    val level: String,
    val timestamp: String,
    val tag: String,
    val message: String,
) : LogcatLine

data class RawLogcatLine(val line: String) : LogcatLine
