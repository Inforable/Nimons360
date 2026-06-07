package com.k03z2s.nimons360.ui.profile

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.k03z2s.nimons360.R
import com.k03z2s.nimons360.di.ServiceLocator
import com.k03z2s.nimons360.databinding.FragmentProfileBinding
import com.k03z2s.nimons360.utils.TokenManager
import com.k03z2s.nimons360.utils.ErrorHandler
import com.k03z2s.nimons360.MainActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    // Lazy ViewModel initialization
    private val viewModel: ProfileViewModel by lazy {
        val authRepository = ServiceLocator.getAuthRepository(requireContext())
        val factory = ProfileViewModelFactory(authRepository)
        androidx.lifecycle.ViewModelProvider(this, factory).get(ProfileViewModel::class.java)
    }

    // Crop/resize the picked image before upload. Outputs a square ~512px JPEG, which keeps
    // the payload small and a real JPEG (the server 500s on full-res / non-JPEG bytes).
    private val cropImage = registerForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { uri ->
                val bytes = requireContext().contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) viewModel.uploadPhoto(bytes)
            }
        } else if (result.error != null) {
            Toast.makeText(requireContext(), "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchPhotoCropper() {
        cropImage.launch(
            CropImageContractOptions(
                uri = null,
                cropImageOptions = CropImageOptions(
                    imageSourceIncludeGallery = true,
                    imageSourceIncludeCamera = false,
                    cropShape = CropImageView.CropShape.OVAL,
                    fixAspectRatio = true,
                    aspectRatioX = 1,
                    aspectRatioY = 1,
                    outputCompressFormat = Bitmap.CompressFormat.JPEG,
                    outputCompressQuality = 85,
                    outputRequestWidth = 512,
                    outputRequestHeight = 512,
                    outputRequestSizeOptions = CropImageView.RequestSizeOptions.RESIZE_INSIDE,
                    // Explicit dark toolbar with a clearly visible "Simpan" action. The library's
                    // crop confirm is a text-only menu item; inheriting the app's theme made it
                    // blend into the toolbar (invisible), so we set contrasting colors + a label.
                    activityTitle = "Atur Foto",
                    activityBackgroundColor = Color.BLACK,
                    toolbarColor = Color.parseColor("#1E1E1E"),
                    toolbarTitleColor = Color.WHITE,
                    toolbarBackButtonColor = Color.WHITE,
                    activityMenuTextColor = Color.WHITE,
                    cropMenuCropButtonTitle = "Simpan"
                )
            )
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tokenManager = ServiceLocator.getTokenManager(requireContext())
        val cachedName = tokenManager.getUserName()
        val cachedEmail = tokenManager.getUserEmail()
        if (!cachedName.isNullOrBlank()) {
            val firstLetter = cachedName.firstOrNull()?.uppercaseChar() ?: "?"
            binding.tvAvatar.text = firstLetter.toString()
            binding.tvName.text = cachedName
        }
        if (!cachedEmail.isNullOrBlank()) {
            binding.tvEmail.text = cachedEmail
        }
        // Analytics
        binding.btnAnalytics.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_analyticsFragment)
        }

        // Toggles
        binding.switchLocationSharing.isChecked = tokenManager.isLocationSharingEnabled()
        binding.switchNotifications.isChecked = tokenManager.isNotificationsEnabled()

        binding.switchLocationSharing.setOnCheckedChangeListener { _, isChecked ->
            tokenManager.setLocationSharingEnabled(isChecked)
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            tokenManager.setNotificationsEnabled(isChecked)
            viewModel.setNotificationsEnabled(isChecked)
        }

        // Defer API call to onResume to prevent blocking
        setupClickListeners()
        observeProfileState()
        observeUpdateNameState()
        observeUploadPhotoState()
        observeLogoutState()
    }

    private fun observeLogoutState() {
        viewModel.logoutState.observe(viewLifecycleOwner) { done ->
            if (done == true) {
                viewModel.resetLogoutState()
                (requireActivity() as MainActivity).redirectToAuth()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Load profile immediately without delay for smooth UI experience
        viewModel.getProfile()
    }

    // Setup
    private fun setupClickListeners() {

        // Edit Photo — the avatar and the pencil badge both open the crop/upload flow
        val openPhotoPicker = View.OnClickListener { launchPhotoCropper() }
        binding.flAvatarContainer.setOnClickListener(openPhotoPicker)
        binding.ivEdit.setOnClickListener(openPhotoPicker)

        // Edit Name — tap the displayed name
        binding.tvName.setOnClickListener {
            showEditNameBottomSheet()
        }

        // Sign Out
        binding.btnSignOut.setOnClickListener {
            showSignOutDialog()
        }

        // Customize Pin 
        binding.btnCustomizePin.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_customizePinFragment)
        }
    }

    // Observe
    private fun observeProfileState() {
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ProfileState.Loading -> {
                    binding.llContent.isVisible = false
                }

                is ProfileState.Success -> {
                    binding.llContent.isVisible = true

                    // Load Avatar — skip caches so a freshly uploaded photo (often same URL)
                    // isn't masked by a stale cached bitmap.
                    if (!state.user.profileImageUrl.isNullOrBlank()) {
                        binding.tvAvatar.visibility = View.INVISIBLE
                        binding.ivAvatar.visibility = View.VISIBLE
                        Glide.with(this@ProfileFragment)
                            .load(toAbsoluteUrl(state.user.profileImageUrl!!))
                            .circleCrop()
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .skipMemoryCache(true)
                            .into(binding.ivAvatar)
                    } else {
                        binding.ivAvatar.visibility = View.GONE
                        binding.tvAvatar.visibility = View.VISIBLE
                        val firstLetter = state.user.fullName.firstOrNull()?.uppercaseChar() ?: "?"
                        binding.tvAvatar.text = firstLetter.toString()
                    }

                    binding.tvName.text = state.user.fullName
                    binding.tvEmail.text = state.user.email
                }

                is ProfileState.Error -> {
                    binding.llContent.isVisible = true
                    val errorMsg = state.exception?.let { ErrorHandler.getUserFriendlyMessage(it) } 
                        ?: state.message
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun observeUpdateNameState() {
        viewModel.updateNameState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UpdateNameState.Loading -> {
                }

                is UpdateNameState.Success -> {
                    Toast.makeText(requireContext(), "Nama berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    viewModel.resetUpdateNameState()
                }

                is UpdateNameState.Error -> {
                    val errorMsg = state.exception?.let { ErrorHandler.getUserFriendlyMessage(it) } 
                        ?: state.message
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                    viewModel.resetUpdateNameState()
                }

                null -> Unit
            }
        }
    }

    private fun observeUploadPhotoState() {
        viewModel.uploadPhotoState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UpdateNameState.Loading -> {
                    Toast.makeText(requireContext(), "Mengunggah foto...", Toast.LENGTH_SHORT).show()
                }

                is UpdateNameState.Success -> {
                    Toast.makeText(requireContext(), "Foto profil berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    viewModel.resetUploadPhotoState()
                }

                is UpdateNameState.Error -> {
                    val errorMsg = state.exception?.let { ErrorHandler.getUserFriendlyMessage(it) } 
                        ?: state.message
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
                    viewModel.resetUploadPhotoState()
                }

                null -> Unit
            }
        }
    }

    // Dialog & Bottom Sheet
    private fun showEditNameBottomSheet() {
        val currentName = binding.tvName.text.toString()

        val bottomSheet = EditNameBottomSheet.newInstance(currentName) { newName ->
            viewModel.updateName(newName)
        }
        bottomSheet.show(parentFragmentManager, "EditNameBottomSheet")
    }

    private fun showSignOutDialog() {
        val dialog = SignOutDialog.newInstance {
            viewModel.logout()

            // requireActivity().let {
            //    it as MainActivity
            //    it.redirectToAuth()
            //}
        }
        dialog.show(parentFragmentManager, "SignOutDialog")
    }

    // The API may return a relative path; Glide needs an absolute URL.
    private fun toAbsoluteUrl(url: String): String =
        if (url.startsWith("http", ignoreCase = true)) url
        else "https://mad.labpro.hmif.dev/" + url.removePrefix("/")

    // Cleanup
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}