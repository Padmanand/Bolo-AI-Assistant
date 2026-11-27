package com.example.nseapplication1

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import java.util.Locale

class TradingViewFragment : Fragment() {

    private var symbol: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        symbol = arguments?.getString(ARG_SYMBOL) ?: "RELIANCE"
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_trading_view, container, false)
        val webView = view.findViewById<WebView>(R.id.webViewChart)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        val cleanSymbol = symbol?.uppercase(Locale.ROOT) ?: "RELIANCE"
        val url = "https://www.tradingview.com/chart/?symbol=NSE:$cleanSymbol"
        webView.loadUrl(url)

        return view
    }

    companion object {
        private const val ARG_SYMBOL = "symbol"

        fun newInstance(symbol: String): TradingViewFragment {
            val fragment = TradingViewFragment()
            val args = Bundle().apply {
                putString(ARG_SYMBOL, symbol)
            }
            fragment.arguments = args
            return fragment
        }
    }
}
