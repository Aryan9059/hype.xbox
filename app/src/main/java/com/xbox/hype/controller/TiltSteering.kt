package com.xbox.hype.controller

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Steering-wheel tilt: hold the phone in landscape and rotate it like a wheel. Level is centre;
 * dipping the right side steers right. Reports -1..1 to [onSteer], full lock at [maxAngleDeg].
 *
 * Uses the gravity sensor (gyro + accelerometer fused by Android, so it is smooth and never drifts),
 * falling back to a low-passed accelerometer on phones without one. Runs only while both [setEnabled]
 * and [setResumed] are true.
 */
class TiltSteering(
    private val activity: Activity,
    private val onSteer: (Float) -> Unit,
) : SensorEventListener {
    private val sensors = activity.getSystemService(SensorManager::class.java)
    private val gravity = sensors?.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val sensor = gravity ?: sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val smooth = gravity == null

    val available: Boolean get() = sensor != null

    @Volatile var maxAngleDeg = 30f
    private var enabled = false
    private var resumed = false
    private var listening = false
    private var fx = 0f
    private var fy = 0f
    private var primed = false
    private var last = 0f

    fun setEnabled(on: Boolean) { enabled = on; update() }
    fun setResumed(on: Boolean) { resumed = on; update() }

    private fun update() {
        val want = enabled && resumed && sensor != null
        if (want == listening) return
        listening = want
        if (want) {
            primed = false
            sensors?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        } else {
            sensors?.unregisterListener(this)
            last = 0f
            onSteer(0f)
        }
    }

    override fun onSensorChanged(e: SensorEvent) {
        var x = e.values[0]
        var y = e.values[1]
        if (smooth) {
            // Accelerometer also picks up shakes and bumps; keep mostly the slow (gravity) part.
            if (!primed) { fx = x; fy = y } else { fx += 0.15f * (x - fx); fy += 0.15f * (y - fy) }
            x = fx; y = fy
        }
        primed = true

        // Device axes -> screen axes for the current orientation (sensorLandscape can flip 180°).
        val (sx, sy) = when (rotation()) {
            Surface.ROTATION_90 -> -y to x
            Surface.ROTATION_180 -> -x to -y
            Surface.ROTATION_270 -> y to -x
            else -> x to y
        }
        // Nearly flat: the wheel angle is meaningless, so hold the last value instead of jittering.
        if (hypot(sx, sy) < SensorManager.GRAVITY_EARTH * 0.25f) return

        val deg = Math.toDegrees(atan2(-sx, sy).toDouble()).toFloat()
        val mag = ((abs(deg) - DEADZONE_DEG) / (maxAngleDeg - DEADZONE_DEG)).coerceIn(0f, 1f)
        val steer = if (deg < 0) -mag else mag
        if (abs(steer - last) < 0.002f) return // ignore sensor noise; saves packets
        last = steer
        onSteer(steer)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun rotation(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) activity.display?.rotation ?: Surface.ROTATION_90
        else @Suppress("DEPRECATION") activity.windowManager.defaultDisplay.rotation

    private companion object {
        const val DEADZONE_DEG = 2f
    }
}
