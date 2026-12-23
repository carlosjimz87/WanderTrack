package com.carlosjimz87.wandertrack.ui.animation

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** True when the system animator duration scale turns animations off. */
fun isReducedMotion(animatorDurationScale: Float): Boolean = animatorDurationScale == 0f

/** Current system animator duration scale ("Animator duration scale" in developer options and
 *  "Remove animations" in accessibility settings); 1 when unset. */
fun Context.animatorDurationScale(): Float =
    Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)

/**
 * Whether transitions must jump to their final state: the system animator duration scale is 0.
 * Follows changes to the setting while the composable is shown. Dragging stays allowed.
 *
 * The setting is read once, when the value is first remembered, so the first frame is already
 * correct; after that only the observer updates it. A change in the few milliseconds between
 * composition and registration would be missed until the next change, which needs the user to
 * leave the app for Settings and come back.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    var reduced by remember(context) { mutableStateOf(isReducedMotion(context.animatorDurationScale())) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = isReducedMotion(context.animatorDurationScale())
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduced
}
