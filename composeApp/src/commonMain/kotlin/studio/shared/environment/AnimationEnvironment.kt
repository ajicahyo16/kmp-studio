package studio.shared.environment

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.MotionDurationScale
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.withContext

data class AnimationEnvironment(
    val isPlaying: Boolean = true,
    val durationMultiplier: Float = 1.0f,
    val reduceMotion: Boolean = false,
    val refreshRateHz: Int = 60,
    val restartKey: Int = 0,
)

val LocalAnimationEnvironment = staticCompositionLocalOf {
    AnimationEnvironment()
}

/**
 * Helper to adjust an AnimationSpec based on the reduce motion setting.
 * If reduce motion is enabled and the animation is non-essential, it returns a snap spec.
 */
@Composable
fun <T> AnimationSpec<T>.rememberLabSpec(essential: Boolean = false): AnimationSpec<T> {
    val env = LocalAnimationEnvironment.current
    return remember(this, env.reduceMotion, essential) {
        if (env.reduceMotion && !essential) {
            snap()
        } else {
            this
        }
    }
}

/**
 * Custom LaunchedEffect wrapper that automatically injects a MotionDurationScale into the
 * coroutine context of the block. Standard animations (like Animatable.animateTo) will automatically
 * pause, scale, and restart with the AnimationEnvironment.
 */
@Composable
fun LabLaunchedEffect(
    vararg keys: Any?,
    block: suspend CoroutineScope.() -> Unit
) {
    val env = LocalAnimationEnvironment.current
    LaunchedEffect(keys = arrayOf(*keys, env.restartKey)) {
        val durationScale = object : MotionDurationScale {
            override val scaleFactor: Float
                get() = if (!env.isPlaying) 0f else env.durationMultiplier
            
            override val key: CoroutineContext.Key<*>
                get() = MotionDurationScale
        }
        withContext(durationScale) {
            block()
        }
    }
}

/**
 * Helper to animate a Float as a state while respecting playing/paused states,
 * duration multipliers, restart triggers, and reduce motion policy.
 */
@Composable
fun labAnimateFloatAsState(
    targetValue: Float,
    animationSpec: AnimationSpec<Float> = spring(),
    essential: Boolean = false,
    initialValue: Float = targetValue,
    finishedListener: ((Float) -> Unit)? = null
): State<Float> {
    val env = LocalAnimationEnvironment.current
    
    // Recreate the Animatable on restart key changes, resetting it to its initial value
    val animatable = remember(env.restartKey) { Animatable(initialValue) }
    
    val resolvedSpec = if (env.reduceMotion && !essential) {
        snap()
    } else {
        animationSpec
    }

    val durationScale = remember(env.isPlaying, env.durationMultiplier) {
        object : MotionDurationScale {
            override val scaleFactor: Float
                get() = if (!env.isPlaying) 0f else env.durationMultiplier
            
            override val key: CoroutineContext.Key<*>
                get() = MotionDurationScale
        }
    }

    LaunchedEffect(targetValue, env.restartKey) {
        withContext(durationScale) {
            animatable.animateTo(
                targetValue = targetValue,
                animationSpec = resolvedSpec
            )
            finishedListener?.invoke(animatable.value)
        }
    }

    return animatable.asState()
}
