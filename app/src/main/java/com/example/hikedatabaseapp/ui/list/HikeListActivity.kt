package com.example.hikedatabaseapp.ui.list

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.databinding.ActivityListHikeBinding
import com.example.hikedatabaseapp.ui.detail.HikeDetailActivity


class HikeListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListHikeBinding
    private lateinit var viewModel: HikeListViewModel
    private lateinit var adapter: HikeListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[HikeListViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupResetButton()
    }

    private fun setupRecyclerView() {
        adapter = HikeListAdapter { selectedHike ->
            val intent = Intent(this, HikeDetailActivity::class.java)
            intent.putExtra("HIKE_ID", selectedHike.id)
            startActivity(intent)
        }

        binding.recyclerViewHikes.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewHikes.adapter = adapter

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val hike = adapter.currentList[position]

                when (direction) {
                    // Swipe RIGHT → Favorite
                    ItemTouchHelper.RIGHT -> {
                        toggleFavorite(hike)
                        adapter.notifyItemChanged(position)
                    }

                    // Swipe LEFT → Confirm delete
                    ItemTouchHelper.LEFT -> {
                        showDeleteConfirmDialog(hike, position)
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)

                val itemView = viewHolder.itemView
                val paint = Paint()

                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    if (dX > 0) { // swipe right → favorite
                        paint.color = Color.GREEN
                        c.drawRect(
                            itemView.left.toFloat(),
                            itemView.top.toFloat(),
                            dX,
                            itemView.bottom.toFloat(),
                            paint
                        )
                        paint.color = Color.WHITE
                        paint.textSize = 40f
                        c.drawText(
                            "FAVORITE",
                            itemView.left + 40f,
                            itemView.top + itemView.height / 2f + 15f,
                            paint
                        )
                    } else if (dX < 0) { // swipe left → delete
                        paint.color = Color.RED
                        c.drawRect(
                            itemView.right + dX,
                            itemView.top.toFloat(),
                            itemView.right.toFloat(),
                            itemView.bottom.toFloat(),
                            paint
                        )
                        paint.color = Color.WHITE
                        paint.textSize = 40f
                        c.drawText(
                            "DELETE",
                            itemView.right - 200f,
                            itemView.top + itemView.height / 2f + 15f,
                            paint
                        )
                    }
                }
            }
        })

        itemTouchHelper.attachToRecyclerView(binding.recyclerViewHikes)
    }

    private fun showDeleteConfirmDialog(hike: Hike, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Hike")
            .setMessage("Are you sure you want to delete \"${hike.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteHike(hike)
                Toast.makeText(this, "${hike.name} deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                adapter.notifyItemChanged(position) // restore item if canceled
            }
            .setCancelable(false)
            .show()
    }

    private fun toggleFavorite(hike: Hike) {
        hike.isFavorite = !hike.isFavorite
        viewModel.updateHike(hike)
        val message = if (hike.isFavorite) "Added to favorites" else "Removed from favorites"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setupObservers() {
        viewModel.hikes.observe(this) { hikes ->
            adapter.submitList(hikes)
        }
    }

    private fun setupResetButton() {
        binding.btnResetAll.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset All Hikes")
                .setMessage("Are you sure you want to delete all hikes?")
                .setPositiveButton("Yes") { _, _ ->
                    viewModel.deleteAllHikes()
                    Toast.makeText(this, "All hikes deleted", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
