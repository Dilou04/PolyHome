package com.dylanprimard.polyhome

data class DevicesResponse(
    val devices: List<DeviceItem> = emptyList()
)

data class DeviceItem(
    val id: String,
    val type: String,
    val availableCommands: List<String> = emptyList(),
    val opening: Double? = null,
    val power: Double? = null
)

data class DeviceCommandRequest(
    val command: String
)

sealed class DeviceRow{ //le sealed permet de faire une boite ou les états invalides sont impossible à représenter.
    data class SectorHeader(val sectorName: String) : DeviceRow()
    data class DeviceEntry(val device: DeviceItem, val sectorName: String) : DeviceRow()
}
fun DeviceItem.resolveSector(): String{
    val t = type.lowercase()
    val n = id.lowercase()

    return when{
        "Shutter" in n || "rolling shutter" in t -> "Volets roulants"
        "GarageDoor" in n || "garage door" in t -> "Garage"
        "Light" in n || "light" in t -> "Lumières"
        id.contains("-") -> id.substringBefore("-").replaceFirstChar { it.uppercase() }
        id.contains("_") -> id.substringBefore("_").replaceFirstChar { it.uppercase() }
        else -> "Autres"
    }
}