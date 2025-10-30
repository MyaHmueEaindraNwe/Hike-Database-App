package com.example.hikedatabaseapp.ui.observation

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hikedatabaseapp.databinding.ActivityListObservationBinding

class ObservationsListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListObservationBinding
    private lateinit var viewModel: ObservationsListViewModel
    private lateinit var adapter: ObservationAdapter
    private var hikeId: Long = 0
    private var hikeName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ObservationsListViewModel::class.java]

        // Get hike ID and name from intent
        hikeId = intent.getLongExtra("HIKE_ID", 0)
        hikeName = intent.getStringExtra("HIKE_NAME") ?: ""

        setupUI()
        setupObservers()
        setupRecyclerView()

        viewModel.loadObservations(hikeId)
    }

    private fun setupUI() {
        binding.tvHikeName.text = hikeName

        binding.btnAddObservation.setOnClickListener {
            val intent = Intent(this, AddObservationActivity::class.java)
            intent.putExtra("HIKE_ID", hikeId)
            startActivity(intent)
        }
    }

    private fun setupObservers() {
        viewModel.observations.observe(this) { observations ->
            if (observations.isEmpty()) {
                binding.recyclerViewObservations.visibility = View.GONE
                binding.tvEmptyMessage.visibility = View.VISIBLE
            } else {
                binding.recyclerViewObservations.visibility = View.VISIBLE
                binding.tvEmptyMessage.visibility = View.GONE
                adapter.submitList(observations)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = ObservationAdapter { observation, action ->
            when (action) {
                "view" -> {
                    val intent = Intent(this, ObservationDetailActivity::class.java)
                    intent.putExtra("OBSERVATION_ID", observation.id)
                    startActivity(intent)
                }
                "edit" -> {
                    val intent = Intent(this, AddObservationActivity::class.java)
                    intent.putExtra("OBSERVATION_ID", observation.id)
                    intent.putExtra("HIKE_ID", hikeId)
                    startActivity(intent)
                }
                "delete" -> {
                    AlertDialog.Builder(this)
                        .setTitle("Delete Observation")
                        .setMessage("Are you sure you want to delete this observation?")
                        .setPositiveButton("Delete") { _, _ ->
                            viewModel.deleteObservation(observation)
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }
        }

        binding.recyclerViewObservations.adapter = adapter
        binding.recyclerViewObservations.layoutManager = LinearLayoutManager(this)
    }
}