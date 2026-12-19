package io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.grid

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.roundToIntRect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.allen_s_projects_d.milauncher.search.AppShortcut
import io.github.allen_s_projects_d.milauncher.search.Application
import io.github.allen_s_projects_d.milauncher.search.Article
import io.github.allen_s_projects_d.milauncher.search.CalendarEvent
import io.github.allen_s_projects_d.milauncher.search.Contact
import io.github.allen_s_projects_d.milauncher.search.File
import io.github.allen_s_projects_d.milauncher.search.Location
import io.github.allen_s_projects_d.milauncher.search.SavableSearchable
import io.github.allen_s_projects_d.milauncher.search.Searchable
import io.github.allen_s_projects_d.milauncher.search.Website
import io.github.allen_s_projects_d.milauncher.ui.component.LauncherCard
import io.github.allen_s_projects_d.milauncher.ui.component.LocalIconShape
import io.github.allen_s_projects_d.milauncher.ui.component.ShapedLauncherIcon
import io.github.allen_s_projects_d.milauncher.ui.ktx.toPixels
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.apps.AppItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.calendar.CalendarItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.common.SearchableItemVM
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.contacts.ContactItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.files.FileItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.listItemViewModel
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.location.LocationItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.shortcut.ShortcutItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.website.WebsiteItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.search.wikipedia.ArticleItemGridPopup
import io.github.allen_s_projects_d.milauncher.ui.launcher.transitions.EnterHomeTransitionParams
import io.github.allen_s_projects_d.milauncher.ui.launcher.transitions.HandleEnterHomeTransition
import io.github.allen_s_projects_d.milauncher.preferences.GridLabelWeight
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalGridSettings
import io.github.allen_s_projects_d.milauncher.ui.locals.LocalWindowSize
import io.github.allen_s_projects_d.milauncher.ui.overlays.Overlay
import io.github.allen_s_projects_d.milauncher.ui.theme.transparency.transparency
import kotlin.math.pow


@Composable
fun GridItem(
    modifier: Modifier = Modifier,
    item: SavableSearchable,
    showLabels: Boolean = true,
    labelMaxLines: Int = LocalGridSettings.current.labelMaxLines,
    highlight: Boolean = false
) {
    val gridSettings = LocalGridSettings.current
    val viewModel: SearchableItemVM = listItemViewModel(key = "search-${item.key}")
    val iconSize = gridSettings.iconSize.dp.toPixels()

    LaunchedEffect(item, iconSize) {
        viewModel.init(item, iconSize.toInt())
    }

    val context = LocalContext.current

    var showPopup by remember(item.key) { mutableStateOf(false) }
    var bounds by remember { mutableStateOf(IntRect.Zero) }

    val launchOnPress = !item.preferDetailsOverLaunch
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(showPopup) {
        if (showPopup) viewModel.requestUpdatedSearchable(context)
    }

    Column(
        modifier = modifier
            .padding(
                horizontal = gridSettings.horizontalSpacing.dp,
                vertical = gridSettings.verticalSpacing.dp,
            )
            .combinedClickable(
                onClick = {
                    if (!launchOnPress || !viewModel.launch(context, bounds)) {
                        showPopup = true
                    }
                },
                onLongClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    showPopup = true
                },
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
            ) then if (!showLabels) Modifier.aspectRatio(1f) else Modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val badge by viewModel.badge.collectAsStateWithLifecycle()
        val icon by viewModel.icon.collectAsStateWithLifecycle()


        val windowSize = LocalWindowSize.current

        if (item is Application) {
            HandleEnterHomeTransition {
                val cn = item.componentName
                if (
                    it.componentName == cn &&
                    bounds.right > 0f && bounds.left < windowSize.width &&
                    bounds.bottom > 0f && bounds.top < windowSize.height
                ) {
                    return@HandleEnterHomeTransition EnterHomeTransitionParams(
                        bounds
                    ) { _, _ ->
                        ShapedLauncherIcon(
                            size = gridSettings.iconSize.dp,
                            icon = { icon })
                    }
                }
                return@HandleEnterHomeTransition null
            }
        }

        val iconShape = LocalIconShape.current

        Box(
            modifier = if (highlight) {
                Modifier
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        iconShape
                    )
            } else Modifier then if (showLabels) Modifier else Modifier
                .semantics {
                    contentDescription = item.label
                },
        ) {
            ShapedLauncherIcon(
                modifier = Modifier
                    .padding(4.dp)
                    .onGloballyPositioned {
                        bounds = it
                            .boundsInWindow()
                            .roundToIntRect()
                    } then
                        if (highlight) Modifier.background(
                            MaterialTheme.colorScheme.surface,
                            iconShape
                        )
                        else Modifier,
                size = gridSettings.iconSize.dp,
                badge = { badge },
                icon = { icon },
            )
        }
        if (showLabels) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                text = item.labelOverride ?: item.label,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = gridSettings.labelTextSize.sp,
                    fontWeight = when (gridSettings.labelWeight) {
                        GridLabelWeight.Normal -> FontWeight.Normal
                        GridLabelWeight.Medium -> FontWeight.Medium
                        GridLabelWeight.Bold -> FontWeight.Bold
                    },
                ),
                maxLines = labelMaxLines.coerceAtMost(gridSettings.labelMaxLines).coerceIn(1, 3),
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }

    if (showPopup) {
        ItemPopup(origin = bounds, searchable = item, onDismissRequest = { showPopup = false })
    }
}

@Composable
fun ItemPopup(origin: IntRect, searchable: Searchable, onDismissRequest: () -> Unit) {
    val show = remember {
        MutableTransitionState(false).apply {
            targetState = true
        }
    }
    val animationProgress = remember {
        Animatable(0f)
    }
    val animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

    LaunchedEffect(show.targetState) {
        if (!show.targetState) {
            animationProgress.animateTo(
                0f, animationSpec
            )
            onDismissRequest()
        } else {
            animationProgress.animateTo(
                100f, animationSpec
            )
        }
    }
    BackHandler {
        show.targetState = false
    }

    Overlay {
        val p = animationProgress.value * 0.01f
        Box(
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.scrim.copy(
                        alpha = 0.32f * p.coerceIn(
                            0f,
                            1f
                        )
                    )
                )
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 8.dp)
                .then(
                    if (show.targetState) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures(onPress = {
                                show.targetState = false
                            })
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            LauncherCard(
                elevation = 8.dp * p,
                backgroundOpacity = MaterialTheme.transparency.elevatedSurface,
                modifier = Modifier
                    .placeOverlay(
                        origin.translate(
                            -8.dp.toPixels().toInt(),
                            -WindowInsets.systemBars.union(WindowInsets.ime)
                                .getTop(LocalDensity.current)
                        ),
                        p,
                    )
            ) {
                when (searchable) {
                    is Application -> {
                        AppItemGridPopup(
                            app = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is Website -> {
                        WebsiteItemGridPopup(
                            website = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is Article -> {
                        ArticleItemGridPopup(
                            article = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is Contact -> {
                        ContactItemGridPopup(
                            contact = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is File -> {
                        FileItemGridPopup(
                            file = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is CalendarEvent -> {
                        CalendarItemGridPopup(
                            calendar = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is AppShortcut -> {
                        ShortcutItemGridPopup(
                            shortcut = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }

                    is Location -> {
                        LocationItemGridPopup(
                            location = searchable,
                            show = show,
                            animationProgress = p,
                            origin = origin,
                            onDismiss = {
                                show.targetState = false
                            }
                        )
                    }
                }
            }
        }
    }

}

private fun Modifier.placeOverlay(
    origin: IntRect,
    animationProgress: Float,
): Modifier {
    return layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(
                (
                        lerp(
                            origin.center.x,
                            constraints.maxWidth / 2,
                            ((placeable.width.toFloat() - origin.width) / (constraints.maxWidth.toFloat() - origin.width))
                        ) - placeable.width / 2),
                lerp(
                    origin.top,
                    (origin.center.y - placeable.height / 2).coerceIn(
                        0,
                        constraints.maxHeight - placeable.height,
                    ),
                    animationProgress.pow(2)
                )
            )
        }
    }
}

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + fraction * (stop - start)
}

private fun lerp(start: Int, stop: Int, fraction: Float): Int {
    return start + (fraction * (stop - start)).toInt()
}
