package com.example.storagelab

import android.database.sqlite.SQLiteDatabase
import android.database.SQLException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding

    private val db by lazy {
        openOrCreateDatabase("import_demo", MODE_PRIVATE, null)
    }

    private fun show(msg: String) {
        b.tvOutput.append("\n$msg")
        Log.d("LAB", msg)
    }


    private fun importSql(db: SQLiteDatabase, resId: Int): Int {
        var count = 0
        val query = StringBuilder()

        Scanner(resources.openRawResource(resId)).use { scan ->
            while (scan.hasNextLine()) {
                val line = scan.nextLine()

                // Ignore blank lines and SQL comments
                if (line.isBlank() || line.trim().startsWith("--")) {
                    continue
                }

                query.append(line).append("\n")

                if (query.toString().trim().endsWith(";")) {
                    db.execSQL(query.toString())
                    count++
                    query.clear()
                }
            }
        }

        return count
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Import SQL with transaction
        b.btnImport.setOnClickListener {
            b.tvOutput.text = "Import Result:"

            db.beginTransaction()

            try {
                val n = importSql(db, R.raw.school_seed)

                db.setTransactionSuccessful()
                show("$n statements executed")

            } catch (e: SQLException) {
                show("Import cancelled: ${e.message}")

            } finally {
                db.endTransaction()
            }
        }

        // List courses
        b.btnList.setOnClickListener {
            b.tvOutput.text = "Course List:"

            db.rawQuery(
                "SELECT code, title, credit FROM courses",
                null
            ).use { c ->

                show("--- ${c.count} courses ---")

                while (c.moveToNext()) {
                    show(
                        "${c.getString(0)} | " +
                                "${c.getString(1)} | " +
                                "${c.getInt(2)}"
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }
}
