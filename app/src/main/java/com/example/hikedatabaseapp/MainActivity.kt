package com.example.hikedatabaseapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.hikedatabaseapp.databinding.ActivityMainBinding
import com.example.hikedatabaseapp.ui.add.AddHikeActivity
import com.example.hikedatabaseapp.ui.list.HikeListActivity
import com.example.hikedatabaseapp.ui.search.SearchHikesActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle system bars padding
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Navigate to AddHikeActivity
        // In your MainActivity.kt, replace the button click listeners with this:

        binding.btnAddHike.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            startActivity(intent)
        }

        // Navigate to HikeListActivity
        binding.btnListHike.setOnClickListener {
            val intent = Intent(this, HikeListActivity::class.java)
            startActivity(intent)
        }

        binding.btnSearchHikes.setOnClickListener {
            val intent = Intent(this, SearchHikesActivity::class.java)
            startActivity(intent)
        }
    }
}
