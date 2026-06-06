package com.k03z2s.nimons360.ui.analytics

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.k03z2s.nimons360.databinding.FragmentAnalyticsBinding
import java.io.OutputStreamWriter

class AnalyticsFragment : Fragment() {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AnalyticsViewModel by viewModels()

    private val createDocumentLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                saveCsvToUri(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupListeners()
        setupChart()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnExportCsv.setOnClickListener {
            exportCsv()
        }
    }

    private fun setupChart() {
        val barChart = binding.barChart
        barChart.description.isEnabled = false
        barChart.setDrawGridBackground(false)
        barChart.setDrawBorders(false)
        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
        
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(false)
        xAxis.textColor = Color.parseColor("#9E9E9E")

        val yAxis = barChart.axisLeft
        yAxis.setDrawGridLines(false)
        yAxis.setDrawAxisLine(false)
        yAxis.setDrawLabels(false)

        val dailyData = viewModel.getDailyDistanceData()
        val entries = ArrayList<BarEntry>()
        dailyData.forEachIndexed { index, value ->
            entries.add(BarEntry((index + 1).toFloat(), value))
        }

        val dataSet = BarDataSet(entries, "Daily Distance")
        dataSet.color = Color.parseColor("#E3F2FD")
        // Highlight active day (e.g. day 7)
        val colors = ArrayList<Int>()
        for (i in entries.indices) {
            if (i == 6) { // Mock today
                colors.add(Color.parseColor("#1976D2"))
            } else {
                colors.add(Color.parseColor("#E3F2FD"))
            }
        }
        dataSet.colors = colors
        dataSet.setDrawValues(false)

        val barData = BarData(dataSet)
        barChart.data = barData
        barChart.invalidate()
    }

    private fun observeViewModel() {
        viewModel.recentLocations.observe(viewLifecycleOwner) { locations ->
            binding.rvRecentLocations.layoutManager = LinearLayoutManager(requireContext())
            binding.rvRecentLocations.adapter = RecentLocationsAdapter(locations)
        }
    }

    private fun exportCsv() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "analytics_export.csv")
        }
        createDocumentLauncher.launch(intent)
    }

    private fun saveCsvToUri(uri: Uri) {
        try {
            requireContext().contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    writer.write(viewModel.generateCsvData())
                }
            }
            Toast.makeText(requireContext(), "Berhasil mengekspor CSV", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal mengekspor CSV: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
