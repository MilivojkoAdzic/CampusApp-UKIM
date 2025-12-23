package com.example.campusaplication

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var txtEmpty: TextView
    private lateinit var dbHelper: CampusDatabaseHelper

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Иницијализација
        recyclerView = view.findViewById(R.id.recyclerFavorites)
        txtEmpty = view.findViewById(R.id.txtEmpty)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        dbHelper = CampusDatabaseHelper(requireContext())

        // Првично вчитување
        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {

        val favoriteList = dbHelper.getFavoriteLocations()


        if (favoriteList.isEmpty()) {
            recyclerView.visibility = View.GONE
            txtEmpty.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            txtEmpty.visibility = View.GONE


            val adapter = LocationAdapter(favoriteList)

            recyclerView.adapter = adapter
        }
    }
}