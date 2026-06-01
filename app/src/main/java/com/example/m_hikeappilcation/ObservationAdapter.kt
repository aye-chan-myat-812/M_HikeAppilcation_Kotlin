package com.example.m_hikeappilcation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.m_hikeappilcation.databinding.ObservationItemLayoutBinding


class ObservationAdapter(val observationList:List<ObservationClass>,
                         val onEditClick: (ObservationClass) -> Unit,
                         val onDeleteClick: (Int) -> Unit
)
    : RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder>()
{
    inner class  ObservationViewHolder(val binding: ObservationItemLayoutBinding):
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObservationViewHolder {
        val binding = ObservationItemLayoutBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ObservationViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return observationList.size
    }

    override fun onBindViewHolder(holder: ObservationViewHolder, position: Int) {
        val observationItem = observationList[position]
        holder.binding.txtObservation.text = observationItem.observation
        holder.binding.txtObservationType.text = observationItem.observationType
        holder.binding.txtObservationTime.text = observationItem.time
        holder.binding.txtComments.text = observationItem.comments

        holder.binding.btnObserveEdit.setOnClickListener{
            onEditClick(observationItem)
        }

        holder.binding.btnObserveDelete.setOnClickListener{
            onDeleteClick(observationItem.id)
        }
    }
}