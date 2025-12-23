package com.example.campusaplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class AddLocationActivity : AppCompatActivity() {

    private lateinit var etLat: EditText
    private lateinit var etLon: EditText
    private lateinit var spCategory: Spinner


    private var isEditMode = false
    private var locationId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_location)


        val etName = findViewById<EditText>(R.id.etName)
        spCategory = findViewById(R.id.spCategory)
        val etDesc = findViewById<EditText>(R.id.etDesc)
        val etAddr = findViewById<EditText>(R.id.etAddress)
        val etPhone = findViewById<EditText>(R.id.etPhone)


        val etWebsite = findViewById<EditText>(R.id.etWebsite)
        val etWorkingHours = findViewById<EditText>(R.id.etWorkingHours)


        etLat = findViewById(R.id.etLat)
        etLon = findViewById(R.id.etLon)

        val btnSave = findViewById<Button>(R.id.btnSaveLocation)
        val btnPick = findViewById<Button>(R.id.btnPickOnMap)

        val dbHelper = CampusDatabaseHelper(this)


        val categories = arrayOf(
            "Факултети",
            "Читални",
            "Услуги",
            "Студентски домови",
            "Храна",
            "Останато"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        spCategory.adapter = adapter


        isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false)

        if (isEditMode) {

            btnSave.text = "Ажурирај Локација"
            locationId = intent.getIntExtra("EXTRA_ID", -1)


            etName.setText(intent.getStringExtra("EXTRA_NAME"))
            etDesc.setText(intent.getStringExtra("EXTRA_DESC"))
            etAddr.setText(intent.getStringExtra("EXTRA_ADDRESS"))
            etPhone.setText(intent.getStringExtra("EXTRA_PHONE"))
            etWebsite.setText(intent.getStringExtra("EXTRA_WEBSITE"))


            val hoursExtra = intent.getStringExtra("EXTRA_HOURS")
            etWorkingHours.setText(hoursExtra ?: "09:00 - 17:00")


            val latVal = intent.getDoubleExtra("EXTRA_LAT", 0.0)
            val lonVal = intent.getDoubleExtra("EXTRA_LON", 0.0)
            etLat.setText(latVal.toString())
            etLon.setText(lonVal.toString())


            val catVal = intent.getStringExtra("EXTRA_CATEGORY")
            if (catVal != null) {
                val spinnerPosition = adapter.getPosition(catVal)
                spCategory.setSelection(spinnerPosition)
            }
        }


        val mapPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val lat = data?.getDoubleExtra("PICKED_LAT", 0.0)
                val lon = data?.getDoubleExtra("PICKED_LON", 0.0)

                if (lat != null && lon != null) {
                    etLat.setText(lat.toString())
                    etLon.setText(lon.toString())
                    Toast.makeText(this, "Координатите се ажурирани!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnPick.setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            mapPickerLauncher.launch(intent)
        }


        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val cat = spCategory.selectedItem.toString()
            val desc = etDesc.text.toString()
            val addr = etAddr.text.toString()
            val phone = etPhone.text.toString()
            val website = etWebsite.text.toString()
            val latStr = etLat.text.toString()
            val lonStr = etLon.text.toString()


            var hours = etWorkingHours.text.toString()
            if (hours.isEmpty()) hours = "09:00 - 17:00" // Default ако е празно

            if (name.isEmpty() || latStr.isEmpty() || lonStr.isEmpty()) {
                Toast.makeText(this, "Името и координатите се задолжителни!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val lat = latStr.toDoubleOrNull()
            val lon = lonStr.toDoubleOrNull()

            if (lat == null || lon == null) {
                Toast.makeText(this, "Невалидни координати", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isEditMode) {

                val success = dbHelper.updateLocation(
                    locationId,
                    name,
                    cat,
                    desc,
                    lat,
                    lon,
                    addr,
                    phone,
                    hours,
                    website
                )

                if (success) {
                    Toast.makeText(this, "Успешно ажурирано!", Toast.LENGTH_SHORT).show()


                    val intent = Intent(this, MainActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Грешка при ажурирање", Toast.LENGTH_SHORT).show()
                }

            } else {

                val success = dbHelper.addUserLocation(
                    name,
                    cat,
                    desc,
                    lat,
                    lon,
                    addr,
                    phone,
                    hours,
                    website
                )

                if (success) {
                    Toast.makeText(this, "Локацијата е додадена!", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this, "Грешка при додавање", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}