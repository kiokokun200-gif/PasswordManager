package com.example.passwordmanager

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.lifecycle.ViewModelProvider
import com.example.passwordmanager.data.PasswordEntry
import com.example.passwordmanager.databinding.ActivityVaultBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class VaultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVaultBinding
    private lateinit var viewModel: VaultViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVaultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[VaultViewModel::class.java]

        binding.addButton.setOnClickListener {
            startActivity(
                Intent(this, AddEntryActivity::class.java)
            )
        }

        viewModel.entries.observe(this) { entries ->
            showEntries(entries)
        }
    }

    private fun showEntries(entries: List<PasswordEntry>) {
        binding.recordsContainer.removeAllViews()

        binding.emptyText.visibility =
            if (entries.isEmpty()) View.VISIBLE else View.GONE

        entries.forEach { entry ->
            addEntryCard(entry)
        }
    }

    private fun addEntryCard(entry: PasswordEntry) {

        val card = MaterialCardView(this).apply {
            radius = 16f
            cardElevation = 4f
            setCardBackgroundColor(
                getColor(com.google.android.material.R.color.design_default_color_surface)
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 16
            }
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16)
        }

        val siteText = TextView(this).apply {
            text = entry.site
            textSize = 20f
            setTextColor(getColor(R.color.primary))
        }

        val loginText = TextView(this).apply {
            text = getString(R.string.login_hint) + ": " + entry.username
            textSize = 16f
            setPadding(0, 8, 0, 8)
        }

        val password = viewModel.decryptPassword(
            entry.encryptedPassword
        )

        val passwordText = TextView(this).apply {
            text = getString(R.string.password_hint) + ": ••••••••"
            textSize = 16f
        }

        val showButton = MaterialButton(this).apply {
            text = "Показать пароль"

            setOnClickListener {
                if (passwordText.text.toString().contains("••••")) {
                    passwordText.text =
                        getString(R.string.password_hint) + ": " + password
                    text = "Скрыть пароль"
                } else {
                    passwordText.text =
                        getString(R.string.password_hint) + ": ••••••••"
                    text = "Показать пароль"
                }
            }
        }

        val copyButton = MaterialButton(this).apply {
            text = getString(R.string.copy)

            setOnClickListener {
                val clipboard = getSystemService(
                    Context.CLIPBOARD_SERVICE
                ) as ClipboardManager

                clipboard.setPrimaryClip(
                    ClipData.newPlainText("password", password)
                )

                Toast.makeText(
                    this@VaultActivity,
                    getString(R.string.copied),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val openButton = MaterialButton(this).apply {
            text = getString(R.string.open_site)

            setOnClickListener {
                var address = entry.site.trim()

                if (!address.startsWith("http://") &&
                    !address.startsWith("https://")
                ) {
                    address = "https://$address"
                }

                try {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(address)
                    )
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(
                        this@VaultActivity,
                        "Не удалось открыть сайт",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        container.addView(siteText)
        container.addView(loginText)
        container.addView(passwordText)
        container.addView(showButton)
        container.addView(copyButton)
        container.addView(openButton)

        card.addView(container)
        binding.recordsContainer.addView(card)
    }
}