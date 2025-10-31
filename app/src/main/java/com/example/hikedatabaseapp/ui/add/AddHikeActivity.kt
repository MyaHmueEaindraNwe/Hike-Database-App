package com.example.hikedatabaseapp.ui.add

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.hikedatabaseapp.R
import com.example.hikedatabaseapp.dat.Hike
import com.example.hikedatabaseapp.databinding.ActivityAddHikeBinding
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class AddHikeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddHikeBinding
    private lateinit var viewModel: AddHikeViewModel
    private var photoUri: Uri? = null
    private var currentLocation: Location? = null
    private var editMode = false
    private var hikeId: Long = 0

    private var currentPhotoPath: String = ""

    private val PHOTO_URI_KEY = "photo_uri"
    private val PHOTO_PATH_KEY = "current_photo_path"

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(PHOTO_URI_KEY, photoUri)
        outState.putString(PHOTO_PATH_KEY, currentPhotoPath)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AddHikeViewModel::class.java]

        hikeId = intent.getLongExtra("HIKE_ID", 0)
        editMode = hikeId != 0L

        if (savedInstanceState != null) {
            photoUri = savedInstanceState.getParcelable(PHOTO_URI_KEY)
            currentPhotoPath = savedInstanceState.getString(PHOTO_PATH_KEY, "")
        }

        setupUI()
        setupObservers()
        requestLocationPermission()
        requestCameraPermission()

        if (editMode) loadHikeData()
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }
    }


    private fun setupUI() {
        // Date picker
        binding.etDate.setOnClickListener { showDatePicker() }

        // Location icon click
        binding.tilLocation.setEndIconOnClickListener { getCurrentLocation() }

        // Take photo
        binding.btnTakePhoto.setOnClickListener { launchPhotoChooser() }

        // Save
        binding.btnSave.setOnClickListener { saveHike() }

        // Cancel
        binding.btnCancel.setOnClickListener { finish() }

        // Difficulty spinner
        val difficulties = arrayOf("Easy", "Medium", "Hard")
        val difficultyAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, difficulties)
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDifficulty.adapter = difficultyAdapter

        // Trail type spinner
        val trailTypes = arrayOf("Loop", "Out and Back", "Point to Point")
        val trailTypeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, trailTypes)
        trailTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTrailType.adapter = trailTypeAdapter
    }

    private fun launchPhotoChooser() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        val photoFile = try { createImageFile() } catch (_: IOException) { null }

        if (photoFile != null) {
            photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                photoFile
            )
            cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
            cameraIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            cameraIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryIntent.type = "image/*"

        val chooser = Intent.createChooser(galleryIntent, "Select Photo")
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntent))

        startActivityForResult(chooser, REQUEST_IMAGE_CHOOSER)
    }


    private fun setupObservers() {
        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Hike saved successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.hike.observe(this) { hike ->
            if (hike != null) populateFields(hike)
        }
    }

    private fun loadHikeData() {
        viewModel.loadHike(hikeId)
    }

    private fun populateFields(hike: Hike) {
        binding.etHikeName.setText(hike.name)
        binding.etLocation.setText(hike.location)
        binding.etDate.setText(hike.date)
        binding.etLength.setText(hike.length.toString())
        binding.etDescription.setText(hike.description)
        binding.etElevation.setText(hike.elevation.toString())
        binding.etEstimatedTime.setText(hike.estimatedTime.toString())

        binding.switchParking.isChecked = hike.parkingAvailable

        when (hike.weather) {
            "Sunny" -> binding.rgWeather.check(R.id.rbSunny)
            "Cloudy" -> binding.rgWeather.check(R.id.rbCloudy)
            "Rainy" -> binding.rgWeather.check(R.id.rbRainy)
        }

        (binding.spinnerDifficulty.adapter as ArrayAdapter<String>)
            .getPosition(hike.difficulty).let {
                binding.spinnerDifficulty.setSelection(it)
            }

        (binding.spinnerTrailType.adapter as ArrayAdapter<String>)
            .getPosition(hike.trailType).let {
                binding.spinnerTrailType.setSelection(it)
            }

        binding.ratingBar.rating = hike.rating

        if (hike.photoPath.isNotEmpty()) {
            Glide.with(this)
                .load(hike.photoPath)
                .placeholder(R.drawable.image_placeholder)
                .into(binding.ivPhoto)
        }

        if (hike.latitude != 0.0 && hike.longitude != 0.0) {
            currentLocation = Location("").apply {
                latitude = hike.latitude
                longitude = hike.longitude
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(
            this,
            { _, y, m, d -> binding.etDate.setText("$d/${m + 1}/$y") },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
        datePickerDialog.show()
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    @SuppressLint("MissingPermission") // we check permission manually
    private fun getCurrentLocation() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    currentLocation = location

                    // Get address from location
                    val geocoder = Geocoder(this, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        binding.etLocation.setText(addresses[0].getAddressLine(0))
                    }
                } else {
                    Toast.makeText(this, "Could not get current location", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            // Request permission if not granted
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }


    private fun dispatchTakePictureIntent() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.resolveActivity(packageManager)?.let {
            val photoFile = try {
                createImageFile()
            } catch (ex: IOException) {
                Toast.makeText(this, "Error creating image file", Toast.LENGTH_SHORT).show()
                null
            }

            photoFile?.let {
                photoUri = FileProvider.getUriForFile(
                    this,
                    "${packageName}.fileprovider",
                    it
                )

                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
                intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

                try {
                    startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
                } catch (e: ActivityNotFoundException) {
                    Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show()
                }
            }
        } ?: run {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show()
        }
    }


    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir).apply {
            currentPhotoPath = absolutePath // <--- This stores the path
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && requestCode == REQUEST_IMAGE_CHOOSER) {
            val isCamera = data == null || data.data == null

            if (isCamera) {
                photoUri?.let {
                    binding.ivPhoto.setImageURI(it)
                    // For camera photos, currentPhotoPath is already set in createImageFile()
                }
            } else {
                photoUri = data?.data
                binding.ivPhoto.setImageURI(photoUri)
                photoUri?.let { uri ->
                    val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

                    try {
                        contentResolver.takePersistableUriPermission(uri, takeFlags)
                        // Store the URI string in currentPhotoPath for gallery photos
                        currentPhotoPath = uri.toString()
                    } catch (e: SecurityException) {
                        currentPhotoPath = uri.toString()
                        Toast.makeText(this, "Photo access may be temporary.", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }


    private fun saveHike() {
        val name = binding.etHikeName.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val parking = binding.switchParking.isChecked
        val lengthText = binding.etLength.text.toString().trim()

        if (name.isEmpty()) {
            binding.tilHikeName.error = "Please enter a hike name"
            return
        }

        if (location.isEmpty()) {
            binding.tilLocation.error = "Please enter a location"
            return
        }

        if (date.isEmpty()) {
            binding.tilDate.error = "Please select a date"
            return
        }

        if (lengthText.isEmpty()) {
            binding.tilLength.error = "Please enter the hike length"
            return
        }


        val hike = Hike(
            id = if (editMode) hikeId else 0,
            name = name,
            location = location,
            date = date,
            parkingAvailable = parking,
            length = lengthText.toFloatOrNull() ?: 0f,
            difficulty = binding.spinnerDifficulty.selectedItem.toString(),
            description = binding.etDescription.text.toString().trim(),
            weather = when (binding.rgWeather.checkedRadioButtonId) {
                R.id.rbSunny -> "Sunny"
                R.id.rbCloudy -> "Cloudy"
                R.id.rbRainy -> "Rainy"
                else -> ""
            },
            photoPath = if (currentPhotoPath.isNotEmpty()) currentPhotoPath else photoUri?.toString() ?: "",
            latitude = currentLocation?.latitude ?: 0.0,
            longitude = currentLocation?.longitude ?: 0.0,
            elevation = binding.etElevation.text.toString().toFloatOrNull() ?: 0f,
            estimatedTime = binding.etEstimatedTime.text.toString().toIntOrNull() ?: 0,
            trailType = binding.spinnerTrailType.selectedItem.toString(),
            rating = binding.ratingBar.rating
        )

        if (editMode) viewModel.updateHike(hike) else viewModel.saveHike(hike)
    }

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
        private const val REQUEST_IMAGE_CAPTURE = 1
        private const val CAMERA_PERMISSION_REQUEST_CODE = 101

        private const val REQUEST_IMAGE_CHOOSER = 3

    }
}
