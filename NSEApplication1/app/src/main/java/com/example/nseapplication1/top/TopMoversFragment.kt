package com.example.nseapplication1.top

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nseapplication1.R
import kotlinx.coroutines.launch

class TopMoversFragment : Fragment() {

    private lateinit var gainersAdapter: StockAdapter
    private lateinit var losersAdapter: StockAdapter
    private lateinit var status: TextView
    private lateinit var gainersList: RecyclerView
    private lateinit var losersList: RecyclerView
    private lateinit var gainer: Button
    private lateinit var looser: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.activity_mover, container, false)

        status = view.findViewById(R.id.tvStatus)
        gainer = view.findViewById(R.id.btnGainers)
        looser = view.findViewById(R.id.btnLosers)
        gainersList = view.findViewById(R.id.rvGainers)
        losersList = view.findViewById(R.id.rvLosers)

        gainersAdapter = StockAdapter(isGainer = true)
        losersAdapter = StockAdapter(isGainer = false)

        gainersList.layoutManager = LinearLayoutManager(requireContext())
        gainersList.adapter = gainersAdapter

        losersList.layoutManager = LinearLayoutManager(requireContext())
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

        return view
    }

    private fun loadTopMovers() {
        status.text = "Loading market data..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val movers = StockRepository.fetchTopMovers("G")
                gainersAdapter.submitList(movers.gainers)
                status.text = "Updated: ${movers.timestamp}\nGainers: ${movers.gainers.size} · Losers: ${movers.losers.size}"
            } catch (e: Exception) {
                status.text = "Unable to load NSE data: ${e.message}"
            }
        }
    }

    private fun loadTopLosers() {
        status.text = "Loading market data..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val movers = StockRepository.fetchTopMovers("L")
                losersAdapter.submitList(movers.losers)
                status.text = "Updated: ${movers.timestamp}\nGainers: ${movers.gainers.size} · Losers: ${movers.losers.size}"
            } catch (e: Exception) {
                status.text = "Unable to load NSE data: ${e.message}"
            }
        }
    }
}
