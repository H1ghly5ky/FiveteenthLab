package com.example.fiveteenthlab

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class MyAdapter(
    private val context: Context,
    private var records: MutableList<DatabaseRecord>,
    private val updateList: () -> Unit
) : RecyclerView.Adapter<MyAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val text: TextView =
            itemView.findViewById(R.id.textViewListItem)

        val editButton: Button =
            itemView.findViewById(R.id.editButton)

        val deleteButton: Button =
            itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MyViewHolder {

        val view = LayoutInflater
            .from(parent.context)
            .inflate(
                R.layout.list_item,
                parent,
                false
            )

        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return records.size
    }

    override fun onBindViewHolder(
        holder: MyViewHolder,
        position: Int
    ) {

        val record = records[position]

        holder.text.text = record.name

        holder.deleteButton.setOnClickListener {

            val db = context.openOrCreateDatabase(
                "DBName",
                Context.MODE_PRIVATE,
                null
            )

            db.execSQL(
                "DELETE FROM MyTable5 WHERE _id = ?",
                arrayOf(record.id)
            )

            db.close()

            Toast.makeText(
                context,
                "Запись удалена",
                Toast.LENGTH_SHORT
            ).show()

            updateList()
        }

        holder.editButton.setOnClickListener {

            val dialogView = LayoutInflater
                .from(context)
                .inflate(
                    R.layout.dialog,
                    null
                )

            val editText =
                dialogView.findViewById<EditText>(
                    R.id.editTextChangeDBRecord
                )

            editText.setText(record.name)

            AlertDialog.Builder(context)
                .setTitle("Изменение записи")
                .setView(dialogView)
                .setPositiveButton("Сохранить") { dialog, _ ->

                    val newText =
                        editText.text.toString()

                    val db =
                        context.openOrCreateDatabase(
                            "DBName",
                            Context.MODE_PRIVATE,
                            null
                        )

                    db.execSQL(
                        "UPDATE MyTable5 " +
                                "SET Name = ? " +
                                "WHERE _id = ?",
                        arrayOf(
                            newText,
                            record.id
                        )
                    )

                    db.close()

                    updateList()

                    dialog.dismiss()
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    fun updateData(
        newRecords: MutableList<DatabaseRecord>
    ) {
        records = newRecords
        notifyDataSetChanged()
    }
}