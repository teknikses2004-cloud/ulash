package com.cakal.ulash.ui.location

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.cakal.ulash.R
import com.cakal.ulash.data.LocationDatabase
import com.cakal.ulash.databinding.FragmentLocationBinding
import com.cakal.ulash.services.LocationService
import kotlinx.coroutines.launch

class LocationFragment : Fragment() {

    private var _binding: FragmentLocationBinding? = null
    private val binding get() = _binding!!

    private lateinit var locationService: LocationService
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var googleMap: GoogleMap? = null
    private lateinit var locationAdapter: LocationAdapter
    private val locationDatabase by lazy { LocationDatabase.getInstance(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        locationService = LocationService(requireContext(), fusedLocationClient)

        setupMap()
        setupRecyclerView()
        setupButtons()
    }

    private fun setupMap() {
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync { map ->
            googleMap = map
        }
    }

    private fun setupRecyclerView() {
        locationAdapter = LocationAdapter()
        binding.locationRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = locationAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            locationService.getLocationHistory().collect { locations ->
                locationAdapter.submitList(locations)
            }
        }
    }

    private fun setupButtons() {
        binding.btnStartTracking.setOnClickListener {
            checkPermissionsAndStartTracking()
        }

        binding.btnStopTracking.setOnClickListener {
            locationService.stopLocationUpdates()
        }

        binding.btnClearHistory.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                locationDatabase.locationDao().deleteAllLocations()
            }
        }
    }

    private fun checkPermissionsAndStartTracking() {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val hasPermissions = permissions.all {
            ContextCompat.checkSelfPermission(requireContext(), it) == PackageManager.PERMISSION_GRANTED
        }

        if (hasPermissions) {
            startLocationTracking()
        } else {
            requestPermissions(permissions, REQUEST_LOCATION_PERMISSION)
        }
    }

    private fun startLocationTracking() {
        locationService.startLocationUpdates { location ->
            val latLng = LatLng(location.latitude, location.longitude)
            googleMap?.apply {
                addMarker(
                    MarkerOptions()
                        .position(latLng)
                        .title("${location.latitude}, ${location.longitude}")
                        .snippet(location.address)
                )
                animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startLocationTracking()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationService.stopLocationUpdates()
        _binding = null
    }

    companion object {
        private const val REQUEST_LOCATION_PERMISSION = 100
    }
}
