package com.example.nseapplication1

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity

class ChartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chart_container)

        val symbol = intent.getStringExtra("SYMBOL") ?: "RELIANCE"

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "$symbol - Chart"

        if (savedInstanceState == null) {
            loadChart(symbol)
        }
    }

    fun loadChart(symbol: String) {
        val fragment = TradingViewFragment.newInstance(symbol)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
