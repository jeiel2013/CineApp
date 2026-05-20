package com.example.cineapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cineapp.adapter.MovieAdapter
import com.example.cineapp.database.DatabaseHelper

class FavoritesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val dbHelper     = DatabaseHelper(this)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerFavorites)
        val tvEmpty      = findViewById<TextView>(R.id.tvEmpty)

        val adapter = MovieAdapter(emptyList()) { movie ->
            startActivity(Intent(this, DetailActivity::class.java).apply {
                putExtra("movie_id",       movie.id)
                putExtra("movie_title",    movie.title)
                putExtra("movie_overview", movie.overview)
                putExtra("movie_poster",   movie.posterPath)
                putExtra("movie_rating",   movie.rating)
                putExtra("movie_year",     movie.releaseYear)
            })
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val favorites = dbHelper.getFavorites()
        if (favorites.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmpty.visibility      = View.VISIBLE
        } else {
            adapter.updateMovies(favorites)
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
