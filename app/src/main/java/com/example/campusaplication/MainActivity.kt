package com.example.campusaplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNavigation)

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_list -> loadFragment(ListFragment())
                R.id.nav_map -> loadFragment(MapFragment())
                R.id.nav_favorites -> loadFragment(FavoritesFragment())
            }
            true
        }

        if (intent?.getBooleanExtra("OPEN_TAB_MAP", false) == true) {
            handleOpenMap(intent)
        } else if (savedInstanceState == null) {
            loadFragment(ListFragment())
        }
    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {

            val sharedPref = getSharedPreferences("CampusPrefs", Context.MODE_PRIVATE)
            val editor = sharedPref.edit()
            editor.clear()
            editor.apply()


            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("OPEN_TAB_MAP", false)) {
            handleOpenMap(intent)
        }
    }

    private fun handleOpenMap(intent: Intent) {
        val mapFragment = MapFragment()
        val bundle = Bundle()
        bundle.putDouble("TARGET_LAT", intent.getDoubleExtra("TARGET_LAT", 0.0))
        bundle.putDouble("TARGET_LON", intent.getDoubleExtra("TARGET_LON", 0.0))
        bundle.putString("TARGET_NAME", intent.getStringExtra("TARGET_NAME"))
        mapFragment.arguments = bundle
        loadFragment(mapFragment)
        bottomNav.menu.findItem(R.id.nav_map).isChecked = true
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
} 