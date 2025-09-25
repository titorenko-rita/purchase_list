package ru.startandroid.develop.user_profile

import android.widget.LinearLayout
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.startandroid.develop.user_profile.ShoppingItem

class ShoppingActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ShoppingAdapter
    private var items = mutableListOf<ShoppingItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shopping)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Загружаем список из SharedPreferences
        loadItems()

        adapter = ShoppingAdapter(
            items,
            onLongClick = { position -> editItem(position) },
            onDelete = { position ->
                items.removeAt(position)
                adapter.notifyItemRemoved(position)
                saveItems()
            }
        )
        recyclerView.adapter = adapter

        // Свайп для удаления
        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                items.removeAt(position)
                adapter.notifyItemRemoved(position)
                saveItems()
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)

        // Кнопка добавления
        findViewById<View>(R.id.fabAdd).setOnClickListener {
            addItem()
        }
    }

    private fun addItem() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Новый товар")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL

        val nameInput = EditText(this)
        nameInput.hint = "Название"
        layout.addView(nameInput)

        val quantityInput = EditText(this)
        quantityInput.hint = "Количество"
        quantityInput.inputType = InputType.TYPE_CLASS_NUMBER
        layout.addView(quantityInput)

        builder.setView(layout)

        builder.setPositiveButton("Добавить") { _, _ ->
            val name = nameInput.text.toString()
            val quantity = quantityInput.text.toString().toIntOrNull() ?: 1
            items.add(ShoppingItem(name, quantity))
            adapter.notifyItemInserted(items.size - 1)
            saveItems()
        }

        builder.setNegativeButton("Отмена", null)
        builder.show()
    }

    private fun editItem(position: Int) {
        val item = items[position]
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Редактировать товар")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL

        val nameInput = EditText(this)
        nameInput.setText(item.name)
        layout.addView(nameInput)

        val quantityInput = EditText(this)
        quantityInput.setText(item.quantity.toString())
        quantityInput.inputType = InputType.TYPE_CLASS_NUMBER
        layout.addView(quantityInput)

        builder.setView(layout)

        builder.setPositiveButton("Сохранить") { _, _ ->
            item.name = nameInput.text.toString()
            item.quantity = quantityInput.text.toString().toIntOrNull() ?: 1
            adapter.notifyItemChanged(position)
            saveItems()
        }
        builder.setNegativeButton("Отмена", null)
        builder.show()
    }

    private fun saveItems() {
        val prefs = getSharedPreferences("shopping", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val json = Gson().toJson(items)
        editor.putString("items", json)
        editor.apply()
    }

    private fun loadItems() {
        val prefs = getSharedPreferences("shopping", Context.MODE_PRIVATE)
        val json = prefs.getString("items", null)
        if (json != null) {
            val type = object : TypeToken<MutableList<ShoppingItem>>() {}.type
            items = Gson().fromJson(json, type)
        }
    }

    class ShoppingAdapter(
        private val items: MutableList<ShoppingItem>,
        private val onLongClick: (Int) -> Unit,
        private val onDelete: (Int) -> Unit
    ) : RecyclerView.Adapter<ShoppingAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(R.id.itemName)
            val quantity: TextView = view.findViewById(R.id.itemQuantity)
            val delete: View = view.findViewById(R.id.delete_button)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_shopping, parent, false)
            return ViewHolder(view)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.name.text = item.name
            holder.quantity.text = item.quantity.toString()
            holder.itemView.setOnLongClickListener {
                onLongClick(position)
                true
            }
            holder.delete.setOnClickListener {
                onDelete(holder.adapterPosition)
            }
        }
    }
}
