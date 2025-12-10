package com.list_249.post8pmobile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.list_249.post8pmobile.databinding.ItemTaskBinding
import android.graphics.Paint

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onTaskClick: (Task) -> Unit,
    private val onDeleteClick: (Task) -> Unit,
    private val onStatusChange: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            binding.tvDeadline.text = task.deadline
            binding.checkboxStatus.isChecked = task.isCompleted

            if (task.isCompleted) {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTitle.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.darker_gray))
                binding.tvDescription.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.darker_gray))
                binding.root.alpha = 0.6f
            } else {
                binding.tvTitle.paintFlags = binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTitle.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.black))
                binding.tvDescription.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.darker_gray))
                binding.root.alpha = 1.0f
            }

            binding.checkboxStatus.setOnCheckedChangeListener { _, isChecked ->
                onStatusChange(task, isChecked)
            }

            binding.root.setOnClickListener {
                onTaskClick(task)
            }

            binding.ivDelete.setOnClickListener {
                onDeleteClick(task)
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
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size

    fun updateData(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }
}