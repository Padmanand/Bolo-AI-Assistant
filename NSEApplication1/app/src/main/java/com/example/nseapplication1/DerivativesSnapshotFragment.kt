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
import com.example.nseapplication1.top.RetrofitClient
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DerivativesSnapshotFragment : Fragment() {

    private lateinit var tvTimeStamp: TextView
    private lateinit var btnRefresh: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: DerivativesSnapshotAdapter
    private val snapshotList = mutableListOf<DerivativeSnapshotItem>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_derivatives_snapshot, container, false)

        tvTimeStamp = view.findViewById(R.id.tvTimeStampSnapshot)
        btnRefresh = view.findViewById(R.id.btnRefreshSnapshot)
        progressBar = view.findViewById(R.id.progressBarSnapshot)
        val rvSnapshot = view.findViewById<RecyclerView>(R.id.rvSnapshot)

        rvSnapshot.layoutManager = LinearLayoutManager(requireContext())
        adapter = DerivativesSnapshotAdapter(snapshotList)
        rvSnapshot.adapter = adapter

        loadData()
        btnRefresh.setOnClickListener { loadData() }

        return view
    }

    private fun loadData() {
        progressBar.visibility = View.VISIBLE
        btnRefresh.isEnabled = false
        tvTimeStamp.text = "Loading snapshot from NSE..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getDerivativesSnapshot("contracts", 20)
                if (!response.isSuccessful) {
                    throw Exception("HTTP error: ${response.code()}")
                }

                val body = response.body()?.string() ?: throw Exception("Empty response")
                val json = JSONObject(body)
                val array = json.optJSONArray("data") ?: json.optJSONArray("list") ?: return@launch

                if (!isAdded) return@launch

                snapshotList.clear()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val symbol = obj.optString("symbol", obj.optString("identifier", obj.optString("instrumentName", "N/A")))
                    val lastPrice = obj.optDouble("lastPrice", obj.optDouble("ltp", 0.0))
                    val pChange = obj.optDouble("pChange", obj.optDouble("perChange", 0.0))
                    val volume = obj.optLong("totalTradedVolume", obj.optLong("volume", 0L))
                    val turnover = obj.optDouble("totalTradedValue", obj.optDouble("turnover", 0.0))

                    snapshotList.add(DerivativeSnapshotItem(symbol, lastPrice, pChange, volume, turnover))
                }

                snapshotList.sortWith(compareByDescending { Math.abs(it.pChange) })
                adapter.notifyDataSetChanged()

                val now = Calendar.getInstance()
                val lastUpdated = SimpleDateFormat("dd-MM-yyyy hh:mm aa", Locale.ENGLISH).format(now.time).uppercase(Locale.ENGLISH)
                tvTimeStamp.text = "Last Updated: $lastUpdated (${snapshotList.size} contracts)"

                progressBar.visibility = View.GONE
                btnRefresh.isEnabled = true
            } catch (e: Exception) {
                if (!isAdded) return@launch
                progressBar.visibility = View.GONE
                btnRefresh.isEnabled = true
                tvTimeStamp.text = "Unable to load snapshot: ${e.message}"
            }
        }
    }
}
