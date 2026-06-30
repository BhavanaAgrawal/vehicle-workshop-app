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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.workshop.app.data.Priority
import com.workshop.app.data.ServiceStatus
import com.workshop.app.data.VehicleEntry
import com.workshop.app.data.CaptureSlot
import com.workshop.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailsScreen(
    entry: VehicleEntry,
    onStatusChange: (ServiceStatus) -> Unit,
    onDeleteEntry: () -> Unit,
    onBack: () -> Unit,
    onCaptureSlotClick: (CaptureSlot) -> Unit,
    onViewMedia: (String) -> Unit,
    onDeleteSlotClick: (CaptureSlot) -> Unit
) {
    val scrollState = rememberScrollState()
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Card Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", fontSize = 24.sp, color = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Text("🗑️", fontSize = 20.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
            )
        },
        containerColor = DarkSlateBackground
    ) { innerPadding ->
        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete Entry") },
                text = { Text("Are you sure you want to remove this vehicle entry from the workshop log?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirm = false
                            onDeleteEntry()
                        }
                    ) {
                        Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = CardBackground,
                titleContentColor = TextPrimary,
                textContentColor = TextSecondary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // Interactive Status Picker Section
            Text(
                text = "Update Service Status",
                color = TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
            )

            val currentStatus = entry.status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ServiceStatus.entries.forEach { status ->
                    val isSelected = currentStatus == status
                    val statusColor = when (status) {
                        ServiceStatus.QUEUED -> StatusQueued
                        ServiceStatus.IN_PROGRESS -> StatusInProgress
                        ServiceStatus.READY -> StatusReady
                        ServiceStatus.DELIVERED -> StatusDelivered
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) statusColor else Color.Transparent)
                            .clickable { onStatusChange(status) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (status) {
                                ServiceStatus.QUEUED -> "Queued"
                                ServiceStatus.IN_PROGRESS -> "Working"
                                ServiceStatus.READY -> "Ready"
                                ServiceStatus.DELIVERED -> "Done"
                            },
                            color = if (isSelected) Color.White else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // The Job Card Sheet (simulate premium paper/invoice style in dark mode)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Header Area of Job Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // License Plate
                        Box(
                            modifier = Modifier
                                .background(DarkSlateBackground, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = entry.licensePlate.uppercase(),
                                color = Color(0xFFFBBF24),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        // Priority Badge
                        val priorityColor = when (entry.priority) {
                            Priority.LOW -> PriorityLow
                            Priority.MEDIUM -> PriorityMedium
                            Priority.HIGH -> PriorityHigh
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(priorityColor.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${entry.priority.name} PRIORITY",
                                color = priorityColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = DarkSlateBackground.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Vehicle Section
                    DetailLabelValueRow(label = "Vehicle Model", value = entry.makeModel, isBold = true)
                    DetailLabelValueRow(label = "Fuel Type", value = entry.fuelType)
                    DetailLabelValueRow(label = "Odometer Reading", value = "${entry.odometer} km")

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = DarkSlateBackground.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Customer Section
                    Text("CUSTOMER DETAILS", color = AccentViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    DetailLabelValueRow(label = "Driver Name", value = entry.ownerName, isBold = true)
                    DetailLabelValueRow(label = "Phone Number", value = entry.ownerPhone)
                    DetailLabelValueRow(label = "Email Address", value = entry.ownerEmail.ifEmpty { "Not Provided" })

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = DarkSlateBackground.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Issue Section
                    Text("REPORTED COMPLAINTS", color = AccentViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateBackground.copy(alpha = 0.4f))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = entry.issueDescription,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = DarkSlateBackground.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Service Info
                    DetailLabelValueRow(label = "Assigned Mechanic", value = entry.assignedMechanic)
                    DetailLabelValueRow(label = "Scheduled Appointment", value = entry.scheduledDate)
                    
                    val dateString = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                        .format(java.util.Date(entry.checkInTime))
                    DetailLabelValueRow(label = "Workshop Check-in Time", value = dateString)

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = DarkSlateBackground.copy(alpha = 0.5f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Media Documentation Header
                    Text(
                        text = "VEHICLE & DRIVER DOCUMENTATION",
                        color = AccentViolet,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 2x2 Grid of specific slots
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) {
                            MediaSlotCard(
                                title = "Front Side",
                                imagePath = entry.frontImage,
                                onCaptureClick = { onCaptureSlotClick(CaptureSlot.FRONT) },
                                onViewClick = { entry.frontImage?.let { onViewMedia(it) } },
                                onDeleteClick = { onDeleteSlotClick(CaptureSlot.FRONT) }
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            MediaSlotCard(
                                title = "Back Side",
                                imagePath = entry.backImage,
                                onCaptureClick = { onCaptureSlotClick(CaptureSlot.BACK) },
                                onViewClick = { entry.backImage?.let { onViewMedia(it) } },
                                onDeleteClick = { onDeleteSlotClick(CaptureSlot.BACK) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.weight(1f)) {
                            MediaSlotCard(
                                title = "Number Plate",
                                imagePath = entry.numberPlateImage,
                                onCaptureClick = { onCaptureSlotClick(CaptureSlot.NUMBER_PLATE) },
                                onViewClick = { entry.numberPlateImage?.let { onViewMedia(it) } },
                                onDeleteClick = { onDeleteSlotClick(CaptureSlot.NUMBER_PLATE) }
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            MediaSlotCard(
                                title = "Driver Photo",
                                imagePath = entry.driverImage,
                                onCaptureClick = { onCaptureSlotClick(CaptureSlot.DRIVER) },
                                onViewClick = { entry.driverImage?.let { onViewMedia(it) } },
                                onDeleteClick = { onDeleteSlotClick(CaptureSlot.DRIVER) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Row for Driver Contact (Representation)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { /* Simulated call action */ },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CardBackground),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📞 Call Driver", color = TextPrimary)
                }
                Button(
                    onClick = { /* Simulated message action */ },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CardBackground),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("✉️ Email Owner", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun DetailLabelValueRow(
    label: String,
    value: String,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 13.sp
        )
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun MediaSlotCard(
    title: String,
    imagePath: String?,
    onCaptureClick: () -> Unit,
    onViewClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSlateBackground.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (imagePath != null) {
                val previewBitmap = remember(imagePath) {
                    try {
                        val options = android.graphics.BitmapFactory.Options().apply {
                            inSampleSize = 4
                        }
                        android.graphics.BitmapFactory.decodeFile(imagePath, options)?.asImageBitmap()
                    } catch (e: Exception) {
                        null
                    }
                }
                
                if (previewBitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = previewBitmap,
                        contentDescription = title,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onViewClick() },
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onViewClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🖼️ View", color = TextPrimary, fontSize = 14.sp)
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Red.copy(alpha = 0.8f))
                        .clickable { onDeleteClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("🗑️", fontSize = 12.sp)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onCaptureClick() }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("📸", fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Tap to capture", color = TextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}
