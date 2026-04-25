package com.example.pr21

import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.SimpleCursorAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Задание 2: два поля ввода и кнопка передачи данных в SQLite.
 * Список записей; по нажатию — Задание 4: переход в [UserActivity] с id.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var readDb: SQLiteDatabase
    private lateinit var nameBox: EditText
    private lateinit var yearBox: EditText
    private lateinit var listView: ListView
    private var userCursor: Cursor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)
        readDb = dbHelper.readableDatabase

        nameBox = findViewById(R.id.mainName)
        yearBox = findViewById(R.id.mainYear)
        listView = findViewById(R.id.list)

        findViewById<Button>(R.id.transferButton).setOnClickListener { transferToSqlite() }

        findViewById<Button>(R.id.openUserFormButton).setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }

        listView.onItemClickListener =
            AdapterView.OnItemClickListener { _, _, _, id ->
                val intent = Intent(this, UserActivity::class.java)
                intent.putExtra("id", id)
                startActivity(intent)
            }
    }

    private fun transferToSqlite() {
        val name = nameBox.text.toString().trim()
        val year = yearBox.text.toString().trim().toIntOrNull()
        if (name.isEmpty()) {
            Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show()
            return
        }
        if (year == null) {
            Toast.makeText(this, "Введите год рождения числом", Toast.LENGTH_SHORT).show()
            return
        }
        val db = dbHelper.writableDatabase
        val cv = ContentValues()
        cv.put(DatabaseHelper.COLUMN_NAME, name)
        cv.put(DatabaseHelper.COLUMN_YEAR, year)
        db.insert(DatabaseHelper.TABLE, null, cv)
        nameBox.text.clear()
        yearBox.text.clear()
        refreshList()
        Toast.makeText(this, "Запись добавлена", Toast.LENGTH_SHORT).show()
    }

    private fun refreshList() {
        userCursor?.close()
        userCursor = readDb.rawQuery(
            "SELECT * FROM ${DatabaseHelper.TABLE} ORDER BY ${DatabaseHelper.COLUMN_ID}",
            null
        )
        val adapter = SimpleCursorAdapter(
            this,
            android.R.layout.simple_list_item_2,
            userCursor,
            arrayOf(DatabaseHelper.COLUMN_NAME, DatabaseHelper.COLUMN_YEAR),
            intArrayOf(android.R.id.text1, android.R.id.text2),
            0
        )
        listView.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (!readDb.isOpen) {
            readDb = dbHelper.readableDatabase
        }
        refreshList()
    }

    override fun onDestroy() {
        userCursor?.close()
        if (readDb.isOpen) {
            readDb.close()
        }
        dbHelper.close()
        super.onDestroy()
    }
}
