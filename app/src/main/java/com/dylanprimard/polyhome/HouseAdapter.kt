package com.dylanprimard.polyhome

import android.text.Layout
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


data class HouseItem(
    val houseId : Int,
    val owner : Boolean
)

class HouseAdapter (
    private var houses : List<HouseItem> = emptyList(),
    private val onHouseClick : (HouseItem) -> Unit
) : RecyclerView.Adapter<HouseAdapter.HouseViewHolder>(){

    class HouseViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val title : TextView = view.findViewById(R.id.tvHouseTitle)
        val role : TextView = view.findViewById(R.id.tvHouseRole)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HouseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_house_row, parent, false)
        return HouseViewHolder(view)
    }

    override fun onBindViewHolder(holder: HouseViewHolder, position: Int) {
        val house = houses[position]
        holder.title.text = "Maison #${house.houseId}"
        holder.role.text = if (house.owner) "Propriétaire" else "Invité"
        holder.itemView.setOnClickListener { onHouseClick(house) }
    }

    override fun getItemCount(): Int = houses.size

    fun submitList(newHouses: List<HouseItem>){
        houses = newHouses
        notifyDataSetChanged()
    }
}