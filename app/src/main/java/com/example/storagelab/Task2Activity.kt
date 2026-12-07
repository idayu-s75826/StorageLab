
package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner
import com.example.storagelab.databinding.ActivityTask2Binding

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)


        // Step 2: Write to internal storage

        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n").toByteArray()
                )
            }

            show("Written: $text")
        }


        // Step 3: Read from internal storage

        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()

            openFileOutput("note.txt", MODE_APPEND).use {
                it.write(
                    ("${System.currentTimeMillis()}: $text\n").toByteArray()
                )
            }

            show("Written: $text")
        }


        // Step 5: Display storage information
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")

            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }


        // Step 6: Write to cache storage
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt").writeText("temporary data")

            show("Written to cacheDir")
        }


        // Step 6: Write to external app-specific storage
        b.btnExternal.setOnClickListener {

            if (Environment.getExternalStorageState() ==
                Environment.MEDIA_MOUNTED) {

                val dir = getExternalFilesDir(null)

                if (dir != null) {
                    File(dir, "ext.txt").writeText(
                        "external app-specific data"
                    )

                    show("Written to: ${dir.absolutePath}")
                } else {
                    show("External directory is unavailable")
                }

            } else {
                show("External storage is not available")
            }
        }


        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->

                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }

    }
}
