package com.goldsikka.xaltrust.ui.home.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.goldsikka.xaltrust.R
import com.goldsikka.xaltrust.data.remote.model.home.response.AreaNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.CityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.StateItem
import com.goldsikka.xaltrust.data.remote.model.home.response.StatesNameResponse

class LocalitiesNameAdapter(
    private val models: ArrayList<LocalityItem>,
    private val onItemClick: (LocalityItem) -> Unit
) : RecyclerView.Adapter<LocalitiesNameAdapter.MyViewHolder>(){


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_state_name, parent, false)

        return MyViewHolder(view)
    }


    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {
        val model = models[position]
        holder.stateName.text = model.name

        holder.itemView.setOnClickListener {
            onItemClick(model)
        }

    }


    override fun getItemCount(): Int = models.size

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val stateName: TextView = itemView.findViewById(R.id.stateName)
    }
}