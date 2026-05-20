package com.example.cineapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.cineapp.model.Movie

/**
 * Banco de dados SQLite local.
 * Requisito do trabalho: gravar dados no banco de dados local SQLite.
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME    = "cineapp.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_MOVIES     = "movies"
        private const val TABLE_FAVORITES  = "favorites"
        private const val COL_ID           = "id"
        private const val COL_TITLE        = "title"
        private const val COL_OVERVIEW     = "overview"
        private const val COL_POSTER       = "poster_path"
        private const val COL_RATING       = "rating"
        private const val COL_YEAR         = "release_year"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val sql = """
            CREATE TABLE IF NOT EXISTS %s (
                $COL_ID       INTEGER PRIMARY KEY,
                $COL_TITLE    TEXT NOT NULL,
                $COL_OVERVIEW TEXT,
                $COL_POSTER   TEXT,
                $COL_RATING   REAL,
                $COL_YEAR     TEXT
            )
        """.trimIndent()
        db.execSQL(sql.format(TABLE_MOVIES))
        db.execSQL(sql.format(TABLE_FAVORITES))
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MOVIES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        onCreate(db)
    }

    // ── Cache de filmes ───────────────────────────────────────────────────

    fun saveMovies(movies: List<Movie>) {
        val db = writableDatabase
        db.delete(TABLE_MOVIES, null, null)
        movies.forEach { db.insert(TABLE_MOVIES, null, toValues(it)) }
        db.close()
    }

    fun getAllMovies(): List<Movie> = query(TABLE_MOVIES)

    // ── Favoritos ─────────────────────────────────────────────────────────

    fun addFavorite(movie: Movie) {
        val db = writableDatabase
        db.insertWithOnConflict(TABLE_FAVORITES, null, toValues(movie),
            SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
    }

    fun removeFavorite(movieId: Int) {
        val db = writableDatabase
        db.delete(TABLE_FAVORITES, "$COL_ID = ?", arrayOf(movieId.toString()))
        db.close()
    }

    fun isFavorite(movieId: Int): Boolean {
        val db     = readableDatabase
        val cursor = db.query(TABLE_FAVORITES, arrayOf(COL_ID),
            "$COL_ID = ?", arrayOf(movieId.toString()), null, null, null)
        val exists = cursor.count > 0
        cursor.close(); db.close()
        return exists
    }

    fun getFavorites(): List<Movie> = query(TABLE_FAVORITES)

    // ── Helpers ───────────────────────────────────────────────────────────

    private fun toValues(m: Movie) = ContentValues().apply {
        put(COL_ID,       m.id)
        put(COL_TITLE,    m.title)
        put(COL_OVERVIEW, m.overview)
        put(COL_POSTER,   m.posterPath)
        put(COL_RATING,   m.rating)
        put(COL_YEAR,     m.releaseYear)
    }

    private fun query(table: String): List<Movie> {
        val list   = mutableListOf<Movie>()
        val db     = readableDatabase
        val cursor = db.query(table, null, null, null, null, null, null)
        if (cursor.moveToFirst()) {
            do {
                list.add(Movie(
                    id          = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    title       = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    overview    = cursor.getString(cursor.getColumnIndexOrThrow(COL_OVERVIEW)) ?: "",
                    posterPath  = cursor.getString(cursor.getColumnIndexOrThrow(COL_POSTER)) ?: "",
                    rating      = cursor.getFloat(cursor.getColumnIndexOrThrow(COL_RATING)),
                    releaseYear = cursor.getString(cursor.getColumnIndexOrThrow(COL_YEAR)) ?: ""
                ))
            } while (cursor.moveToNext())
        }
        cursor.close(); db.close()
        return list
    }
}
