package com.example.hikedatabaseapp.ui.observation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.hikedatabaseapp.databinding.ActivityAddObservationBinding
import com.example.hikedatabaseapp.dat.Observation
import java.text.SimpleDateFormat
import java.util.*

class AddObservationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddObservationBinding
    private lateinit var viewModel: ObservationViewModel
    private var hikeId: Long = 0
    private var editMode = false
    private var observationId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ObservationViewModel::class.java]

        // Get hike ID from intent
        hikeId = intent.getLongExtra("HIKE_ID", 0)

        // Check if we're in edit mode
        observationId = intent.getLongExtra("OBSERVATION_ID", 0)
        editMode = observationId != 0L

        setupUI()
        setupObservers()

        // Set default time to current time
        if (!editMode) {
            val currentTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            binding.etTimeOfObservation.setText(currentTime)
        } else {
            loadObservationData()
        }
    }

    private fun setupUI() {
        // Set up time picker
        binding.etTimeOfObservation.setOnClickListener {
            showDateTimePicker()
        }

        // Set up save button
        binding.btnSave.setOnClickListener {
            saveObservation()
        }

        // Set up cancel button
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Observation saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.observation.observe(this) { observation ->
            if (observation != null) {
                populateFields(observation)
            }
        }
    }

    private fun loadObservationData() {
        viewModel.loadObservation(observationId)
    }

    private fun populateFields(observation: Observation) {
        binding.etObservation.setText(observation.observation)
        binding.etTimeOfObservation.setText(observation.timeOfObservation)
        binding.etAdditionalComments.setText(observation.additionalComments)
    }

    private fun showDateTimePicker() {
        val currentDateTime = Calendar.getInstance()

        // Try to parse existing time if available
        val existingTime = binding.etTimeOfObservation.text.toString()
        if (existingTime.isNotEmpty()) {
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                val date = sdf.parse(existingTime)
                if (date != null) {
                    currentDateTime.time = date
                }
            } catch (e: Exception) {
                // Use current time if parsing fails
            }
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        val selectedDateTime = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, hourOfDay, minute)
                        }
                        val formattedDateTime = SimpleDateFormat(
                            "dd/MM/yyyy HH:mm",
                            Locale.getDefault()
                        ).format(selectedDateTime.time)
                        binding.etTimeOfObservation.setText(formattedDateTime)
                    },
                    currentDateTime.get(Calendar.HOUR_OF_DAY),
                    currentDateTime.get(Calendar.MINUTE),
                    DateFormat.is24HourFormat(this)
                ).show()
            },
            currentDateTime.get(Calendar.YEAR),
            currentDateTime.get(Calendar.MONTH),
            currentDateTime.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveObservation() {
        val observationText = binding.etObservation.text.toString().trim()
        val timeOfObservation = binding.etTimeOfObservation.text.toString().trim()
        val additionalComments = binding.etAdditionalComments.text.toString().trim()

        // Validate required fields
        if (observationText.isEmpty()) {
            binding.tilObservation.error = "Please enter an observation"
            return
        }

        if (timeOfObservation.isEmpty()) {
            binding.tilTimeOfObservation.error = "Please select a time"
            return
        }

        val observation = Observation(
            id = if (editMode) observationId else 0,
            hikeId = hikeId,
            observation = observationText,
            timeOfObservation = timeOfObservation,
            additionalComments = additionalComments
        )

        if (editMode) {
            viewModel.updateObservation(observation)
        } else {
            viewModel.saveObservation(observation)
        }
    }
}