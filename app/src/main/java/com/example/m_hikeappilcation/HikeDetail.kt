package com.example.m_hikeappilcation

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.m_hikeappilcation.databinding.ActivityHikeDetailBinding

class HikeDetail : AppCompatActivity() {
    private lateinit var binding: ActivityHikeDetailBinding
    private lateinit var dbHelper: HikesDbHelper
    private var hikeId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHikeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = HikesDbHelper(this)

        hikeId = intent.getIntExtra("hike_id", -1)
        Log.e("***HikeDetail", "Hike ID: $hikeId")
        if (hikeId != -1) {
            val hike = dbHelper.getHikeByID(hikeId)
            if (hike != null) {
                hikeDetail(hike)
            } else {
                Log.e("HikeDetail", "No hike found for ID: $hikeId")
                Toast.makeText(this, "Hike not found in database", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            Log.e("HikeDetail", "Invalid hikeId received: -1")
            Toast.makeText(this, "Invalid hike ID", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Edit button listener - inside onCreate scope
        binding.btnHikeEdit.setOnClickListener {
            val intent = Intent(this, EditHike::class.java)
            intent.putExtra("HikeID", hikeId)
            startActivity(intent)
            // No finish() to keep detail view open after edit
        }

        // Delete button listener - inside onCreate scope
        binding.btnHikeDelete.setOnClickListener {
            deleteAction(hikeId)
        }


        Log.e("***HikeDetail", "Hike ID: $hikeId")
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_hike -> {
                    // Already on hike detail → do nothing or refresh
                    true
                }
                R.id.nav_observation -> {
                    val intent = Intent(this, ShowObservation::class.java)
                    Log.e("***HikeDetail", "Hike ID: $hikeId")
                    intent.putExtra("HikeID", hikeId)
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }

        // Optional: Highlight current item
        binding.bottomNavigation.selectedItemId = R.id.nav_hike
    }

    @SuppressLint("SetTextI18n")
    private fun hikeDetail(hike: HikesClass) {
        binding.txtHikeName.text = hike.name ?: "Unknown"
        binding.txtLocation.text = "${hike.address ?: ""}, ${hike.city ?: ""}, ${hike.country ?: ""}".trim()
        binding.txtDate.text = hike.dateOfHike ?: ""
        binding.txtTime.text = hike.startTime ?: ""
        binding.txtDuration.text = hike.estimatedDuration ?: ""
        binding.txtParking.text = hike.parkingAvailability ?: ""
        binding.txtDifficulty.text = hike.lvlOfDifficulty ?: ""
        binding.txtLength.text = (hike.length ?: 0).toString()
        binding.txtDesc.text = hike.desc ?: ""
    }

    private fun deleteAction(hikeID: Int) {
        val alertDialog = AlertDialog.Builder(this)
            .setTitle("Delete Hike")  // Fixed title and message typos
            .setMessage("Are you sure you want to delete this hike?")
            .setCancelable(false)
            .setPositiveButton("YES") { _, _ ->  // Proper lambda syntax
                val result = dbHelper.deleteHike(hikeID)
                if (result == 0) {
                    Toast.makeText(this, "Delete Error!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Hike Deleted!", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}
