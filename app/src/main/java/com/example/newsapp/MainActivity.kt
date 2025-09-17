package com.example.newsapp

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.newsapp.APIs.RetrofitInstance
import com.example.newsapp.Adapter.NewsAdapter
import com.example.newsapp.data.NewsResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // make sure you have activity_main.xml

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        newsAdapter = NewsAdapter(emptyList()) // start with empty list
        recyclerView.adapter = newsAdapter
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout)

        fetchNews()

        swipeRefreshLayout.setOnRefreshListener {
            fetchNews()
        }
    }

    private fun fetchNews() {
        val apiKey = "853b69fa10dc405cb3a970bfd383fc74" // replace with your actual key

        RetrofitInstance.api.getNews(
            query = "india",
            from = LocalDate.now().minusDays(1).toString(), // yesterday
            to = LocalDate.now().toString(),                // today
            sortBy = "publishedAt",
            apiKey = apiKey,
            pageSize = 100
        ).enqueue(object : Callback<NewsResponse> {
            override fun onResponse(call: Call<NewsResponse>, response: Response<NewsResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val articles = response.body()!!.articles
                    newsAdapter.updateNews(articles)
                } else {
                    Toast.makeText(this@MainActivity, "No news found", Toast.LENGTH_SHORT).show()
                }
                swipeRefreshLayout.isRefreshing = false
            }

            override fun onFailure(call: Call<NewsResponse>, t: Throwable) {
                Log.e("MainActivity", "Error fetching news", t)
                Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                swipeRefreshLayout.isRefreshing = false
            }
        })
    }
}
