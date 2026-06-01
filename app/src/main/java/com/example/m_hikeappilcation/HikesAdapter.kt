package com.example.m_hikeappilcation

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hikeappilcation.databinding.HikeItemLayoutBinding



class HikesAdapter(
                   val hikesList:List<HikesClass>,
                   val onMoreClicked: (HikesClass) -> Unit,
                   )
    :RecyclerView.Adapter<HikesAdapter.HikeViewHolder>()
{
    inner class  HikeViewHolder(val binding: HikeItemLayoutBinding):
        RecyclerView.ViewHolder(binding.root){
            init{
                binding.root.setOnClickListener {
                    val position = adapterPosition
                    if (position != RecyclerView.NO_POSITION){
                        onMoreClicked(hikesList[position])
                    }
                }
            }
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val binding = HikeItemLayoutBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return HikeViewHolder(binding)
    }



    override fun getItemCount(): Int {
        return hikesList.size
    }

    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        val hikeItem = hikesList[position]
        holder.binding.txtHikeName.text = hikeItem.name
        holder.binding.txtLocation.text = hikeItem.address
        holder.binding.txtDate.text = hikeItem.dateOfHike

    }
}