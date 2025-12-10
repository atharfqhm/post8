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

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference
) {

    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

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
            .setTitle("Tambah Tugas Baru")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { dialog, _ ->
                val title = dialogBinding.editTextTitleTask.text.toString().trim()
                val desc = dialogBinding.editTextDesc.text.toString().trim()
                val deadline = dialogBinding.editTextDeadline.text.toString().trim()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Isi Judul/Deadline!", Toast.LENGTH_SHORT).show()
                } else {
                    saveDataToFirebase(title, desc, deadline)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveDataToFirebase(title: String, desc: String, deadline: String) {
        val id = tasksRef.push().key
        if (id == null) {
            Toast.makeText(context, "Gagal membuat id", Toast.LENGTH_SHORT).show()
            return
        }

        val newTask = Task(id = id, title = title, desc = desc, deadline = deadline, checked = false)

        tasksRef.child(id).setValue(newTask)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil ditambah!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { error ->
                Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
            }
    }
}
