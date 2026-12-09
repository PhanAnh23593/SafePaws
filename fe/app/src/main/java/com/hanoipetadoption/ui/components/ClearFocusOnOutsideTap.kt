package com.hanoipetadoption.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusTargetModifierNode
import androidx.compose.ui.focus.Focusability
import androidx.compose.ui.focus.getFocusedRect
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntSize

/** Clears focus outside the focused control without consuming child gestures. */
@Composable
fun ClearFocusOnOutsideTap(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.then(ClearFocusElement(LocalFocusManager.current)),
        content = content,
    )
}

private data class ClearFocusElement(
    val focusManager: FocusManager,
) : ModifierNodeElement<ClearFocusNode>() {
    override fun create() = ClearFocusNode(focusManager)

    override fun update(node: ClearFocusNode) {
        node.focusManager = focusManager
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "clearFocusOnOutsideTap"
    }
}

private class ClearFocusNode(
    var focusManager: FocusManager,
) : DelegatingNode(), PointerInputModifierNode {
    // A focus group that never takes focus away from its editable children.
    private val focusTarget = delegate(FocusTargetModifierNode(focusability = Focusability.Never))

    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        if (pass != PointerEventPass.Initial || pointerEvent.changes.any { it.previousPressed }) return
        val down = pointerEvent.changes.firstOrNull { it.changedToDownIgnoreConsumed() } ?: return
        val focusedBounds = focusTarget.getFocusedRect() ?: return
        if (!focusedBounds.contains(down.position)) {
            focusManager.clearFocus()
        }
    }

    override fun onCancelPointerInput() = Unit
}
