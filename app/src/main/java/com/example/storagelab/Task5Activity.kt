package com.example.storagelab

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask5Binding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.edit
import androidx.appcompat.app.AppCompatDelegate
import androidx.datastore.preferences.core.edit
import java.io.IOException
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.catch

class Task5Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask5Binding

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask5Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 2: Save data
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.NAME] = name
                    prefs[Keys.AGE] = age
                }

                show("Saved: $name, $age")
            }
        }

        // STEP 3: Read data once
        b.btnRead.setOnClickListener {

            lifecycleScope.launch {
                val prefs = dataStore.data.first()

                val name = prefs[Keys.NAME] ?: ""
                val age = prefs[Keys.AGE] ?: 0

                show("Read: $name, $age")
            }
        }

        // STEP 4: Observe changes using Flow
        // Observe name and dark mode
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                dataStore.data
                    .catch { exception ->
                        if (exception is IOException) {
                            emit(emptyPreferences())
                        } else {
                            throw exception
                        }
                    }
                    .map { prefs ->
                        Pair(
                            prefs[Keys.NAME] ?: "(none yet)",
                            prefs[Keys.DARK] ?: false
                        )
                    }

                    .collect { (name, dark) ->

                        b.tvLive.text = "Current name: $name"

                        if (b.swDark.isChecked != dark) {
                            b.swDark.isChecked = dark
                        }

                        AppCompatDelegate.setDefaultNightMode(
                            if (dark) {
                                AppCompatDelegate.MODE_NIGHT_YES
                            } else {
                                AppCompatDelegate.MODE_NIGHT_NO
                            }
                        )
                    }
            }
        }

        // Modification A: Save Dark Mode setting
        b.swDark.setOnCheckedChangeListener { _, isChecked ->

            lifecycleScope.launch {
                dataStore.edit { prefs ->
                    prefs[Keys.DARK] = isChecked
                }

                show("Dark mode saved: $isChecked")
            }
        }
    }
}
