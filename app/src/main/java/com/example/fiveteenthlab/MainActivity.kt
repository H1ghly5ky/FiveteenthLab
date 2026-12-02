package com.example.fiveteenthlab

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
class MainActivity : AppCompatActivity() {
    override fun onCreateOptionsMenu(menu: Menu): Boolean {

        menuInflater.inflate(
            R.menu.menu,
            menu
        )

        return true
    }

    private lateinit var editText: EditText
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MyAdapter

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        editText =
            findViewById(R.id.editTextText)

        recyclerView =
            findViewById(R.id.recyclerView)

        val addButton =
            findViewById<Button>(R.id.addButton)

        val showButton =
            findViewById<Button>(R.id.showButton)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        createDatabase()

        val save =
            getSharedPreferences(
                "SAVE",
                MODE_PRIVATE
            )

        editText.setText(
            save.getString(
                "text",
                ""
            )
        )

        adapter = MyAdapter(
            this,
            mutableListOf()
        ) {
            showRecords()
        }

        recyclerView.adapter = adapter

        addButton.setOnClickListener {

            val text =
                editText.text.toString()

            if (text.isBlank()) {

                Toast.makeText(
                    this,
                    "Введите текст",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            addRecord(text)

            editText.text.clear()

            Toast.makeText(
                this,
                "Запись добавлена",
                Toast.LENGTH_SHORT
            ).show()
        }

        showButton.setOnClickListener {
            showRecords()
        }
    }

    private fun createDatabase() {

        val db = openOrCreateDatabase(
            "DBName",
            MODE_PRIVATE,
            null
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS MyTable5 (
                _id INTEGER PRIMARY KEY AUTOINCREMENT,
                Name TEXT
            )
            """.trimIndent()
        )

        db.close()
    }

    private fun addRecord(
        text: String
    ) {

        val db = openOrCreateDatabase(
            "DBName",
            MODE_PRIVATE,
            null
        )

        db.execSQL(
            "INSERT INTO MyTable5 (Name) VALUES (?)",
            arrayOf(text)
        )

        db.close()
    }

    private fun showRecords() {

        val records =
            mutableListOf<DatabaseRecord>()

        val db = openOrCreateDatabase(
            "DBName",
            MODE_PRIVATE,
            null
        )

        val cursor = db.rawQuery(
            "SELECT * FROM MyTable5",
            null
        )

        while (cursor.moveToNext()) {

            val id =
                cursor.getInt(
                    cursor.getColumnIndexOrThrow(
                        "_id"
                    )
                )

            val name =
                cursor.getString(
                    cursor.getColumnIndexOrThrow(
                        "Name"
                    )
                )

            records.add(
                DatabaseRecord(
                    id,
                    name
                )
            )
        }

        cursor.close()
        db.close()

        adapter.updateData(records)
    }

    override fun onStop() {
        super.onStop()

        val save =
            getSharedPreferences(
                "SAVE",
                MODE_PRIVATE
            )

        save.edit()
            .putString(
                "text",
                editText.text.toString()
            )
            .apply()
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        when (item.itemId) {

            R.id.settings -> {

                val intent = Intent(
                    this,
                    SettingsActivity::class.java
                )

                startActivity(intent)

                return true
            }

            R.id.about -> {

                showAboutDialog()

                return true
            }
        }

        return super.onOptionsItemSelected(item)
    }
    private fun showAboutDialog() {

        val dialog = AlertDialog.Builder(this)

        dialog.setTitle("О программе")

        dialog.setMessage(
            "Лабораторная работа №15\n\n" +
                    "Работа с настройками и базой данных SQLite.\n\n" +
                    "Автор – Вашковец С. В."
        )

        dialog.setIcon(
            R.mipmap.ic_launcher_round
        )

        dialog.setNeutralButton("OK") { dialogInterface, _ ->

            dialogInterface.dismiss()
        }

        dialog.create().show()
    }
}