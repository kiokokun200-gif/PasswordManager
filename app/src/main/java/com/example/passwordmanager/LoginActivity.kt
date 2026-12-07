package com.example.passwordmanager

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.passwordmanager.databinding.ActivityLoginBinding
import com.example.passwordmanager.security.PinManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var pinManager: PinManager

    private var isFirstLaunch = false
    private var firstPin = ""
    private var isProcessing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pinManager = PinManager(applicationContext)

        firstPin = savedInstanceState?.getString("firstPin").orEmpty()
        isFirstLaunch = savedInstanceState?.getBoolean("isFirstLaunch") ?: false

        binding.pinInput.doAfterTextChanged { text ->
            val pin = text?.toString().orEmpty()

            if (pin.length == 4 && !isProcessing) {
                processPin(pin)
            }
        }

        binding.loginButton.setOnClickListener {
            val pin = binding.pinInput.text?.toString().orEmpty()

            if (pin.length == 4) {
                processPin(pin)
            } else {
                binding.pinLayout.error = "Введите 4 цифры"
            }
        }

        checkFirstLaunch()
    }

    private fun checkFirstLaunch() {
        lifecycleScope.launch {
            isFirstLaunch = !pinManager.hasPin()

            if (isFirstLaunch) {
                binding.pinInfo.text = getString(R.string.pin_create)
                binding.loginButton.text = getString(R.string.login_button)
            } else {
                binding.pinInfo.text = getString(R.string.pin_hint)
            }
        }
    }

    private fun processPin(pin: String) {
        if (isProcessing) return
        isProcessing = true

        binding.pinLayout.error = null

        lifecycleScope.launch {
            if (isFirstLaunch) {

                if (firstPin.isEmpty()) {
                    firstPin = pin

                    binding.pinInfo.text =
                        getString(R.string.pin_repeat)

                    binding.pinInput.text?.clear()
                    isProcessing = false

                } else {
                    if (firstPin == pin) {
                        pinManager.savePin(pin)
                        openVault()
                    } else {
                        firstPin = ""
                        binding.pinInfo.text =
                            getString(R.string.pin_create)

                        binding.pinLayout.error =
                            getString(R.string.pin_wrong)

                        binding.pinInput.text?.clear()
                        isProcessing = false
                    }
                }

            } else {
                val correct = pinManager.checkPin(pin)

                if (correct) {
                    openVault()
                } else {
                    binding.pinLayout.error =
                        getString(R.string.pin_wrong)

                    binding.pinInput.text?.clear()
                    isProcessing = false
                }
            }
        }
    }

    private fun openVault() {
        val intent = Intent(this, VaultActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putString("firstPin", firstPin)
        outState.putBoolean("isFirstLaunch", isFirstLaunch)
    }
}