package com.example.nseapplication1.top

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nseapplication1.R
import kotlinx.coroutines.launch

class MoverActivity : AppCompatActivity() {

    private lateinit var gainersAdapter: StockAdapter
    private lateinit var losersAdapter: StockAdapter
    private lateinit var status: TextView
    private lateinit var gainersList: RecyclerView
    private lateinit var losersList: RecyclerView

    private lateinit var gainer : Button

    private lateinit var looser : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mover)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        status = findViewById(R.id.tvStatus)
        gainer = findViewById(R.id.btnGainers)
        looser = findViewById(R.id.btnLosers)
        gainersList = findViewById(R.id.rvGainers)
        losersList = findViewById(R.id.rvLosers)

        gainersAdapter = StockAdapter(isGainer = true)
        losersAdapter = StockAdapter(isGainer = false)

        gainersList.layoutManager = LinearLayoutManager(this)
        gainersList.adapter = gainersAdapter

        losersList.layoutManager = LinearLayoutManager(this)
        losersList.adapter = losersAdapter

        gainer.setOnClickListener {
            gainersList.visibility = View.VISIBLE
            losersList.visibility = View.GONE
            loadTopMovers()
        }

        looser.setOnClickListener {
            gainersList.visibility = View.GONE
            losersList.visibility = View.VISIBLE
            loadTopLosers()
        }

        loadTopMovers()
        loadTopLosers()
    }

        private fun loadTopMovers() {
            status.text = "Loading market data..."

            lifecycleScope.launch {
                try {
                    val movers = StockRepository.fetchTopMovers("G")

                    gainersAdapter.submitList(movers.gainers)

                    status.text =
                        "Updated: ${movers.timestamp}\n" +
                                "Gainers: ${movers.gainers.size} · " +
                                "Losers: ${movers.losers.size}"

                } catch (e: Exception) {
                    status.text = "Unable to load NSE data: ${e.message}"
                }
            }
        }

    private fun loadTopLosers() {
        status.text = "Loading market data..."

        lifecycleScope.launch {
            try {
                val movers = StockRepository.fetchTopMovers("L")

                losersAdapter.submitList(movers.losers)

                status.text =
                    "Updated: ${movers.timestamp}\n" +
                            "Gainers: ${movers.gainers.size} · " +
                            "Losers: ${movers.losers.size}"

            } catch (e: Exception) {
                status.text = "Unable to load NSE data: ${e.message}"
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
