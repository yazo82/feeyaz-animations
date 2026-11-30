package com.feeyaz.animations.core.model

/**
 * Stable categories used to organise the component library and the playground gallery.
 * The [id] is safe to persist; [displayName] and [description] are presentation copy.
 */
enum class AnimationCategory(
    val id: String,
    val displayName: String,
    val description: String,
) {
    BUTTONS(
        id = "buttons",
        displayName = "Buttons",
        description = "Press, release and hold states with spring-driven response.",
    ),
    CARDS(
        id = "cards",
        displayName = "Cards",
        description = "Surfaces that tilt, expand and reveal layered content.",
    ),
    TEXT(
        id = "text",
        displayName = "Text Effects",
        description = "Typography that assembles, shimmers and reacts.",
    ),
    LOADERS(
        id = "loaders",
        displayName = "Loaders",
        description = "Ambient progress made from dots, bars and motion.",
    ),
    TRANSITIONS(
        id = "transitions",
        displayName = "Transitions",
        description = "Content swaps that keep spatial context.",
    ),
    GESTURES(
        id = "gestures",
        displayName = "Gestures",
        description = "Direct manipulation with snapping and thresholds.",
    ),
    FEEDBACK(
        id = "feedback",
        displayName = "Feedback",
        description = "Micro-interactions that confirm an action.",
    ),
    NAVIGATION(
        id = "navigation",
        displayName = "Navigation",
        description = "Tabs and selectors with gliding indicators.",
    ),
    BACKGROUNDS(
        id = "backgrounds",
        displayName = "Backgrounds",
        description = "Generative ambience for hero surfaces.",
    ),
    MISCELLANEOUS(
        id = "misc",
        displayName = "Miscellaneous",
        description = "Utility motion for loading and celebration.",
    ),
}
