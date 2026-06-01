package com.example.m_hikeappilcation

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.m_hikeappilcation.databinding.ActivityEditHikeBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.io.IOException
import java.lang.StringBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.toString


class EditHike : AppCompatActivity() {

    lateinit var binding: ActivityEditHikeBinding
    private lateinit var dbHelper: HikesDbHelper
    private var hikeId: Int = -1


    private val REQUEST_CODE = 100
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient

    private var name: String = ""
    private var latitude: String = ""
    private var longtitude: String = ""
    private var address: String = ""
    private var city: String = ""
    private var country: String = ""
    private var date: String = ""
    private var startTime: String = ""
    private var length: String = ""
    private var desc: String = ""
    private var selectedDuration: String = ""
    private var parking: String = ""
    private var difficulty: String = ""
    private val duration = listOf(
        "Short (1-2 hours)",
        "Medium (3-5 hours)",
        "Long (6-8 hours)",
        "Full Day (9+ hours)",
        "Multi-Day (2+ days)"
    )

    private var errorMsg: Boolean = false





    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)



        binding = ActivityEditHikeBinding.inflate(layoutInflater)
        setContentView(binding.root)


        dbHelper = HikesDbHelper(this)

        hikeId = intent.getIntExtra("HikeID", -1)



        binding.txtLatitude.visibility = View.GONE
        binding.txtLongitude.visibility = View.GONE


        if (hikeId != -1) {
            val hike = dbHelper.getHikeByID(hikeId)
            Log.e("****HikeDetail***", "Hike: $hike")
            if (hike != null) {
                hikeDetail(hike)

                Log.e("***HikeDetail", "Hike Details: $hike")
                Log.e("***HikeDetail", "Hike Details: ${hike.name}")
            } else {
                Log.e("HikeDetail", "No hike found for ID: $hikeId")
            }
        }



        //Date of Hike
        val calendar = Calendar.getInstance()
        binding.editDoH.setOnClickListener{

            val datePickerDialog = DatePickerDialog(this,{
                    _, y, m, d ->
                val cal = Calendar.getInstance()
                cal.set(y,m,d)

                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val selectedDate = dateFormat.format(cal.time)


                if (isFutureDateValid(selectedDate)) {

                    binding.editDoH.setText(selectedDate)
                    errorMsg =false
                } else {
                    binding.editDoH.error ="Date must be in the future"
                    Toast.makeText(this, "Date must be in the future", Toast.LENGTH_SHORT).show()
                    errorMsg = true
                }


            },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )//datePickerDialog

            datePickerDialog.show()
        }//datePickerListener


        //Time of Hike  ==> Time Picker
        val timeCalendar  = Calendar.getInstance()
        binding.editTime.setOnClickListener{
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

                binding.editTime.setText(selectedTime)



            },
                timeCalendar.get(Calendar.HOUR_OF_DAY),
                timeCalendar.get(Calendar.MINUTE),
                false //12 hour
            )

            timePickerDialog.show()
        }


        // Adding Spinner items
        val arrayAdapter = ArrayAdapter(this,android.R.layout.simple_spinner_item,duration) // spinner view
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) // dropdown view
        binding.spnDuration.prompt = "Select Estimated Duration"
        binding.spnDuration.adapter =arrayAdapter
        binding.spnDuration.onItemSelectedListener= object:AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {


                selectedDuration = duration[position]

            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                //do nothing
            }

        }


        // Location
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        binding.btnLocation.setOnClickListener @androidx.annotation.RequiresPermission(allOf = [android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION]) {
            getLastLocation()
        }


        binding.btnUpdate.setOnClickListener {

            name = binding.editHikeName.text.toString()

            if (name.isEmpty()){
                binding.editHikeName.error = "Please fill the Hike Name!"
                errorMsg =true
            }

            latitude = binding.txtLatitude.text.toString()
            longtitude = binding.txtLongitude.text.toString()
            address = binding.txtAddress.text.toString()
            if (address.isEmpty()){
                binding.txtAddress.error = "Please Click Get Location!"
                errorMsg =true
            }
            city = binding.txtCity.text.toString()
            if (city.isEmpty()){
                binding.txtCity.error = "Please Click Get Location!"
                errorMsg =true
            }
            country = binding.txtCountry.text.toString()
            if (country.isEmpty()){
                binding.txtCountry.error = "Please Click Get Location!"
                errorMsg =true
            }

            date = binding.editDoH.text.toString()

            if (date.isEmpty()){
                binding.editDoH.error = "Please fill Date of Hike!"
                errorMsg =true
            }

            startTime = binding.editTime.text.toString()

            if (startTime.isEmpty()){
                binding.editTime.error = "Please fill Date of Hike!"
                errorMsg =true
            }


            var parkingID = binding.rdoParking.checkedRadioButtonId // calling Id of the checked item

            if(parkingID!= -1) {
                val rdoBtn =
                    findViewById<RadioButton>(parkingID) //getting radio button of the checked item using ID

                parking = rdoBtn.text.toString() // getting text of the radio button

            }else{
                Toast.makeText(this, "Please select Parking Availability", Toast.LENGTH_SHORT).show()
                errorMsg =true
            }

            //Length

            length = binding.editLength.text.toString()

            if (length.isEmpty()){
                binding.editLength.error = "Please fill Length of Hike!"
                errorMsg =true
            }

            if (selectedDuration.isEmpty()) {
                Toast.makeText(this, "Please select a duration", Toast.LENGTH_SHORT).show()
                errorMsg = true
            }


            // Level of Difficulty => Radio
            var selectedID = binding.rdoDifficulty.checkedRadioButtonId // calling Id of the checked item

            if(selectedID!= -1) {
                val rdoBtn =
                    findViewById<RadioButton>(selectedID) //getting radio button of the checked item using ID

                difficulty = rdoBtn.text.toString() // getting text of the radio button

            }else{
                Toast.makeText(this, "Please select Difficulty Level", Toast.LENGTH_SHORT).show()
                errorMsg =true
            }

            desc = binding.editTxtDesc.text.toString()


            if (!errorMsg) {

                val stringBuilder = StringBuilder()
                stringBuilder.append("Hike Information:\n")
                    .append("Name: $name \n")
                    .append("Location: $address, $city, $country  \n")
                    .append("Date of Hike: $date \n")
                    .append("Start Time: $startTime \n")
                    .append("Estimated Duration: $selectedDuration \n")
                    .append("Parking Availability: $parking \n")
                    .append("Length: $length \n")
                    .append("Level of Difficulty: $difficulty \n")
                    .append("Description: $desc \n")

                val updatedHike = HikesClass(hikeId,name,latitude,longtitude,address,city,country,date,startTime,selectedDuration,parking,length.toInt(), difficulty,desc)

                val alertDialog = AlertDialog.Builder(this)
                alertDialog.setTitle("Entry Confirmation").setMessage(stringBuilder.toString())
                    .setCancelable(false) // can only cancel by clicking yes/no
                    .setPositiveButton("Yes") { dialog, _ ->

                        val result = dbHelper.editHikes(updatedHike)

                        if(result ==0){
                            Toast.makeText(this,"Updating Error!",Toast.LENGTH_LONG).show()
                        }else{
                            Toast.makeText(this,"Updated Hike!",Toast.LENGTH_LONG).show()
                        }
                        dialog.dismiss()

                        intent = Intent(this, MainActivity::class.java)
                        startActivity(intent)
                        finish()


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

    private fun hikeDetail(hike: HikesClass) {
        binding.editHikeName.setText(hike.name ?: "")
        binding.txtOldLocation.text = "${hike.address ?: ""}, ${hike.city ?: ""}, ${hike.country ?: ""}"
        binding.editDoH.setText(hike.dateOfHike ?: "")
        binding.editTime.setText(hike.startTime ?: "")
        binding.editLength.setText(hike.length.toString())
        binding.editTxtDesc.setText(hike.desc ?: "")

        // Set parking radio buttons
        if (hike.parkingAvailability == "Yes") {
            binding.rdoYes.isChecked = true
        } else if (hike.parkingAvailability == "No") {
            binding.rdoNo.isChecked = true
        }

        // Set difficulty radio buttons
        when (hike.lvlOfDifficulty) {
            "High" -> binding.rdoHigh.isChecked = true
            "Medium" -> binding.rdoMedium.isChecked = true
            "Low" -> binding.rdoLow.isChecked = true
        }

        // Set duration spinner (assuming you have an ArrayAdapter set up with values like "1 hour", "2 hours", etc.)
        val durationAdapter = binding.spnDuration.adapter as? ArrayAdapter<String>
        durationAdapter?.let {
            val position = it.getPosition(hike.estimatedDuration)
            if (position >= 0) {
                binding.spnDuration.setSelection(position)
            }
        }
    }


    private fun isFutureDateValid(dateString: String): Boolean {
        return try {
            val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
            val selectedDate = LocalDate.parse(dateString, formatter)
            val today = LocalDate.now()
            selectedDate.isAfter(today)
        } catch (e: Exception) {
            false // Invalid format or unparseable date
        }
    }


    @SuppressLint("SetTextI18n")
    private fun getLastLocation() {
        if (ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            Log.d("Location***", "***Location 1 ***")
            fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->

                if (location == null) {
                    Log.d("Location***", "***Location is NULL - No cached location***")
                    Toast.makeText(
                        this,
                        "No location available. Please turn on GPS and try again.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    try {
                        Log.d("Location***", "***Location 2***")
                        Log.d(
                            "Location***",
                            "***Location***" + location.latitude + "..." + location.longitude
                        )
                        // ... rest of your code
                        location.let {
                            try {
                                Log.d("Location***", "***Location 2***")
                                Log.d(
                                    "Location***",
                                    "***Location***" + it.latitude + "..." + it.longitude
                                )
                                val geocoder = Geocoder(this, Locale.getDefault())
                                val addresses: List<Address>? =
                                    geocoder.getFromLocation(it.latitude, it.longitude, 1)
                                val address = addresses?.get(0)
                                binding.txtLatitude.text = "Lattitude: ${address!!.latitude}"
                                binding.txtLongitude.text = "Longitude: ${address.longitude}"
                                binding.txtAddress.text = "Address: ${address.getAddressLine(0)}"
                                binding.txtCity.text = "City: ${address.locality}"
                                binding.txtCountry.text = "Country: ${address.countryName}"
                            } catch (e: IOException) {
                                e.printStackTrace()
                            }
                        }
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                }
            }.addOnFailureListener { exception ->
                Log.d("Location***", "***Failed to get location: ${exception.message}***")
                Toast.makeText(this, "Failed to get location: ${exception.message}", Toast.LENGTH_LONG).show()
            }
        } else {
            askPermission()
        }
    }


    private fun askPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
            REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("Location***", "Last Location")
                getLastLocation()
            } else {
                Toast.makeText(this, "Please provide the required permission", Toast.LENGTH_LONG)
                    .show()
            }
        }
    }



}

