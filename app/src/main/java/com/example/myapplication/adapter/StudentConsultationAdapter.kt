package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Consultation

class StudentConsultationAdapter(
    private var items: List<Consultation>,
    private val onItemClick: (Consultation) -> Unit
) : RecyclerView.Adapter<StudentConsultationAdapter.ViewHolder>() {

    fun updateData(newItems: List<Consultation>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_consultation_student, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTopic: TextView = itemView.findViewById(R.id.tvItemTopic)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvItemStatus)
        private val tvLecturer: TextView = itemView.findViewById(R.id.tvItemLecturer)
        private val tvSemesterAndDate: TextView = itemView.findViewById(R.id.tvItemSemesterAndDate)
        private val tvFeedback: TextView = itemView.findViewById(R.id.tvItemFeedback)

        fun bind(item: Consultation) {
            tvTopic.text = item.topic
            tvLecturer.text = "Lecturer: ${item.lecturerName}"
            tvSemesterAndDate.text = "${item.semester} • ${item.dateCreated}"
            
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

            if (item.feedback.isNotBlank()) {
                tvFeedback.text = item.feedback
                tvFeedback.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray_800))
            } else {
                tvFeedback.text = "Awaiting feedback from lecturer."
                tvFeedback.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray_600))
            }

            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}
