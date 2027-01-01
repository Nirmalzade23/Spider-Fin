package com.example.spider_fin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.viewmodel.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen(
    state: DashboardUiState,
    onSimulateMessage: (title: String, body: String) -> Unit,
    onRenamePerson: (oldName: String, newName: String) -> Unit,
    onUpdateCategory: (txId: Long, category: String) -> Unit,
    onDeleteTx: (txId: Long) -> Unit,
    onExportCsv: (List<TransactionEntity>) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var editingTx by remember { mutableStateOf<TransactionEntity?>(null) }
    var showSimulateDialog by remember { mutableStateOf(false) }

    val filtered = state.transactions.filter { tx ->
        val matchesSearch = search.isBlank() ||
            tx.personName.contains(search, ignoreCase = true) ||
            tx.category.contains(search, ignoreCase = true)
        val matchesChip = when (filter) {
            "Outflow" -> tx.type == TransactionType.DEBIT
            "Inflow" -> tx.type == TransactionType.CREDIT
            "People" -> tx.isPerson
            else -> true
        }
        matchesSearch && matchesChip
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search person or category...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = { showSimulateDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SpiderFinPalette.SpiderRed)
            ) { Text("Log") }
            IconButton(onClick = { onExportCsv(filtered) }) {
                Icon(
                    Icons.Default.Share,
                    contentDescription = "Export CSV",
                    tint = SpiderFinPalette.InkWhite
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Outflow", "Inflow", "People").forEach { chip ->
                FilterChip(
                    selected = filter == chip,
                    onClick = { filter = chip },
                    label = { Text(chip) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { tx ->
                PersonTransactionRow(
                    tx = tx,
                    onClick = { editingTx = tx },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }

    editingTx?.let { tx ->
        var newName by remember(tx.id) { mutableStateOf(tx.personName) }
        ModalBottomSheet(
            onDismissRequest = { editingTx = null },
            containerColor = SpiderFinPalette.DarkSurfaceContainer
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Edit Contact & Category", color = SpiderFinPalette.InkWhite)
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Canonical Person Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onRenamePerson(tx.personName, newName)
                        editingTx = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpiderFinPalette.SpiderRed),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Alias for Past & Future Alerts") }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Food", "Travel", "Shopping", "Bills", "Transfer").forEach { cat ->
                        Text(
                            cat,
                            color = SpiderFinPalette.InkWhite,
                            modifier = Modifier
                                .background(
                                    SpiderFinPalette.DarkSurfaceHigh,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    onUpdateCategory(tx.id, cat)
                                    editingTx = null
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                TextButton(onClick = {
                    onDeleteTx(tx.id)
                    editingTx = null
                }) { Text("Delete Entry", color = SpiderFinPalette.SpiderRed) }
            }
        }
    }

    if (showSimulateDialog) {
        var title by remember { mutableStateOf("Rahul Sharma") }
        var body by remember { mutableStateOf("Paid ₹450.00 to Rahul Sharma via UPI") }
        AlertDialog(
            onDismissRequest = { showSimulateDialog = false },
            title = { Text("Simulate Local Notification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Notification Title") })
                    OutlinedTextField(body, { body = it }, label = { Text("SMS / UPI Body") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSimulateMessage(title, body)
                    showSimulateDialog = false
                }) { Text("Parse & Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSimulateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
