package com.example.hikedatabaseapp.ui.search

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hikedatabaseapp.databinding.ActivitySearchHikeBinding
import com.example.hikedatabaseapp.ui.detail.HikeDetailActivity
import com.example.hikedatabaseapp.ui.list.HikeListAdapter
import java.text.SimpleDateFormat
import java.util.*

class SearchHikesActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchHikeBinding
    private lateinit var viewModel: SearchHikesViewModel
    private lateinit var adapter: HikeListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[SearchHikesViewModel::class.java]

        setupUI()
        setupObservers()
        setupRecyclerView()
    }

    private fun setupUI() {
        // Basic search with real-time updates
        binding.etSearchName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!binding.switchAdvancedSearch.isChecked) {
                    viewModel.searchHikesByName(s.toString())
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Basic search button
        binding.btnBasicSearch.setOnClickListener {
            val searchQuery = binding.etSearchName.text.toString().trim()
            if (searchQuery.isNotEmpty()) {
                viewModel.searchHikesByName(searchQuery)
            } else {
                Toast.makeText(this, "Please enter a search term", Toast.LENGTH_SHORT).show()
            }
        }

        // Advanced search toggle
        binding.switchAdvancedSearch.setOnCheckedChangeListener { _, isChecked ->
            binding.llAdvancedSearch.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (!isChecked) {
                // When switching back to basic search, perform basic search
                val searchQuery = binding.etSearchName.text.toString().trim()
                if (searchQuery.isNotEmpty()) {
                    viewModel.searchHikesByName(searchQuery)
                }
            }
        }

        // Advanced search button
        binding.btnAdvancedSearch.setOnClickListener {
            performAdvancedSearch()
        }

        // Date picker
        binding.etSearchDate.setOnClickListener {
            showDatePicker()
        }
    }

    private fun setupObservers() {
        viewModel.searchResults.observe(this) { hikes ->
            if (hikes.isEmpty()) {
                binding.recyclerViewSearchResults.visibility = View.GONE
                binding.tvNoResults.visibility = View.VISIBLE
            } else {
                binding.recyclerViewSearchResults.visibility = View.VISIBLE
                binding.tvNoResults.visibility = View.GONE
                adapter.submitList(hikes)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = HikeListAdapter { hike ->
            val intent = Intent(this, HikeDetailActivity::class.java)
            intent.putExtra("HIKE_ID", hike.id)
            startActivity(intent)
        }

        binding.recyclerViewSearchResults.adapter = adapter
        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(this)
    }

    private fun performAdvancedSearch() {
        val name = binding.etSearchName.text.toString().trim().takeIf { it.isNotEmpty() }
        val location = binding.etSearchLocation.text.toString().trim().takeIf { it.isNotEmpty() }
        val minLengthText = binding.etMinLength.text.toString().trim()
        val maxLengthText = binding.etMaxLength.text.toString().trim()
        val date = binding.etSearchDate.text.toString().trim().takeIf { it.isNotEmpty() }

        val minLength = if (minLengthText.isNotEmpty()) minLengthText.toFloatOrNull() else null
        val maxLength = if (maxLengthText.isNotEmpty()) maxLengthText.toFloatOrNull() else null

        viewModel.searchHikesAdvanced(name, location, minLength, maxLength, date)
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val selectedDate = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                binding.etSearchDate.setText(selectedDate)
            },
            year, month, day
        ).show()
    }
}