package com.athar.post8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.athar.post8.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val task: Task
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // Pre-fill
        dialogBinding.editTextTitleTask.setText(task.title)
        dialogBinding.editTextDesc.setText(task.desc)
        dialogBinding.editTextDeadline.setText(task.deadline)

        // DatePicker
        dialogBinding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    dialogBinding.editTextDeadline.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Edit Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Edit") { dialog, _ ->
                val title = dialogBinding.editTextTitleTask.text.toString().trim()
                val desc = dialogBinding.editTextDesc.text.toString().trim()
                val deadline = dialogBinding.editTextDeadline.text.toString().trim()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Isi Judul/Deadline!", Toast.LENGTH_SHORT).show()
                } else {
                    updateTask(title, desc, deadline)
                }
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }

    private fun updateTask(title: String, desc: String, deadline: String) {
        val id = task.id ?: return
        val updated = Task(id = id, title = title, desc = desc, deadline = deadline, checked = task.checked)
        tasksRef.child(id).setValue(updated)
            .addOnSuccessListener { Toast.makeText(context, "Tugas berhasil diperbarui", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { e -> Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show() }
    }
}
