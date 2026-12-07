package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    // Access SharedPreferences
    private val prefs by lazy {
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // STEP 2: Save using apply()
        b.btnSave.setOnClickListener {

            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0

            prefs.edit()
                .putString("name", name)
                .putInt("age", age)
                .apply()

            show("Saved (apply): $name, $age")
        }

        // STEP 3: Load saved data
        b.btnLoad.setOnClickListener {

            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)

            show("Loaded: name=$name, age=$age")

            // STEP 6: Display all keys and values
            prefs.all.forEach { (key, value) ->
                show("$key = $value (${value?.javaClass?.simpleName})")
            }
        }

        // STEP 5: Save using commit()
        b.btnCommit.setOnClickListener {

            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()

            show("commit succeeded = $ok")
        }

        // Clear saved data
        b.btnClear.setOnClickListener {
            prefs.edit().clear().apply()
            show("All data cleared")
        }
    }
}
