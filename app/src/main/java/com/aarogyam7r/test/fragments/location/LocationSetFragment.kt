package com.aarogyam7r.test.fragments.location

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.PhotoSelect
import com.aarogyam7r.test.databinding.FragmentLocationSetBinding
import com.aarogyam7r.test.fragments.BaseFragment
import com.aarogyam7r.test.helpers.GpsTracker
import com.aarogyam7r.test.models.address.Location
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.user.User
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.enums.LocationType
import com.aarogyam7r.test.utils.gone
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.utils.visible
import com.aarogyam7r.test.viewmodels.AddressViewModel
import com.aarogyam7r.test.viewmodels.UserViewModel
import com.aarogyam7r.test.views.PrimaryDropdown
import com.google.android.material.textfield.TextInputLayout
import com.shashank.sony.fancytoastlib.FancyToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LocationSetFragment : BaseFragment() {

    private lateinit var binding: FragmentLocationSetBinding
    private val addressViewModel: AddressViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()
    private var selectedDistrictId = ""
    private var user: User? = null
    var currentLongitude: String = ""
    var currentLatitude: String = ""

    private var isFirstCall = true

    private var districtHandler: PrimaryDropdown.AutoCompleteHandler<Location>? = null
    private var janpadPanchayatHandler: PrimaryDropdown.AutoCompleteHandler<Location>? = null
    private var gramPanchayatHandler: PrimaryDropdown.AutoCompleteHandler<Location>? = null
    private var tehsilHandler: PrimaryDropdown.AutoCompleteHandler<Location>? = null
    private var selectedLocationType: LocationType? = null
    private var selectedMapLink: String? = null
    private var updateOnServer = true
    private var initialMyLocation: MyLocation? = null

    companion object {
        @JvmStatic
        fun newInstance(updateOnServer: Boolean, myLocation: MyLocation?) =
            LocationSetFragment().apply {
                arguments = Bundle().apply {
                    putBoolean("updateOnServer", updateOnServer)
                    putSerializable("myLocation", myLocation)
                }
            }

        const val TAG = "LocationSetFragment"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            updateOnServer = it.getBoolean("updateOnServer", true)
            initialMyLocation = it.getSerializable("myLocation") as MyLocation?
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentLocationSetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!updateOnServer) {
            binding.llIsInVillage.gone()
            binding.etPincode.gone()
        } else {
            binding.llIsInVillage.visible()
            binding.etPincode.visible()
        }

        setObservers()
        setListeners()
        getUserData()
    }

    private fun setListeners() {
        val requestLocationPermissionLauncher = registerForActivityResult(RequestPermission()
            ) { isGranted: Boolean ->
                if (isGranted) {
                    getLocation()
                } else {
                    context?.showToast("Permission Denied!")
                }
            }

        binding.etDistrict.let { et ->
            et.autoCompleteTxtView.doOnTextChanged { value, _, _, _ ->
                if (value.isNullOrBlank()) {
                    et.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU)
                } else {
                    et.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT)
                }
            }
        }

        binding.etJanpadPanchayat.let { et ->
            et.autoCompleteTxtView.doOnTextChanged { value, _, _, _ ->
                if (value.isNullOrBlank()) {
                    et.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU)
                } else {
                    et.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT)
                }
            }
        }

        binding.etGramPanchayat.let { et ->
            et.autoCompleteTxtView.doOnTextChanged { value, _, _, _ ->
                if (value.isNullOrBlank()) {
                    et.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU)
                } else {
                    et.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT)
                }
            }
        }

        binding.etTehsil.let { et ->
            et.autoCompleteTxtView.doOnTextChanged { value, _, _, _ ->
                if (value.isNullOrBlank()) {
                    et.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU)
                } else {
                    et.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT)
                }
            }
        }

        binding.switchIsInVillage.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                try {
                    if (ContextCompat.checkSelfPermission(
                            requireContext().applicationContext,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    } else {
                        getLocation()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        binding.rgLocationType.setOnCheckedChangeListener { group, id ->
            if (id == R.id.radioCity) {
                binding.etArea.visible()
                binding.etGramPanchayat.gone()
            } else {
                binding.etArea.gone()
                binding.etGramPanchayat.visible()
            }
        }

        binding.submitBtn.setOnClickListener {
            val state = Constants.STATE_MP_ID
            val selectedDistrict = districtHandler?.getSelectedItem()
            val selectedJanpadPanchayat = janpadPanchayatHandler?.getSelectedItem()
            val selectedGramPanchayat = gramPanchayatHandler?.getSelectedItem()
            val selectedTehsil = tehsilHandler?.getSelectedItem()
            selectedLocationType = if (binding.rgLocationType.checkedRadioButtonId == R.id.radioVillage) {
                LocationType.Village
            } else {
                LocationType.City
            }
            val area = binding.etArea.getText()
            val pincode = binding.etPincode.getText()
            selectedMapLink = "$currentLongitude, $currentLatitude"

            if (selectedDistrict == null) {
                context?.showToast("District is required")
                return@setOnClickListener
            }

            if (selectedJanpadPanchayat == null) {
                context?.showToast("Janpad Panchayat is required")
                return@setOnClickListener
            }

            if (selectedLocationType == LocationType.Village && selectedGramPanchayat == null) {
                context?.showToast("Gram Panchayat is required")
                return@setOnClickListener
            }

            if (selectedTehsil == null) {
                context?.showToast("Tehsil is required")
                return@setOnClickListener
            }

            if (updateOnServer && pincode.isNotBlank() && pincode.length != 6) {
                context?.showToast("Pincode should be 6-digits long")
                return@setOnClickListener
            }

            if (updateOnServer) {
                userViewModel.updateLocation(
                    state = state,
                    district = selectedDistrict,
                    janpad = selectedJanpadPanchayat,
                    gramPanchayat = selectedGramPanchayat,
                    gram = selectedGramPanchayat?.grams?.get(0),
                    tehsil = selectedTehsil,
                    locationType = selectedLocationType!!,
                    area = area,
                    pinCode = pincode,
                    mapLink = selectedMapLink,
                )
            } else {
                val myLocation = MyLocation(
                    current_district = selectedDistrict,
                    current_area = area,
                    current_gram = selectedGramPanchayat?.grams?.get(0),
                    current_state = state,
                    current_maplink = selectedMapLink,
                    current_janpad = selectedJanpadPanchayat,
                    current_tehsil = selectedTehsil,
                    current_pincode = pincode,
                    current_location_type = selectedLocationType,
                    current_gram_panchayat = selectedGramPanchayat
                )

                setFragmentResult(TAG, Bundle().apply {
                    putSerializable("myLocation", myLocation)
                })
            }
        }
    }

    private fun getUserData() {
        if (initialMyLocation == null) {
            userViewModel.getDetails()
        } else {
            if (initialMyLocation!!.current_location_type == LocationType.City) {
                binding.rgLocationType.check(R.id.radioCity)
                binding.etArea.visible()
                binding.etGramPanchayat.gone()
            } else {
                binding.rgLocationType.check(R.id.radioVillage)
                binding.etArea.gone()
                binding.etGramPanchayat.visible()
            }

            initialMyLocation!!.current_pincode?.let { binding.etPincode.setText(it) }
            initialMyLocation!!.current_area?.let { binding.etArea.setText(it) }

            getDistricts()
        }
    }

    private fun getDistricts() {
        addressViewModel.getDistricts(Constants.STATE_MP_ID)
    }

    private fun setObservers() {
        userViewModel.userData.observe(viewLifecycleOwner) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    errorViewVisible(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    loadingViewVisible()
                }

                is ApiResponse.Success -> {
                    response.data?.let {
                        setInitialData(it.data)
                    }
                }
            }
        }

        addressViewModel.districtsData.observe(viewLifecycleOwner) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    errorViewVisible(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    loadingViewVisible()
                }

                is ApiResponse.Success -> {
                    response.data?.let {
                        setDistrictsData(it.data)
                    }
                }
            }
        }

        addressViewModel.janpadData.observe(viewLifecycleOwner) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    closeLoadingDialog()
                    context?.showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    showLoadingDialog()
                }

                is ApiResponse.Success -> {
                    closeLoadingDialog()
                    response.data?.let {
                        setJanpadPanchayatData(it.data)
                    }
                }
            }
        }

        addressViewModel.gramPanchayatData.observe(viewLifecycleOwner) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    closeLoadingDialog()
                    context?.showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    showLoadingDialog()
                }

                is ApiResponse.Success -> {
                    closeLoadingDialog()
                    response.data?.let {
                        setGramPanchayatData(it.data)
                    }
                }
            }
        }

        addressViewModel.tehsilData.observe(viewLifecycleOwner) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    closeLoadingDialog()
                    context?.showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    showLoadingDialog()
                }

                is ApiResponse.Success -> {
                    closeLoadingDialog()
                    response.data?.let {
                        setTehsilData(it.data)
                    }
                }
            }
        }

        userViewModel.updateLocationData.observe(viewLifecycleOwner) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    closeLoadingDialog()
                    context?.showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    showLoadingDialog()
                }

                is ApiResponse.Success -> {
                    closeLoadingDialog()
                    response.data?.let {
                        context?.showToast(it.message, toastType = FancyToast.SUCCESS)

                        if (activity?.intent?.hasExtra(Constants.INTENT_KEY_LAUNCH_PHOTO_PICKER) == true) {
                            startActivity(Intent(activity, PhotoSelect::class.java))
                        }
                        activity?.finish()
                    }
                }
            }
        }
    }

    private fun setInitialData(data: User) {
        user = data

        if (data.current_location_type == LocationType.City) {
            binding.rgLocationType.check(R.id.radioCity)
            binding.etArea.visible()
            binding.etGramPanchayat.gone()
        } else {
            binding.rgLocationType.check(R.id.radioVillage)
            binding.etArea.gone()
            binding.etGramPanchayat.visible()
        }

        data.current_pincode?.let { binding.etPincode.setText(it) }
        data.current_area?.let { binding.etArea.setText(it) }

        getDistricts()
    }

    private fun setDistrictsData(data: List<Location>) {
        binding.etJanpadPanchayat.isEnabled = false
        binding.etGramPanchayat.isEnabled = false
        binding.etTehsil.isEnabled = false
        janpadPanchayatHandler?.clearSelection()
        gramPanchayatHandler?.clearSelection()
        tehsilHandler?.clearSelection()

        districtHandler = binding.etDistrict.setCustomItems(
            data,
            itemToString = { it.name },
            onItemSelected = {
                selectedDistrictId = it._id
                addressViewModel.getJanPanchayat(selectedDistrictId)
            }
        )

        if (isFirstCall) {
            val currentDistrict = if (initialMyLocation != null) {
                initialMyLocation!!.current_district
            } else {
                user?.current_district
            }
            districtHandler?.selectItem(currentDistrict)
        }

//        binding.etDistrict.isEnabled = false
        mainLayoutVisible()
    }

    private fun setJanpadPanchayatData(data: List<Location>) {
        binding.etJanpadPanchayat.isEnabled = true
        binding.etGramPanchayat.isEnabled = false
        binding.etTehsil.isEnabled = false
        janpadPanchayatHandler?.clearSelection()
        gramPanchayatHandler?.clearSelection()
        tehsilHandler?.clearSelection()

        janpadPanchayatHandler = binding.etJanpadPanchayat.setCustomItems(
            data,
            itemToString = { it.name },
            onItemSelected = {
                addressViewModel.getGramPanchayat(it._id)
            }
        )

        if (isFirstCall) {
            val currentJanpad = if (initialMyLocation != null) {
                initialMyLocation!!.current_janpad
            } else {
                user?.current_janpad
            }
            janpadPanchayatHandler?.selectItem(currentJanpad)
        }

        mainLayoutVisible()
    }

    private fun setGramPanchayatData(data: List<Location>) {
        binding.etGramPanchayat.isEnabled = true
        binding.etTehsil.isEnabled = false
        gramPanchayatHandler?.clearSelection()
        tehsilHandler?.clearSelection()

        val finalData = data.flatMap { location ->
            if (!location.grams.isNullOrEmpty()) {
                location.grams.map { gram ->
                    Location(
                        __v = location.__v,
                        _id = location._id,
                        active = location.active,
                        name = "${gram.name} - ${location.name}",
                        grams = listOf(gram),
                        gram_id = gram._id
                    )
                }
            } else {
                emptyList()
            }
        }

        gramPanchayatHandler = binding.etGramPanchayat.setCustomItems(
            finalData,
            itemToString = { it.name },
            onItemSelected = {
                addressViewModel.getTehsil(selectedDistrictId)
            }
        )

        if (isFirstCall) {
            val currentGramPanchayat: Location? = if (initialMyLocation != null) {
                initialMyLocation!!.current_gram_panchayat
            } else {
                user?.current_gram_panchayat
            }

            val currentGram: Location? = if (initialMyLocation != null) {
                initialMyLocation!!.current_gram
            } else {
                user?.current_gram
            }

            var index = -1
            for (i in finalData.indices) {
                val item = finalData[i]
                if (item._id == currentGramPanchayat?._id) {
                    if (item.gram_id != null) {
                        if (item.gram_id == currentGram?._id) {
                            index = i
                            break
                        }
                    } else {
                        index = i
                        break
                    }
                }
            }
            if (index != -1) {
                gramPanchayatHandler?.selectItemByIndex(index)
            }
        }

        mainLayoutVisible()
    }

    private fun setTehsilData(data: List<Location>) {
        binding.etTehsil.isEnabled = true
        tehsilHandler?.clearSelection()

        tehsilHandler = binding.etTehsil.setCustomItems(
            data,
            itemToString = { it.name },
            onItemSelected = {

            }
        )

        if (isFirstCall) {
            val currentTehsil = if (initialMyLocation != null) {
                initialMyLocation!!.current_tehsil
            } else {
                user?.current_tehsil
            }
            tehsilHandler?.selectItem(currentTehsil)
            isFirstCall = false
        }

        mainLayoutVisible()
    }

    fun getLocation() {
        showLoadingDialog()

        CoroutineScope(Dispatchers.Default).launch {
            val gpsTracker = GpsTracker(context)
            if (gpsTracker.canGetLocation()) {
                val latitude = gpsTracker.getLatitude()
                val longitude = gpsTracker.getLongitude()
                currentLongitude = longitude.toString()
                currentLatitude = latitude.toString()
            } else {
                withContext(Dispatchers.Main) { gpsTracker.showSettingsAlert() }
            }

            withContext(Dispatchers.Main) {
                closeLoadingDialog()
            }
        }
    }

    private fun mainLayoutVisible() {
        binding.mainLayout.visibility = View.VISIBLE
        binding.loadingView.root.visibility = View.GONE
        binding.errorView.root.visibility = View.GONE
    }

    private fun loadingViewVisible() {
        binding.mainLayout.visibility = View.GONE
        binding.loadingView.root.visibility = View.VISIBLE
        binding.errorView.root.visibility = View.GONE
    }

    private fun errorViewVisible(errorMsg: String) {
        binding.mainLayout.visibility = View.GONE
        binding.loadingView.root.visibility = View.GONE
        binding.errorView.root.visibility = View.VISIBLE
        binding.errorView.tvError.text = errorMsg

        binding.errorView.btnTryAgain.setOnClickListener {
            getUserData()
        }
    }
}