package dev.biraj.tetherlens.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

sealed interface TopLevelRoute {
    val label: String
    val icon: ImageVector
}

@Serializable
data object DiagnoseRoute : TopLevelRoute {
    override val label: String = "Diagnose"
    override val icon: ImageVector = Icons.Rounded.Radar
}

@Serializable
data object GuidesRoute : TopLevelRoute {
    override val label: String = "Guides"
    override val icon: ImageVector = Icons.AutoMirrored.Rounded.MenuBook
}

@Serializable
data object BridgeRoute : TopLevelRoute {
    override val label: String = "Bridge"
    override val icon: ImageVector = Icons.Rounded.AutoFixHigh
}

@Serializable
data object InfoRoute : TopLevelRoute {
    override val label: String = "Info"
    override val icon: ImageVector = Icons.Rounded.Info
}

val TOP_LEVEL_ROUTES: List<TopLevelRoute> = listOf(
    DiagnoseRoute,
    GuidesRoute,
    BridgeRoute,
    InfoRoute
)

class TopLevelBackStack<T : Any>(startKey: T) {
    private val topLevelStacks: LinkedHashMap<T, SnapshotStateList<T>> = linkedMapOf(
        startKey to mutableStateListOf(startKey)
    )

    var topLevelKey by mutableStateOf(startKey)
        private set

    val backStack: SnapshotStateList<T> = mutableStateListOf(startKey)

    private fun updateBackStack() {
        backStack.apply {
            clear()
            addAll(topLevelStacks.flatMap { it.value })
        }
    }

    fun addTopLevel(key: T) {
        if (key == topLevelKey && (topLevelStacks[key]?.size ?: 1) <= 1) return
        if (topLevelStacks[key] == null) {
            topLevelStacks[key] = mutableStateListOf(key)
        } else {
            topLevelStacks.apply {
                remove(key)?.let { put(key, it) }
            }
        }
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        topLevelStacks[topLevelKey]?.add(key)
        updateBackStack()
    }

    fun removeLast() {
        if (topLevelStacks.size <= 1 && (topLevelStacks[topLevelKey]?.size ?: 0) <= 1) return
        val removedKey = topLevelStacks[topLevelKey]?.removeLastOrNull()
        if ((topLevelStacks[topLevelKey]?.isEmpty()) == true) {
            topLevelStacks.remove(removedKey)
        }
        topLevelKey = topLevelStacks.keys.last()
        updateBackStack()
    }
}
