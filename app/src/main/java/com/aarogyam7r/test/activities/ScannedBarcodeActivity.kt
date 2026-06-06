package com.aarogyam7r.test.activities

import android.Manifest.permission.CAMERA
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Size
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.TorchState
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.cards.ScannedCardsListAdapter
import com.aarogyam7r.test.databinding.ActivityScannedBarcodeBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.QRCodeAnalyzer
import com.aarogyam7r.test.utils.getCopiedText
import com.aarogyam7r.test.utils.getDrawableFromId
import com.aarogyam7r.test.utils.gone
import com.aarogyam7r.test.utils.showErrorToast
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.utils.visible
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.shashank.sony.fancytoastlib.FancyToast
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@AndroidEntryPoint
class ScannedBarcodeActivity : BaseActivity() {

    private lateinit var binding: ActivityScannedBarcodeBinding
    private lateinit var analysisExecutor: ExecutorService
    private lateinit var scannerType: ScannerType
    private val cardsViewModel: CardsViewModel by viewModels()
    private val totalScannedCards = ArrayList<String>()
    private var currentScannedCardNo = ""
    private lateinit var imageAnalysis: ImageAnalysis
    private lateinit var scannedCardsListAdapter: ScannedCardsListAdapter

    override fun onDestroy() {
        super.onDestroy()
        analysisExecutor.shutdown()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScannedBarcodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()

        setObservers()
        setScannedCardsAdapter()

        scannerType = intent.getSerializableExtra("scannerType") as ScannerType
        analysisExecutor = Executors.newSingleThreadExecutor()

        if (scannerType == ScannerType.RECEIVED_STATUS) {
            binding.overlayView.setCustomText("Scanned Cards: 0")
            binding.llReceivedStatus.visibility = View.VISIBLE
            binding.cardSearchLayout.visibility = View.GONE
            getScannedCards()
        } else {
            binding.llReceivedStatus.visibility = View.GONE
            binding.cardSearchLayout.visibility = View.VISIBLE
        }

        binding.overlayView.setCloseVisibilityAndOnClick(true) {
            finish()
        }

        requestCameraPermissionIfMissing { granted ->
            if (granted) {
                startCamera()
            } else {
                setResult(7876, null)
                finish()
            }
        }

        binding.cardSearchLayout.contentDescription = "Paste"
        binding.cardSearchLayout.endIconDrawable =
            getDrawableFromId(R.drawable.baseline_content_paste_24)

        binding.searchEditTxt.setOnEditorActionListener { _, _, _ ->
            val query = binding.searchEditTxt.text.toString().trim()

            if (query.isNotBlank()) {
                giveResult(query)
            }
            true
        }

        binding.searchEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                if (binding.searchEditTxt.text.toString() == "") {
                    binding.cardSearchLayout.endIconDrawable =
                        getDrawableFromId(R.drawable.baseline_content_paste_24)
                    binding.cardSearchLayout.contentDescription = "Paste"
                } else {
                    binding.cardSearchLayout.endIconDrawable =
                        getDrawableFromId(R.drawable.baseline_cancel_24)
                    binding.cardSearchLayout.contentDescription = "Clear"
                }
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        binding.cardSearchLayout.setEndIconOnClickListener {
            if (binding.cardSearchLayout.contentDescription.toString() == "Paste") {
                val text = getCopiedText()
                if (text.isNotBlank()) {
                    giveResult(text)
                }
            } else {
                binding.searchEditTxt.setText("")
            }
        }

        binding.searchEditTxt.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.tvScanningPaused.visible()
            }
        }

        binding.tvScanningPaused.setOnClickListener {
            binding.tvScanningPaused.gone()
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = try {
            ProcessCameraProvider.getInstance(this)
        } catch (e: Exception) {
            onFailure(e)
            return
        }

        cameraProviderFuture.addListener({
            val cameraProvider = try {
                cameraProviderFuture.get()
            } catch (e: Exception) {
                onFailure(e)
                return@addListener
            }

            val preview = Preview.Builder().build().also { it.surfaceProvider = binding.previewView.surfaceProvider }
            imageAnalysis = ImageAnalysis.Builder()
                .setResolutionSelector(
                    ResolutionSelector.Builder().setResolutionStrategy(
                        ResolutionStrategy(
                            Size(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    ).build()
                )
                .build()

            startScanning()

            cameraProvider.unbindAll()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                val camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis)
                binding.overlayView.visibility = View.VISIBLE
                binding.overlayView.setTorchVisibilityAndOnClick(true) { camera.cameraControl.enableTorch(it) }
                camera.cameraInfo.torchState.observe(this) { binding.overlayView.setTorchState(it == TorchState.ON) }
            } catch (e: Exception) {
                binding.overlayView.visibility = View.INVISIBLE
                onFailure(e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun startScanning(delay: Long = 0L) {
        Handler(Looper.getMainLooper()).postDelayed({
            binding.overlayView.isHighlighted = false

            imageAnalysis.setAnalyzer(
                analysisExecutor,
                QRCodeAnalyzer(
                    barcodeFormats = intArrayOf(Barcode.FORMAT_ALL_FORMATS),
                    onSuccess = { barcode ->
                        imageAnalysis.clearAnalyzer()
                        onSuccess(barcode)
                    },
                    onFailure = { exception -> onFailure(exception) },
                    onPassCompleted = { failureOccurred -> onPassCompleted(failureOccurred) }
                )
            )
        }, delay)
    }

    private fun getScannedCards() {
        cardsViewModel.getCardsByStatus(Constants.CARD_STATUS_SUBMITTED, 3)
    }

    private fun updateCardStatus(cardId: String, newStatus: String) {
        cardsViewModel.updateCardStatus(cardId, newStatus)
    }

    private fun getCardByUniqueNumber(uNumber: String) {
        cardsViewModel.getCardByUniqueNumber(uNumber)
    }

    private fun setObservers() {
        cardsViewModel.byStatusCardsData.observe(this) {
            when (it) {
                is ApiResponse.Error -> {
                    scannedCardsErrorVisible(it.errorMessage)
                }

                is ApiResponse.Loading -> {
                    scannedCardsLoadingVisible()
                }

                is ApiResponse.Success -> {
                    it.data?.let { data ->
                        if (data.data.isNotEmpty()) {
                            val cards = data.data[0].data
                            if (cards.isNotEmpty()) {
                                scannedCardsListAdapter.setData(cards)
                                rvScannedCardsVisible()
                                return@let
                            }
                        }

                        scannedCardsErrorVisible("No scanned cards found!")
                    }
                }
            }
        }

        cardsViewModel.queriedCardsData.observe(this) {
            when (it) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    onApiCallFailed(it.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    it.data?.let { data ->
                        if (data.status == Constants.STATUS_SUCCESS) {
                            if (data.data.isEmpty()) {
                                onApiCallFailed("No cards found")
                            } else {
                                val cards = data.data[0].data
                                if (cards.isEmpty()) {
                                    onApiCallFailed("No cards found")
                                } else {
                                    val card = cards[0]
                                    updateCardStatus(card._id, Constants.CARD_STATUS_RECEIVED)
                                }
                            }
                        } else {
                            data.message?.let { it1 -> onApiCallFailed(it1) }
                        }
                    }
                }
            }
        }

        cardsViewModel.cardStatusUpdateData.observe(this) {
            when (it) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    onApiCallFailed(it.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    it.data?.let { data ->
                        showToast(data.message, FancyToast.DEFAULT)
//                        if (data.status == Constants.STATUS_SUCCESS) {
                            totalScannedCards.add(currentScannedCardNo)
                            binding.overlayView.setCustomText("Scanned Cards: ${totalScannedCards.size}")
                        startScanning(SCANNER_RESTART_DELAY)
//                        }
                    }
                }
            }
        }
    }

    private fun setScannedCardsAdapter() {
        scannedCardsListAdapter = ScannedCardsListAdapter(this)
        binding.rvScannedCards.apply {
            adapter = scannedCardsListAdapter
            layoutManager = LinearLayoutManager(this@ScannedBarcodeActivity)
        }
    }

    private fun onApiCallFailed(message: String) {
        showToast(message)
        startScanning(SCANNER_RESTART_DELAY)
    }

    private fun onSuccess(result: Barcode) {
        @Suppress("DEPRECATION")
        val flags = HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING or HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        binding.overlayView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP, flags)

        binding.overlayView.isHighlighted = true

        if (scannerType == ScannerType.SEARCH) {
            result.rawValue?.let { giveResult(it) }
        } else {
            result.rawValue?.let {
                currentScannedCardNo = it
                if (totalScannedCards.contains(currentScannedCardNo)) {
                    onApiCallFailed("This card is already scanned")
                } else {
                    getCardByUniqueNumber(it)
                }
            }
        }
    }

    private fun onFailure(exception: Exception) {
        showErrorToast()
    }

    private fun onPassCompleted(failureOccurred: Boolean) {
        if (!isFinishing) binding.overlayView.isLoading = failureOccurred
    }

    private fun giveResult(data: String) {
        if (data.isNotEmpty()) {
            val intent = Intent(this, SearchCard::class.java)
            intent.putExtra("Query", data)
//            setResult(123, intent)
            startActivity(intent)
            startScanning(SCANNER_RESTART_DELAY)
        }
    }

    private fun requestCameraPermissionIfMissing(onResult: ((Boolean) -> Unit)) {
        if (ContextCompat.checkSelfPermission(this, CAMERA) == PackageManager.PERMISSION_GRANTED) {
            onResult(true)
        } else {
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { onResult(it) }.launch(CAMERA)
        }
    }

    private fun rvScannedCardsVisible() {
        binding.rvScannedCards.visible()
        binding.scannedCardsLoading.gone()
        binding.tvScannedCardsError.gone()
    }

    private fun scannedCardsLoadingVisible() {
        binding.rvScannedCards.gone()
        binding.scannedCardsLoading.visible()
        binding.tvScannedCardsError.gone()
    }

    private fun scannedCardsErrorVisible(error: String) {
        binding.rvScannedCards.gone()
        binding.scannedCardsLoading.gone()
        binding.tvScannedCardsError.visible()
        binding.tvScannedCardsError.text = error
    }

    companion object {
        fun getIntent(context: Context, scannerType: ScannerType): Intent {
            val intent = Intent(context, ScannedBarcodeActivity::class.java)
            intent.putExtra("scannerType", scannerType)
            return intent
        }

        private const val SCANNER_RESTART_DELAY = 1500L
    }

    enum class ScannerType {
        SEARCH,
        RECEIVED_STATUS
    }
}