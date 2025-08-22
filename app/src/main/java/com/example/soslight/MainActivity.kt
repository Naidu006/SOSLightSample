package com.example.soslight

import android.animation.ObjectAnimator
import android.content.Context
import android.hardware.Camera
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.thread


import android.hardware.camera2.CameraAccessException

import android.os.*
import android.widget.*
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var cameraManager: CameraManager
    private lateinit var cameraId: String
    private var isBlinking = false
    private val sosPattern = listOf(".", ".", ".", "-", "-", "-", ".", ".", ".") // SOS
    private val dotDuration = 200L  // base unit
    private lateinit var btnStart: Button
    private var blinkSpeed = 5  // SeekBar default

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager.cameraIdList.first { cameraManager.getCameraCharacteristics(it).get(
            android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }

        val seekBar = findViewById<SeekBar>(R.id.seekBar)
        val seekValue = findViewById<TextView>(R.id.seekValue)
        btnStart = findViewById(R.id.btnStart)

        seekBar.progress = blinkSpeed
        seekValue.text = "Blink Speed: $blinkSpeed"

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                blinkSpeed = progress
                seekValue.text = "Blink Speed: $blinkSpeed"
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        btnStart.setOnClickListener {
            if (isBlinking) {
                stopBlinking()
            } else {
                if (blinkSpeed == 0) {
                    Toast.makeText(this, "Set speed > 0 to start", Toast.LENGTH_SHORT).show()
                } else {
                    startBlinking()
                }
            }
        }
    }

    private fun startBlinking() {
        isBlinking = true
        btnStart.text = "STOP"

        thread {
            while (isBlinking) {
                for (symbol in sosPattern) {
                    if (!isBlinking) break
                    val duration = if (symbol == ".") dotDuration else dotDuration * 3
                    toggleFlashlight(true)
                    Thread.sleep(duration / blinkSpeed)
                    toggleFlashlight(false)
                    Thread.sleep(dotDuration / blinkSpeed)
                }
                Thread.sleep((500 / blinkSpeed).toLong()) // Pause between SOS cycles
            }
        }
    }

    private fun stopBlinking() {
        isBlinking = false
        btnStart.text = "START"
        toggleFlashlight(false)
    }

    private fun toggleFlashlight(state: Boolean) {
        try {
            cameraManager.setTorchMode(cameraId, state)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopBlinking()
    }
}



