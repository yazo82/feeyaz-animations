package com.feeyaz.playground.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import com.feeyaz.animations.core.model.AnimationCategory
import com.feeyaz.playground.registry.AnimationComponent
import com.feeyaz.playground.registry.ComponentRegistry
import com.feeyaz.playground.ui.category.CategoryScreen
import com.feeyaz.playground.ui.components.EmptyState
import com.feeyaz.playground.ui.home.HomeScreen
import com.feeyaz.playground.ui.preview.ComponentPreviewScreen
import com.feeyaz.playground.ui.theme.PlaygroundTheme

private sealed interface Screen {
    data object Home : Screen
    data class Category(val category: AnimationCategory) : Screen
    data class Preview(val componentId: String) : Screen
}

private fun Screen.encode(): String = when (this) {
    Screen.Home -> "home"
    is Screen.Category -> "category:${category.id}"
    is Screen.Preview -> "preview:$componentId"
}

private fun decodeRoute(route: String): Screen? = when {
    route == "home" -> Screen.Home
    route.startsWith("category:") -> AnimationCategory.entries
        .firstOrNull { it.id == route.substringAfter("category:") }
        ?.let { Screen.Category(it) }

    route.startsWith("preview:") -> Screen.Preview(route.substringAfter("preview:"))
    else -> null
}

private val backStackSaver = listSaver<SnapshotStateList<Screen>, String>(
    save = { stack -> stack.map { it.encode() } },
    restore = { routes ->
        mutableStateListOf<Screen>().apply {
            routes.mapNotNullTo(this) { decodeRoute(it) }
        }
    },
)

/**
 * State-driven navigation for the playground.
 *
 * Three destinations are enough for this milestone, so the app avoids a navigation dependency.
 * The back stack is saved and restored across configuration changes.
 */
@Composable
fun PlaygroundApp() {
    val colors = PlaygroundTheme.colors
    val backStack = rememberSaveable(saver = backStackSaver) { mutableStateListOf<Screen>() }
    val current = backStack.lastOrNull() ?: Screen.Home

    val navigateTo: (Screen) -> Unit = { backStack.add(it) }
    val goBack: () -> Unit = { backStack.removeLastOrNull() }

    BackHandler(enabled = backStack.isNotEmpty(), onBack = goBack)

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AnimatedContent(
            targetState = current,
            transitionSpec = {
                val enteringForward = targetState !is Screen.Home
                (fadeIn(tween(240)) + slideInHorizontally(tween(300)) { if (enteringForward) it / 10 else -it / 10 }) togetherWith
                    (fadeOut(tween(160)) + slideOutHorizontally(tween(300)) { if (enteringForward) -it / 10 else it / 10 })
            },
            label = "screenTransition",
        ) { screen ->
            when (screen) {
                Screen.Home -> HomeScreen(
                    onOpenComponent = { component: AnimationComponent ->
                        navigateTo(Screen.Preview(component.id))
                    },
                    onOpenCategory = { category -> navigateTo(Screen.Category(category)) },
                )

                is Screen.Category -> CategoryScreen(
                    category = screen.category,
                    onBack = goBack,
                    onOpenComponent = { component ->
                        navigateTo(Screen.Preview(component.id))
                    },
                )

                is Screen.Preview -> {
                    val component = ComponentRegistry.findById(screen.componentId)
                    if (component == null) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(colors.background),
                        ) {
                            EmptyState(
                                title = "Component not found",
                                message = "This entry is no longer in the registry.",
                                actionLabel = "Go back",
                                onAction = goBack,
                            )
                        }
                    } else {
                        ComponentPreviewScreen(
                            component = component,
                            onBack = goBack,
                            onOpenCategory = {
                                navigateTo(Screen.Category(component.category))
                            },
                        )
                    }
                }
            }
        }
    }
}
