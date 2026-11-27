package com.example.nseapplication1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nseapplication1.top.TopMoversFragment

private val BuyGreen = Color(0xFF20AD68)
private val SellRed = Color(0xFFF2383B)
private val MoversBlue = Color(0xFF246BCE)
private val TotalBuyPurple = Color(0xFF7C3AED)
private val TotalSellOrange = Color(0xFFEA580C)
private val DerivativesIndigo = Color(0xFF4F46E5)

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ActivityScreen(
                    onBack = { finish() },
                    onBuy = {
                        supportFragmentManager.beginTransaction()
                            .replace(android.R.id.content, BuyRatioFragment())
                            .addToBackStack(null)
                            .commit()
                    },
                    onSell = {
                        supportFragmentManager.beginTransaction()
                            .replace(android.R.id.content, SellRatioFragment())
                            .addToBackStack(null)
                            .commit()
                    },
                    onMovers = {
                        supportFragmentManager.beginTransaction()
                            .replace(android.R.id.content, TopMoversFragment())
                            .addToBackStack(null)
                            .commit()
                    },
                    onTotalBuy = {
                        supportFragmentManager.beginTransaction()
                            .replace(android.R.id.content, TotalBuyFragment())
                            .addToBackStack(null)
                            .commit()
                    },
                    onTotalSell = {
                        supportFragmentManager.beginTransaction()
                            .replace(android.R.id.content, TotalSellFragment())
                            .addToBackStack(null)
                            .commit()
                    },
                    onDerivativesActive = {
                        supportFragmentManager.beginTransaction()
                            .replace(android.R.id.content, DerivativesActiveFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                )
            }
        }
    }
}

@Composable
fun ActivityScreen(
    onBack: () -> Unit,
    onBuy: () -> Unit,
    onSell: () -> Unit,
    onMovers: () -> Unit,
    onTotalBuy: () -> Unit,
    onTotalSell: () -> Unit,
    onDerivativesActive: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.nse_logo),
                contentDescription = "NSE Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp)
                    .height(90.dp),
                contentScale = ContentScale.Fit
            )

            Button(
                onClick = onBuy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BuyGreen
                )
            ) {
                Icon(
                    Icons.Default.TrendingUp,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Buy Ratio",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSell,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SellRed
                )
            ) {
                Icon(
                    Icons.Default.TrendingDown,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Sell Ratio",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onMovers,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MoversBlue
                )
            ) {
                Icon(
                    Icons.Default.BarChart,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Top Gainers & Losers",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onTotalBuy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TotalBuyPurple
                )
            ) {
                Icon(
                    Icons.Default.AccountBalance,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Total Buy/Sell Amounts",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onTotalSell,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TotalSellOrange
                )
            ) {
                Icon(
                    Icons.Default.TrendingDown,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Total Sell Amount",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onDerivativesActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DerivativesIndigo
                )
            ) {
                Icon(
                    Icons.Default.TrendingUp,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Most Active Derivatives",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
