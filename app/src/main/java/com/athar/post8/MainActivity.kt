package com.athar.post8

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.athar.post8.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskRef: DatabaseReference
    private lateinit var adapter: TaskAdapter
    private var taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvTask.layoutManager = LinearLayoutManager(this)

        taskRef = FirebaseDatabase.getInstance().getReference("tasks")

        adapter = TaskAdapter(taskList,
            onEdit = { task -> openEditDialog(task) },
            onDelete = { task -> deleteTask(task) },
            onCheck = { task, checked -> toggleCheck(task, checked) }
        )
        binding.rvTask.adapter = adapter

        fetchData()
        setupAddButton()
    }

    private fun setupAddButton() {
        binding.fabAddTask.setOnClickListener {
            val dialog = AddTaskDialog(this, taskRef)
            dialog.show()
        }
    }

    private fun fetchData() {
        taskRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tasks = mutableListOf<Task>()
                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    task?.let { tasks.add(it) }
                }
                // Sort: unchecked (false) first, checked (true) last
                tasks.sortWith(compareBy({ it.checked }, { it.title }))
                taskList = tasks
                adapter.updateList(taskList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun openEditDialog(task: Task) {
        // Prevent editing if checked
        if (task.checked) {
            Toast.makeText(this, "Tidak bisa edit: tugas sudah selesai", Toast.LENGTH_SHORT).show()
            return
        }
        val dialog = EditTaskDialog(this, taskRef, task)
        dialog.show()
    }

    private fun deleteTask(task: Task) {
        val id = task.id ?: return
        taskRef.child(id).removeValue()
            .addOnSuccessListener { Toast.makeText(this, "Task dihapus", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { e -> Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show() }
    }

    private fun toggleCheck(task: Task, checked: Boolean) {
        val id = task.id ?: return
        val updated = Task(id = id, title = task.title, desc = task.desc, deadline = task.deadline, checked = checked)
        taskRef.child(id).setValue(updated)
            .addOnSuccessListener { /* nothing special */ }
            .addOnFailureListener { e -> Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show() }
    }
}
