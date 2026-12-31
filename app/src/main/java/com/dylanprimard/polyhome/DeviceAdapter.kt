package com.dylanprimard.polyhome

import android.bluetooth.BluetoothClass
import android.preference.PreferenceActivity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DeviceAdapter (
    private var rows: List<DeviceRow> = emptyList(),
    private val onDeviceClick: (DeviceItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(){

    companion object{
        private const val TYPE_HEADER = 0
        private const val TYPE_DEVICE = 1
    }

    class HeaderViewHolder(view: View): RecyclerView.ViewHolder(view){
        val title: TextView = view.findViewById(R.id.tvSectorTitle)
    }

    class DeviceViewHolder(view: View): RecyclerView.ViewHolder(view){
        val name: TextView = view.findViewById(R.id.tvDeviceName)
        val meta: TextView = view.findViewById(R.id.tvDeviceMeta)
    }

    override fun getItemViewType(position: Int): Int = when(rows[position]) {
        is DeviceRow.SectorHeader -> TYPE_HEADER
        is DeviceRow.DeviceEntry -> TYPE_DEVICE
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if(viewType == TYPE_HEADER){
            HeaderViewHolder(inflater.inflate(R.layout.item_sector_header, parent, false))
        }
        else{
            DeviceViewHolder(inflater.inflate(R.layout.item_device_row, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]){
            is DeviceRow.SectorHeader -> {
                (holder as HeaderViewHolder).title.text = row.sectorName
            }
            is DeviceRow.DeviceEntry -> {
                val vh = holder as DeviceViewHolder
                val d = row.device
                vh.name.text = "${d.id} (${d.type})"
                val stateText = when {
                    d.opening != null -> "Ouverture: ${d.opening}"
                    d.power != null -> "Puissance : ${d.power}"
                    else -> "Commandes : ${d.availableCommands.joinToString() }"
                }
                vh.meta.text = stateText
                vh.itemView.setOnClickListener { onDeviceClick(d) }
            }
        }
    }

    override fun getItemCount(): Int = rows.size

    fun submitDevices(devices: List<DeviceItem>){
        val grouped = devices
            .groupBy { it.resolveSector() }
            .toSortedMap()
        val flatRows = mutableListOf<DeviceRow>()
        grouped.forEach { (sector, list) ->
            flatRows += DeviceRow.SectorHeader(sector)
            list.forEach { device ->
                flatRows += DeviceRow.DeviceEntry(device, sector)
            }
        }
        rows = flatRows
        Log.d("POLYHOME_DEBUG", "flatRows=${flatRows.size}")
        notifyDataSetChanged()
    }
}