@file:JvmName("ComposeInteraction")

package zip.nebula.client.ui.compose.facade

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationConstants
import androidx.compose.animation.core.AnimationResult
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Indication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.PressGestureScope
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntSize
import kotlin.coroutines.Continuation

// --- Clickable / Hoverable / Pointer ---
@JvmName("clickable")
fun clickable(
    modifier: Modifier,
    interactionSource: MutableInteractionSource?,
    indication: Indication?,
    enabled: Boolean,
    onClickLabel: String?,
    role: Role?,
    onClick: () -> Unit,
    mask: Int
): Modifier = modifier.clickable(
    interactionSource = interactionSource,
    indication = indication,
    enabled = if ((mask and 4) != 0) true else enabled,
    onClickLabel = if ((mask and 8) != 0) null else onClickLabel,
    role = if ((mask and 16) != 0) null else role,
    onClick = onClick
)

@JvmName("hoverable")
fun hoverable(
    modifier: Modifier,
    interactionSource: MutableInteractionSource,
    enabled: Boolean,
    mask: Int
): Modifier = modifier.hoverable(
    interactionSource = interactionSource,
    enabled = if ((mask and 2) != 0) true else enabled
)

@JvmName("pointerHoverIcon")
fun pointerHoverIcon(
    modifier: Modifier,
    icon: PointerIcon,
    overrideDescendants: Boolean,
    mask: Int
): Modifier = modifier.pointerHoverIcon(
    icon = icon,
    overrideDescendants = if ((mask and 2) != 0) false else overrideDescendants
)

@JvmName("pointerEventType")
fun pointerEventType(event: PointerEvent): PointerEventType = event.type

@JvmName("pointerEventTypeEquals")
fun pointerEventTypeEquals(a: PointerEventType, b: PointerEventType): Boolean = a == b

@JvmName("pointerButtonEquals")
fun pointerButtonEquals(a: PointerButton, b: PointerButton): Boolean = a == b

@JvmName("pointerPosition")
fun pointerPosition(change: PointerInputChange): Offset = change.position

@JvmName("pointerScopeSize")
fun pointerScopeSize(scope: PointerInputScope): IntSize = scope.size

@JvmName("keyEquals")
fun keyEquals(a: Key, b: Key): Boolean = a == b

@JvmName("keyEventKey")
fun keyEventKey(event: KeyEvent): Key = event.key

// --- Animation ---
@JvmName("tween")
fun <T> tweenSpec(durationMillis: Int, delayMillis: Int, easing: Easing?, mask: Int): TweenSpec<T> =
    tween(
        durationMillis = if ((mask and 1) != 0) AnimationConstants.DefaultDurationMillis else durationMillis,
        delayMillis = if ((mask and 2) != 0) 0 else delayMillis,
        easing = if ((mask and 4) != 0 || easing == null) FastOutSlowInEasing else easing
    )

@JvmName("fadeIn")
fun fadeInTransition(animationSpec: FiniteAnimationSpec<Float>?, initialAlpha: Float, mask: Int): EnterTransition =
    fadeIn(
        animationSpec = if ((mask and 1) != 0 || animationSpec == null) spring() else animationSpec,
        initialAlpha = if ((mask and 2) != 0) 0f else initialAlpha
    )

@JvmName("fadeOut")
fun fadeOutTransition(animationSpec: FiniteAnimationSpec<Float>?, targetAlpha: Float, mask: Int): ExitTransition =
    fadeOut(
        animationSpec = if ((mask and 1) != 0 || animationSpec == null) spring() else animationSpec,
        targetAlpha = if ((mask and 2) != 0) 0f else targetAlpha
    )

@JvmName("animatable")
fun animatableFloat(initialValue: Float, visibilityThreshold: Float, mask: Int): Animatable<Float, AnimationVector1D> =
    Animatable(
        initialValue = initialValue,
        visibilityThreshold = if ((mask and 2) != 0) 0.01f else visibilityThreshold
    )

@Suppress("UNCHECKED_CAST")
@JvmName("animateTo")
suspend fun <T, V : AnimationVector> animateTo(
    animatable: Animatable<T, V>,
    targetValue: T,
    animationSpec: AnimationSpec<T>?,
    initialVelocity: T?,
    block: (Animatable<T, V>.() -> Unit)?,
    mask: Int
): AnimationResult<T, V> {
    val resolvedVel: T = if ((mask and 4) != 0) animatable.velocity else initialVelocity as T
    val resolvedBlock: (Animatable<T, V>.() -> Unit)? = if ((mask and 8) != 0) null else block
    return if ((mask and 2) != 0 || animationSpec == null) {
        animatable.animateTo(
            targetValue = targetValue,
            initialVelocity = resolvedVel,
            block = resolvedBlock
        )
    } else {
        animatable.animateTo(
            targetValue = targetValue,
            animationSpec = animationSpec,
            initialVelocity = resolvedVel,
            block = resolvedBlock
        )
    }
}

@JvmName("detectTapGestures")
suspend fun detectTapGesturesDefault(
    scope: PointerInputScope,
    onDoubleTap: ((Offset) -> Unit)?,
    onLongPress: ((Offset) -> Unit)?,
    onPress: (suspend PressGestureScope.(Offset) -> Unit)?,
    onTap: ((Offset) -> Unit)?,
    mask: Int
) {
    val defaultPress: suspend PressGestureScope.(Offset) -> Unit = { }
    scope.detectTapGestures(
        onDoubleTap = if ((mask and 1) != 0) null else onDoubleTap,
        onLongPress = if ((mask and 2) != 0) null else onLongPress,
        onPress = if ((mask and 4) != 0 || onPress == null) defaultPress else onPress,
        onTap = if ((mask and 8) != 0) null else onTap
    )
}
