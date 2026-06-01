package com.example.m_hikeappilcation

import android.app.TimePickerDialog
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.m_hikeappilcation.databinding.ActivityObservationEntryBinding
import java.lang.StringBuilder
import java.util.Locale



class ObservationEntry : AppCompatActivity() {

    private lateinit var binding: ActivityObservationEntryBinding

    lateinit var dbHelper: HikesDbHelper
    private val type = listOf(
        "Select Observation Type",
        "Sightings of animals",
        "Types of vegetation",
        "Weather conditions",
        "Conditions of the trails",
    )

    private var selectedType: String = ""
    private var observation: String = ""
    private var comments: String = ""

    private var time: String = ""
    private var hikeId: Int = -1

    private var errorMsg: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityObservationEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = HikesDbHelper(this)

        hikeId = intent.getIntExtra("Hike_ID", -1)

        //Time of Hike  ==> Time Picker
        val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Calendar.getInstance().time)
        binding.editTxtTime.setText(currentTime)

        val timeCalendar  = Calendar.getInstance()
        binding.editTxtTime.setOnClickListener{
            val timePickerDialog = TimePickerDialog(this,{
                //parameter
                    _,hr, min ->

                // formatting the Time
                val cal = Calendar.getInstance()
                cal.set(Calendar.HOUR_OF_DAY,hr)
                cal.set(Calendar.MINUTE,min)
                //hour, minute am/pm
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault()) //
                val selectedTime = timeFormat.format(cal.time)

                binding.editTxtTime.setText(selectedTime)



            },
                timeCalendar.get(Calendar.HOUR_OF_DAY),
                timeCalendar.get(Calendar.MINUTE),
                false //12 hour
            )

            timePickerDialog.show()
        }

        //spinner
        val arrayAdapter = ArrayAdapter(this,android.R.layout.simple_spinner_item,type) // spinner view
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) // dropdown view
        binding.spnObserveType.adapter =arrayAdapter
        binding.spnObserveType.onItemSelectedListener= object:AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                if (position !==0) {
                    selectedType = type[position]
                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                //do nothing
            }

        }

        binding.btnSave.setOnClickListener {
            observation = binding.editTxtObservation.text.toString()

            comments = binding.editTxtComments.text.toString()

            time = binding.editTxtTime.text.toString()

            if (observation.isEmpty()){
                binding.editTxtObservation.error = "Please Write Observation!!"
                errorMsg =true
            }

            if (selectedType.isEmpty()){
                Toast.makeText(this, "Please select time availability", Toast.LENGTH_SHORT).show()
                errorMsg =true
            }

            if (time.isEmpty()){
                binding.editTxtTime.error = "Please select Time"
                errorMsg =true
            }

            if (!errorMsg) {

                val stringBuilder = StringBuilder()
                stringBuilder.append("Observation Information:\n")
                    .append("Observation: $observation \n")
                    .append("Type: $selectedType \n")
                    .append("Time: $time \n")
                    .append("Comment: $comments \n")


                val observationObj = ObservationClass(0,observation,selectedType,time,comments,hikeId)

                val alertDialog = AlertDialog.Builder(this)
                alertDialog.setTitle("Entry Confirmation").setMessage(stringBuilder.toString())
                    .setCancelable(false) // can only cancel by clicking yes/no
                    .setPositiveButton("Yes") { dialog, _ ->

                        val result = dbHelper.saveObservation(observationObj)

                        if (result != (-1).toLong()) {
                            Toast.makeText(this, "Save Observation Record!", Toast.LENGTH_LONG).show()

                        } else {
                            Toast.makeText(this, "Save Observation Error!", Toast.LENGTH_LONG).show()
                        }

                        val intent = Intent(this, ShowObservation::class.java)
                        intent.putExtra("HikeID", hikeId)  // CRITICAL: Pass hikeId
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                        finish()
                        dialog.dismiss()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        Toast.makeText(this, "No clicked", Toast.LENGTH_LONG).show()
                        dialog.dismiss()
                    }
                val alert = alertDialog.create()
                alert.show()
            }

        }
    }
}

