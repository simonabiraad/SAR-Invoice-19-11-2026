package com.sarinvoice.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

class NewBillActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppVM = viewModel()
            val dark by vm.dark.collectAsState()
            SarTheme(dark) {
                NewBillScreen(vm, onBack = { finish() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBillScreen(vm: AppVM, onBack: () -> Unit) {
    val db = vm.db
    var vendor by remember { mutableStateOf("") }
    var billNumber by remember { mutableStateOf("BILL-%05d".format(db.bills.size + 1)) }
    var orderNumber by remember { mutableStateOf("") }
    var billDate by remember { mutableStateOf("10 Dec 2026") }
    var terms by remember { mutableStateOf("Due on Receipt") }
    var dueDate by remember { mutableStateOf("10 Dec 2026") }
    var subject by remember { mutableStateOf("") }
    var taxType by remember { mutableStateOf("Exclusive") }
    var discountType by remember { mutableStateOf("At Transaction Level") }
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("It will not be shown in PDF") }

    val ctx = androidx.compose.ui.platform.LocalContext.current

    val saveAction = {
        val vendorName = vendor.ifBlank { "Vendor" }
        val amt = amount.toDoubleOrNull() ?: 0.0
        vm.addBill(vendorName, amt)
        Toast.makeText(ctx, "Bill saved successfully", Toast.LENGTH_SHORT).show()
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Bill", fontWeight = FontWeight.Bold) },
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
            Text("Bill Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = vendor,
                onValueChange = { vendor = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Vendor Name *") },
                placeholder = { Text("Start typing to select a Vendor") },
                singleLine = true
            )

            OutlinedTextField(
                value = billNumber,
                onValueChange = { billNumber = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Bill# *") },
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
                    value = billDate,
                    onValueChange = { billDate = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Bill Date *") },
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

            Text("Subject & Tax", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Subject") },
                placeholder = { Text("What is this bill for?") },
                singleLine = true
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Tax", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { taxType = "Exclusive" }) {
                        RadioButton(selected = taxType == "Exclusive", onClick = { taxType = "Exclusive" })
                        Text("Exclusive")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { taxType = "Inclusive" }) {
                        RadioButton(selected = taxType == "Inclusive", onClick = { taxType = "Inclusive" })
                        Text("Inclusive")
                    }
                }
            }

            OutlinedTextField(
                value = discountType,
                onValueChange = { discountType = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Discount type") },
                singleLine = true
            )

            HorizontalDivider()

            Text("Items & Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedButton(
                onClick = { Toast.makeText(ctx, "Line item added", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("+ Add Line Item", fontWeight = FontWeight.Bold)
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Amount (SAR)") },
                placeholder = { Text("Amount (SAR)") },
                singleLine = true
            )

            HorizontalDivider()

            Text("Notes & Attachments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Notes") },
                placeholder = { Text("It will not be shown in PDF") },
                singleLine = true
            )

            OutlinedButton(
                onClick = { Toast.makeText(ctx, "Upload File selected", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.AttachFile, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Upload File", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = saveAction,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("SAVE BILL", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
