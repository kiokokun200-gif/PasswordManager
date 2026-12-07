package com.example.passwordmanager

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import com.example.passwordmanager.databinding.ActivityAddEntryBinding

class AddEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEntryBinding
    private lateinit var viewModel: VaultViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[VaultViewModel::class.java]

        binding.passwordInput.doAfterTextChanged { text ->
            updatePasswordStrength(text?.toString().orEmpty())
        }

        binding.saveButton.setOnClickListener {
            saveEntry()
        }

        binding.cancelButton.setOnClickListener {
            finish()
        }
    }

    private fun updatePasswordStrength(password: String) {

        if (password.isEmpty()) {
            binding.strengthText.text =
                getString(R.string.strength_empty)
            binding.strengthText.setTextColor(
                getColor(R.color.text_secondary)
            )
            return
        }

        var score = 0

        if (password.length >= 8) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++

        when {
            score <= 2 -> {
                binding.strengthText.text =
                    getString(R.string.strength_weak)

                binding.strengthText.setTextColor(
                    getColor(R.color.weak)
                )
            }

            score <= 4 -> {
                binding.strengthText.text =
                    getString(R.string.strength_medium)

                binding.strengthText.setTextColor(
                    getColor(R.color.medium)
                )
            }

            else -> {
                binding.strengthText.text =
                    getString(R.string.strength_strong)

                binding.strengthText.setTextColor(
                    getColor(R.color.strong)
                )
            }
        }
    }

    private fun saveEntry() {

        val site = binding.siteInput.text?.toString()?.trim().orEmpty()
        val username = binding.usernameInput.text?.toString()?.trim().orEmpty()
        val password = binding.passwordInput.text?.toString().orEmpty()

        binding.siteLayout.error = null
        binding.usernameLayout.error = null
        binding.passwordLayout.error = null

        var valid = true

        if (site.isEmpty()) {
            binding.siteLayout.error = getString(R.string.fill_fields)
            valid = false
        }

        if (username.isEmpty()) {
            binding.usernameLayout.error = getString(R.string.fill_fields)
            valid = false
        }

        if (password.isEmpty()) {
            binding.passwordLayout.error = getString(R.string.fill_fields)
            valid = false
        }

        if (!valid) return

        binding.saveButton.isEnabled = false

        viewModel.addEntry(site, username, password) { success ->

            binding.saveButton.isEnabled = true

            if (success) {
                Toast.makeText(
                    this,
                    "Запись сохранена",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.save_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}