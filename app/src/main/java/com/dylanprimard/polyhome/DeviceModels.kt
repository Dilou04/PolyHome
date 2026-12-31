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

sealed class DeviceRow{ //le sealed permet de faire une boite ou les états invalides sont impossible à représenter.
    data class SectorHeader(val sectorName: String) : DeviceRow()
    data class DeviceEntry(val device: DeviceItem, val sectorName: String) : DeviceRow()
}
fun DeviceItem.resolveSector(): String{
    val normalized = id.lowercase()
    return when{
        "salon" in normalized || "living" in normalized -> "Salon"
        "chambre" in normalized || "room" in normalized -> "Chambre"
        "cuisine" in normalized || "kitchen" in normalized -> "Cuisine"
        "salle de bain" in normalized || "bath" in normalized -> "Salle de bain"
        "entree" in normalized || "entrée" in normalized -> "Entrée"
        id.contains("-") -> id.substringBefore("-").replaceFirstChar { it.uppercase() }
        id.contains("_") -> id.substringBefore("_").replaceFirstChar { it.uppercase() }
        else -> "Autres"
    }
}