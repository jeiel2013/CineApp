package com.example.cineapp

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.cineapp.database.DatabaseHelper
import com.example.cineapp.model.Movie

class DetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        dbHelper = DatabaseHelper(this)

        // Recupera dados enviados via Intent
        val movieId    = intent.getIntExtra("movie_id", 0)
        val title      = intent.getStringExtra("movie_title") ?: ""
        val overview   = intent.getStringExtra("movie_overview") ?: ""
        val posterPath = intent.getStringExtra("movie_poster") ?: ""
        val rating     = intent.getFloatExtra("movie_rating", 0f)
        val year       = intent.getStringExtra("movie_year") ?: ""

        findViewById<TextView>(R.id.tvTitle).text    = title
        findViewById<TextView>(R.id.tvYear).text     = "Ano: $year"
        findViewById<TextView>(R.id.tvOverview).text = overview
        findViewById<RatingBar>(R.id.ratingBar).rating = rating / 2f

        findViewById<ImageView>(R.id.ivPoster).load(
            "https://image.tmdb.org/t/p/w500$posterPath"
        ) {
            placeholder(R.drawable.ic_movie_placeholder)
            error(R.drawable.ic_movie_placeholder)
        }

        val btnFavorite = findViewById<Button>(R.id.btnFavorite)
        updateFavBtn(btnFavorite, dbHelper.isFavorite(movieId))

        btnFavorite.setOnClickListener {
            val fav = dbHelper.isFavorite(movieId)
            if (fav) {
                dbHelper.removeFavorite(movieId)
                Toast.makeText(this, "Removido dos favoritos", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.addFavorite(Movie(movieId, title, overview, posterPath, rating, year))
                Toast.makeText(this, "Adicionado aos favoritos!", Toast.LENGTH_SHORT).show()
            }
            updateFavBtn(btnFavorite, !fav)
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }

    private fun updateFavBtn(btn: Button, isFav: Boolean) {
        btn.text = if (isFav) "★ Favoritado" else "☆ Favoritar"
    }
}
