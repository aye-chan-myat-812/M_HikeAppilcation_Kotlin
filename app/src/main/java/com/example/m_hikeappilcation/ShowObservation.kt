package com.example.m_hikeappilcation

import android.app.TimePickerDialog
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.m_hikeappilcation.databinding.ActivityShowObservationBinding
import java.util.Locale

class ShowObservation : AppCompatActivity() {


    private lateinit var binding: ActivityShowObservationBinding
    private lateinit var dbHelper: HikesDbHelper
    private var selectedType:String =""
    private var hikeId: Int = -1
    private val observeType = listOf(
        "Select Observation Type",
        "Sightings of animals",
        "Types of vegetation",
        "Weather conditions",
        "Conditions of the trails",
    )

    private var errorMsg: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShowObservationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hikeId = intent.getIntExtra("HikeID", -1)

        binding.txtErrorMsg.visibility = View.INVISIBLE
        binding.recyclerView.visibility = View.VISIBLE
        dbHelper = HikesDbHelper(this)


        val observationList = dbHelper.getObservationByID(hikeId)

        if (observationList.isEmpty()) {
            binding.txtErrorMsg.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.INVISIBLE
        } else {
            Log.i("MH DB","***Observation list size: "+observationList.size)
            binding.txtErrorMsg.visibility = View.INVISIBLE
            binding.recyclerView.visibility = View.VISIBLE

            val adapter = ObservationAdapter(observationList,
                onEditClick = { observation ->
                    editAction(observation)
                },
                onDeleteClick = {observationID->
                    deleteAction(observationID)
                })

            adapter.notifyDataSetChanged()

            binding.recyclerView.layoutManager = LinearLayoutManager(this)

            binding.recyclerView.adapter = adapter
        }

        binding.btnObservationEntry.setOnClickListener{
            intent = Intent(this, ObservationEntry::class.java)
            intent.putExtra("Hike_ID", hikeId)
            startActivity(intent)
        }

    }

    private fun editAction(observationClass: ObservationClass) {
        val alertDialog = AlertDialog.Builder(this)
        val dialogLayout = LayoutInflater.from(this).inflate(R.layout.edit_observation_layout,null)
        alertDialog.setView(dialogLayout)



        val observation = dialogLayout.findViewById<EditText>(R.id.editTxtObservation)


        val type = dialogLayout.findViewById<Spinner>(R.id.spnObserveType)


        val time = dialogLayout.findViewById<EditText>(R.id.editTxtTime)
        val comments = dialogLayout.findViewById<EditText>(R.id.editTxtComments)

        val btnUpdate = dialogLayout.findViewById<Button>(R.id.btnUpdate)




        //Time of Hike  ==> Time Picker
        val timeCalendar  = Calendar.getInstance()
       time.setOnClickListener{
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

                time.setText(selectedTime)



            },
                timeCalendar.get(Calendar.HOUR_OF_DAY),
                timeCalendar.get(Calendar.MINUTE),
                false //12 hour
            )

            timePickerDialog.show()
        }



        //spinner
        val arrayAdapter = ArrayAdapter(this,android.R.layout.simple_spinner_item,observeType) // spinner view
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) // dropdown view
        type.adapter =arrayAdapter
        type.onItemSelectedListener= object:AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {

                if (position !==0) {
                    selectedType = observeType[position]
                }

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                //do nothing
            }

        }


        observation.setText(observationClass.observation)

        val typeAdapter = type.adapter as? ArrayAdapter<String>
        typeAdapter?.let {
            val position = it.getPosition(observationClass.observationType)
            if (position >= 0) {
                type.setSelection(position)
            }
        }

        time.setText(observationClass.time.toString())
        comments.setText(observationClass.comments.toString())


        btnUpdate.setOnClickListener{

            if (observation.text.isEmpty()){
                observation.error = "Please Write Observation!!"
                errorMsg = true
            }
           if(time.text.isEmpty()){
                time.error ="Please Select Time"
               errorMsg = true
            }
            if(selectedType.isEmpty()){
                Toast.makeText(this, "Please select Observation Type", Toast.LENGTH_SHORT).show()
                errorMsg = true
            }

            if(!errorMsg){
                val newObservation = ObservationClass(observationClass.id,
                    observation.text.toString(),
                    selectedType,
                    time.text.toString(),
                    comments.text.toString(),
                    hikeId
                )

                val result = dbHelper.editObservation(newObservation)
                if(result ==0){
                    Toast.makeText(this,"Updating Error!",Toast.LENGTH_LONG).show()
                }else{
                    Toast.makeText(this,"Updated Observation!",Toast.LENGTH_LONG).show()
                }
                intent = Intent(this, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }

        }
        val alert = alertDialog.create()
        alert.show()
    }

    private fun deleteAction(observationID:Int){

        var alertDialog =AlertDialog.Builder(this)
        alertDialog.setTitle("Delete Observation")
            .setMessage("Are you sure you want tot delete it?")
            .setCancelable(false)
            .setPositiveButton("YES"){
                    dialog,_ ->

                val result = dbHelper.deleteObservation(observationID)

                if(result ==0){
                    Toast.makeText(this,"Deletation Error!",Toast.LENGTH_LONG).show()
                }else{
                    Toast.makeText(this,"Deleted Observation!",Toast.LENGTH_LONG).show()
                }
                intent = Intent(this, ShowObservation::class.java)
                startActivity(intent)
                finish()

            }
            .setNegativeButton("No"){
                    dialog,_ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }//deleteAction


}