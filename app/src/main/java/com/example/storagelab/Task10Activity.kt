
package com.example.storagelab

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.storagelab.databinding.ActivityTask10Binding
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class Task10Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask10Binding

    private val dao by lazy {
        AppDb.get(this).students()
    }

    // Stores the current search text
    private val searchTerms = MutableStateFlow("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityTask10Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Observe database changes and live search
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                searchTerms
                    .flatMapLatest { term ->
                        if (term.isBlank()) {
                            dao.all()
                        } else {
                            dao.search(term)
                        }
                    }
                    .collect { list ->

                        b.tvOutput.text = if (list.isEmpty()) {
                            "No students found"
                        } else {
                            list.joinToString("\n") {
                                "${it.id} | ${it.name} | ${it.email}"
                            }
                        }
                    }
            }
        }

        // Live search
        b.etSearch.doAfterTextChanged {
            searchTerms.value = it?.toString().orEmpty()
        }

        // Insert student
        b.btnInsert.setOnClickListener {

            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(
                    this,
                    "Enter name and email",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            lifecycleScope.launch {
                dao.insert(
                    Student(
                        name = name,
                        email = email
                    )
                )

                Toast.makeText(
                    this@Task10Activity,
                    "Student inserted",
                    Toast.LENGTH_SHORT
                ).show()

                b.etName.text.clear()
                b.etEmail.text.clear()
            }
        }

        // Update student
        b.btnUpdate.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()

            if (id == null) {
                Toast.makeText(
                    this,
                    "Enter a valid student ID",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(
                    this,
                    "Enter name and email",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            lifecycleScope.launch {
                dao.update(
                    Student(
                        id = id,
                        name = name,
                        email = email
                    )
                )

                Toast.makeText(
                    this@Task10Activity,
                    "Student updated",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Delete student
        b.btnDelete.setOnClickListener {

            val id = b.etId.text.toString().toIntOrNull()

            if (id == null) {
                Toast.makeText(
                    this,
                    "Enter a valid student ID",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            lifecycleScope.launch {
                dao.delete(
                    Student(
                        id = id,
                        name = "",
                        email = ""
                    )
                )

                Toast.makeText(
                    this@Task10Activity,
                    "Student deleted",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Count students using a suspend DAO function
        b.btnCountMain.setOnClickListener {

            lifecycleScope.launch {

                val count = dao.countNow()

                Toast.makeText(
                    this@Task10Activity,
                    "Total students: $count",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
