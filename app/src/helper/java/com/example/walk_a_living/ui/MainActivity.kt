package com.example.walk_a_living.ui

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.walk_a_living.ui.security.PinLockScreen
import com.example.walk_a_living.ui.theme.WalkALivingTheme

class MainActivity : ComponentActivity() {

    private var isUnlocked by mutableStateOf(false)
    private var backgroundTimestamp: Long = 0L

    companion object {
        private const val AUTO_LOCK_TIMEOUT_MS = 120_000L // 2 minutes auto-lock in background
        private const val KEY_IS_UNLOCKED = "is_unlocked"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState != null) {
            isUnlocked = savedInstanceState.getBoolean(KEY_IS_UNLOCKED, false)
        }

        // HELPER SECURITY: Block screenshots & screen recording in Helper app
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContent {
            WalkALivingTheme {
                var unlocked by rememberSaveable { mutableStateOf(isUnlocked) }

                LaunchedEffect(isUnlocked) {
                    unlocked = isUnlocked
                }

                if (!unlocked) {
                    PinLockScreen(
                        onUnlocked = {
                            isUnlocked = true
                            unlocked = true
                        }
                    )
                } else {
                    HelperMainScreen(
                        onLockRequested = {
                            isUnlocked = false
                            unlocked = false
                        }
                    )
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_IS_UNLOCKED, isUnlocked)
    }

    override fun onStop() {
        super.onStop()
        backgroundTimestamp = System.currentTimeMillis()
    }

    override fun onStart() {
        super.onStart()
        if (backgroundTimestamp > 0L) {
            val elapsed = System.currentTimeMillis() - backgroundTimestamp
            if (elapsed >= AUTO_LOCK_TIMEOUT_MS) {
                isUnlocked = false // Auto-lock requirement
            }
        }
    }
}
