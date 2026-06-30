package com.workshop.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class Repository(private val context: Context) {
    private val fileName = "entries.json"
    private val file: File
        get() = File(context.filesDir, fileName)

    fun saveEntries(entries: List<VehicleEntry>) {
        val jsonArray = JSONArray()
        for (entry in entries) {
            val jsonObject = JSONObject()
            jsonObject.put("id", entry.id)
            jsonObject.put("licensePlate", entry.licensePlate)
            jsonObject.put("makeModel", entry.makeModel)
            jsonObject.put("fuelType", entry.fuelType)
            jsonObject.put("odometer", entry.odometer)
            jsonObject.put("ownerName", entry.ownerName)
            jsonObject.put("ownerPhone", entry.ownerPhone)
            jsonObject.put("ownerEmail", entry.ownerEmail)
            jsonObject.put("issueDescription", entry.issueDescription)
            jsonObject.put("priority", entry.priority.name)
            jsonObject.put("assignedMechanic", entry.assignedMechanic)
            jsonObject.put("scheduledDate", entry.scheduledDate)
            jsonObject.put("status", entry.status.name)
            jsonObject.put("checkInTime", entry.checkInTime)
            
            jsonObject.put("frontImage", entry.frontImage ?: JSONObject.NULL)
            jsonObject.put("backImage", entry.backImage ?: JSONObject.NULL)
            jsonObject.put("numberPlateImage", entry.numberPlateImage ?: JSONObject.NULL)
            jsonObject.put("driverImage", entry.driverImage ?: JSONObject.NULL)

            jsonArray.put(jsonObject)
        }
        file.writeText(jsonArray.toString(4))
    }

    fun loadEntries(): List<VehicleEntry> {
        if (!file.exists()) {
            val defaults = getMockEntries()
            saveEntries(defaults)
            return defaults
        }
        val entries = mutableListOf<VehicleEntry>()
        try {
            val content = file.readText()
            val jsonArray = JSONArray(content)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val frontImage = if (jsonObject.has("frontImage") && !jsonObject.isNull("frontImage")) jsonObject.getString("frontImage") else null
                val backImage = if (jsonObject.has("backImage") && !jsonObject.isNull("backImage")) jsonObject.getString("backImage") else null
                val numberPlateImage = if (jsonObject.has("numberPlateImage") && !jsonObject.isNull("numberPlateImage")) jsonObject.getString("numberPlateImage") else null
                val driverImage = if (jsonObject.has("driverImage") && !jsonObject.isNull("driverImage")) jsonObject.getString("driverImage") else null
                val entry = VehicleEntry(
                    id = jsonObject.getString("id"),
                    licensePlate = jsonObject.getString("licensePlate"),
                    makeModel = jsonObject.getString("makeModel"),
                    fuelType = jsonObject.getString("fuelType"),
                    odometer = jsonObject.getString("odometer"),
                    ownerName = jsonObject.getString("ownerName"),
                    ownerPhone = jsonObject.getString("ownerPhone"),
                    ownerEmail = jsonObject.getString("ownerEmail"),
                    issueDescription = jsonObject.getString("issueDescription"),
                    priority = Priority.valueOf(jsonObject.getString("priority")),
                    assignedMechanic = jsonObject.getString("assignedMechanic"),
                    scheduledDate = jsonObject.getString("scheduledDate"),
                    status = ServiceStatus.valueOf(jsonObject.getString("status")),
                    checkInTime = jsonObject.getLong("checkInTime"),
                    frontImage = frontImage,
                    backImage = backImage,
                    numberPlateImage = numberPlateImage,
                    driverImage = driverImage
                )
                entries.add(entry)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return entries
    }

    private fun getMockEntries(): List<VehicleEntry> {
        val now = System.currentTimeMillis()
        return listOf(
            VehicleEntry(
                id = "1",
                licensePlate = "MH-12-AB-1234",
                makeModel = "Tesla Model 3",
                fuelType = "EV",
                odometer = "12000",
                ownerName = "John Doe",
                ownerPhone = "+91 98765 43210",
                ownerEmail = "john@example.com",
                issueDescription = "Brake pads replacement and full checkup",
                priority = Priority.HIGH,
                assignedMechanic = "Alex Rivera",
                scheduledDate = "2026-06-26 10:00 AM",
                status = ServiceStatus.IN_PROGRESS,
                checkInTime = now - 4 * 3600 * 1000
            ),
            VehicleEntry(
                id = "2",
                licensePlate = "KA-05-CD-5678",
                makeModel = "Honda Civic",
                fuelType = "Petrol",
                odometer = "45000",
                ownerName = "Alice Smith",
                ownerPhone = "+91 98123 45678",
                ownerEmail = "alice@example.com",
                issueDescription = "Periodic engine oil change and filter replacement",
                priority = Priority.MEDIUM,
                assignedMechanic = "Marcus Brody",
                scheduledDate = "2026-06-25 02:30 PM",
                status = ServiceStatus.READY,
                checkInTime = now - 24 * 3600 * 1000
            ),
            VehicleEntry(
                id = "3",
                licensePlate = "DL-03-EF-9012",
                makeModel = "Toyota Prius",
                fuelType = "Hybrid",
                odometer = "89000",
                ownerName = "Bob Johnson",
                ownerPhone = "+91 97123 89012",
                ownerEmail = "bob@example.com",
                issueDescription = "AC cooling issue and check engine light diagnosis",
                priority = Priority.LOW,
                assignedMechanic = "Sarah Connor",
                scheduledDate = "2026-06-27 11:15 AM",
                status = ServiceStatus.QUEUED,
                checkInTime = now - 1 * 3600 * 1000
            )
        )
    }
}
