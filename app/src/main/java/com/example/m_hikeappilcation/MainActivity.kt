package com.example.m_hikeappilcation

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.m_hikeappilcation.databinding.ActivityHikeDetailBinding
import com.example.m_hikeappilcation.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding:ActivityMainBinding
    private lateinit var dbHelper: HikesDbHelper
    @SuppressLint("UnsafeIntentLaunch")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dbHelper = HikesDbHelper(this)
        updateHikeRecView(dbHelper.getAllHikes())

        binding.btnFloatHikeEntry.setOnClickListener{
            intent = Intent(this,HikesEntry::class.java)
            startActivity(intent)
        }
    }


    private fun updateHikeRecView(updateHikeList: List<HikesClass>) {
        if (updateHikeList.isEmpty()) {
            binding.txtErrorMsg.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.INVISIBLE
        } else {
            binding.txtErrorMsg.visibility = View.INVISIBLE
            binding.recyclerView.visibility = View.VISIBLE

            val adapter = HikesAdapter(updateHikeList) { hike ->
                val intent = Intent(this, HikeDetail::class.java)
                intent.putExtra("hike_id", hike.id)
                startActivity(intent)
            }
            adapter.notifyDataSetChanged()
            binding.recyclerView.layoutManager = LinearLayoutManager(this)
            binding.recyclerView.adapter = adapter
        }
    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.top_menu, menu)

        val searchHikeItem = menu?.findItem(R.id.itemSearchHikes)
        val searchHikeView = searchHikeItem?.actionView as SearchView

        searchHikeView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                searchingHikes(newText.orEmpty())
                return true
            }
        })

        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        val result = when (item.itemId) {
            R.id.itemResetHikes -> {
                var alertDialog = AlertDialog.Builder(this)
                alertDialog.setTitle("Reset Hikes")
                    .setMessage("Are you sure you want to reset it?")
                    .setCancelable(false)
                    .setPositiveButton("YES") { dialog, _ ->

                        val result = dbHelper.resetHikes()

                        if (result == 0) {
                            Toast.makeText(this, "Reset Error!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this, "Reset All Hikes!", Toast.LENGTH_LONG).show()
                        }
                        intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()

                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .create()
                    .show()
                true
            }

            R.id.itemSetting -> {
                Toast.makeText(this, "Setting Item", Toast.LENGTH_LONG).show()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
        return result
    }


    private fun searchingHikes(query: String) {
        val searchList = if (query.isBlank()) {
            dbHelper.getAllHikes()
        } else {
            dbHelper.searchHikesByName(query)
        }
        updateHikeRecView(searchList)
    }

    override fun onResume() {
        super.onResume()
        updateHikeRecView(dbHelper.getAllHikes())
    }





}