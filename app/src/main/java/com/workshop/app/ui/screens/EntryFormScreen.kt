package com.workshop.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workshop.app.data.Priority
import com.workshop.app.data.ServiceStatus
import com.workshop.app.data.VehicleEntry
import com.workshop.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryFormScreen(
    onSaveEntry: (VehicleEntry) -> Unit,
    onCancel: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Form states
    var licensePlate by remember { mutableStateOf("") }
    var makeModel by remember { mutableStateOf("") }
    var fuelType by remember { mutableStateOf("Petrol") }
    var odometer by remember { mutableStateOf("") }
    
    var ownerName by remember { mutableStateOf("") }
    var ownerPhone by remember { mutableStateOf("") }
    var ownerEmail by remember { mutableStateOf("") }

    var issueDescription by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var assignedMechanic by remember { mutableStateOf("") }
    var scheduledDate by remember { mutableStateOf("") }

    // Validation state
    var showErrors by remember { mutableStateOf(false) }

    val isFormValid = licensePlate.isNotBlank() &&
            makeModel.isNotBlank() &&
            ownerName.isNotBlank() &&
            ownerPhone.isNotBlank() &&
            issueDescription.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Workshop Entry", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Text("←", fontSize = 24.sp, color = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
            )
        },
        containerColor = DarkSlateBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // SECTION 1: VEHICLE DETAILS
            FormSectionHeader(title = "🚗 Vehicle Specifications")
            
            FormTextField(
                label = "License Plate*",
                value = licensePlate,
                onValueChange = { licensePlate = it.uppercase() },
                placeholder = "e.g. MH-12-AB-1234",
                isError = showErrors && licensePlate.isBlank()
            )

            FormTextField(
                label = "Make & Model*",
                value = makeModel,
                onValueChange = { makeModel = it },
                placeholder = "e.g. Toyota Innova, Tesla Model Y",
                isError = showErrors && makeModel.isBlank()
            )

            Text(
                "Fuel Type",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Petrol", "Diesel", "EV", "Hybrid").forEach { type ->
                    val isSelected = fuelType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) AccentIndigo else CardBackground)
                            .clickable { fuelType = type }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = type,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            FormTextField(
                label = "Odometer Reading (km)",
                value = odometer,
                onValueChange = { odometer = it },
                placeholder = "e.g. 24500",
                isError = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 2: OWNER / DRIVER DETAILS
            FormSectionHeader(title = "👤 Driver / Owner Details")

            FormTextField(
                label = "Owner Full Name*",
                value = ownerName,
                onValueChange = { ownerName = it },
                placeholder = "e.g. Jane Smith",
                isError = showErrors && ownerName.isBlank()
            )

            FormTextField(
                label = "Phone Number*",
                value = ownerPhone,
                onValueChange = { ownerPhone = it },
                placeholder = "e.g. +91 98765 43210",
                isError = showErrors && ownerPhone.isBlank()
            )

            FormTextField(
                label = "Email Address",
                value = ownerEmail,
                onValueChange = { ownerEmail = it },
                placeholder = "e.g. jane@example.com",
                isError = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 3: WORKSHOP INFO
            FormSectionHeader(title = "🔧 Workshop Service Info")

            FormTextField(
                label = "Issue Description*",
                value = issueDescription,
                onValueChange = { issueDescription = it },
                placeholder = "Describe the complaints/maintenance needed...",
                singleLine = false,
                modifier = Modifier.height(100.dp),
                isError = showErrors && issueDescription.isBlank()
            )

            Text(
                "Priority Level",
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Priority.entries.forEach { p ->
                    val isSelected = priority == p
                    val pColor = when (p) {
                        Priority.LOW -> PriorityLow
                        Priority.MEDIUM -> PriorityMedium
                        Priority.HIGH -> PriorityHigh
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) pColor else CardBackground)
                            .clickable { priority = p }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = p.name,
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            FormTextField(
                label = "Assigned Mechanic",
                value = assignedMechanic,
                onValueChange = { assignedMechanic = it },
                placeholder = "e.g. Sarah Connor",
                isError = false
            )

            FormTextField(
                label = "Scheduled Appointment Date/Time",
                value = scheduledDate,
                onValueChange = { scheduledDate = it },
                placeholder = "e.g. 2026-06-25 10:00 AM",
                isError = false
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (showErrors && !isFormValid) {
                Text(
                    text = "⚠️ Please fill in all required (*) fields.",
                    color = Color.Red,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Save Button
            Button(
                onClick = {
                    if (isFormValid) {
                        val newEntry = VehicleEntry(
                            id = UUID.randomUUID().toString(),
                            licensePlate = licensePlate.trim(),
                            makeModel = makeModel.trim(),
                            fuelType = fuelType,
                            odometer = odometer.trim().ifEmpty { "0" },
                            ownerName = ownerName.trim(),
                            ownerPhone = ownerPhone.trim(),
                            ownerEmail = ownerEmail.trim(),
                            issueDescription = issueDescription.trim(),
                            priority = priority,
                            assignedMechanic = assignedMechanic.trim().ifEmpty { "Unassigned" },
                            scheduledDate = scheduledDate.trim().ifEmpty { "Immediately" },
                            status = ServiceStatus.QUEUED,
                            checkInTime = System.currentTimeMillis()
                        )
                        onSaveEntry(newEntry)
                    } else {
                        showErrors = true
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentIndigo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Workshop Entry", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun FormSectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = TextPrimary,
        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
    )
}

@Composable
fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(
            text = label,
            color = if (isError) Color.Red else TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextSecondary) },
            singleLine = singleLine,
            isError = isError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentIndigo,
                unfocusedBorderColor = CardBackground,
                focusedContainerColor = CardBackground,
                unfocusedContainerColor = CardBackground,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                errorBorderColor = Color.Red
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = modifier.fillMaxWidth()
        )
    }
}
