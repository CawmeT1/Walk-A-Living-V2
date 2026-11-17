package com.example.walk_a_living.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StepRepository(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

    private fun isActivityRecognitionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private val _hasPermission = MutableStateFlow(isActivityRecognitionGranted())
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _isSensorAvailable = MutableStateFlow(stepSensor != null)
    val isSensorAvailable: StateFlow<Boolean> = _isSensorAvailable.asStateFlow()

    private var lastRawSensorSteps: Float = -1f
    private var onSystemStepsDetected: ((Int) -> Unit)? = null

    fun checkPermission(): Boolean {
        val granted = isActivityRecognitionGranted()
        _hasPermission.value = granted
        return granted
    }

    fun startListening(onSteps: (Int) -> Unit) {
        if (!checkPermission() || stepSensor == null) return
        this.onSystemStepsDetected = onSteps
        sensorManager?.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI)
    }

    fun stopListening() {
        sensorManager?.unregisterListener(this)
        lastRawSensorSteps = -1f
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_STEP_COUNTER) return
        val currentRawSteps = event.values[0]
        if (lastRawSensorSteps >= 0f) {
            val delta = (currentRawSteps - lastRawSensorSteps).toInt()
            if (delta > 0 && delta < 10000) {
                onSystemStepsDetected?.invoke(delta)
            }
        }
        lastRawSensorSteps = currentRawSteps
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
