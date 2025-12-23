package com.example.campusaplication

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class DetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: CampusDatabaseHelper
    private var isFavorite = false
    private var locationId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        dbHelper = CampusDatabaseHelper(this)


        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnEdit = findViewById<ImageView>(R.id.btnEdit)

        val tvName = findViewById<TextView>(R.id.txtDetailTitle)
        val tvCategory = findViewById<TextView>(R.id.txtDetailCategory)
        val tvDesc = findViewById<TextView>(R.id.txtDetailDesc)
        val tvAddress = findViewById<TextView>(R.id.txtDetailAddress)
        val tvPhone = findViewById<TextView>(R.id.txtDetailPhone)
        val tvHours = findViewById<TextView>(R.id.txtDetailHours)

        val lblWebsite = findViewById<TextView>(R.id.lblWebsite)
        val btnWebsite = findViewById<Button>(R.id.btnWebsite)

        val btnShowMap = findViewById<Button>(R.id.btnShowMap)
        val btnFavorite = findViewById<MaterialButton>(R.id.btnFavorite)


        btnBack.setOnClickListener {
            finish()
        }


        val name = intent.getStringExtra("EXTRA_NAME") ?: ""
        val category = intent.getStringExtra("EXTRA_CATEGORY") ?: ""
        val description = intent.getStringExtra("EXTRA_DESC") ?: ""
        val address = intent.getStringExtra("EXTRA_ADDRESS") ?: ""
        val phone = intent.getStringExtra("EXTRA_PHONE") ?: ""
        val workingHours = intent.getStringExtra("EXTRA_HOURS") ?: "Unknown"
        val websiteUrl = intent.getStringExtra("EXTRA_WEBSITE")
        val lat = intent.getDoubleExtra("EXTRA_LAT", 0.0)
        val lon = intent.getDoubleExtra("EXTRA_LON", 0.0)

        locationId = intent.getIntExtra("EXTRA_ID", -1)
        isFavorite = intent.getBooleanExtra("EXTRA_IS_FAV", false)


        tvName.text = name
        tvCategory.text = category


        if (description.isNotEmpty()) {
            tvDesc.text = description
        } else {
            tvDesc.text = "Нема опис."
        }


        if (address.isNotEmpty()) {
            tvAddress.visibility = View.VISIBLE
            tvAddress.text = address
        } else {

            tvAddress.text = "Непозната адреса"

        }


        if (phone.isNotEmpty()) {
            tvPhone.visibility = View.VISIBLE
            tvPhone.text = phone
        } else {
            tvPhone.visibility = View.GONE
        }

        tvHours.text = workingHours


        if (!websiteUrl.isNullOrEmpty()) {
            lblWebsite.visibility = View.VISIBLE
            btnWebsite.visibility = View.VISIBLE

            btnWebsite.setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl))
                    startActivity(browserIntent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Вебсајтот не може да се отвори", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            lblWebsite.visibility = View.GONE
            btnWebsite.visibility = View.GONE
        }


        btnEdit.setOnClickListener {
            val intent = Intent(this, AddLocationActivity::class.java)
            intent.putExtra("IS_EDIT_MODE", true)
            intent.putExtra("EXTRA_ID", locationId)
            intent.putExtra("EXTRA_NAME", name)
            intent.putExtra("EXTRA_CATEGORY", category)
            intent.putExtra("EXTRA_DESC", description)
            intent.putExtra("EXTRA_ADDRESS", address)
            intent.putExtra("EXTRA_PHONE", phone)
            intent.putExtra("EXTRA_HOURS", workingHours)
            intent.putExtra("EXTRA_WEBSITE", websiteUrl)
            intent.putExtra("EXTRA_LAT", lat)
            intent.putExtra("EXTRA_LON", lon)
            startActivity(intent)
        }

        updateFavoriteButtonUI(btnFavorite)


        btnFavorite.setOnClickListener {
            if (locationId != -1) {
                isFavorite = !isFavorite
                dbHelper.toggleFavorite(locationId, isFavorite)
                updateFavoriteButtonUI(btnFavorite)
            }
        }


        btnShowMap.setOnClickListener {
            val mapIntent = Intent(this, MainActivity::class.java)
            mapIntent.putExtra("OPEN_TAB_MAP", true)
            mapIntent.putExtra("TARGET_LAT", lat)
            mapIntent.putExtra("TARGET_LON", lon)
            mapIntent.putExtra("TARGET_NAME", name)
            mapIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(mapIntent)
        }


        tvAddress.setOnClickListener {
            val gmmIntentUri = Uri.parse("google.navigation:q=$lat,$lon")
            val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
            mapIntent.setPackage("com.google.android.apps.maps")
            try {
                startActivity(mapIntent)
            } catch (e: Exception) {
                Toast.makeText(this, "Google Maps не е инсталиран", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateFavoriteButtonUI(btn: MaterialButton) {
        if (isFavorite) {
            btn.text = "Тргни од Омилени"
            btn.setIconResource(android.R.drawable.star_big_on)
        } else {
            btn.text = "Додај во Омилени"
            btn.setIconResource(android.R.drawable.star_big_off)
        }
    }
}