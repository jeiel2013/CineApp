package com.example.cineapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.cineapp.R
import com.example.cineapp.model.Movie

class MovieAdapter(
    private var movies: List<Movie>,
    private val onClick: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPoster  : ImageView = view.findViewById(R.id.ivPoster)
        val tvTitle   : TextView  = view.findViewById(R.id.tvTitle)
        val tvYear    : TextView  = view.findViewById(R.id.tvYear)
        val ratingBar : RatingBar = view.findViewById(R.id.ratingBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]
        holder.tvTitle.text    = movie.title
        holder.tvYear.text     = movie.releaseYear
        holder.ratingBar.rating = movie.rating / 2f  // TMDB usa 0-10; RatingBar usa 0-5

        // Coil — sem kapt/ksp necessário
        holder.ivPoster.load("https://image.tmdb.org/t/p/w185${movie.posterPath}") {
            placeholder(R.drawable.ic_movie_placeholder)
            error(R.drawable.ic_movie_placeholder)
        }

        holder.itemView.setOnClickListener { onClick(movie) }
    }

    override fun getItemCount() = movies.size

    fun updateMovies(newMovies: List<Movie>) {
        movies = newMovies
        notifyDataSetChanged()
    }
}
