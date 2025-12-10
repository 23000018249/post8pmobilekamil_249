package com.list_249.post8pmobile

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import com.list_249.post8pmobile.databinding.DialogAddEditTaskBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskDialog(
    context: Context,
    private val onSave: (Task) -> Unit,
    private val task: Task? = null
) : AlertDialog(context) {

    private lateinit var binding: DialogAddEditTaskBinding
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DialogAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (task == null) {
            binding.dialogTitle.text = "Tambah Tugas Baru"
            binding.btnSave.text = "Simpan"
        } else {
            binding.dialogTitle.text = "Edit Tugas"
            binding.btnSave.text = "Perbarui"

            binding.etJudulTugas.setText(task.title)
            binding.etDeskripsiOpsional.setText(task.description)
            binding.etDeadline.setText(task.deadline)
        }

        binding.etDeadline.setOnClickListener {
            showDatePicker()
        }

        binding.btnSave.setOnClickListener {
            saveTask()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        if (task != null && task.deadline.isNotEmpty()) {
            try {
                val date = dateFormat.parse(task.deadline)
                if (date != null) calendar.time = date
            } catch (e: Exception) {  }
        }

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                binding.etDeadline.setText(dateFormat.format(selectedCalendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun saveTask() {
        val title = binding.etJudulTugas.text.toString().trim()
        val description = binding.etDeskripsiOpsional.text.toString().trim()
        val deadline = binding.etDeadline.text.toString().trim()

        if (title.isEmpty()) {
            binding.etJudulTugas.error = "Judul tidak boleh kosong"
            return
        }

        val newTask = task ?: Task(id = null, isCompleted = false)

        newTask.title = title
        newTask.description = description
        newTask.deadline = deadline

        onSave(newTask)
        dismiss()
    }
}