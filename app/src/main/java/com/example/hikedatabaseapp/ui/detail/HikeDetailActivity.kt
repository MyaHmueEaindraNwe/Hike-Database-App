package com.example.hikedatabaseapp.ui.detail

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.hikedatabaseapp.R
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.databinding.ActivityDetailsHikeBinding
import com.example.hikedatabaseapp.ui.add.AddHikeActivity
import com.example.hikedatabaseapp.ui.observation.ObservationsListActivity

class HikeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsHikeBinding
    private lateinit var viewModel: HikeDetailViewModel
    private var hikeId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[HikeDetailViewModel::class.java]

        // Get Hike ID from intent
        hikeId = intent.getLongExtra("HIKE_ID", 0)

        setupUI()
        setupObservers()

        // Load hike data
        viewModel.loadHike(hikeId)
    }

    private fun setupUI() {
        // Edit button navigates to AddHikeActivity
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            intent.putExtra("HIKE_ID", hikeId)
            startActivity(intent)
        }

        // Confirm button just shows a toast and closes activity
        binding.btnConfirm.setOnClickListener {
            Toast.makeText(this, "Hike confirmed!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupObservers() {
        // Observe hike LiveData from ViewModel
        viewModel.hike.observe(this) { hike ->
            if (hike != null) displayHikeDetails(hike)
        }
    }

    private fun displayHikeDetails(hike: Hike) {
        // Basic details
        binding.tvHikeName.text = hike.name
        binding.tvLocation.text = hike.location
        binding.tvDate.text = hike.date
        binding.tvLength.text = "${hike.length} km"
        binding.tvDifficulty.text = hike.difficulty
        binding.tvParking.text =
            if (hike.parkingAvailable) "Parking Available" else "No Parking"
        binding.tvWeather.text = hike.weather
        binding.tvElevation.text = "${hike.elevation} m"
        binding.tvEstimatedTime.text = "${hike.estimatedTime} min"
        binding.tvDescription.text = hike.description
        binding.tvTrailType.text = hike.trailType

        // Load photo with Glide or placeholder
        if (hike.photoPath.isNotEmpty()) {
            Glide.with(this)
                .load(hike.photoPath)
                .placeholder(R.drawable.image_placeholder)
                .into(binding.ivPhoto)
        } else {
            binding.ivPhoto.setImageResource(R.drawable.image_placeholder)
        }

        // Display coordinates
        binding.tvCoordinates.text = if (hike.latitude != 0.0 && hike.longitude != 0.0) {
            "Lat: ${hike.latitude}, Lng: ${hike.longitude}"
        } else {
            "Location not available"
        }

        binding.btnViewObservation.setOnClickListener {
            val intent = Intent(this, ObservationsListActivity::class.java)
            intent.putExtra("HIKE_ID", hikeId)
            intent.putExtra("HIKE_NAME", binding.tvHikeName.text.toString())
            startActivity(intent)
        }

    }
}