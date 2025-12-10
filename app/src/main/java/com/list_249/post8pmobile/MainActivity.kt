package com.list_249.post8pmobile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.list_249.post8pmobile.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private lateinit var taskAdapter: TaskAdapter
    private val tasksList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = FirebaseDatabase.getInstance()
        tasksRef = database.getReference("tasks")

        setupRecyclerView()
        fetchData()
        setupAddButton()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasksList,
            onTaskClick = { task -> showTaskDialog(task) },
            onDeleteClick = { task -> deleteTask(task) },
            onStatusChange = { task, isCompleted -> updateTaskStatus(task, isCompleted) }
        )
        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = taskAdapter
    }

    private fun fetchData() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newTasks = mutableListOf<Task>()
                if (snapshot.exists()) {
                    for (taskSnapshot in snapshot.children) {
                        val task = taskSnapshot.getValue(Task::class.java)
                        task?.id = taskSnapshot.key
                        task?.let { newTasks.add(it) }
                    }
                }
                newTasks.sortBy { it.isCompleted }
                taskAdapter.updateData(newTasks)
                binding.emptyView.visibility = if (newTasks.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Gagal memuat data: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun setupAddButton() {
        binding.fabAdd.setOnClickListener {
            showTaskDialog(null)
        }
    }

    private fun showTaskDialog(taskToEdit: Task? = null) {
        val dialog = TaskDialog(this, onSave = { task ->
            if (taskToEdit == null) {
                createTask(task)
            } else {
                updateTask(task)
            }
        }, task = taskToEdit)
        dialog.show()
    }

    private fun createTask(task: Task) {
        val newTaskId = tasksRef.push().key
        if (newTaskId != null) {
            task.id = newTaskId
            tasksRef.child(newTaskId).setValue(task)
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateTask(task: Task) {
        task.id?.let { taskId ->
            tasksRef.child(taskId).setValue(task)
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas diperbarui", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun updateTaskStatus(task: Task, isCompleted: Boolean) {
        task.id?.let { taskId ->
            tasksRef.child(taskId).child("isCompleted").setValue(isCompleted)
                .addOnSuccessListener {
                    Toast.makeText(this, if (isCompleted) "Tugas Selesai" else "Tugas Belum Selesai", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun deleteTask(task: Task) {
        task.id?.let { taskId ->
            tasksRef.child(taskId).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                }
        }
    }
}