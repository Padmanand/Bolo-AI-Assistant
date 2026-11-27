package com.scaler.hackos.bolo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.scaler.hackos.bolo.data.model.Transaction
import com.scaler.hackos.bolo.ui.theme.DeepBluePrimary
import com.scaler.hackos.bolo.ui.theme.SaffronSecondary
import com.scaler.hackos.bolo.ui.theme.SubtleGreenAccent
import com.scaler.hackos.bolo.ui.theme.UdharRed

@Composable
fun ReceiptDialog(
    transaction: Transaction?,
    onDismiss: () -> Unit
) {
    if (transaction == null) return

    val isUdharLedger = (transaction.paymentMode as java.lang.String).equalsIgnoreCase("CREDIT")

    if (isUdharLedger) {
        UdharLedgerReceiptDialog(transaction = transaction, onDismiss = onDismiss)
    } else {
        CatalogueReceiptDialog(transaction = transaction, onDismiss = onDismiss)
    }
}

@Composable
fun CatalogueReceiptDialog(
    transaction: Transaction,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = "Catalogue Store Bill",
                    tint = DeepBluePrimary,
                    modifier = Modifier.size(52.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "CATALOGUE INVENTORY BILL",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBluePrimary
                )

                Text(
                    text = "BOLO Kirana Stock Register",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Customer: ${transaction.customerName}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SubtleGreenAccent.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = transaction.paymentMode, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = SubtleGreenAccent)
                    }
                }

                Text(
                    text = "Date: ${transaction.timestamp}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Matched Inventory Stock Items:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBluePrimary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Items list with Catalogue Stock details
                for (item in transaction.items) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = item.productName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepBluePrimary
                            )
                            Text(
                                text = "${item.quantity} ${item.unit} @ ₹${item.unitPrice}/${item.unit}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "₹${item.totalPrice}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaffronSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "BILL TOTAL:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                    Text(text = "₹${transaction.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = SubtleGreenAccent)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBluePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Share Catalogue Bill Receipt", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun UdharLedgerReceiptDialog(
    transaction: Transaction,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = "Udhar Ledger Receipt",
                    tint = UdharRed,
                    modifier = Modifier.size(52.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "UDHAR LEDGER RECEIPT",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = UdharRed
                )

                Text(
                    text = "BOLO Customer Credit Register",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Customer: ${transaction.customerName}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(UdharRed.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = "UDHAR CREDIT", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = UdharRed)
                    }
                }

                Text(
                    text = "Date: ${transaction.timestamp}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Items or Ledger Addition Details
                for (item in transaction.items) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.productName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeepBluePrimary
                        )
                        Text(
                            text = "+ ₹${item.totalPrice}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = UdharRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "CREDIT ADDED:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DeepBluePrimary)
                    Text(text = "₹${transaction.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = UdharRed)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = UdharRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Share Udhar Ledger Receipt", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
