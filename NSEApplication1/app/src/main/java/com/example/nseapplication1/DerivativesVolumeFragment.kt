package com.example.nseapplication1

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nseapplication1.pojo.StockItemActive
import com.example.nseapplication1.top.StockRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DerivativesActiveFragment : Fragment() {

    private lateinit var tvTimeStamp: TextView
    private lateinit var btnRefresh: Button
    private lateinit var btnVolume: Button
    private lateinit var btnValue: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: DerivativesAdapter
    private val contractList = mutableListOf<StockItemActive>()

    private var isVolumeMode = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_derivatives_active, container, false)

        activity?.actionBar?.let { it.title = "Most Active Derivatives (F&O)" }

        tvTimeStamp = view.findViewById(R.id.tvTimeStampDerivatives)
        btnRefresh = view.findViewById(R.id.btnRefreshDerivatives)
        btnVolume = view.findViewById(R.id.btnVolume)
        btnValue = view.findViewById(R.id.btnValue)
        progressBar = view.findViewById(R.id.progressBarDerivatives)
        val rvDerivatives = view.findViewById<RecyclerView>(R.id.rvDerivatives)

        rvDerivatives.layoutManager = LinearLayoutManager(requireContext())
        adapter = DerivativesAdapter(contractList)
        rvDerivatives.adapter = adapter

        loadData(true)

        btnVolume.setOnClickListener {
            isVolumeMode = true
            loadData(true)
        }

        btnValue.setOnClickListener {
            isVolumeMode = false
            loadData(false)
        }

        btnRefresh.setOnClickListener { loadData(isVolumeMode) }

        return view
    }

    private fun loadData(byVolume: Boolean) {
        progressBar.visibility = View.VISIBLE
        btnRefresh.isEnabled = false
        tvTimeStamp.text = if (byVolume) "Loading derivatives by volume..." else "Loading derivatives by value..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val snapshot = if (byVolume) {
                    StockRepository.fetchDerivativesSnapshotByVolume()
                } else {
                    StockRepository.fetchDerivativesSnapshotByValue()
                }

                if (!isAdded) return@launch

                contractList.clear()
                contractList.addAll(snapshot)

                contractList.sortWith(compareByDescending { maxOf(it.buyQuantity, it.sellQuantity) })
                adapter.notifyDataSetChanged()

                val now = Calendar.getInstance()
                val lastUpdated = SimpleDateFormat("dd-MM-yyyy hh:mm aa", Locale.ENGLISH).format(now.time).uppercase(Locale.ENGLISH)
                val modeStr = if (byVolume) "Volume" else "Value"
                tvTimeStamp.text = "Last Updated ($modeStr): $lastUpdated (${contractList.size} contracts)"

                progressBar.visibility = View.GONE
                btnRefresh.isEnabled = true
            } catch (e: Exception) {
                if (!isAdded) return@launch
                try {
                    if (isAdded) {
                        contractList.clear()
                        val snapshot = if (byVolume) StockRepository.fetchDerivativesSnapshotByVolume() else StockRepository.fetchDerivativesSnapshotByValue()
                        contractList.addAll(snapshot)
                        contractList.sortWith(compareByDescending { maxOf(it.buyQuantity, it.sellQuantity) })
                        adapter.notifyDataSetChanged()
                        tvTimeStamp.text = "Live Updated (Fallback): (${contractList.size} contracts)"
                    }
                } catch (_: Exception) {}

                progressBar.visibility = View.GONE
                btnRefresh.isEnabled = true
            }
        }
    }
}

class DerivativesAdapter(private val items: List<StockItemActive>) : RecyclerView.Adapter<DerivativesAdapter.ViewHolder>() {

    private val numberFormat = NumberFormat.getNumberInstance(Locale.US)

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvSymbol: TextView = view.findViewById(R.id.tvSymbol)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val tvChange: TextView = view.findViewById(R.id.tvChange)
        val tvBuyQty: TextView = view.findViewById(R.id.tvBuyQty)
        val tvSellQty: TextView = view.findViewById(R.id.tvSellQty)
        val btnChart: ImageButton = view.findViewById(R.id.btnChart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_derivative, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvSymbol.text = item.symbol
        holder.tvPrice.text = String.format(Locale.US, "₹%.2f", item.lastPrice)

        val change = item.percentChange
        holder.tvChange.text = String.format(Locale.US, "%+.2f%%", change)
        holder.tvChange.setTextColor(Color.parseColor(if (change >= 0) "#16A34A" else "#DC2626"))

        holder.tvBuyQty.text = "Buy Qty: ${numberFormat.format(item.buyQuantity)}"
        holder.tvSellQty.text = "Sell Qty: ${numberFormat.format(item.sellQuantity)}"

        holder.btnChart.setOnClickListener {
            val context = it.context
            val cleanSymbol = getCleanSymbolForTradingView(item.symbol)
            val intent = Intent(context, ChartActivity::class.java).apply {
                putExtra("SYMBOL", cleanSymbol)
                putExtra("webview","yes")
            }
            context.startActivity(intent)
        }
    }

    private fun getCleanSymbolForTradingView(symbol: String): String {
        val upper = symbol.uppercase(Locale.ROOT)

       val string = "https://www.nseindia.com/api/NextApi/apiClient/GetQuoteApi?functionName=getIntradayGraphDerivative&identifier="+symbol+"&type=W&token=1"

        return string

//        return when {
//            upper.contains("NIFTY") && !upper.contains("BANK") && !upper.contains("FIN") -> "NIFTY"
//            upper.contains("BANKNIFTY") -> "BANKNIFTY"
//            upper.contains("FINNIFTY") -> "FINNIFTY"
//            upper.startsWith("OPTIDX") || upper.startsWith("FUTIDX") -> {
//                val sub = upper.substring(6)
//                when {
//                    sub.contains("NIFTY") -> "NIFTY"
//                    sub.contains("BANKNIFTY") -> "BANKNIFTY"
//                    sub.contains("FINNIFTY") -> "FINNIFTY"
//                    else -> sub.takeWhile { it.isLetter() }
//                }
//            }
//            upper.startsWith("OPTSTK") || upper.startsWith("FUTSTK") -> {
//                val sub = upper.substring(6)
//                sub.takeWhile { it.isLetter() }
//            }
//            else -> {
//                upper.replace(" FUT", "")
//                    .replace(Regex("\\d{2}-[A-Z]{3}-\\d{4}"), "")
//                    .replace(Regex("\\d{2}[A-Z]{3}\\d{4}"), "")
//                    .replace(Regex("(CE|PE)\\d+(\\.\\d+)?"), "")
//                    .replace(Regex(" \\d+ (CE|PE)"), "")
//                    .replace(Regex("-(EQ|FUT)"), "")
//                    .takeWhile { it.isLetter() }
//            }
//        }
    }

    override fun getItemCount(): Int = items.size
}
