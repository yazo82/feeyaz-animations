package com.feeyaz.playground.registry

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.feeyaz.animations.core.model.AnimationCategory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Metadata and preview entry for a component in the gallery.
 *
 * The registry is the single source of truth for the home screen, category collections and
 * search. Adding a component means adding one entry here plus its preview composable; no screen
 * needs to be edited.
 */
data class AnimationComponent(
    val id: String,
    val name: String,
    val category: AnimationCategory,
    val description: String,
    val keywords: List<String>,
    val version: String,
    val dateAdded: LocalDate,
    val isFeatured: Boolean = false,
    val stageHeight: Dp = 300.dp,
    val explanation: String,
    val techniques: List<String>,
    val preview: @Composable () -> Unit,
) {
    val formattedDate: String
        get() = dateAdded.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US))

    /** Case-insensitive match across name, description, category and keywords. */
    fun matches(query: String): Boolean {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return true
        return name.contains(trimmed, ignoreCase = true) ||
            description.contains(trimmed, ignoreCase = true) ||
            category.displayName.contains(trimmed, ignoreCase = true) ||
            category.id.contains(trimmed, ignoreCase = true) ||
            keywords.any { it.contains(trimmed, ignoreCase = true) }
    }
}
