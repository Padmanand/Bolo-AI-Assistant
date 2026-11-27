package com.scaler.hackos.bolo.ui.screens.shop

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scaler.hackos.bolo.data.model.Customer
import com.scaler.hackos.bolo.data.model.Language
import com.scaler.hackos.bolo.data.model.Product
import com.scaler.hackos.bolo.data.model.Transaction
import com.scaler.hackos.bolo.localization.BoloStrings
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent
import com.scaler.hackos.bolo.ui.theme.UdharRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    products: List<Product>,
    customers: List<Customer>,
    transactions: List<Transaction>,
    currentLanguage: Language,
    onStartVoiceOrder: () -> Unit,
    onClearUdhar: (Long) -> Unit,
    onViewReceipt: (Transaction) -> Unit,
    onAddProduct: (Product) -> Unit,
    onRefresh: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    // Dynamic reactive calculation of totals on state change
    val totalSales = remember(transactions) {
        var sum = 0.0
        for (t in transactions) {
            sum += t.totalAmount
        }
        sum
    }

    val totalUdhar = remember(customers) {
        var sum = 0.0
        for (c in customers) {
            sum += c.udharBalance
        }
        sum
    }

    // Force data refresh from SQLite whenever user navigates or opens ShopScreen
    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // Summary Dashboard Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepBluePrimary),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = BoloStrings.totalSales(currentLanguage), fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "₹$totalSales", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SubtleGreenAccent)
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = BoloStrings.udharBalance(currentLanguage), fontSize = 12.sp, color = Color.Gray)
                        IconButton(onClick = onRefresh, modifier = Modifier.size(16.dp)) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Udhar", tint = UdharRed)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "₹$totalUdhar", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = UdharRed)
                }
            }
        }

        // Voice Order Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SaffronSecondary.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onStartVoiceOrder() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Voice Order Creator", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                    Text(text = "Speak: \"Do kilo cheeni aur ek litre tel add karo\"", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = DeepBluePrimary
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text(text = "${BoloStrings.catalogueTab(currentLanguage)} (${products.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text(text = BoloStrings.udharLedgerTab(currentLanguage), modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text(text = BoloStrings.billsHistoryTab(currentLanguage), modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold)
            }
        }

        // Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> CatalogueTab(products = products, currentLanguage = currentLanguage, onOpenAddDialog = { showAddProductDialog = true })
                1 -> UdharLedgerTab(customers = customers, currentLanguage = currentLanguage, onClearUdhar = onClearUdhar, onRefresh = onRefresh)
                2 -> TransactionsTab(transactions = transactions, currentLanguage = currentLanguage, onViewReceipt = onViewReceipt)
            }
        }
    }

    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onAdd = { p ->
                onAddProduct(p)
                showAddProductDialog = false
            }
        )
    }
}

@Composable
private fun CatalogueTab(
    products: List<Product>,
    currentLanguage: Language,
    onOpenAddDialog: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Inventory Stock (${products.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
                Button(
                    onClick = onOpenAddDialog,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBluePrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Add Stock", fontSize = 12.sp, color = Color.White)
                }
            }
        }

        for (product in products) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = product.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBluePrimary)
                            Text(text = product.nameRegional, fontSize = 12.sp, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "₹${product.price} / ${product.unit}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SaffronSecondary)
                            Text(text = "Stock: ${product.stockQuantity} ${product.unit}", fontSize = 12.sp, color = SubtleGreenAccent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UdharLedgerTab(
    customers: List<Customer>,
    currentLanguage: Language,
    onClearUdhar: (Long) -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${BoloStrings.udharLedgerTab(currentLanguage)} (${customers.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DeepBluePrimary
                )
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = DeepBluePrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Refresh", fontSize = 12.sp, color = DeepBluePrimary)
                }
            }
        }

        for (c in customers) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = DeepBluePrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = c.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                                Text(text = c.phone, fontSize = 12.sp, color = Color.Gray)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "₹${c.udharBalance}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (c.udharBalance > 0) UdharRed else SubtleGreenAccent)
                            if (c.udharBalance > 0) {
                                TextButton(onClick = { onClearUdhar(c.id) }) {
                                    Text(text = BoloStrings.clearUdharBtn(currentLanguage), fontSize = 11.sp, color = SubtleGreenAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionsTab(
    transactions: List<Transaction>,
    currentLanguage: Language,
    onViewReceipt: (Transaction) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (tx in transactions) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth().clickable { onViewReceipt(tx) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = tx.customerName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                            Text(text = "${BoloStrings.itemsCount(tx.items.size, currentLanguage)} • ${tx.timestamp}", fontSize = 12.sp, color = Color.Gray)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "₹${tx.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SubtleGreenAccent)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Receipt, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = tx.paymentMode, fontSize = 11.sp, color = SaffronSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddProductDialog(
    onDismiss: () -> Unit,
    onAdd: (Product) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var nameRegional by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kg") }
    var stock by remember { mutableStateOf("") }

    val tfColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = DeepBluePrimary,
        unfocusedTextColor = DeepBluePrimary,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = SaffronSecondary,
        unfocusedBorderColor = Color.LightGray
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Product Stock", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name (e.g. Sugar)") }, colors = tfColors)
                OutlinedTextField(value = nameRegional, onValueChange = { nameRegional = it }, label = { Text("Regional Name (e.g. चीनी / ಸಕ್ಕರೆ)") }, colors = tfColors)
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (₹)") }, colors = tfColors)
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit (kg, L, pack)") }, colors = tfColors)
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock Quantity") }, colors = tfColors)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.length > 0) {
                        val priceNum = try { java.lang.Double.parseDouble(price) } catch (e: Exception) { 50.0 }
                        val stockNum = try { java.lang.Double.parseDouble(stock) } catch (e: Exception) { 20.0 }
                        onAdd(
                            Product(
                                name = name,
                                nameRegional = if (nameRegional.length == 0) name else nameRegional,
                                price = priceNum,
                                unit = unit,
                                stockQuantity = stockNum
                            )
                        )
                    }
                }
            ) {
                Text("Add Product")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
