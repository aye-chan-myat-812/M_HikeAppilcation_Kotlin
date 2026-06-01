package com.example.m_hikeappilcation

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.sql.SQLException

class HikesDbHelper(context: Context) : SQLiteOpenHelper(context, "hikes.db", null, 1) {

    private val hikesTableName = "hikes"
    private val id = "id"
    private val name = "name"
    private val latitude = "latitude"
    private val longtitude = "longtitude"

    private val address = "address"
    private val city = "city"

    private val country = "country"


    private val dateOfHike = "date_of_hike"
    private val startTime = "start_time"
    private val estimatedDuration = "estimated_duration"
    private val parkingAvailability = "parking_availability"
    private val length = "length"
    private val lvlOfDifficulty = "level_of_difficulty"
    private val desc = "description"



    private val observationTableName = "observations"
    private val observation = "observation"
    private val observationType = "observation_type"
    private val time = "time_of_observation"
    private val comments = "additional_comments"
    private val hikeID = "hike_id"


    override fun onCreate(db: SQLiteDatabase?) {

        var sql = "create table $hikesTableName ($id integer primary key autoincrement," +
                "$name varchar(20)," +
                "$latitude real not null," +
                "$longtitude real not null," +
                "$address varchar(255)," +
                "$city varchar(100)," +
                "$country varchar(100)," +
                "$dateOfHike varchar(50)," +
                "$startTime varchar(50)," +
                "$estimatedDuration varchar(50)," +
                "$parkingAvailability varchar(10)," +
                "$length varchar(10)," +
                "$lvlOfDifficulty varchar(10)," +
                "$desc text" +
                ")"

        db?.execSQL(sql)

        sql = "create table $observationTableName ($id integer primary key autoincrement," +
                "$observation varchar(250)," +
                "$observationType varchar(30)," +
                "$time varchar(30)," +
                "$comments varchar(100)," +
                "$hikeID integer," +
                "foreign key ($hikeID) references $hikesTableName($id) on delete cascade" +
                ")"

        db?.execSQL(sql)



        Log.i("M-Hike DB", "*** Two Tables Created ***")


    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVer: Int, newVer: Int) {

        var sql = "drop table if exists $hikesTableName"
        db?.execSQL(sql)

        sql = "drop table if exists $observationTableName"
        db?.execSQL(sql)

        Log.i("M-Hike DB", "*** Two Table Upgraded!***")

        onCreate(db)


    }//onUpgrade


    fun saveHikes(hikes: HikesClass): Long {
        val db = this.writableDatabase

        val values = ContentValues()
        values.put(name,hikes.name)
        values.put(latitude, hikes.latitude)
        values.put(longtitude, hikes.longtitude)
        values.put(address, hikes.address)
        values.put(city, hikes.city)
        values.put(country, hikes.country)
        values.put(dateOfHike, hikes.dateOfHike)
        values.put(startTime, hikes.startTime)
        values.put(estimatedDuration, hikes.estimatedDuration)
        values.put(parkingAvailability, hikes.parkingAvailability)
        values.put(length, hikes.length)
        values.put(lvlOfDifficulty, hikes.lvlOfDifficulty)
        values.put(desc, hikes.desc)

        val result = db.insert(hikesTableName, null, values)
        Log.i("M-Hikes DB", "***Save result: $result ***")
        db.close()

        return result
    }

    fun getAllHikes(): List<HikesClass> {
        val hikesList = mutableListOf<HikesClass>()
        val db = this.readableDatabase
        val query = "select * from $hikesTableName"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val hikeID = cursor.getInt(cursor.getColumnIndexOrThrow(id))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(name))
                val latitude = cursor.getString(cursor.getColumnIndexOrThrow(latitude))
                val longtitude = cursor.getString(cursor.getColumnIndexOrThrow(longtitude))
                val address = cursor.getString(cursor.getColumnIndexOrThrow(address))
                val city = cursor.getString(cursor.getColumnIndexOrThrow(city))
                val country = cursor.getString(cursor.getColumnIndexOrThrow(country))
                val dateOfHike = cursor.getString(cursor.getColumnIndexOrThrow(dateOfHike))
                val startTime = cursor.getString(cursor.getColumnIndexOrThrow(startTime))
                val estimatedDuration = cursor.getString(cursor.getColumnIndexOrThrow(estimatedDuration))
                val parkingAvailability = cursor.getString(cursor.getColumnIndexOrThrow(parkingAvailability))
                val length = cursor.getString(cursor.getColumnIndexOrThrow(length))
                val lvlOfDifficulty = cursor.getString(cursor.getColumnIndexOrThrow(lvlOfDifficulty))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(desc))

                val hikesObj = HikesClass(
                    hikeID,
                    name,
                    latitude,
                    longtitude,
                    address,
                    city,
                    country,
                    dateOfHike,
                    startTime,
                    estimatedDuration,
                    parkingAvailability,
                    length.toInt(),
                    lvlOfDifficulty,
                    desc
                )
                hikesList.add(hikesObj)

            } while (
                cursor.moveToNext()

            )
        }
        cursor.close()
        db.close()

        Log.i("M-Hike DB", "***Hike List size:" + hikesList.size)
        return hikesList

    }



    fun getHikeByID(hikeID: Int): HikesClass? {
        val db = this.readableDatabase
        val query = "select * from $hikesTableName where $id=? "
        val cursor = db.rawQuery(query,arrayOf(hikeID.toString()) )

        var hike: HikesClass? = null
        if (cursor.moveToFirst()) {
            do {
                val hikeID = cursor.getInt(cursor.getColumnIndexOrThrow(id))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(name))
                val latitude = cursor.getString(cursor.getColumnIndexOrThrow(latitude))
                val longtitude = cursor.getString(cursor.getColumnIndexOrThrow(longtitude))
                val address = cursor.getString(cursor.getColumnIndexOrThrow(address))
                val city = cursor.getString(cursor.getColumnIndexOrThrow(city))
                val country = cursor.getString(cursor.getColumnIndexOrThrow(country))
                val dateOfHike = cursor.getString(cursor.getColumnIndexOrThrow(dateOfHike))
                val startTime = cursor.getString(cursor.getColumnIndexOrThrow(startTime))
                val estimatedDuration = cursor.getString(cursor.getColumnIndexOrThrow(estimatedDuration))
                val parkingAvailability = cursor.getString(cursor.getColumnIndexOrThrow(parkingAvailability))
                val length = cursor.getString(cursor.getColumnIndexOrThrow(length))
                val lvlOfDifficulty = cursor.getString(cursor.getColumnIndexOrThrow(lvlOfDifficulty))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(desc))

                hike = HikesClass(
                    hikeID,
                    name,
                    latitude,
                    longtitude,
                    address,
                    city,
                    country,
                    dateOfHike,
                    startTime,
                    estimatedDuration,
                    parkingAvailability,
                    length.toInt(),
                    lvlOfDifficulty,
                    desc
                )
            } while (
                cursor.moveToNext()

            )
        }
        cursor.close()
        db.close()

        Log.i("M-Hike DB", "***Hike List:" + hike)
        return hike

    }

    fun editHikes(hikes: HikesClass): Int {
        val db = this.writableDatabase

        val values = ContentValues()
        values.put(name,hikes.name)
        values.put(latitude, hikes.latitude)
        values.put(longtitude, hikes.longtitude)
        values.put(address, hikes.address)
        values.put(city, hikes.city)
        values.put(country, hikes.country)
        values.put(dateOfHike, hikes.dateOfHike)
        values.put(startTime, hikes.startTime)
        values.put(estimatedDuration, hikes.estimatedDuration)
        values.put(parkingAvailability, hikes.parkingAvailability)
        values.put(length, hikes.length)
        values.put(lvlOfDifficulty, hikes.lvlOfDifficulty)
        values.put(desc, hikes.desc)

        val result = db.update(hikesTableName, values, "id=?", arrayOf(hikes.id.toString()))

        db.close()
        Log.i("M-Hike DB", "Updated record: $result")
        return result
    }

    fun deleteHike(hikeID: Int): Int {
        val db = this.writableDatabase

        val result = db.delete(hikesTableName, "id=?", arrayOf(hikeID.toString()))
        db.close()
        Log.i("M-Hike DB", "Deleted record: $result")

        return result
    }


    fun resetHikes(): Int {
        val db = this.writableDatabase

        val result = db.delete(hikesTableName, null, null)
        db.close()

        return result

    }//resetHikes


    fun searchHikesByName(dataQuery: String): List<HikesClass> {
        val searchHikeList = mutableListOf<HikesClass>()
        val db = this.readableDatabase
        val searchDataQuery = "%$dataQuery%"  // Wildcard search
        val cursor = db.query(
            hikesTableName,
            null,
            "$name LIKE ?",
            arrayOf(searchDataQuery),
            null,
            null,
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val hike_id = cursor.getInt(cursor.getColumnIndexOrThrow(id))
                val hikeName = cursor.getString(cursor.getColumnIndexOrThrow(name))
                val hikeLat = cursor.getDouble(cursor.getColumnIndexOrThrow(latitude)).toString()
                val hikeLong = cursor.getDouble(cursor.getColumnIndexOrThrow(longtitude)).toString()
                val hikeAddress = cursor.getString(cursor.getColumnIndexOrThrow(address))
                val hikeCity = cursor.getString(cursor.getColumnIndexOrThrow(city))
                val hikeCountry = cursor.getString(cursor.getColumnIndexOrThrow(country))
                val date_of_hike = cursor.getString(cursor.getColumnIndexOrThrow(dateOfHike))
                val start_time = cursor.getString(cursor.getColumnIndexOrThrow(startTime))
                val estDuration = cursor.getString(cursor.getColumnIndexOrThrow(estimatedDuration))
                val park = cursor.getString(cursor.getColumnIndexOrThrow(parkingAvailability))
                val hikeLen = cursor.getString(cursor.getColumnIndexOrThrow(length)).toInt()
                val difficulty_lvl = cursor.getString(cursor.getColumnIndexOrThrow(lvlOfDifficulty))
                val hikeDescription = cursor.getString(cursor.getColumnIndexOrThrow(desc))

                val hike = HikesClass(hike_id, hikeName, hikeLat, hikeLong, hikeAddress, hikeCity, hikeCountry, date_of_hike, start_time, estDuration, park, hikeLen, difficulty_lvl, hikeDescription)
                searchHikeList.add(hike)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return searchHikeList
    }


///////////////////////// Observation /////////////////////
fun saveObservation(observe: ObservationClass): Long {
    val db = this.writableDatabase

    val values = ContentValues()
    values.put(observation,observe.observation)
    values.put(observationType,observe.observationType)
    values.put(time, observe.time)
    values.put(comments, observe.comments)
    values.put(hikeID, observe.hikeID)

    var result: Long = -1
    try {
        result = db.insertOrThrow(observationTableName, null, values)  // Use insertOrThrow to get exception details
    } catch (e: SQLException) {
        Log.e("M-Hikes DB", "Save error: ${e.message}", e)  // Log the exact error (check logcat)
    } finally {
        db.close()
    }
    Log.i("M-Hikes DB", "***Save result: $result ***")
    return result
}

    fun getObservationByID(hikeId: Int): List<ObservationClass> {
        val observationList = mutableListOf<ObservationClass>()
        val db = this.readableDatabase
        val query = "select * from $observationTableName where $hikeID=? "
        val cursor = db.rawQuery(query,arrayOf(hikeId.toString()) )


        if (cursor.moveToFirst()) {
            do {
                val observationID = cursor.getInt(cursor.getColumnIndexOrThrow(id))
                val observation = cursor.getString(cursor.getColumnIndexOrThrow(observation))
                val observationType = cursor.getString(cursor.getColumnIndexOrThrow(observationType))
                val time = cursor.getString(cursor.getColumnIndexOrThrow(time))
                val comments = cursor.getString(cursor.getColumnIndexOrThrow(comments))
                val hike_id = cursor.getString(cursor.getColumnIndexOrThrow(hikeID))


                val observeObj = ObservationClass(
                    observationID,
                    observation,
                    observationType,
                    time,
                    comments,
                    hike_id.toInt(),

                )

                observationList.add(observeObj)
            } while (
                cursor.moveToNext()

            )
        }
        cursor.close()
        db.close()

        Log.i("M-Hike DB", "***Hike List:" + observationList)
        return observationList

    }

    fun editObservation(observe: ObservationClass): Int {
        val db = this.writableDatabase

        val values = ContentValues()
        values.put(observation,observe.observation)
        values.put(observationType,observe.observationType)
        values.put(time, observe.time)
        values.put(comments, observe.comments)
        values.put(hikeID, observe.hikeID)

        val result = db.update(observationTableName, values, "id=?", arrayOf(observe.id.toString()))

        db.close()
        Log.i("***M-Hike DB", "Updated record: $result")
        return result
    }

    fun deleteObservation(observationID: Int): Int {
        val db = this.writableDatabase

        val result = db.delete(observationTableName, "id=?", arrayOf(observationID.toString()))
        db.close()
        Log.i("***M-Hike DB", "Deleted record: $result")

        return result
    }
}