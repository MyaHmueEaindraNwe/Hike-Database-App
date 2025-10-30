package com.example.hikedatabaseapp.ui.observation

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.hikedatabaseapp.dat.Observation
import com.example.hikedatabaseapp.databinding.ActivityDetailObservationBinding

class ObservationDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailObservationBinding
    private lateinit var viewModel: ObservationViewModel
    private var observationId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ObservationViewModel::class.java]

        observationId = intent.getLongExtra("OBSERVATION_ID", 0)

        setupUI()
        setupObservers()

        viewModel.loadObservation(observationId)
    }

    private fun setupUI() {
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddObservationActivity::class.java)
            intent.putExtra("OBSERVATION_ID", observationId)
            startActivity(intent)
        }

        binding.btnDelete.setOnClickListener {
            viewModel.observation.value?.let { observation ->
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

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.observation.observe(this) { observation ->
            if (observation != null) {
                displayObservationDetails(observation)
            }
        }

        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Observation deleted successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayObservationDetails(observation: Observation) {
        binding.tvObservation.text = observation.observation
        binding.tvTime.text = observation.timeOfObservation

        if (observation.additionalComments.isNotEmpty()) {
            binding.tvComments.text = observation.additionalComments
            binding.tvComments.visibility = View.VISIBLE
            binding.labelComments.visibility = View.VISIBLE
        } else {
            binding.tvComments.visibility = View.GONE
            binding.labelComments.visibility = View.GONE
        }
    }
}