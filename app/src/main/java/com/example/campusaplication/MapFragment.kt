package com.example.campusaplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var dbHelper: CampusDatabaseHelper
    private val LOCATION_PERMISSION_REQUEST_CODE = 1

    private var allLocations: List<CampusLocation> = ArrayList()
    private lateinit var spinnerFilter: Spinner

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = CampusDatabaseHelper(requireContext())
        spinnerFilter = view.findViewById(R.id.spinnerMapFilter)


        val categories = arrayOf(
            "Сите",
            "Факултети",
            "Читални",
            "Услуги",
            "Студентски домови",
            "Храна",
            "Останато"
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        spinnerFilter.adapter = adapter

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap


        allLocations = dbHelper.getAllLocations()
        updateMapMarkers("Сите")


        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedCategory = parent?.getItemAtPosition(position).toString()
                updateMapMarkers(selectedCategory)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }


        mMap.setOnInfoWindowClickListener { marker ->
            val selectedLoc = allLocations.find { it.name == marker.title }
            if (selectedLoc != null) {
                val intent = Intent(requireContext(), DetailActivity::class.java)
                intent.putExtra("EXTRA_ID", selectedLoc.id)
                intent.putExtra("EXTRA_NAME", selectedLoc.name)
                intent.putExtra("EXTRA_CATEGORY", selectedLoc.category)
                intent.putExtra("EXTRA_DESC", selectedLoc.description)
                intent.putExtra("EXTRA_LAT", selectedLoc.latitude)
                intent.putExtra("EXTRA_LON", selectedLoc.longitude)
                intent.putExtra("EXTRA_ADDRESS", selectedLoc.address)
                intent.putExtra("EXTRA_PHONE", selectedLoc.phone)
                intent.putExtra("EXTRA_HOURS", selectedLoc.workingHours)
                intent.putExtra("EXTRA_IS_FAV", selectedLoc.isFavorite)
                startActivity(intent)
            }
        }

        mMap.uiSettings.isZoomControlsEnabled = true
        enableMyLocation()


        val targetLat = arguments?.getDouble("TARGET_LAT", 0.0) ?: 0.0
        val targetLon = arguments?.getDouble("TARGET_LON", 0.0) ?: 0.0


        if (targetLat != 0.0 && targetLon != 0.0) {
            val target = LatLng(targetLat, targetLon)
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(target, 18f))
        } else {

            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(42.0045, 21.4095), 15f))
        }
    }

    private fun updateMapMarkers(category: String) {
        mMap.clear()
        val filteredList = if (category == "Сите") {
            allLocations
        } else {
            allLocations.filter { it.category.equals(category, ignoreCase = true) }
        }

        for (loc in filteredList) {
            val position = LatLng(loc.latitude, loc.longitude)
            mMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(loc.name)
                    .snippet(loc.category)
            )
        }
    }

    private fun enableMyLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED) {
            mMap.isMyLocationEnabled = true
        } else {
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation()
            } else {
                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}