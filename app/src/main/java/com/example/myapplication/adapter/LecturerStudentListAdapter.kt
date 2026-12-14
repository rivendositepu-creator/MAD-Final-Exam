package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.db.DatabaseHelper
import com.example.myapplication.model.User

class LecturerStudentListAdapter(
    private var students: List<User>,
    private val currentSemester: String,
    private val dbHelper: DatabaseHelper
) : RecyclerView.Adapter<LecturerStudentListAdapter.ViewHolder>() {

    fun updateData(newStudents: List<User>) {
        students = newStudents
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student_lecturer, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvStudentItemName)
        private val tvNim: TextView = itemView.findViewById(R.id.tvStudentItemNim)
        private val tvBadge: TextView = itemView.findViewById(R.id.tvStudentSemesterBadge)

        fun bind(student: User) {
            tvName.text = student.name
            tvNim.text = "NIM: ${student.identifier} • ${student.email}"

            val hasConsultation = dbHelper.hasStudentConsultationInSemester(student.id, currentSemester)
            if (hasConsultation) {
                tvBadge.text = "HAS RECORD"
                tvBadge.setBackgroundResource(R.drawable.bg_status_approved)
            } else {
                tvBadge.text = "NO RECORD"
                tvBadge.setBackgroundResource(R.drawable.bg_status_rejected)
            }
        }
    }
}
