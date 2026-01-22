package com.goldsikka.xaltrust.ui.home.fragment

import android.app.Dialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.goldsikka.xaltrust.databinding.FragmentHomeBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.formatter.ValueFormatter
import com.goldsikka.xaltrust.R
import com.goldsikka.xaltrust.ui.home.viewModel.PropertyFormViewModel
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.monosage.utils.NetworkResult
import com.goldsikka.xaltrust.data.remote.model.home.request.PropertyFormRequest
import com.goldsikka.xaltrust.data.remote.model.home.response.AllCityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.AreaNameResponse
import com.goldsikka.xaltrust.data.remote.model.home.response.CityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.LocalityItem
import com.goldsikka.xaltrust.data.remote.model.home.response.StateItem
import com.goldsikka.xaltrust.data.remote.model.home.response.YearlyPrice
import com.goldsikka.xaltrust.ui.home.adapter.AllCitiesAdapter
import com.goldsikka.xaltrust.ui.home.adapter.PrimeLocalitiesAdapter
import com.goldsikka.xaltrust.ui.home.adapter.CitiesNameAdapter
import com.goldsikka.xaltrust.ui.home.adapter.LocalitiesNameAdapter
import com.goldsikka.xaltrust.ui.home.adapter.StateNameAdapter
import com.goldsikka.xaltrust.ui.home.viewModel.PriceDiscoveryViewModel
import com.goldsikka.xaltrust.ui.home.viewModel.PrimeLocalitiesViewModel
import com.goldsikka.xaltrust.utils.Constants.Toasty
import com.goldsikka.xaltrust.utils.Constants.formatIndianPrice
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PropertyFormViewModel by viewModels()
    private val priceDiscoveryViewModel: PriceDiscoveryViewModel by viewModels()
    private val primeLocalitiesViewModel: PrimeLocalitiesViewModel by viewModels()

    private var selectedPropertyType: String? = null

    var openDialog = false

    var selectedProperty = true
    var propertyTypeForGraph = "Residential Plot"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.layoutPropertyForm.loginButton.setOnClickListener {
            if (validateForm()) {
                submitPropertyForm()
            }
        }

        binding.layoutPropertyForm.enterNumber.apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(10))
        }

        binding.layoutPropertyForm.whatsap.apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(10))
        }

        binding.layoutPropertyForm.eneterPin.apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(6))
        }

        binding.layoutPropertyForm.expectedValue.apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(12))
        }

        binding.layoutPropertyForm.area.apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            filters = arrayOf(InputFilter.LengthFilter(12))
        }

        binding.layoutPropertyForm.enterName.filters = arrayOf(
            InputFilter { source, _, _, _, _, _ ->
                source.filter { it.isLetter() || it == ' ' || it == '.' }
            }
        )

        binding.layoutGraphForm.tvArea.setText("All Area")
        priceDiscoveryViewModel.getPriceDiscoveryWithoutLocality(
            "Hyderabad",
            propertyTypeForGraph
        )

        observePriceDiscovery()
        observeResponse()
        observeStatesResponse()
        observeAllCitiesResponse()
        observeAllLocalitiesByCitiesResponse("Hyderabad")
        observePrimeLocalitiesResponse()
        roadSizeList()
        commercialResidential()
        footer()

        binding.layoutPropertyForm.bgState.setOnClickListener {
            viewModel.cachedStates?.let {
                showStatesNameDialog(ArrayList(it))
            }
        }

        binding.layoutPropertyForm.enterState.setOnClickListener {
            viewModel.cachedStates?.let {
                showStatesNameDialog(ArrayList(it))
            }
        }

        binding.layoutPropertyForm.bgCity.setOnClickListener {
            if (!binding.layoutPropertyForm.enterState.text.isEmpty()) {
                viewModel.cachedCities?.let {
                    showCitiesNameDialog(it)
                }
            } else {
                Toasty(requireContext(), "Select State")
            }
        }

        binding.layoutPropertyForm.enterCity.setOnClickListener {
            if (!binding.layoutPropertyForm.enterState.text.isEmpty()) {
                viewModel.cachedCities?.let {
                    showCitiesNameDialog(it)
                }
            } else {
                Toasty(requireContext(), "Select State")
            }

        }

        binding.layoutPropertyForm.bgAddress.setOnClickListener {
            if (!selectedPropertyType.isNullOrEmpty()) {
                if (!binding.layoutPropertyForm.enterCity.text.isEmpty()) {
                    viewModel.cachedLocalities?.let {
                        showLocalitiesNameDialog(it)
                    }

                } else {
                    Toasty(requireContext(), "Select City")
                }
            } else {
                Toasty(requireContext(), "Please select property type")
            }
        }

        binding.layoutPropertyForm.enterAdress.setOnClickListener {
            if (!selectedPropertyType.isNullOrEmpty()) {
                if (!binding.layoutPropertyForm.enterCity.text.isEmpty()) {
                    viewModel.cachedLocalities?.let {
                        showLocalitiesNameDialog(it)
                    }
                } else {
                    Toasty(requireContext(), "Select City")
                }
            } else {
                Toasty(requireContext(), "Please select property type")
            }
        }

        binding.layoutPropertyForm.commercial.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedPropertyType = "commercial"
                observeLocalitiesResponse(binding.layoutPropertyForm.enterCity.text.toString())
            }
        }

        binding.layoutPropertyForm.NonCommercial.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedPropertyType = "non-commercial"
                observeLocalitiesResponse(binding.layoutPropertyForm.enterCity.text.toString())
            }
        }

        binding.layoutPropertyForm.toggleCheckBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val mobile = binding.layoutPropertyForm.enterNumber.text.toString().trim()
                if (mobile.length != 10 ||
                    mobile[0] !in listOf('6', '7', '8', '9')
                ) {
                    binding.layoutPropertyForm.whatsap.setText("")
                    binding.layoutPropertyForm.toggleCheckBox.isChecked = false
                    Toasty(requireContext(), "Enter valid 10-digit mobile number")
                } else {
                    binding.layoutPropertyForm.whatsap.setText(mobile)
                }
            } else {
                binding.layoutPropertyForm.whatsap.setText("")
            }
        }

        // Price discovery graph
        binding.layoutGraphForm.tvlocation.setOnClickListener {
            priceDiscoveryViewModel.cachedAllCities?.let {
                showAllCitiesDialog(it)
            }
        }

        binding.layoutGraphForm.linearLocation.setOnClickListener {
            priceDiscoveryViewModel.cachedAllCities?.let {
                showAllCitiesDialog(it)
            }
        }

        binding.layoutGraphForm.tvArea.setOnClickListener {
            if (priceDiscoveryViewModel.cachedAllLocalities == null) {
                Toasty(requireContext(), "First Select City")
            } else {
                priceDiscoveryViewModel.cachedAllLocalities?.let {
                    showAllLocalitiesByCitiesDialog(it)
                }
            }

        }

        binding.layoutGraphForm.linearArea.setOnClickListener {
            if (priceDiscoveryViewModel.cachedAllLocalities == null) {
                Toasty(requireContext(), "First Select City")
            } else {
                priceDiscoveryViewModel.cachedAllLocalities?.let {
                    showAllLocalitiesByCitiesDialog(it)
                }
            }
        }

    }

    private fun validateForm(): Boolean {

        // Full Name
        val name = binding.layoutPropertyForm.enterName.text.toString().trim()

        if (name.length <= 2) {
            binding.layoutPropertyForm.enterName.error = "Enter full name"
            binding.layoutPropertyForm.enterName.requestFocus()
            return false
        }

        if (!name.matches(Regex("^[a-zA-Z .]+$"))) {
            binding.layoutPropertyForm.enterName.error = "Name should contain only letters"
            binding.layoutPropertyForm.enterName.requestFocus()
            return false
        }

        // Mobile Number
        val mobile = binding.layoutPropertyForm.enterNumber.text.toString().trim()
        if (mobile.length != 10 ||
            mobile[0] !in listOf('6', '7', '8', '9')
        ) {
            binding.layoutPropertyForm.enterNumber.error = "Enter valid 10-digit mobile number"
            binding.layoutPropertyForm.enterNumber.requestFocus()
            return false
        }

        // Email
        val email = binding.layoutPropertyForm.enterEmail.text.toString().trim()
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutPropertyForm.enterEmail.error = "Enter valid email"
            binding.layoutPropertyForm.enterEmail.requestFocus()
            return false
        }

        // WhatsApp
        if (binding.layoutPropertyForm.whatsap.text.toString().trim().length != 10 ||
            binding.layoutPropertyForm.whatsap.text[0] !in listOf('6', '7', '8', '9')
        ) {
            binding.layoutPropertyForm.whatsap.error = "Enter valid WhatsApp number"
            binding.layoutPropertyForm.whatsap.requestFocus()
            return false
        }

        // Want To (Buy / Sell)
        if (binding.layoutPropertyForm.rgWantTo.checkedRadioButtonId == -1) {
            Toasty(requireContext(), "Please select Buy or Sell")
            return false
        }

        // Property Type
        if (!binding.layoutPropertyForm.commercial.isChecked && !binding.layoutPropertyForm.NonCommercial.isChecked) {
            Toasty(requireContext(), "Please select property type")
            return false
        }

        // Address
        if (binding.layoutPropertyForm.enterAdress.text.toString().trim().isEmpty()) {
            binding.layoutPropertyForm.enterAdress.error = "Enter address"
            binding.layoutPropertyForm.enterAdress.requestFocus()
            return false
        }

        // State
        if (binding.layoutPropertyForm.enterState.text.toString().trim().isEmpty()) {
            binding.layoutPropertyForm.enterState.error = "Enter state"
            binding.layoutPropertyForm.enterState.requestFocus()
            return false
        }

        // City
        if (binding.layoutPropertyForm.enterCity.text.toString().trim().isEmpty()) {
            binding.layoutPropertyForm.enterCity.error = "Enter city"
            binding.layoutPropertyForm.enterCity.requestFocus()
            return false
        }

        // District
        if (binding.layoutPropertyForm.enterDisct.text.toString().trim().isEmpty()) {
            binding.layoutPropertyForm.enterDisct.error = "Enter district/zone"
            binding.layoutPropertyForm.enterDisct.requestFocus()
            return false
        }

        // Pincode
        val pin = binding.layoutPropertyForm.eneterPin.text.toString().trim()
        if (pin.length != 6) {
            binding.layoutPropertyForm.eneterPin.error = "Enter valid pincode"
            binding.layoutPropertyForm.eneterPin.requestFocus()
            return false
        }

        if (pin.startsWith("0")) {
            binding.layoutPropertyForm.eneterPin.error =
                "Value should not start with 0"
            binding.layoutPropertyForm.eneterPin.requestFocus()
            return false
        }

        // Area
        val areaText = binding.layoutPropertyForm.area.text.toString().trim()

        if (areaText.isEmpty()) {
            binding.layoutPropertyForm.area.error = "Enter area"
            binding.layoutPropertyForm.area.requestFocus()
            return false
        }

        val areaValue = areaText.toIntOrNull()
        if (areaValue == null || areaValue <= 0) {
            binding.layoutPropertyForm.area.error = "Enter valid area"
            binding.layoutPropertyForm.area.requestFocus()
            return false
        }

        val valueText =
            binding.layoutPropertyForm.expectedValue.text.toString().trim()

        if (valueText.isEmpty()) {
            binding.layoutPropertyForm.expectedValue.error = "Enter value"
            binding.layoutPropertyForm.expectedValue.requestFocus()
            return false
        }

        if (valueText.startsWith("0")) {
            binding.layoutPropertyForm.expectedValue.error =
                "Value should not start with 0"
            binding.layoutPropertyForm.expectedValue.requestFocus()
            return false
        }

        // Road Size
        if (binding.layoutPropertyForm.sizeFT.text.toString().trim().isEmpty()) {
            binding.layoutPropertyForm.sizeFT.error = "Enter road size"
            binding.layoutPropertyForm.sizeFT.requestFocus()
            return false
        }

        // Agreement checkbox
        if (!binding.layoutPropertyForm.cbAgreement.isChecked) {
            Toasty(requireContext(), "Please accept the agreement")
            return false
        }

        return true
    }

    fun roadSizeList() {

        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.road_size_list,
            android.R.layout.simple_spinner_item
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.layoutPropertyForm.spinnerRoadSize.adapter = adapter

        binding.layoutPropertyForm.spinnerRoadSize.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {

                    // Ignore first item
                    if (position == 0) {
                        binding.layoutPropertyForm.sizeFT.setText("")
                        return
                    }

                    val selectedItem = parent?.getItemAtPosition(position).toString()
                    binding.layoutPropertyForm.sizeFT.setText(selectedItem)
                    binding.layoutPropertyForm.sizeFT.error = null
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
    }

    private fun submitPropertyForm() {

        val request = PropertyFormRequest(
            fullName = binding.layoutPropertyForm.enterName.text.toString().trim(),
            email = binding.layoutPropertyForm.enterEmail.text.toString().trim(),
            mobileNumber = binding.layoutPropertyForm.enterNumber.text.toString().trim(),
            whatsapp = binding.layoutPropertyForm.whatsap.text.toString().trim(),
            sameAsMobile = true,

            city = binding.layoutPropertyForm.enterCity.text.toString().trim(),
            district = binding.layoutPropertyForm.enterDisct.text.toString().trim(),
            state = binding.layoutPropertyForm.enterState.text.toString().trim(),

            propertyType = if (binding.layoutPropertyForm.commercial.isChecked) "commercial" else "non-commercial",

            transactionType = if (binding.layoutPropertyForm.rbBuy.isChecked)
                "buy" else "sell",

            addressLocality = binding.layoutPropertyForm.enterAdress.text.toString().trim(),
            pincode = binding.layoutPropertyForm.eneterPin.text.toString().trim(),
            expected_value = binding.layoutPropertyForm.expectedValue.text.toString().trim(),
            areaSquareYards = binding.layoutPropertyForm.area.text.toString().trim(),
            road_size = binding.layoutPropertyForm.sizeFT.text.toString().trim(),

            agree = binding.layoutPropertyForm.cbAgreement.isChecked
        )

        Log.d("FORM_REQUEST", Gson().toJson(request))
        viewModel.submitPropertyForm(request)
        openDialog = true
    }

    private fun observeResponse() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.propertyFormResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message
                            if (openDialog) {
                                showPropertyPriceInsightsDialog(
                                    result.data?.priceEstimate?.averagePriceRange?.range.toString(),
                                    result.data?.priceEstimate?.recommendedPrice?.forYourArea?.total.toString(),
                                )
                                openDialog = false
                            }
                        }

                        is NetworkResult.Error -> {
                            // show error
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun observePriceDiscovery() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                priceDiscoveryViewModel.priceDiscoveryResponse.collect { result ->
                    when (result) {

                        is NetworkResult.Loading -> {
                            // show shimmer or loader
                        }

                        is NetworkResult.Success -> {
                            if (result.data?.yearlySummary == null){
                                Toasty(requireContext(), "No Commercial price data available")
                                selectResidential()
                                selectedProperty = true
                                propertyTypeForGraph = "Residential Plot"

                                binding.layoutGraphForm.tvArea.setText("All Area")
                                binding.layoutGraphForm.apply {
                                    priceDiscoveryViewModel.getPriceDiscoveryWithoutLocality(
                                        tvlocation.text.toString(),
                                        propertyTypeForGraph
                                    )
                                }
                            }else {
                                val yearlyData = result.data?.yearlySummary
                                yearlyData?.let { setupChart(it) } // ✅ APPLY API DATA HERE
                                binding.layoutGraphForm.tvCurrentAvgPrice.text =
                                    formatIndianPrice(result.data?.currentPrice?.toLong())

                                binding.layoutGraphForm.tvGrowth.setText("+" + result.data?.currentGrowth + " %")
                            }
                        }

                        is NetworkResult.Error -> {
                            // show error
                            Toasty(requireContext(), result.message.toString())
                            selectResidential()
                            selectedProperty = true
                            propertyTypeForGraph = "Residential Plot"

                            binding.layoutGraphForm.tvArea.setText("All Area")
                            binding.layoutGraphForm.apply {
                                priceDiscoveryViewModel.getPriceDiscoveryWithoutLocality(
                                    tvlocation.text.toString(),
                                    propertyTypeForGraph
                                )
                            }
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun setupChart(yearlySummary: List<YearlyPrice>) {

        val chart = binding.layoutGraphForm.lineChart

        // -------- CONVERT API DATA --------
        val entries = ArrayList<Entry>()

        yearlySummary.forEachIndexed { index, item ->
            entries.add(
                Entry(
                    item.year.toFloat(),     // X-axis (Year)
                    item.price.toFloat()     // Y-axis (Price)
                )
            )
        }

        // -------- LINE DATASET --------
        val dataSet = LineDataSet(entries, "").apply {
            color = Color.parseColor("#6DB7A1")
            setCircleColor(color)
            circleRadius = 3f
            lineWidth = 2f
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillDrawable = ContextCompat.getDrawable(
                requireContext(),
                R.drawable.bg_green_fade
            )
            setDrawValues(false)
        }

        chart.data = LineData(dataSet)

        // -------- X AXIS (YEARS) --------
        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f
            setDrawGridLines(false)
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return value.toInt().toString()
                }
            }
            textColor = Color.GRAY
        }

        // -------- Y AXIS (PRICE) --------
        chart.axisLeft.apply {
            setDrawGridLines(true)
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return "₹ ${value.toInt() / 1000}K"
                }
            }
            textColor = Color.GRAY
        }

        chart.axisRight.isEnabled = false

        // -------- FINAL CONFIG --------
        chart.apply {
            description.isEnabled = false
            legend.isEnabled = false
            setTouchEnabled(false)
            setScaleEnabled(false)
            animateX(1000)
            invalidate()
        }
    }

    private fun showPropertyPriceInsightsDialog(priceRangeText: String, propertyValueText: String) {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_property_price_insights)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val btnClose = dialog.findViewById<TextView>(R.id.btnClose)
        val priceRange = dialog.findViewById<TextView>(R.id.priceRange)
        val propertyValue = dialog.findViewById<TextView>(R.id.propertyValue)
        val cityName = dialog.findViewById<TextView>(R.id.cityName)
        val localityName = dialog.findViewById<TextView>(R.id.localityName)
        val propertyType = dialog.findViewById<TextView>(R.id.propertyType)
        val area = dialog.findViewById<TextView>(R.id.area)

        area.setText(binding.layoutPropertyForm.area.text.toString())
        cityName.setText("\uD83D\uDCCD City : " + binding.layoutPropertyForm.enterCity.text.toString())
        localityName.setText("\uD83D\uDCCC Locality : " + binding.layoutPropertyForm.enterAdress.text.toString())
        propertyType.setText("\uD83C\uDFE0 Property Type : " + if (binding.layoutPropertyForm.commercial.isChecked) "commercial" else "non-commercial")

        propertyValue.setText(propertyValueText)
        priceRange.setText(priceRangeText)

        btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun observeStatesResponse() {
        viewModel.getStatesName()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.statesNameResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message
                            viewModel.cachedStates = result.data?.data?.states

                        }

                        is NetworkResult.Error -> {
                            // show error

                        }

                        else -> {}
                    }
                }
            }
        }
    }

    fun observeCitiesResponse(stateName: String) {
        viewModel.getCitiesNameByState(stateName)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.citiesNameByStateResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message

                            viewModel.cachedCities = result.data?.data?.cities

                        }

                        is NetworkResult.Error -> {
                            // show error

                        }

                        else -> {}
                    }
                }
            }
        }
    }

    fun observeLocalitiesResponse(cityName: String) {
        viewModel.getLocalitiesByCity(cityName, selectedPropertyType.toString())
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.localitiesNameByCityResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message
                            viewModel.cachedLocalities =
                                result.data?.data?.localities as ArrayList<LocalityItem>?
                        }

                        is NetworkResult.Error -> {
                            // show error
                            binding.layoutPropertyForm.propertyTitle.setText(result.message)
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    /// Graph Section Response
    fun observeAllCitiesResponse() {
        priceDiscoveryViewModel.getAllCities()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                priceDiscoveryViewModel.allCitiesResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message

                            priceDiscoveryViewModel.cachedAllCities = result.data?.data?.cities

                        }

                        is NetworkResult.Error -> {
                            // show error

                        }

                        else -> {}
                    }
                }
            }
        }
    }

    fun observeAllLocalitiesByCitiesResponse(cityName: String) {
        priceDiscoveryViewModel.getAllLocalitiesByCity(cityName)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                priceDiscoveryViewModel.allLocalitiesByCityResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message
                            priceDiscoveryViewModel.cachedAllLocalities =
                                result.data?.data?.localities
                        }

                        is NetworkResult.Error -> {

                        }

                        else -> {}
                    }
                }
            }
        }
    }

    private fun showStatesNameDialog(stateItem: ArrayList<StateItem>) {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_state_name)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val stateRecyclerView = dialog.findViewById<RecyclerView>(R.id.stateNameRecyclerView)
        val adapter = StateNameAdapter(stateItem) { selectedState ->
            observeCitiesResponse(selectedState.state)
            binding.layoutPropertyForm.enterState.setText(selectedState.state)
            binding.layoutPropertyForm.enterCity.setText("")
            binding.layoutPropertyForm.enterAdress.setText("")
            dialog.dismiss()
        }

        stateRecyclerView.layoutManager =
            GridLayoutManager(
                requireContext(),
                1, // number of ROWS
                RecyclerView.VERTICAL,
                false
            )

        stateRecyclerView.adapter = adapter

        dialog.show()
    }

    private fun showCitiesNameDialog(citiesItem: List<CityItem>?) {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_state_name)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val stateRecyclerView = dialog.findViewById<RecyclerView>(R.id.stateNameRecyclerView)
        val dialogTitle = dialog.findViewById<TextView>(R.id.dialogTitle)

        dialogTitle.setText("Select City")

        val adapter = CitiesNameAdapter(citiesItem as ArrayList<CityItem>) { selectedState ->
            observeLocalitiesResponse(selectedState.city)
            binding.layoutPropertyForm.enterCity.setText(selectedState.city)
            binding.layoutPropertyForm.enterAdress.setText("")
            dialog.dismiss()
        }

        stateRecyclerView.layoutManager =
            GridLayoutManager(
                requireContext(),
                1, // number of ROWS
                RecyclerView.VERTICAL,
                false
            )

        stateRecyclerView.adapter = adapter

        dialog.show()
    }

    private fun showLocalitiesNameDialog(localityItem: ArrayList<LocalityItem>?) {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_state_name)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val stateRecyclerView = dialog.findViewById<RecyclerView>(R.id.stateNameRecyclerView)
        val dialogTitle = dialog.findViewById<TextView>(R.id.dialogTitle)
        val comingSoonText = dialog.findViewById<TextView>(R.id.comingSoonText)

        dialogTitle.setText("Select Locality")

        if (localityItem?.isEmpty != true) {
            comingSoonText.visibility = View.GONE
            stateRecyclerView.visibility = View.VISIBLE
            val adapter =
                LocalitiesNameAdapter(localityItem as ArrayList<LocalityItem>) { selectedLocality ->
                    binding.layoutPropertyForm.enterAdress.setText(selectedLocality.name)
                    binding.layoutPropertyForm.enterAdress.error = null
                    dialog.dismiss()
                }

            stateRecyclerView.layoutManager =
                GridLayoutManager(
                    requireContext(),
                    1, // number of ROWS
                    RecyclerView.VERTICAL,
                    false
                )

            stateRecyclerView.adapter = adapter
        } else {
            comingSoonText.visibility = View.VISIBLE
            stateRecyclerView.visibility = View.GONE
        }

        dialog.show()
    }

    ///Graph Section Dialog
    fun commercialResidential() {
        selectResidential()
        binding.layoutGraphForm.apply {

            btnCommercial.setOnClickListener {
                if (selectedProperty) {
                    selectCommercial()
                    selectedProperty = false
                    propertyTypeForGraph = "Commercial"
                    if (tvArea.text == "All Area"){
                        priceDiscoveryViewModel.getPriceDiscoveryWithoutLocality(
                            tvlocation.text.toString(),
                            propertyTypeForGraph
                        )
                    }else {
                        priceDiscoveryViewModel.getPriceDiscovery(
                            tvArea.text.toString(),
                            tvlocation.text.toString(),
                            propertyTypeForGraph
                        )
                    }
                }
            }

            btnResidential.setOnClickListener {
                if (!selectedProperty) {
                    selectResidential()
                    selectedProperty = true
                    propertyTypeForGraph = "Residential Plot"
                    if (tvArea.text == "All Area"){
                        priceDiscoveryViewModel.getPriceDiscoveryWithoutLocality(
                            tvlocation.text.toString(),
                            propertyTypeForGraph
                        )
                    }else {
                        priceDiscoveryViewModel.getPriceDiscovery(
                            tvArea.text.toString(),
                            tvlocation.text.toString(),
                            propertyTypeForGraph
                        )
                    }
                }

            }

        }

    }

    private fun selectResidential() {
        binding.layoutGraphForm.apply {
            btnResidential.setBackgroundResource(R.drawable.bg_selected_location)
            tvResidential.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

            btnCommercial.setBackgroundResource(R.drawable.bg_location)
            tvCommercial.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.colorPrimary
                )
            )
        }
    }

    private fun selectCommercial() {
        binding.layoutGraphForm.apply {
            btnCommercial.setBackgroundResource(R.drawable.bg_selected_location)
            tvCommercial.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

            btnResidential.setBackgroundResource(R.drawable.bg_location)
            tvResidential.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.colorPrimary
                )
            )
        }
    }

    private fun showAllCitiesDialog(citiesItem: List<AllCityItem>?) {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_state_name)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val stateRecyclerView = dialog.findViewById<RecyclerView>(R.id.stateNameRecyclerView)
        val dialogTitle = dialog.findViewById<TextView>(R.id.dialogTitle)

        dialogTitle.setText("Select City")

        val adapter = AllCitiesAdapter(citiesItem as ArrayList<AllCityItem>) { selectedState ->
            observeAllLocalitiesByCitiesResponse(selectedState.name.toString())
            binding.layoutGraphForm.tvlocation.setText(selectedState.name)
            binding.layoutGraphForm.tvArea.setText("All Area")
            binding.layoutGraphForm.apply {
                priceDiscoveryViewModel.getPriceDiscoveryWithoutLocality(
                    tvlocation.text.toString(),
                    propertyTypeForGraph
                )
            }
            dialog.dismiss()
        }

        stateRecyclerView.layoutManager =
            GridLayoutManager(
                requireContext(),
                1, // number of ROWS
                RecyclerView.VERTICAL,
                false
            )

        stateRecyclerView.adapter = adapter

        dialog.show()
    }

    private fun showAllLocalitiesByCitiesDialog(localityItem: List<LocalityItem>?) {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_state_name)
        dialog.setCancelable(true)

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val stateRecyclerView = dialog.findViewById<RecyclerView>(R.id.stateNameRecyclerView)
        val dialogTitle = dialog.findViewById<TextView>(R.id.dialogTitle)

        dialogTitle.setText("Select Locality")

        val adapter =
            LocalitiesNameAdapter(localityItem as ArrayList<LocalityItem>) { selectedLocality ->
                binding.layoutGraphForm.tvArea.setText(selectedLocality.name)
                binding.layoutGraphForm.apply {
                    priceDiscoveryViewModel.getPriceDiscovery(
                        selectedLocality.name,
                        tvlocation.text.toString(),
                        propertyTypeForGraph
                    )
                }
                dialog.dismiss()
            }

        stateRecyclerView.layoutManager =
            GridLayoutManager(
                requireContext(),
                1, // number of ROWS
                RecyclerView.VERTICAL,
                false
            )

        stateRecyclerView.adapter = adapter

        dialog.show()
    }

    ///Prime Localities
    fun observePrimeLocalitiesResponse() {
        primeLocalitiesViewModel.getPrimeLocalities()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                primeLocalitiesViewModel.primeLocalitiesResponse.collect { result ->
                    when (result) {
                        is NetworkResult.Loading -> {
                            // show loader
                        }

                        is NetworkResult.Success -> {
                            // success message
                            val adapter =
                                result.data?.data?.primeLocalities?.let { PrimeLocalitiesAdapter(it) }

                            binding.layoutAreaName.areaNameRecyclerView.layoutManager =
                                GridLayoutManager(
                                    requireContext(),
                                    2, // number of ROWS
                                    RecyclerView.HORIZONTAL,
                                    false
                                )

                            binding.layoutAreaName.areaNameRecyclerView.adapter = adapter
                        }

                        is NetworkResult.Error -> {
                            // show error

                        }

                        else -> {}
                    }
                }
            }
        }
    }

    fun footer() {
        binding.layoutFooter.tvPrivacyPolicy.setOnClickListener {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("http://stg.xaltrust.com/privacy-policy")
            )
            startActivity(intent)
        }

        binding.layoutFooter.tvTermAndConditions.setOnClickListener {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("http://stg.xaltrust.com/terms-and-conditions")
            )
            startActivity(intent)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // ✅ prevents memory leak
    }
}
