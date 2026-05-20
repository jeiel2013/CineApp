package com.example.cineapp.network

import android.os.AsyncTask
import android.util.Log
import com.example.cineapp.model.Movie
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream

@Suppress("DEPRECATION")
class FetchMoviesTask(private val callback: Callback) :
    AsyncTask<Void, Void, FetchMoviesTask.TaskResult>() {

    var contentType: ContentType = ContentType.MOVIES
    var page: Int = 1

    enum class ContentType { MOVIES, SERIES }

    sealed class TaskResult {
        data class Success(val movies: List<Movie>) : TaskResult()
        data class Error(val message: String) : TaskResult()
    }

    interface Callback {
        fun onMoviesFetched(movies: List<Movie>)
        fun onError(message: String)
    }

    override fun doInBackground(vararg params: Void?): TaskResult {
        return try {
            val apiKey    = "SUA_CHAVE_API_AQUI"
            val endpoint  = if (contentType == ContentType.MOVIES) "movie" else "tv"
            val urlString = "https://api.themoviedb.org/3/$endpoint/popular" +
                    "?api_key=$apiKey&language=pt-BR&page=$page"

            Log.d("CINEAPP", "Requisitando: $urlString")

            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod  = "GET"
                connectTimeout = 15_000
                readTimeout    = 15_000
                setRequestProperty("Accept", "application/json")
                // Não pedimos gzip mas o servidor pode enviar mesmo assim
                setRequestProperty("Accept-Encoding", "identity")
                instanceFollowRedirects = true
            }
            connection.connect()

            val responseCode = connection.responseCode
            val encoding     = connection.contentEncoding ?: ""
            Log.d("CINEAPP", "Response code: $responseCode | Encoding: $encoding")

            val rawStream = if (responseCode == HttpURLConnection.HTTP_OK)
                connection.inputStream else connection.errorStream

            // Lê os bytes brutos primeiro
            val bytes = rawStream?.let {
                val buffer = ByteArrayOutputStream()
                val chunk  = ByteArray(4096)
                var n: Int
                while (it.read(chunk).also { n = it } != -1) buffer.write(chunk, 0, n)
                buffer.toByteArray()
            } ?: ByteArray(0)
            connection.disconnect()

            // Tenta descomprimir como GZIP; se falhar usa os bytes originais
            val response = tryDecompress(bytes)
            Log.d("CINEAPP", "Resposta (300 chars): ${response.take(300)}")

            if (responseCode != HttpURLConnection.HTTP_OK) {
                return TaskResult.Error("HTTP $responseCode")
            }

            val trimmed = response.trim()
            if (trimmed.isEmpty()) return TaskResult.Error("Resposta vazia da API")
            if (!trimmed.startsWith("{")) return TaskResult.Error("Formato inesperado: ${trimmed.take(80)}")

            TaskResult.Success(parseItems(trimmed, contentType))
        } catch (e: Exception) {
            Log.e("CINEAPP", "Excecao: ${e.message}", e)
            TaskResult.Error(e.message ?: "Erro desconhecido")
        }
    }

    /**
     * Tenta descomprimir os bytes como GZIP.
     * Se não for GZIP (lança exceção), retorna o texto original como UTF-8.
     */
    private fun tryDecompress(bytes: ByteArray): String {
        return try {
            val gzip = GZIPInputStream(ByteArrayInputStream(bytes))
            gzip.bufferedReader(Charsets.UTF_8).readText()
        } catch (e: Exception) {
            // Não era GZIP — usa como texto normal
            String(bytes, Charsets.UTF_8)
        }
    }

    override fun onPostExecute(result: TaskResult) {
        if (isCancelled) return
        when (result) {
            is TaskResult.Success -> callback.onMoviesFetched(result.movies)
            is TaskResult.Error   -> callback.onError(result.message)
        }
    }

    private fun parseItems(json: String, type: ContentType): List<Movie> {
        val list    = mutableListOf<Movie>()
        val root    = JSONObject(json)
        if (!root.has("results")) return list
        val results = root.getJSONArray("results")

        for (i in 0 until results.length()) {
            val obj    = results.getJSONObject(i)
            val title  = if (type == ContentType.MOVIES)
                obj.optString("title", "Sem titulo")
            else
                obj.optString("name", "Sem titulo")
            val date   = if (type == ContentType.MOVIES)
                obj.optString("release_date", "")
            else
                obj.optString("first_air_date", "")
            val year   = if (date.length >= 4) date.substring(0, 4) else "N/A"
            val prefix = if (type == ContentType.MOVIES) "🎬 " else "📺 "

            list.add(Movie(
                id          = obj.optInt("id", 0),
                title       = prefix + title,
                overview    = obj.optString("overview", "Sem descricao disponivel."),
                posterPath  = obj.optString("poster_path", ""),
                rating      = obj.optDouble("vote_average", 0.0).toFloat(),
                releaseYear = year
            ))
        }
        return list
    }
}