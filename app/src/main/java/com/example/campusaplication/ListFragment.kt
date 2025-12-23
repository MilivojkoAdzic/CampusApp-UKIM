package com.example.campusaplication

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ListFragment : Fragment(R.layout.fragment_list) {

    private lateinit var dbHelper: CampusDatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var spinner: Spinner

    private var allLocations = listOf<CampusLocation>() // Сите податоци

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = CampusDatabaseHelper(requireContext())
        recyclerView = view.findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        etSearch = view.findViewById(R.id.etSearch)
        spinner = view.findViewById(R.id.spinnerFilter)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAdd)


        val categories = arrayOf(
            "Сите",
            "Факултети",
            "Читални",
            "Услуги",
            "Студентски домови",
            "Храна",
            "Останато"
        )

        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)
        spinner.adapter = spinnerAdapter

        // 2. Вчитување податоци
        refreshList()

        // 3. Лисенер за Пребарување (Текст)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { filterData() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 4. Лисенер за Спинер (Категорија)
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                filterData()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Копче за додавање нова локација
        fabAdd.setOnClickListener {
            val intent = Intent(requireContext(), AddLocationActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList() // Освежи ја листата кога ќе се вратиш од AddLocationActivity
    }

    private fun refreshList() {
        allLocations = dbHelper.getAllLocations()
        filterData() // Прикажи ги (филтрирани)
    }

    private fun filterData() {
        val searchText = etSearch.text.toString().lowercase()
        val selectedCategory = spinner.selectedItem.toString()

        // Филтрирање
        val filteredList = allLocations.filter { loc ->
            // А) Дали името го содржи текстот за пребарување?
            val matchesSearch = loc.name.lowercase().contains(searchText)

            // Б) Дали категоријата одговара? (Ако е "Сите", тогаш одговара сѐ)
            val matchesCategory = if (selectedCategory == "Сите") {
                true
            } else {
                loc.category.equals(selectedCategory, ignoreCase = true)
            }

            // Локацијата мора да ги исполнува И двата услови
            matchesSearch && matchesCategory
        }

        // Постави го адаптерот со филтрираната листа
        recyclerView.adapter = LocationAdapter(filteredList)
    }
}