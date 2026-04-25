package com.example.pr21

import android.content.ContentValues
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class UserActivity : AppCompatActivity() {

    private lateinit var nameBox: EditText
    private lateinit var yearBox: EditText
    private lateinit var delButton: Button
    private lateinit var saveButton: Button
    private lateinit var sqlHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase
    private var userId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        nameBox = findViewById(R.id.name)
        yearBox = findViewById(R.id.year)
        delButton = findViewById(R.id.deleteButton)
        saveButton = findViewById(R.id.saveButton)

        sqlHelper = DatabaseHelper(this)
        db = sqlHelper.writableDatabase

        val extras = intent.extras
        if (extras != null) {
            userId = extras.getLong("id", 0L)
        }

        if (userId > 0) {
            db.rawQuery(
                "select * from ${DatabaseHelper.TABLE} where ${DatabaseHelper.COLUMN_ID}=?",
                arrayOf(userId.toString())
            ).use { userCursor ->
                if (userCursor.moveToFirst()) {
                    nameBox.setText(userCursor.getString(1))
                    yearBox.setText(userCursor.getInt(2).toString())
                }
            }
        } else {
            delButton.visibility = View.GONE
        }

        saveButton.setOnClickListener { save() }
        delButton.setOnClickListener { delete() }
    }

    private fun save() {
        val year = yearBox.text.toString().trim().toIntOrNull()
        if (year == null) {
            Toast.makeText(this, "Введите год числом", Toast.LENGTH_SHORT).show()
            return
        }
        val cv = ContentValues()
        cv.put(DatabaseHelper.COLUMN_NAME, nameBox.text.toString())
        cv.put(DatabaseHelper.COLUMN_YEAR, year)
        if (userId > 0) {
            db.update(
                DatabaseHelper.TABLE,
                cv,
                "${DatabaseHelper.COLUMN_ID}=?",
                arrayOf(userId.toString())
            )
        } else {
            db.insert(DatabaseHelper.TABLE, null, cv)
        }
        goHome()
    }

    private fun delete() {
        db.delete(
            DatabaseHelper.TABLE,
            "${DatabaseHelper.COLUMN_ID} = ?",
            arrayOf(userId.toString())
        )
        goHome()
    }

    private fun goHome() {
        db.close()
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }
}
