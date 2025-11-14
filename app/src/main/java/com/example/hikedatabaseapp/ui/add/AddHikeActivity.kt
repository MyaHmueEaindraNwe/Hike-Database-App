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
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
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

    // photoUri is used for currently selected image (camera or gallery)
    private var photoUri: Uri? = null

    // Keep a stable string to save to DB: for camera we save file path, for gallery we save content:// uri string
    private var currentPhotoPath: String = ""

    private var currentLocation: Location? = null
    private var editMode = false
    private var hikeId: Long = 0

    private val PHOTO_URI_KEY = "photo_uri"
    private val PHOTO_PATH_KEY = "current_photo_path"

    // Launcher for chooser (camera + gallery). We create a chooser Intent and launch it via this.
    private val chooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) return@registerForActivityResult

        val data = result.data

        // If data is null -> likely camera (we already prepared photoUri and file)
        val isCamera = data == null || data.data == null

        if (isCamera) {
            // camera: photoUri was set when creating file; currentPhotoPath already set in createImageFile()
            photoUri?.let {
                // Show preview using the content Uri from FileProvider
                binding.ivPhoto.setImageURI(it)
            }
        } else {
            // gallery: retrieve uri
            val uri = data.data
            if (uri != null) {
                photoUri = uri
                binding.ivPhoto.setImageURI(uri)

                // Try to persist permission so the app can read this URI later (across restarts)
                try {
                    val takeFlags = (data.flags
                            and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION))
                    contentResolver.takePersistableUriPermission(uri, takeFlags)
                } catch (e: SecurityException) {
                    // permission may be temporary on some devices/providers
                    // that's OK — we'll still save the URI string; but persistent permission is preferred
                }

                // Store the content URI string as the photo path for the DB
                currentPhotoPath = uri.toString()
            }
        }
    }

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
            // If we have a photoUri restored, show it
            photoUri?.let { binding.ivPhoto.setImageURI(it) }
        }

        setupUI()
        setupObservers()
        requestLocationPermission()
        requestCameraPermission()

        if (editMode) loadHikeData()
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun setupUI() {
        binding.etDate.setOnClickListener { showDatePicker() }
        binding.tilLocation.setEndIconOnClickListener { getCurrentLocation() }
        binding.btnTakePhoto.setOnClickListener { launchPhotoChooser() }

        binding.btnSave.setOnClickListener { showConfirmationDialog() }
        binding.btnCancel.setOnClickListener { finish() }

        val difficulties = arrayOf("Easy", "Medium", "Hard")
        val difficultyAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, difficulties)
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDifficulty.adapter = difficultyAdapter

        val trailTypes = arrayOf("Loop", "Out and Back", "Point to Point")
        val trailTypeAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, trailTypes)
        trailTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTrailType.adapter = trailTypeAdapter
    }

    private fun launchPhotoChooser() {

        // CAMERA
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        var photoFile: File? = null

        try {
            photoFile = createImageFile()
        } catch (e: IOException) {}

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

        // GALLERY (NO FILE PICKER)
        val galleryIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryIntent.type = "image/*"

        // CHOOSER
        val chooser = Intent.createChooser(galleryIntent, "Select Photo")
        chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(cameraIntent))

        chooserLauncher.launch(chooser)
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

        binding.spinnerDifficulty.setSelection(
            (binding.spinnerDifficulty.adapter as ArrayAdapter<String>).getPosition(hike.difficulty)
        )

        binding.spinnerTrailType.setSelection(
            (binding.spinnerTrailType.adapter as ArrayAdapter<String>).getPosition(hike.trailType)
        )

        binding.ratingBar.rating = hike.rating

        // Load photo with Glide. Also prepare photoUri/currentPhotoPath so editing preserves it.
        if (hike.photoPath.isNotEmpty()) {
            Glide.with(this)
                .load(hike.photoPath)
                .placeholder(R.drawable.image_placeholder)
                .into(binding.ivPhoto)

            // Prepare internal state so saveHike() doesn't overwrite photoPath with empty value
            currentPhotoPath = hike.photoPath

            // Also set photoUri if possible (useful if user wants to retake or reuse)
            try {
                photoUri = when {
                    hike.photoPath.startsWith("content://") || hike.photoPath.startsWith("file://") ->
                        Uri.parse(hike.photoPath)
                    hike.photoPath.startsWith("/") -> Uri.fromFile(File(hike.photoPath))
                    else -> Uri.parse(hike.photoPath)
                }
            } catch (e: Exception) {
                photoUri = null
            }
        } else {
            binding.ivPhoto.setImageResource(R.drawable.image_placeholder)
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
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    @SuppressLint("MissingPermission")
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

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir).apply {
            // store absolute path for camera photos
            currentPhotoPath = absolutePath
        }
    }

    // ------------------------------------------
    //     CONFIRMATION DIALOG BEFORE SAVING
    // ------------------------------------------
    private fun showConfirmationDialog() {
        val name = binding.etHikeName.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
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

        val message = """
            Name: $name
            Location: $location
            Date: $date
            Parking: ${if (binding.switchParking.isChecked) "Yes" else "No"}
            Length: $lengthText km
            Difficulty: ${binding.spinnerDifficulty.selectedItem}
            Trail Type: ${binding.spinnerTrailType.selectedItem}
            Weather: ${
            when (binding.rgWeather.checkedRadioButtonId) {
                R.id.rbSunny -> "Sunny"
                R.id.rbCloudy -> "Cloudy"
                R.id.rbRainy -> "Rainy"
                else -> ""
            }
        }
            Elevation: ${binding.etElevation.text}
            Time: ${binding.etEstimatedTime.text}
            Description: ${binding.etDescription.text}
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Confirm Hike Details")
            .setMessage(message)
            .setPositiveButton("Confirm") { _, _ -> saveHike() }
            .setNegativeButton("Edit") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun saveHike() {
        val name = binding.etHikeName.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val parking = binding.switchParking.isChecked
        val lengthText = binding.etLength.text.toString().trim()

        // If user selected gallery and currentPhotoPath contains content:// URI string, we save it.
        // If user used camera and currentPhotoPath contains file absolute path (set in createImageFile), we save it.
        // If both are empty, photoPath will be empty string.
        val photoForDb = currentPhotoPath.ifEmpty { photoUri?.toString() ?: "" }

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
            photoPath = photoForDb,
            latitude = currentLocation?.latitude ?: 0.0,
            longitude = currentLocation?.longitude ?: 0.0,
            elevation = binding.etElevation.text.toString().toFloatOrNull() ?: 0f,
            estimatedTime = binding.etEstimatedTime.text.toString().toIntOrNull() ?: 0,
            trailType = binding.spinnerTrailType.selectedItem.toString(),
            rating = binding.ratingBar.rating
        )

        if (editMode) viewModel.updateHike(hike)
        else viewModel.saveHike(hike)
    }

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 100
        private const val CAMERA_PERMISSION_REQUEST_CODE = 101
    }
}
