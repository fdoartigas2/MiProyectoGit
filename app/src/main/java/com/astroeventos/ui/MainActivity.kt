package com.astroeventos.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.astroeventos.R
import com.astroeventos.databinding.ActivityMainBinding
import com.astroeventos.model.AstroEvent
import com.astroeventos.model.EventFilter
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: EventAdapter

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.loadLocation()
        } else {
            showPermissionDeniedMessage()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        // Setup RecyclerView
        adapter = EventAdapter { event ->
            // Navigate to event detail
            openEventDetail(event)
        }
        binding.recyclerViewEvents.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewEvents.adapter = adapter

        // Setup ViewModel
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Observe events
        viewModel.events.observe(this) { events ->
            adapter.submitList(events)
            binding.progressBar.visibility = View.GONE
        }

        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe location status
        viewModel.locationStatus.observe(this) { status ->
            when (status) {
                is LocationStatus.Error -> {
                    showError(status.message)
                }
                is LocationStatus.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is LocationStatus.Success -> {
                    binding.textLocation.text = status.locationInfo
                }
            }
        }

        // Setup filter buttons
        setupFilterButtons()

        // Check permissions and load data
        checkLocationPermission()
    }

    private fun setupFilterButtons() {
        binding.buttonDaily.setOnClickListener {
            viewModel.setFilter(EventFilter.DAILY)
            updateFilterButtons(EventFilter.DAILY)
        }

        binding.buttonWeekly.setOnClickListener {
            viewModel.setFilter(EventFilter.WEEKLY)
            updateFilterButtons(EventFilter.WEEKLY)
        }

        binding.buttonMonthly.setOnClickListener {
            viewModel.setFilter(EventFilter.MONTHLY)
            updateFilterButtons(EventFilter.MONTHLY)
        }

        // Set initial filter
        updateFilterButtons(viewModel.currentFilter)
    }

    private fun updateFilterButtons(currentFilter: EventFilter) {
        binding.buttonDaily.isSelected = currentFilter == EventFilter.DAILY
        binding.buttonWeekly.isSelected = currentFilter == EventFilter.WEEKLY
        binding.buttonMonthly.isSelected = currentFilter == EventFilter.MONTHLY
    }

    private fun checkLocationPermission() {
        when {
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == 
                    PackageManager.PERMISSION_GRANTED -> {
                viewModel.loadLocation()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                Snackbar.make(
                    binding.root,
                    R.string.permission_rationale,
                    Snackbar.LENGTH_INDEFINITE
                ).setAction(R.string.grant) {
                    requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }.show()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    private fun showPermissionDeniedMessage() {
        Snackbar.make(
            binding.root,
            R.string.permission_denied,
            Snackbar.LENGTH_LONG
        ).setAction(R.string.settings) {
            // Open app settings
        }.show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        binding.progressBar.visibility = View.GONE
    }

    private fun openEventDetail(event: AstroEvent) {
        val intent = Intent(this, EventDetailActivity::class.java).apply {
            putExtra("event", event)
        }
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                viewModel.loadLocation()
                true
            }
            R.id.action_settings -> {
                // Open settings
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
