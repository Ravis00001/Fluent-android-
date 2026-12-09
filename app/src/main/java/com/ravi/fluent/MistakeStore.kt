package com.ravi.fluent

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class SavedMistake(
    val id: Long,
    val target: String,
    val spoken: String,
    val feedback: String,
    val createdAt: Long
)

class MistakeStore(context: Context) : SQLiteOpenHelper(context, "fluent_learning.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE mistakes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                target TEXT NOT NULL,
                spoken TEXT NOT NULL,
                feedback TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                corrected_at INTEGER
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Keep this database upgrade path for future schema changes.
    }

    fun saveIncorrect(target: String, spoken: String, feedback: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Keep only one record for a target sentence, regardless of how often it is repeated.
            db.execSQL(
                "DELETE FROM mistakes WHERE id NOT IN " +
                    "(SELECT MIN(id) FROM mistakes GROUP BY lower(trim(target)))"
            )
            db.query(
                "mistakes", arrayOf("id"),
                "lower(trim(target)) = lower(trim(?))",
                arrayOf(target), null, null, null
            ).use {
                if (it.moveToFirst()) {
                    db.setTransactionSuccessful()
                    return
                }
            }
            val values = ContentValues().apply {
                put("target", target)
                put("spoken", spoken)
                put("feedback", feedback)
                put("created_at", System.currentTimeMillis())
            }
            db.insert("mistakes", null, values)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getActive(): List<SavedMistake> = getMistakes("corrected_at IS NULL")

    fun getCompleted(): List<SavedMistake> = getMistakes("corrected_at IS NOT NULL")

    private fun getMistakes(selection: String): List<SavedMistake> {
        // Also clean up repeated entries created by earlier app versions.
        writableDatabase.execSQL(
            "DELETE FROM mistakes WHERE id NOT IN " +
                "(SELECT MIN(id) FROM mistakes GROUP BY lower(trim(target)))"
        )
        val items = mutableListOf<SavedMistake>()
        readableDatabase.query(
            "mistakes", arrayOf("id", "target", "spoken", "feedback", "created_at"),
            selection, null, null, null, "created_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items += SavedMistake(
                    id = cursor.getLong(0),
                    target = cursor.getString(1),
                    spoken = cursor.getString(2),
                    feedback = cursor.getString(3),
                    createdAt = cursor.getLong(4)
                )
            }
        }
        return items
    }

    fun markCorrected(id: Long) {
        val values = ContentValues().apply { put("corrected_at", System.currentTimeMillis()) }
        writableDatabase.update("mistakes", values, "id = ?", arrayOf(id.toString()))
    }
}