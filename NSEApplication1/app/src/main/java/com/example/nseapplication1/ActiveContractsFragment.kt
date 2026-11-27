package com.example.nseapplication1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nseapplication1.top.StockItem
import com.example.nseapplication1.top.StockRepository
import kotlinx.coroutines.launch

class ActiveContractsFragment : Fragment() {

    private lateinit var tvTimeStampActive: TextView
    private lateinit var btnRefreshActive: Button
    private lateinit var progressBarActive: ProgressBar
    private lateinit var adapter: ActiveContractsAdapter
    private val stockList = mutableListOf<StockItem>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_active_contracts, container, false)

        tvTimeStampActive = view.findViewById(R.id.tvTimeStampActive)
        btnRefreshActive = view.findViewById(R.id.btnRefreshActive)
        progressBarActive = view.findViewById(R.id.progressBarActive)
        val rvActiveContracts = view.findViewById<RecyclerView>(R.id.rvActiveContracts)

        rvActiveContracts.layoutManager = LinearLayoutManager(requireContext())
        adapter = ActiveContractsAdapter(stockList)
        rvActiveContracts.adapter = adapter

        loadData()

        btnRefreshActive.setOnClickListener { loadData() }

        return view
    }

    private fun loadData() {
        progressBarActive.visibility = View.VISIBLE
        btnRefreshActive.isEnabled = false
        tvTimeStampActive.text = "Loading live NSE data..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val gainersMovers = StockRepository.fetchTopMovers("G")
                val losersMovers = StockRepository.fetchTopMovers("L")

                if (!isAdded) return@launch

                stockList.clear()
                stockList.addAll(gainersMovers.gainers)
                stockList.addAll(losersMovers.losers)

                // Sort by absolute percentage change (most active movement)
                stockList.sortWith(compareByDescending { Math.abs(it.percentChange) })
                adapter.notifyDataSetChanged()

                progressBarActive.visibility = View.GONE
                btnRefreshActive.isEnabled = true
                tvTimeStampActive.text = "Live NSE Updated: ${gainersMovers.timestamp} (${stockList.size} active contracts)"
            } catch (e: Exception) {
                if (!isAdded) return@launch
                progressBarActive.visibility = View.GONE
                btnRefreshActive.isEnabled = true
                tvTimeStampActive.text = "Unable to load live NSE data: ${e.message}"
            }
        }
    }
}
