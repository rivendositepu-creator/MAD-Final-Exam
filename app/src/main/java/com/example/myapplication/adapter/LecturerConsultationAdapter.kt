package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Consultation

class LecturerConsultationAdapter(
    private var items: List<Consultation>,
    private val onItemClick: (Consultation) -> Unit
) : RecyclerView.Adapter<LecturerConsultationAdapter.ViewHolder>() {

    fun updateData(newItems: List<Consultation>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_consultation_lecturer, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvStudentName: TextView = itemView.findViewById(R.id.tvLecItemStudentName)
        private val tvTopic: TextView = itemView.findViewById(R.id.tvLecItemTopic)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvLecItemStatus)
        private val tvSemesterDate: TextView = itemView.findViewById(R.id.tvLecItemSemesterDate)
        private val btnAction: Button = itemView.findViewById(R.id.btnLecAction)

        fun bind(item: Consultation) {
            tvStudentName.text = "${item.studentName} (${item.studentNim})"
            tvTopic.text = "Topic: ${item.topic}"
            tvSemesterDate.text = "${item.semester} • ${item.dateCreated}"
            
            tvStatus.text = item.status
            when (item.status) {
                Consultation.STATUS_APPROVED -> {
                    tvStatus.setBackgroundResource(R.drawable.bg_status_approved)
                }
                Consultation.STATUS_REJECTED -> {
                    tvStatus.setBackgroundResource(R.drawable.bg_status_rejected)
                }
                else -> {
                    tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
                }
            }

            btnAction.setOnClickListener {
                onItemClick(item)
            }
            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}
