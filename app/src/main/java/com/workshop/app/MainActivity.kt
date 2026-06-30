package com.workshop.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.workshop.app.data.Repository
import com.workshop.app.data.VehicleEntry
import com.workshop.app.data.CaptureSlot
import com.workshop.app.ui.screens.DashboardScreen
import com.workshop.app.ui.screens.EntryFormScreen
import com.workshop.app.ui.screens.VehicleDetailsScreen
import com.workshop.app.ui.screens.CameraScreen
import com.workshop.app.ui.screens.MediaPreviewScreen
import com.workshop.app.ui.theme.WorkshopTheme

enum class Screen {
    DASHBOARD,
    ENTRY_FORM,
    DETAILS,
    CAMERA,
    PREVIEW
}

class MainActivity : ComponentActivity() {
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = Repository(applicationContext)

        setContent {
            WorkshopTheme {
                var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }
                val entries = remember { mutableStateListOf<VehicleEntry>() }
                var selectedEntry by remember { mutableStateOf<VehicleEntry?>(null) }
                var previewFilePath by remember { mutableStateOf("") }
                var activeCaptureSlot by remember { mutableStateOf<CaptureSlot?>(null) }

                // Load initial entries from local JSON
                LaunchedEffect(Unit) {
                    entries.clear()
                    entries.addAll(repository.loadEntries())
                }

                when (currentScreen) {
                    Screen.DASHBOARD -> {
                        DashboardScreen(
                            entries = entries,
                            onAddEntryClick = {
                                currentScreen = Screen.ENTRY_FORM
                            },
                            onEntryClick = { entry ->
                                selectedEntry = entry
                                currentScreen = Screen.DETAILS
                            }
                        )
                    }
                    Screen.ENTRY_FORM -> {
                        EntryFormScreen(
                            onSaveEntry = { newEntry ->
                                entries.add(newEntry)
                                repository.saveEntries(entries)
                                currentScreen = Screen.DASHBOARD
                            },
                            onCancel = {
                                currentScreen = Screen.DASHBOARD
                            }
                        )
                    }
                    Screen.DETAILS -> {
                        selectedEntry?.let { entry ->
                            // Find the live object in state to ensure recomposition on change
                            val liveEntryIndex = entries.indexOfFirst { it.id == entry.id }
                            if (liveEntryIndex != -1) {
                                val liveEntry = entries[liveEntryIndex]
                                VehicleDetailsScreen(
                                    entry = liveEntry,
                                    onStatusChange = { newStatus ->
                                        // Update status
                                        val updated = liveEntry.copy(status = newStatus)
                                        entries[liveEntryIndex] = updated
                                        repository.saveEntries(entries)
                                        // Update selected reference so details UI updates
                                        selectedEntry = updated
                                    },
                                    onDeleteEntry = {
                                        entries.removeAt(liveEntryIndex)
                                        repository.saveEntries(entries)
                                        selectedEntry = null
                                        currentScreen = Screen.DASHBOARD
                                    },
                                    onBack = {
                                        selectedEntry = null
                                        currentScreen = Screen.DASHBOARD
                                    },
                                    onCaptureSlotClick = { slot ->
                                        activeCaptureSlot = slot
                                        currentScreen = Screen.CAMERA
                                    },
                                    onViewMedia = { path ->
                                        previewFilePath = path
                                        currentScreen = Screen.PREVIEW
                                    },
                                    onDeleteSlotClick = { slot ->
                                        val updated = when (slot) {
                                            CaptureSlot.FRONT -> liveEntry.copy(frontImage = null)
                                            CaptureSlot.BACK -> liveEntry.copy(backImage = null)
                                            CaptureSlot.NUMBER_PLATE -> liveEntry.copy(numberPlateImage = null)
                                            CaptureSlot.DRIVER -> liveEntry.copy(driverImage = null)
                                        }
                                        entries[liveEntryIndex] = updated
                                        repository.saveEntries(entries)
                                        selectedEntry = updated
                                    }
                                )
                            } else {
                                currentScreen = Screen.DASHBOARD
                            }
                        } ?: run {
                            currentScreen = Screen.DASHBOARD
                        }
                    }
                    Screen.CAMERA -> {
                        CameraScreen(
                            onMediaCaptured = { path ->
                                selectedEntry?.let { entry ->
                                    val liveEntryIndex = entries.indexOfFirst { it.id == entry.id }
                                    if (liveEntryIndex != -1) {
                                        val liveEntry = entries[liveEntryIndex]
                                        val updated = when (activeCaptureSlot) {
                                            CaptureSlot.FRONT -> liveEntry.copy(frontImage = path)
                                            CaptureSlot.BACK -> liveEntry.copy(backImage = path)
                                            CaptureSlot.NUMBER_PLATE -> liveEntry.copy(numberPlateImage = path)
                                            CaptureSlot.DRIVER -> liveEntry.copy(driverImage = path)
                                            null -> liveEntry
                                        }
                                        entries[liveEntryIndex] = updated
                                        repository.saveEntries(entries)
                                        selectedEntry = updated
                                    }
                                }
                                currentScreen = Screen.DETAILS
                            },
                            onBack = {
                                currentScreen = Screen.DETAILS
                            }
                        )
                    }
                    Screen.PREVIEW -> {
                        MediaPreviewScreen(
                            filePath = previewFilePath,
                            onBack = {
                                currentScreen = Screen.DETAILS
                            }
                        )
                    }
                }
            }
        }
    }
}
