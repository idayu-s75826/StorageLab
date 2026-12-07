
package com.example.storagelab

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnA.setOnClickListener {
            val input = binding.etInput.text.toString()

            binding.tvOutput.text = "Save button clicked: $input"
        }

        binding.btnB.setOnClickListener {
            binding.tvOutput.text = binding.etInput.text.toString()
        }

        findViewById<Button>(R.id.btnTask2).setOnClickListener {
            val intent = Intent(this, Task2Activity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnTask3).setOnClickListener {
            val intent = Intent(this, Task3Activity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnTask4).setOnClickListener {
            val intent = Intent(this, Task4Activity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnTask5).setOnClickListener {
            val intent = Intent(this, Task5Activity::class.java)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnTask6).setOnClickListener {
            startActivity(Intent(this, Task6Activity::class.java))
        }

        findViewById<Button>(R.id.btnTask7).setOnClickListener {
            startActivity(Intent(this, Task7Activity::class.java))
        }

        findViewById<Button>(R.id.btnTask8).setOnClickListener {
            startActivity(Intent(this, Task8Activity::class.java))
        }

        findViewById<Button>(R.id.btnTask9).setOnClickListener {
            startActivity(Intent(this, Task9Activity::class.java))
        }

        findViewById<Button>(R.id.btnTask10).setOnClickListener {
            startActivity(Intent(this, Task10Activity::class.java))
        }

        binding.btnTask11.setOnClickListener {
            startActivity(
                Intent(this, Task11Activity::class.java)
            )
        }

    }
}
