package com.athar.post8

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.athar.post8.databinding.ItemTaskBinding

class TaskAdapter(
    private var tasks: List<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onCheck: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvDesc.text = task.desc
            binding.tvDeadline.text = task.deadline

            // Visual cue when checked: reduce alpha and disable edit
            if (task.checked) {
                binding.root.alpha = 0.5f
                binding.btnEdit.isEnabled = false
            } else {
                binding.root.alpha = 1.0f
                binding.btnEdit.isEnabled = true
            }

            // Button listeners
            binding.btnEdit.setOnClickListener { onEdit(task) }
            binding.btnDelete.setOnClickListener { onDelete(task) }

            binding.btnCheck.setOnClickListener {
                val newChecked = !task.checked
                onCheck(task, newChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task)
    }

    override fun getItemCount() = tasks.size

    fun updateList(newTasks: List<Task>) {
        this.tasks = newTasks
        notifyDataSetChanged()
    }
}
