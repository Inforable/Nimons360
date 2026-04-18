package com.k03z2s.nimons360.ui.families

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.di.ServiceLocator

class CreateFamilyFragment : Fragment() {

    private val viewModel: CreateFamilyViewModel by viewModels {
        val familyRepository = ServiceLocator.getFamilyRepository(requireContext())
        CreateFamilyViewModelFactory(familyRepository)
    }

    private lateinit var etFamilyName: TextInputEditText
    private lateinit var rvFamilyIcons: RecyclerView
    private lateinit var btnCreateFamily: Button
    private lateinit var progressBar: ProgressBar

    private var selectedIconUrl: String? = null

    // Sesuai spesifikasi doc/2.md: /assets/family_icon_1.png melalui 8
    private val iconAssets = listOf(
        "family_icon_1.png",
        "family_icon_2.png",
        "family_icon_3.png",
        "family_icon_4.png",
        "family_icon_5.png",
        "family_icon_6.png",
        "family_icon_7.png",
        "family_icon_8.png"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_create_family, container, false)
        etFamilyName = view.findViewById(R.id.etFamilyName)
        rvFamilyIcons = view.findViewById(R.id.rvFamilyIcons)
        btnCreateFamily = view.findViewById(R.id.btnCreateFamily)
        progressBar = view.findViewById(R.id.progressBar)

        setupRecyclerView()
        setupListeners()
        observeViewModel()

        return view
    }

    private fun setupRecyclerView() {
        val adapter = FamilyIconAdapter(requireContext(), iconAssets) { selectedIcon ->
            // Mengubah format asset string ke absolute url atau format yang diminta spesifikasi.
            // Gunakan host lokal file:///android_asset/...
            selectedIconUrl = "file:///android_asset/$selectedIcon"
        }
        rvFamilyIcons.layoutManager = GridLayoutManager(requireContext(), 4) // 4 kolom biar rapi
        rvFamilyIcons.adapter = adapter
    }

    private fun setupListeners() {
        btnCreateFamily.setOnClickListener {
            val familyName = etFamilyName.text.toString().trim()
            if (familyName.isEmpty()) {
                etFamilyName.error = "Family name is required"
                return@setOnClickListener
            }
            if (selectedIconUrl == null) {
                Toast.makeText(requireContext(), "Please select an icon", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.createFamily(familyName, selectedIconUrl!!)
        }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is CreateFamilyUiState.Idle -> {
                    progressBar.visibility = View.GONE
                    btnCreateFamily.isEnabled = true
                }
                is CreateFamilyUiState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnCreateFamily.isEnabled = false
                }
                is CreateFamilyUiState.Success -> {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Family Created Successfully!", Toast.LENGTH_SHORT).show()
                    viewModel.resetState()

                    // Navigasi ke layarnya FamilyDetailFragment setelah berhasil create, mempassing familyId
                    val bundle = Bundle().apply { putInt("familyId", state.familyId) }
                    findNavController().navigate(R.id.action_createFamilyFragment_to_familyDetailFragment, bundle)
                }
                is CreateFamilyUiState.Error -> {
                    progressBar.visibility = View.GONE
                    btnCreateFamily.isEnabled = true
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetState()
                }
            }
        }
    }
}
