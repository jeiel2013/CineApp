package com.example.cineapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cineapp.adapter.MovieAdapter
import com.example.cineapp.database.DatabaseHelper
import com.example.cineapp.model.Movie
import com.example.cineapp.network.FetchMoviesTask

class MainActivity : AppCompatActivity(), FetchMoviesTask.Callback {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnLoadMoreMovies: Button
    private lateinit var btnLoadMoreSeries: Button
    private lateinit var adapter: MovieAdapter
    private lateinit var dbHelper: DatabaseHelper

    private val allItems = mutableListOf<Movie>()
    private var moviePage  = 1
    private var seriesPage = 1

    // Guarda a task ativa para poder cancelar antes de iniciar outra
    private var currentTask: FetchMoviesTask? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView      = findViewById(R.id.recyclerView)
        progressBar       = findViewById(R.id.progressBar)
        btnLoadMoreMovies = findViewById(R.id.btnLoadMoreMovies)
        btnLoadMoreSeries = findViewById(R.id.btnLoadMoreSeries)
        dbHelper          = DatabaseHelper(this)

        adapter = MovieAdapter(allItems) { movie ->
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

        val local = dbHelper.getAllMovies()
        if (local.isNotEmpty()) {
            allItems.addAll(local)
            adapter.notifyDataSetChanged()
        }

        // Carrega primeira página de filmes ao abrir
        fetchContent(FetchMoviesTask.ContentType.MOVIES, moviePage)

        btnLoadMoreMovies.setOnClickListener {
            moviePage++
            fetchContent(FetchMoviesTask.ContentType.MOVIES, moviePage)
        }

        btnLoadMoreSeries.setOnClickListener {
            fetchContent(FetchMoviesTask.ContentType.SERIES, seriesPage)
            seriesPage++
        }
    }

    fun openFavorites(view: View) {
        startActivity(Intent(this, FavoritesActivity::class.java))
    }

    private fun fetchContent(type: FetchMoviesTask.ContentType, page: Int) {
        // Cancela qualquer task em andamento antes de iniciar nova
        currentTask?.cancel(true)

        setButtonsEnabled(false)
        progressBar.visibility = View.VISIBLE

        val task = FetchMoviesTask(this)
        task.contentType = type
        task.page        = page
        currentTask      = task
        task.execute()
    }

    override fun onMoviesFetched(movies: List<Movie>) {
        progressBar.visibility = View.GONE
        setButtonsEnabled(true)

        if (movies.isNotEmpty()) {
            // Embaralha os itens antes de adicionar — mistura filmes e séries aleatoriamente
            val shuffled = movies.shuffled()
            val startPos = allItems.size
            allItems.addAll(shuffled)
            adapter.notifyItemRangeInserted(startPos, shuffled.size)
            dbHelper.saveMovies(allItems)
            recyclerView.scrollToPosition(startPos)
        } else {
            Toast.makeText(this, "Nenhum item encontrado.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onError(message: String) {
        progressBar.visibility = View.GONE
        setButtonsEnabled(true)
        Toast.makeText(this, "Erro: $message", Toast.LENGTH_LONG).show()
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        btnLoadMoreMovies.isEnabled = enabled
        btnLoadMoreSeries.isEnabled = enabled
    }

    override fun onDestroy() {
        super.onDestroy()
        currentTask?.cancel(true) // evita leak ao fechar a Activity
    }
}