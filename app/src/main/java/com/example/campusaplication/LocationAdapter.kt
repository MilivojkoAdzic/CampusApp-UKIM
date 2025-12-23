package com.example.campusaplication

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LocationAdapter(
    private val locations: List<CampusLocation>
) : RecyclerView.Adapter<LocationAdapter.LocationViewHolder>() {

    class LocationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtName: TextView = itemView.findViewById(R.id.txtRowName)
        val txtCategory: TextView = itemView.findViewById(R.id.txtRowCategory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_location, parent, false)
        return LocationViewHolder(view)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        val location = locations[position]


        holder.txtName.text = location.name
        holder.txtCategory.text = location.category


        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, DetailActivity::class.java)




            intent.putExtra("EXTRA_ID", location.id) // ВАЖНО ЗА ОМИЛЕНИ
            intent.putExtra("EXTRA_NAME", location.name)
            intent.putExtra("EXTRA_CATEGORY", location.category)
            intent.putExtra("EXTRA_DESC", location.description)


            intent.putExtra("EXTRA_LAT", location.latitude)
            intent.putExtra("EXTRA_LON", location.longitude)


            intent.putExtra("EXTRA_ADDRESS", location.address)
            intent.putExtra("EXTRA_PHONE", location.phone)
            intent.putExtra("EXTRA_HOURS", location.workingHours)


            intent.putExtra("EXTRA_WEBSITE", location.websiteUrl)


            intent.putExtra("EXTRA_IS_FAV", location.isFavorite)

            context.startActivity(intent)
        }
    }

    override fun getItemCount() = locations.size
}