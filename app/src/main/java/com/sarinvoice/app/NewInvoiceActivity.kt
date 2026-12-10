package com.sarinvoice.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.LocalDate
import java.util.UUID

class NewInvoiceActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppVM = viewModel()
            val dark by vm.dark.collectAsState()
            SarTheme(dark) {
                NewInvoiceScreen(vm, onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewInvoiceScreen(vm: AppVM, onBack: () -> Unit) {
    val db = vm.db
    val vatRate = db.business.vatRate

    var customer by rememberSaveable { mutableStateOf("") }
    var invoiceNumber by rememberSaveable { mutableStateOf("INV-%06d".format(db.invoices.size + 1)) }
    var orderNumber by rememberSaveable { mutableStateOf("") }
    var invoiceDate by rememberSaveable { mutableStateOf("30 Nov 2026") }
    var terms by rememberSaveable { mutableStateOf("Due on Receipt") }
    var dueDate by rememberSaveable { mutableStateOf("30 Nov 2026") }

    var salesperson by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf("") }

    val lines = remember { mutableStateListOf<Line>() }
    var itemName by rememberSaveable { mutableStateOf("") }
    var qty by rememberSaveable { mutableStateOf("1") }
    var price by rememberSaveable { mutableStateOf("") }

    var customerNotes by rememberSaveable { mutableStateOf("Thanks for your business.") }
    var termsConditions by rememberSaveable { mutableStateOf("") }

    val ctx = LocalContext.current

    val currentQty = qty.toDoubleOrNull() ?: 1.0
    val currentPrice = price.toDoubleOrNull() ?: 0.0
    val subtotal = lines.sumOf { it.total } + (currentQty * currentPrice)
    val vat = subtotal * vatRate / 100.0
    val total = subtotal + vat

    val saveAction = {
        val custName = customer.ifBlank { "Walk-in customer" }
        val itemDesc = itemName.ifBlank { "Service" }
        val q = qty.toDoubleOrNull() ?: 1.0
        val p = price.toDoubleOrNull() ?: 0.0

        val lineList = lines.toMutableList()
        if (lineList.isEmpty() && p > 0) {
            lineList.add(Line(itemDesc, q, p))
        }
        if (lineList.isEmpty()) {
            lineList.add(Line("Service", 1.0, 0.0))
        }

        val number = invoiceNumber.ifBlank { "INV-%06d".format(db.invoices.size + 1) }
        val inv = Invoice(
            id = UUID.randomUUID().toString(),
            number = number,
            customer = custName,
            date = LocalDate.now().toString(),
            lines = lineList.toList(),
            vatRate = vatRate,
            paid = false
        )
        val store = Store(ctx)
        store.save(db.copy(invoices = db.invoices + inv))
        Toast.makeText(ctx, "Invoice saved successfully", Toast.LENGTH_SHORT).show()
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Invoice", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = saveAction) {
                        Text("SAVE AS DRAFT", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(pad)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Invoice Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = customer,
                onValueChange = { customer = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Customer Name *") },
                placeholder = { Text("Start typing to select a Customer") },
                singleLine = true
            )

            OutlinedTextField(
                value = invoiceNumber,
                onValueChange = { invoiceNumber = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Invoice# *") },
                singleLine = true
            )

            OutlinedTextField(
                value = orderNumber,
                onValueChange = { orderNumber = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Order Number") },
                placeholder = { Text("Order Number") },
                singleLine = true
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = invoiceDate,
                    onValueChange = { invoiceDate = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Invoice Date *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = terms,
                    onValueChange = { terms = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Terms *") },
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = dueDate,
                onValueChange = { dueDate = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Due Date") },
                singleLine = true
            )

            HorizontalDivider()

            Text("Salesperson & Subject", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = salesperson,
                onValueChange = { salesperson = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Salesperson") },
                placeholder = { Text("Select or Add Salesperson") },
                singleLine = true
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Subject") },
                placeholder = { Text("What is this invoice for?") },
                singleLine = true
            )

            HorizontalDivider()

            Text("Line Items", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedButton(
                onClick = {
                    val name = itemName.ifBlank { "Item" }
                    val q = qty.toDoubleOrNull() ?: 1.0
                    val p = price.toDoubleOrNull() ?: 0.0
                    if (p > 0) {
                        lines.add(Line(name, q, p))
                        itemName = ""
                        qty = "1"
                        price = ""
                        Toast.makeText(ctx, "Line item added", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("+ Add Line Item", fontWeight = FontWeight.Bold)
            }

            lines.forEachIndexed { idx, line ->
                Panel {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(line.name, fontWeight = FontWeight.Bold)
                            Text("${line.qty} × ${sar(line.price)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(sar(line.total), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { lines.removeAt(idx) }) {
                                Icon(Icons.Default.Delete, "Remove", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Item Description") },
                placeholder = { Text("Item Description") },
                singleLine = true
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Qty") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Price (SAR)") },
                    placeholder = { Text("Price (SAR)") },
                    singleLine = true
                )
            }

            HorizontalDivider()

            Text("Notes & Terms", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = customerNotes,
                onValueChange = { customerNotes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Customer Notes") },
                placeholder = { Text("Thanks for your business.") },
                singleLine = true
            )

            OutlinedTextField(
                value = termsConditions,
                onValueChange = { termsConditions = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Terms & Conditions") },
                placeholder = { Text("Enter terms and conditions") },
                singleLine = true
            )

            HorizontalDivider()

            Text("Attachments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedButton(
                onClick = { Toast.makeText(ctx, "Upload File selected", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.AttachFile, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Upload File", fontWeight = FontWeight.Bold)
            }

            HorizontalDivider()

            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(sar(subtotal), fontWeight = FontWeight.Medium)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("VAT ($vatRate%)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(sar(vat), fontWeight = FontWeight.Medium)
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(sar(total), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = saveAction,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("SAVE INVOICE", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
