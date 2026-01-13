package com.goldsikka.xaltrust.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.goldsikka.xaltrust.R
import com.goldsikka.xaltrust.data.remote.model.home.response.AreaNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.PrimeLocality

class PrimeLocalitiesAdapter(private val model: List<PrimeLocality>) : RecyclerView.Adapter<PrimeLocalitiesAdapter.MyViewHolder>(){


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_area_name, parent, false)

        return MyViewHolder(view)
    }


    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        val user = model[position]
        holder.tvName.text = user.name
        holder.pricePerSqYard.text = user.formattedPrice
        holder.growth.text = user.growth.toString()+" %"
    }


    override fun getItemCount(): Int = model.size

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.cityName)
        val pricePerSqYard: TextView = itemView.findViewById(R.id.tvRssqft)
        val growth: TextView = itemView.findViewById(R.id.tvPercentage)
    }
}