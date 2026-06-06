package com.aarogyam7r.test.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.AdapterView
import android.widget.Button
import androidx.activity.addCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.CustomSpinnerAdapter
import com.aarogyam7r.test.adapters.cards.FamilyMembersListAdapter
import com.aarogyam7r.test.databinding.ActivityAddCardBinding
import com.aarogyam7r.test.dialogs.LocationSetDialog
import com.aarogyam7r.test.dialogs.location.OneTimeLocationDialog
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.helpers.Const
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.models.address.Location
import com.aarogyam7r.test.models.address.MyLocation
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardFamilyMember
import com.aarogyam7r.test.models.cards.CardIdProof
import com.aarogyam7r.test.models.cards.CardPlanValidity
import com.aarogyam7r.test.paging.cards.CardsPagingSource
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.OnOneClickListener
import com.aarogyam7r.test.utils.RedirectionHelper
import com.aarogyam7r.test.utils.capitalizeEachWord
import com.aarogyam7r.test.utils.capitalizeWords
import com.aarogyam7r.test.utils.clearText
import com.aarogyam7r.test.utils.enums.CardsDataType
import com.aarogyam7r.test.utils.enums.LocationType
import com.aarogyam7r.test.utils.getColorFromId
import com.aarogyam7r.test.utils.getCopiedText
import com.aarogyam7r.test.utils.getCurrentYear
import com.aarogyam7r.test.utils.gone
import com.aarogyam7r.test.utils.hideKeyboard
import com.aarogyam7r.test.utils.invisible
import com.aarogyam7r.test.utils.isViewBackgroundDark
import com.aarogyam7r.test.utils.loadImage
import com.aarogyam7r.test.utils.setColoredHint
import com.aarogyam7r.test.utils.showKeyboard
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.utils.visible
import com.aarogyam7r.test.viewmodels.AddressViewModel
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.aarogyam7r.test.viewmodels.FilesViewModel
import com.aarogyam7r.test.viewmodels.UserViewModel
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.hbisoft.pickit.PickiT
import com.hbisoft.pickit.PickiTCallbacks
import com.shashank.sony.fancytoastlib.FancyToast
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import io.paperdb.Paper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TreeMap
import java.util.regex.Pattern
import kotlin.math.min
import androidx.core.net.toUri

@AndroidEntryPoint
class AddCard : BaseActivity(), PickiTCallbacks, OneTimeLocationDialog.OneTimeLocationSelectedListener {

    companion object {
        private const val IMAGE_WHAT_PICK_CODE: Int = 4857574
    }

    private val cardsViewModel: CardsViewModel by viewModels()
    private val filesViewModel: FilesViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()

    private var myLocation: MyLocation? = null

    private var originalImageUri: String = ""
    private var selectedImageUri: String = ""
    private var lengthFilter: LengthFilter? = null
    private var pickiT: PickiT? = null
    private var userIsInteracting: Boolean = false
    private lateinit var binding: ActivityAddCardBinding
    private lateinit var familyMembersListAdapter: FamilyMembersListAdapter

    private var planPrice: Int = 0
    private var totalPrice = MutableLiveData<Int>()
    private var finalPrice = MutableLiveData<Int>()
    private var discountAmount = MutableLiveData<Int>()
    private var receivedAmount = MutableLiveData<Int>()
    private var remainingAmount: Int? = null
    private var minimumReceiveAmount: Int = 0

    private var currentCard: Card? = null
    private var isImageCropped: Boolean = false
    private var isSubmittedCard = false
    private var currentYear = getCurrentYear()
    private var minYear = 1920

    private lateinit var bottomBtnsHideAnim: Animation
    private lateinit var bottomBtnsShowAnim: Animation
    private var uploadedCroppedImage = ""
    private var isSavingCardInLocal = false
    private var isByTL = false

    enum class CardSaveType {
        SAVE_ONLY,
        SAVE_AND_PRINT,
        SUBMIT
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        userIsInteracting = true
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()
        isByTL = intent.getBooleanExtra("isByTL", false)

        pickiT = PickiT(this, this, this)
        setupFamilyMembersRv()
        setObservers()
        initAnims()

        onBackPressedDispatcher.addCallback {
            val builder = MaterialAlertDialogBuilder(
                this@AddCard
            )
            builder.setTitle("Are you sure?")
                .setMessage("Are you sure you want to go back?")

            val customButtonView: View =
                LayoutInflater.from(this@AddCard).inflate(R.layout.back_dialog_btn_design, null)
            val noBtn: Button = customButtonView.findViewById(R.id.noBtn)
            val yesBtn: Button = customButtonView.findViewById(R.id.yesBtn)
            builder.setView(customButtonView)
            val dialog: AlertDialog = builder.show()

            yesBtn.setOnClickListener {
                dialog.dismiss()
                finish()
            }
            noBtn.setOnClickListener {
                dialog.dismiss()
            }
        }

        binding.backBtn.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        if (intent.hasExtra("phone")) {
            binding.mobileNoEditTxt.setText(intent.getStringExtra("phone"))
        }
        if (intent.hasExtra("name")) {
            binding.fatherHusbandNameEditTxt.setText(intent.getStringExtra("name"))
        }
        if (intent.hasExtra("path")) {
            binding.pickImageTxtBtn.visibility = View.VISIBLE
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
            pickiT!!.getPath(intent.getStringExtra("path")?.toUri(), Build.VERSION.SDK_INT)
        }

        progressVisible()

        binding.bloodGroupEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor)

        val adapter = CustomSpinnerAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf(*resources.getStringArray(R.array.verificationIdOptionList))
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.verificationIdSpinner.adapter = adapter
        binding.verificationIdEditTxt.filters =
            arrayOf<InputFilter>(LengthFilter(4).also { lengthFilter = it })
        binding.verificationIdSpinner.setSelection(0)

        binding.verificationIdEditTxt.hint =
            binding.verificationIdSpinner.selectedItem.toString()

        binding.verificationIdSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    adapterView: AdapterView<*>?,
                    view: View,
                    i: Int,
                    l: Long,
                ) {
                    adapter.setSelection(i)
                    if (userIsInteracting) {
                        when (binding.verificationIdSpinner.selectedItemPosition) {
                            1 -> {
                                binding.verificationIdEditTxt.hint =
                                    binding.verificationIdSpinner.selectedItem.toString()
                                binding.verificationIdEditTxt.filters =
                                    arrayOf<InputFilter>(LengthFilter(10).also {
                                        lengthFilter = it
                                    })
                                binding.verificationIdEditTxt.inputType =
                                    InputType.TYPE_CLASS_TEXT
                                binding.verificationIdEditTxt.setText("")
                            }

                            0 -> {
                                binding.verificationIdEditTxt.hint = "Aadhaar number"
                                binding.verificationIdEditTxt.filters =
                                    arrayOf<InputFilter>(LengthFilter(4).also {
                                        lengthFilter = it
                                    })
                                binding.verificationIdEditTxt.inputType =
                                    InputType.TYPE_CLASS_NUMBER
                                binding.verificationIdEditTxt.setText("")
                            }

                            2 -> {
                                binding.verificationIdEditTxt.hint = "Enter"
                                binding.verificationIdEditTxt.filters =
                                    arrayOf<InputFilter>(LengthFilter(1000).also {
                                        lengthFilter = it
                                    })
                                binding.verificationIdEditTxt.inputType =
                                    InputType.TYPE_CLASS_TEXT
                            }
                        }
                    }
                }

                override fun onNothingSelected(adapterView: AdapterView<*>?) {
                }
            }

        binding.yearOfBirthTextLayout.endIconDrawable = getDrawable(R.drawable.baseline_cancel_24)

        binding.addressTextLayout.endIconDrawable =
            getDrawable(R.drawable.baseline_edit_location_alt_24)

        binding.addressTextLayout.isEndIconVisible = true

        binding.addressTextLayout.setEndIconOnClickListener { locationSetDialogShow() }

        binding.yearOfBirthTextLayout.setEndIconOnClickListener {
            binding.yearOfBirthEditTxt.setText("")
            binding.yearOfBirthTextLayout.isEndIconVisible = false
            binding.yearOfBirthEditTxt.requestFocus()
            binding.yearOfBirthEditTxt.showKeyboard()
        }

        binding.yearOfBirthEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                binding.yearOfBirthTextLayout.isEndIconVisible =
                    binding.yearOfBirthEditTxt.text.toString() != ""
                if (binding.yearOfBirthEditTxt.text!!.length == 4) {
                    if (!isFamilyPlanSelected()) {
                        binding.yearOfBirthEditTxt.clearFocus()
                        moveFocusToNextEligibleField()
                    }
                }

                val text = charSequence.toString().trim { it <= ' ' }
                if (text != "") {
                    if (!Common.containsOnlyNumbers(text)) {
                        binding.yearOfBirthTextLayout.error = "Invalid YOB, please edit"
                        return
                    }

                    val yob = text.toInt()
                    if (yob < minYear || yob > currentYear) {
                        binding.yearOfBirthTextLayout.error = "Yob should be more than $minYear and less than $currentYear"
                        return
                    }

                    binding.yearOfBirthTextLayout.error = null
                } else {
                    binding.yearOfBirthTextLayout.error = null
                }
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        binding.verificationIdEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                if (binding.verificationIdEditTxt.text.length == lengthFilter!!.max) {
                    binding.verificationIdEditTxt.clearFocus()
                    moveFocusToNextEligibleField()
                }
                if (charSequence.toString() != "") {
                    if (binding.verificationIdSpinner.selectedItemPosition == 1) {
                        if (!Common.containsOnlyNumbers(charSequence.toString())) {
                            binding.verificationIdEditTxt.setError("ID# is not valid", null)
                        } else {
                            binding.verificationIdEditTxt.error = null
                        }
                    }
                } else {
                    binding.verificationIdEditTxt.error = null
                }
                if ((binding.verificationIdEditTxt.text.toString() == "")) {
                    binding.verificationIdDeleteTxtBtn.visibility = View.GONE
                } else {
                    binding.verificationIdDeleteTxtBtn.visibility = View.VISIBLE
                }
            }

            override fun afterTextChanged(s: Editable?) {
//                if (binding.verificationIdSpinner.selectedItemPosition == 0) {
//                    binding.verificationIdEditTxt.removeTextChangedListener(this)
//                    binding.verificationIdEditTxt.setText(s.toString().maskText(4))
//                    binding.verificationIdEditTxt.setSelection(s.toString().length)
//                    binding.verificationIdEditTxt.addTextChangedListener(this)
//                }
            }
        })

        binding.verificationIdDeleteTxtBtn.setOnClickListener {
            binding.verificationIdEditTxt.setText("")
            binding.verificationIdDeleteTxtBtn.setVisibility(View.GONE)
        }

        binding.mobileNoEditTxtLayout.endIconDrawable = getDrawable(R.drawable.baseline_cancel_24)

        binding.mobileNoEditTxtLayout.setEndIconOnClickListener {
            binding.mobileNoEditTxt.setText("")
            binding.mobileNoEditTxtLayout.isEndIconVisible = false
            binding.mobileNoEditTxt.requestFocus()
            binding.mobileNoEditTxt.showKeyboard()
        }

        binding.mobileNoEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                if ((binding.mobileNoEditTxt.text.toString() == "")) {
                    binding.mobileNoEditTxtLayout.isEndIconVisible = false
                } else {
                    val firstDigit = binding.mobileNoEditTxt.text.toString()[0]
                    if ((firstDigit == '6') || (firstDigit == '7') || (firstDigit == '8') || (firstDigit == '9')) {
                        binding.mobileNoEditTxtLayout.error = null
                    } else {
                        binding.mobileNoEditTxtLayout.error =
                            "Mobile no. should start with 6,7,8,9"
                    }
                    binding.mobileNoEditTxtLayout.isEndIconVisible = true
                }
                if (binding.mobileNoEditTxt.text!!.length == 10) {
                    binding.mobileNoEditTxt.clearFocus()
                    moveFocusToNextEligibleField()
                }
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        binding.fullNameEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                binding.fullNameEditTxtLayout.isEndIconVisible =
                    binding.fullNameEditTxt.text.toString() != ""
                val text = charSequence.toString().trim { it <= ' ' }
                if (text != "") {
                    if (!Common.isValidName(text)) {
                        binding.fullNameEditTxtLayout.error = "Invalid name, please edit"
                    } else {
                        binding.fullNameEditTxtLayout.error = null
                    }
                } else {
                    binding.fullNameEditTxtLayout.error = null
                }
            }

            override fun afterTextChanged(editable: Editable) {
                val userInput = editable.toString()
                val capitalizedText = capitalizeWords(userInput)
                if (capitalizedText != userInput) {
                    binding.fullNameEditTxt.removeTextChangedListener(this) // Remove the listener to avoid an infinite loop
                    binding.fullNameEditTxt.setText(capitalizedText)
                    binding.fullNameEditTxt.setSelection(capitalizedText.length) // Maintain cursor position at the end
                    binding.fullNameEditTxt.addTextChangedListener(this) // Add the listener back
                }
            }
        })

        binding.fullNameEditTxtLayout.endIconDrawable = getDrawable(R.drawable.baseline_cancel_24)

        binding.fullNameEditTxtLayout.setEndIconOnClickListener {
            binding.fullNameEditTxt.setText("")
            binding.fullNameEditTxtLayout.isEndIconVisible = false
            binding.fullNameEditTxt.requestFocus()
            binding.fullNameEditTxt.showKeyboard()
        }

        binding.fatherHusbandEditTxtLayout.endIconDrawable =
            getDrawable(R.drawable.baseline_cancel_24)

        binding.fatherHusbandEditTxtLayout.setEndIconOnClickListener {
            binding.fatherHusbandNameEditTxt.setText("")
            binding.fatherHusbandEditTxtLayout.isEndIconVisible = false
            binding.fatherHusbandNameEditTxt.requestFocus()
            binding.fatherHusbandNameEditTxt.showKeyboard()
        }

        binding.fatherHusbandNameEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                binding.fatherHusbandEditTxtLayout.isEndIconVisible =
                    binding.fatherHusbandNameEditTxt.text.toString() != ""
                val text = charSequence.toString().trim { it <= ' ' }
                if (text != "") {
                    if (!Common.isValidName(text)) {
                        binding.fatherHusbandEditTxtLayout.error = "Invalid name, please edit"
                    } else {
                        binding.fatherHusbandEditTxtLayout.error = null
                    }
                } else {
                    binding.fatherHusbandEditTxtLayout.error = null
                }
            }

            override fun afterTextChanged(editable: Editable) {
                val userInput = editable.toString()
                val capitalizedText = capitalizeWords(userInput)
                if (capitalizedText != userInput) {
                    binding.fatherHusbandNameEditTxt.removeTextChangedListener(this) // Remove the listener to avoid an infinite loop
                    binding.fatherHusbandNameEditTxt.setText(capitalizedText)
                    binding.fatherHusbandNameEditTxt.setSelection(capitalizedText.length) // Maintain cursor position at the end
                    binding.fatherHusbandNameEditTxt.addTextChangedListener(this) // Add the listener back
                }
            }
        })

        binding.pickImageCenterBtn.setOnClickListener {
            binding.imageView.performClick()
        }

        binding.pickImageTxtBtn.setOnClickListener {
            val intent: Intent =
                Intent(this@AddCard, PhotoSelect::class.java).putExtra("isFirstPick", "false")
                    .putExtra("lastTimePickedImage", selectedImageUri)

            if (isEditingCard()) {
                intent.putExtra("profileCrop", "pjd")
            }
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE)
        }

        binding.cropBtn.setOnClickListener {
            if (isEditingCard()) {
                openImageCropperForPersonPic()
            } else {
                val outputFile = File(File(selectedImageUri).parent!! + "/" + System.currentTimeMillis() + ".png")
                val sourceFile = File(selectedImageUri)
                UCrop.of(Uri.fromFile(sourceFile), Uri.fromFile(outputFile))
                    .withAspectRatio(3f, 2f)
                    .start(this)
            }
        }

        binding.imageView.setOnClickListener {
            if (binding.pickImageCenterBtn.isVisible) {
                val intent: Intent =
                    Intent(this@AddCard, PhotoSelect::class.java).putExtra("isFirstPick", "false")
                        .putExtra("lastTimePickedImage", selectedImageUri)

                if (isEditingCard()) {
                    intent.putExtra("profileCrop", "pjd")
                }
                startActivityForResult(intent, IMAGE_WHAT_PICK_CODE)
            } else {
                if (isEditingCard()) {
                    openImageCropperForPersonPic()
                } else {
                    val outputFile = File(File(selectedImageUri).parent!! + "/" + System.currentTimeMillis() + ".png")
                    val sourceFile = File(selectedImageUri)
                    UCrop.of(Uri.fromFile(sourceFile), Uri.fromFile(outputFile))
                        .withAspectRatio(3f, 2f)
                        .start(this)
                }
            }
        }

        binding.emergencyNoEditTxtLayout.endIconDrawable =
            getDrawable(R.drawable.baseline_cancel_24)

        binding.emergencyNoEditTxtLayout.setEndIconOnClickListener {
            binding.emergencyNoEditTxt.setText("")
            binding.emergencyNoEditTxtLayout.isEndIconVisible = false
            binding.emergencyNoEditTxt.requestFocus()
            binding.emergencyNoEditTxt.showKeyboard()
        }

        binding.emergencyNoEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                if ((binding.emergencyNoEditTxt.text.toString() == "")) {
                    binding.emergencyNoEditTxtLayout.isEndIconVisible = false
                } else {
                    val firstDigit = binding.emergencyNoEditTxt.text.toString()[0]
                    if ((firstDigit == '6') || (firstDigit == '7') || (firstDigit == '8') || (firstDigit == '9')) {
                        binding.emergencyNoEditTxtLayout.error = null
                    } else {
                        binding.emergencyNoEditTxtLayout.error =
                            "Emergency Mobile no. should start with 6,7,8,9"
                    }
                    binding.emergencyNoEditTxtLayout.isEndIconVisible = true
                }

                if (charSequence.toString().length == 10) {
                    binding.emergencyNoEditTxt.hideKeyboard()
                }
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        binding.etAbhaId.doOnTextChanged { text, _, _, _ ->
            if (text.toString().contains(" ")) {
                binding.etAbhaIdLayout.error = "Abha id cannot contains space"
            } else {
                binding.etAbhaIdLayout.error = null
            }
        }

        binding.additionalDetailsLayout.visibility = View.GONE

        binding.additionalDetailsOpenBtn.setOnClickListener {
            if (binding.additionalDetailsLayout.isVisible) {
                binding.additionalDetailsOpenBtn.text = getString(R.string.plus_additional_details)
                binding.additionalDetailsLayout.visibility = View.GONE
                binding.etAbhaId.hideKeyboard()
            } else {
                binding.additionalDetailsOpenBtn.text = getString(R.string.minus_additional_details)
                binding.additionalDetailsLayout.visibility = View.VISIBLE
                binding.etAbhaId.requestFocus()
                binding.etAbhaId.showKeyboard()
            }
        }

        binding.tokenNoEditTxtLayout.endIconDrawable = getDrawable(R.drawable.baseline_cancel_24)

        binding.tokenNoEditTxtLayout.setEndIconOnClickListener {
            binding.tokenNoEditTxt.setText("")
            binding.tokenNoEditTxtLayout.isEndIconVisible = false
            binding.tokenNoEditTxt.requestFocus()
            binding.tokenNoEditTxt.showKeyboard()
        }

        binding.tokenNoEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                binding.tokenNoEditTxtLayout.isEndIconVisible =
                    binding.tokenNoEditTxt.text.toString() != ""
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        if (Paper.book().contains(getString(R.string.tokenNo))) {
            val tokenNo: String = Paper.book().read(getString(R.string.tokenNo))!!
            binding.tokenNoEditTxt.setText(tokenNo)
        } else {
            binding.tokenNoEditTxt.setText("")
        }

        if (intent.hasExtra(Constants.INTENT_KEY_EDITING_INCOMPLETE_CARD)) {
            binding.llAddCardBtns.visibility = View.GONE
            binding.submitBtn.text = "SUBMIT"
            binding.deleteBtn.invisible()
        } else if (intent.hasExtra(Constants.INTENT_KEY_EDITING_DISCARDED_CARD)) {
            binding.llAddCardBtns.visibility = View.GONE

            binding.submitBtn.text = "Re-Submit"
            binding.reSaveBtn.visibility = View.GONE
            binding.deleteBtn.invisible()
            binding.cropBtn.visibility = View.GONE
        } else {
            binding.llAddCardBtns.visibility = View.VISIBLE
            binding.llEditCardBtns.visibility = View.GONE
            binding.bottomSpace.post {
                binding.bottomSpace.layoutParams.height = 0
            }
            binding.tvDeliveryDate.text = getDeliveryDate()
            binding.tvDeliveryDate.visibility = View.VISIBLE
            binding.deleteBtn.invisible()
        }

        if (isEditingCard()) {
            setupHeader(getString(R.string.edit_card))
        } else {
            setupHeader(getString(R.string.add_card))
        }

        if (intent.hasExtra("Reason")) {
            setupHeader("Discarded", "Reason : " + intent.getStringExtra("Reason"), getColorFromId(R.color.red))
        }

        binding.emgNoPasteBtnLayout.setOnClickListener {
            binding.emergencyNoEditTxt.setText(getCopiedText())
        }

        binding.pasteBtnLayout.setOnClickListener {
            binding.mobileNoEditTxt.setText(getCopiedText())
        }

        binding.resetBtn.setOnClickListener {
            resetCardData()
        }

        binding.deleteBtn.setOnClickListener {
            deleteCardFromLocal()
        }

        binding.saveBtn.setOnClickListener(object : OnOneClickListener() {
            override fun onOneClick(v: View?) {
                shouldSave(CardSaveType.SAVE_ONLY)
            }
        })

        binding.reSaveBtn.setOnClickListener(object : OnOneClickListener() {
            override fun onOneClick(v: View?) {
                shouldSave(CardSaveType.SAVE_ONLY)
            }
        })

        binding.submitBtn.setOnClickListener {
            shouldSubmit(CardSaveType.SUBMIT)
        }

        binding.btnSaveAndPrint.setOnClickListener(object : OnOneClickListener() {
            override fun onOneClick(v: View?) {
                shouldSave(CardSaveType.SAVE_AND_PRINT)
            }
        })

//        ding.addFamilyMemberBtn.setOnClickListener {
//            shouldSave()
//        }

        binding.btnCopyNumber.setOnClickListener {
            Common.copyText(this, binding.mobileNoEditTxt.text.toString())
        }

        binding.noPasteTxtShow.post {
            val copiedText = getCopiedText()
            if (copiedText.isBlank()) {
                binding.noPasteTxtShow.visibility = View.GONE
                return@post
            }

            if (copiedText.length > 14) {
                binding.noPasteTxtShow.text = copiedText.substring(
                    0, min(copiedText.length.toDouble(), 14.0)
                        .toInt()
                )
            } else {
                binding.noPasteTxtShow.text = copiedText
            }
            binding.noPasteTxtShow.visibility = View.VISIBLE
        }

        binding.emgNoPasteTxtShow.post {
            val copiedText = getCopiedText()
            if (copiedText.isBlank()) {
                binding.emgNoPasteTxtShow.visibility = View.GONE
                return@post
            }

            if (copiedText.length > 14) {
                binding.emgNoPasteTxtShow.text = copiedText.substring(
                    0, min(copiedText.length.toDouble(), 14.0)
                        .toInt()
                )
            } else {
                binding.emgNoPasteTxtShow.text = copiedText
            }
            binding.emgNoPasteTxtShow.visibility = View.VISIBLE
        }

        singlePlanSelected()

        binding.rgCardType.setOnCheckedChangeListener { group, checkedId ->
            if (checkedId == R.id.rbFamily) {
                familyPlanSelected()
            } else {
                singlePlanSelected()
            }
        }

        binding.rgValidity.setOnCheckedChangeListener { group, checkedId ->
            calculateTotalPrice()
        }

        binding.layoutMembers.etMemberName.doOnTextChanged { text, _, _, _ ->
            val value = text.toString().trim()
            if (value != "") {
                if (!Common.isValidName(value)) {
                    binding.layoutMembers.etMemberNameLayout.error = "Invalid member name, please edit"
                } else {
                    binding.layoutMembers.etMemberNameLayout.error = null
                }
            } else {
                binding.layoutMembers.etMemberNameLayout.error = null
            }
        }

        binding.layoutMembers.etMemberYob.doOnTextChanged { text, _, _, _ ->
            if (text?.length == 4) {
                binding.layoutMembers.etMemberYob.hideKeyboard()
            }
        }

        binding.layoutMembers.btnAddMember.setOnClickListener {
            validateAndAddFamilyMember()
        }

        binding.layoutMembers.btnClear.setOnClickListener {
            clearMemberEnterForm()
        }

        binding.btnAddNote.setOnClickListener {
            if (binding.etNotesLayout.isVisible) {
                binding.etNotesLayout.gone()
                binding.etNotes.hideKeyboard()
            } else {
                binding.etNotesLayout.visible()
                binding.etNotes.requestFocus()
                binding.etNotes.showKeyboard()
            }
        }

        binding.cbPwd.setOnCheckedChangeListener { buttonView, isChecked ->
            calculateDiscount()
        }

        binding.tvTotalPrice.setOnClickListener {
            binding.etAmount.setText(finalPrice.value.toString())
        }

        binding.etAmount.doOnTextChanged { text, start, before, count ->
            validateReceivedAmount()
        }

        binding.mainLayout.setOnScrollChangeListener { v, scrollX, scrollY, oldScrollX, oldScrollY ->
            if (isEditingCard()) {
                if (scrollY > 200) {
                    showExtraItemsOnScrollDown()
                } else if (scrollY < 200) {
                    hideExtraItemsOnScrollUp()
                }
            }
        }

        //keep it to the last of onCreate method
        if (isEditingCard() && !isEditingDiscardedCard()) {
            currentCard = intent.getSerializableExtra("card") as Card
            setCardData()
        } else if (isEditingDiscardedCard()) {
            val card = intent.getSerializableExtra("card") as Card
            getCardDetails(card._id)
        } else {
            userDataCall()
        }
    }

    private fun deleteAllImages() {
        try {
            File(selectedImageUri).parentFile?.deleteRecursively()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setCardData() {
        if (currentCard == null) {
            throw NullPointerException("Cannot set data with null currentCard")
        }

        binding.pickImageTxtBtn.visibility = View.VISIBLE
        if (intent.hasExtra("Other")) {
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
        } else {
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
        }

        if (isByTL) {
            binding.imageView.loadImage(currentCard!!.uncropped_adhar_image)
        } else {
            binding.imageView.loadImage(currentCard!!.image)
        }

        selectedImageUri = if (isByTL) {
            currentCard!!.uncropped_adhar_image
        } else {
            currentCard!!.image
        }
        originalImageUri = currentCard!!.uncropped_adhar_image
        binding.fullNameEditTxt.setText(currentCard!!.name)
        binding.yearOfBirthEditTxt.setText(currentCard!!.birth_year)

        if ((currentCard!!.gender == "Female")) {
            binding.radioFemale.isChecked = true
        } else if ((currentCard!!.gender == "Male")) {
            binding.radioMale.isChecked = true
        } else if (currentCard!!.gender == "Other") {
            binding.radioOther.isChecked = true
        }

//        areaId = currentCard!!.area
//        districtId = currentCard!!.district
//        stateId = currentCard!!.state
//        tehsilId = currentCard!!.tehsil

        println("currentDistrict: ${currentCard!!.district}")
        myLocation = MyLocation(
            current_district = currentCard!!.district,
            current_gram_panchayat = currentCard!!.gramPanchayat,
            current_gram = currentCard!!.gram,
            current_janpad = currentCard!!.janpad,
            current_tehsil = currentCard!!.tehsil,
            current_location_type = currentCard!!.villOrCity,
            current_maplink = "",
            current_pincode = "",
            current_area = currentCard!!.area,
            current_state = currentCard!!.state?._id.toString(),
        )

        if (currentCard!!.id_proof!!.type.equals(
                binding.verificationIdSpinner.getItemAtPosition(1).toString().lowercase(
                    Locale.getDefault()
                ), ignoreCase = true
            )
        ) {
            binding.verificationIdSpinner.setSelection(1)
            binding.verificationIdEditTxt.filters =
                arrayOf<InputFilter>(LengthFilter(10).also { lengthFilter = it })
            binding.verificationIdEditTxt.hint = "Voter Id"
        } else if (currentCard!!.id_proof!!.type.equals(
                binding.verificationIdSpinner.getItemAtPosition(0).toString(),
                ignoreCase = true
            )
        ) {
            binding.verificationIdSpinner.setSelection(0)
            binding.verificationIdEditTxt.filters =
                arrayOf<InputFilter>(LengthFilter(4).also { lengthFilter = it })
            binding.verificationIdEditTxt.hint = "Aadhaar number"
        } else {
            binding.verificationIdSpinner.setSelection(2)
            binding.verificationIdEditTxt.filters =
                arrayOf<InputFilter>(LengthFilter(1000).also { lengthFilter = it })
            binding.verificationIdEditTxt.hint = "Enter"
        }

        binding.verificationIdEditTxt.setText(
            currentCard!!.id_proof!!.value
        )

        if (binding.verificationIdEditTxt.text.toString() != "") {
            if (binding.verificationIdSpinner.selectedItemPosition == 1) {
                if (!Common.containsOnlyNumbers(binding.verificationIdEditTxt.text.toString())) {
                    binding.verificationIdEditTxt.setError("ID# is not valid", null)
                } else {
                    binding.verificationIdEditTxt.error = null
                }
            }
        } else {
            binding.verificationIdEditTxt.error = null
        }

        setMyLocationData(myLocation)
//        selectedAddress = currentCard?.address.orEmpty()
//        try {
//            val addressPartsS = selectedAddress.split(", ")
//            val addressParts = ArrayList<String>()
//            addressParts.addAll(addressPartsS)
//
//            val indexToUpdate = addressParts.size - 3
//            val tehsil = addressParts[indexToUpdate]
//            if (!tehsil.startsWith("\n")) {
//                addressParts[indexToUpdate] = "\n${tehsil}"
//            }
//
//            if (addressParts.isNotEmpty() && addressParts[0].isEmpty()) {
//                val updatedAddress = addressParts.drop(1).joinToString(", ")
//                binding.addressEditTxt.setText(updatedAddress)
//            } else {
//                binding.addressEditTxt.setText(addressParts.joinToString(", "))
//            }
//        } catch (e: Exception) {
//            binding.addressEditTxt.setText(selectedAddress)
//        }

        binding.mobileNoEditTxt.setText(currentCard!!.phone)
        binding.fatherHusbandNameEditTxt.setText(currentCard!!.father_husband_name)
        binding.tokenNoEditTxt.setText(currentCard!!.s_no)
        binding.bloodGroupEditTxt.setText(currentCard!!.blood_group)
        binding.emergencyNoEditTxt.setText(currentCard!!.emergency_contact)

        if (binding.yearOfBirthEditTxt.text.toString() != "" && !Common.containsOnlyNumbers(
                binding.yearOfBirthEditTxt.text.toString()
            )
        ) {
            binding.yearOfBirthTextLayout.error = "Enter valid year of birth"
        } else {
            binding.yearOfBirthTextLayout.error = null
        }

        val name = binding.fullNameEditTxt.text.toString()
        if (name != "" && !Common.isValidName(name)) {
            binding.fullNameEditTxtLayout.error = "Name not accepted, please edit"
        } else {
            binding.fullNameEditTxtLayout.error = null
        }

        if (currentCard!!.card_type == Constants.CARD_TYPE_FAMILY) {
            familyPlanSelected()
            binding.rbFamily.isChecked = true
        } else {
            singlePlanSelected()
            binding.rbSingle.isChecked = true
        }

        if (currentCard!!.plan_validity?.value == 2) {
            binding.rb2yearPlan.isChecked = true
        } else {
            binding.rb1yearPlan.isChecked = true
        }

        receivedAmount.value = currentCard?.received_amount ?: 0
        remainingAmount = currentCard?.remaining_amount
        totalPrice.value = currentCard?.total_price_before_discount ?: 0
        finalPrice.value = currentCard?.total_price_after_discount ?: 0

        binding.etAmount.setText(receivedAmount.value.toString())

        binding.cbPwd.isChecked = currentCard!!.pwd == true
        binding.etAbhaId.setText(currentCard!!.abha_id)

        currentCard!!.notes.let {
            if (it.isNullOrBlank()) {
                binding.etNotesLayout.gone()
            } else {
                binding.etNotesLayout.visible()
                binding.etNotes.setText(it)
            }
        }

        currentCard!!.family_members?.let {
            familyMembersListAdapter.setData(it)
        }

        mainLayoutVisible()
    }

    private fun initAnims() {
        bottomBtnsHideAnim = AnimationUtils.loadAnimation(this, R.anim.slide_down)
        bottomBtnsShowAnim = AnimationUtils.loadAnimation(this, R.anim.slide_up)

        bottomBtnsHideAnim.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation) {}

            override fun onAnimationEnd(animation: Animation) {
                binding.llEditCardBtns.visibility = View.GONE
            }

            override fun onAnimationRepeat(animation: Animation) {}
        })
    }

    private fun isEditingCard(): Boolean {
        return intent.hasExtra(Constants.INTENT_KEY_MODE_EDITING)
    }

    private fun isEditingDiscardedCard(): Boolean {
        return intent.hasExtra(Constants.INTENT_KEY_EDITING_DISCARDED_CARD) || intent.hasExtra(Constants.INTENT_KEY_EDITING_SUBMITTED_CARD)
    }

    private fun isEditingSubmittedCard(): Boolean {
        return intent.hasExtra(Constants.INTENT_KEY_EDITING_SUBMITTED_CARD)
    }

    private fun calculateTotalPrice() {
        val cardType = binding.rgCardType.checkedRadioButtonId
        val planType = binding.rgValidity.checkedRadioButtonId

        if (planType == R.id.rb1yearPlan) {
            if (cardType == R.id.rbFamily) {
                totalPrice.value =
                    Constants.FAMILY_CARD_ONE_YEAR_PLAN_PRICE + Constants.CONVENIENCE_FEE
            } else {
                totalPrice.value =
                    Constants.SINGLE_CARD_ONE_YEAR_PLAN_PRICE + Constants.CONVENIENCE_FEE
            }
        } else {
            if (cardType == R.id.rbFamily) {
                totalPrice.value =
                    Constants.FAMILY_CARD_TWO_YEAR_PLAN_PRICE + Constants.CONVENIENCE_FEE
            } else {
                totalPrice.value =
                    Constants.SINGLE_CARD_TWO_YEAR_PLAN_PRICE + Constants.CONVENIENCE_FEE
            }
        }

        finalPrice.value = totalPrice.value
        calculateDiscount()
    }

    private fun calculateDiscount() {
        var pwdDiscountPercentage = 0
        if (binding.cbPwd.isChecked) {
            pwdDiscountPercentage = Constants.PWD_DISCOUNT_PRICE_PERCENTAGE
        }

        discountAmount.value = (totalPrice.value ?: 0) * pwdDiscountPercentage / 100

        finalPrice.value = totalPrice.value?.minus(discountAmount.value!!)

        validateReceivedAmount()

        if (receivedAmount.value!! > finalPrice.value!!) {
            binding.etAmount.setText(finalPrice.value.toString())
        }
    }

    private fun validateReceivedAmount() {
        val text = binding.etAmount.text
        receivedAmount.value = 0

        if (text.isNullOrBlank()) {
            binding.etAmount.error = null
            return
        }

        text.toString().let { string ->
            if (Common.containsOnlyNumbers(string)) {
                val int = string.toInt()
                if (int < minimumReceiveAmount) {
                    binding.etAmount.error =
                        "Cannot be less than $minimumReceiveAmount${Constants.CURRENCY_SYMBOL}"
                } else if (int > (finalPrice.value ?: 0)) {
                    binding.etAmount.error =
                        "Cannot be more than ${finalPrice.value}${Constants.CURRENCY_SYMBOL}"
                } else {
                    binding.etAmount.error = null
                }
                receivedAmount.value = int
            } else {
                binding.etAmount.error = "Enter valid received amount"
            }
        }
    }

    private fun setObservers() {
        receivedAmount.observe(this) { value ->
            binding.saveBtn.text =
                String.format("SAVE (%s)", Constants.CURRENCY_SYMBOL + value.toString())
            remainingAmount = receivedAmount.value?.let { finalPrice.value?.minus(it) }
            binding.tvRemainingAmount.text = String.format(
                "Remaining\n%s",
                Constants.CURRENCY_SYMBOL +
                remainingAmount.toString()
            )
        }

        totalPrice.observe(this) { value ->
            planPrice = value - 1
            binding.tvPlanPrice.text = String.format(
                "Plan: %s (%s1 convenience fee)",
                Constants.CURRENCY_SYMBOL + planPrice,
                Constants.CURRENCY_SYMBOL
            )
        }

        finalPrice.observe(this) { value ->
            binding.tvTotalPrice.text = String.format(
                "Total Amount: %s",
                Constants.CURRENCY_SYMBOL +
                value.toString()
            )
        }

        filesViewModel.fileUploadData.observe(this) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    response.data?.path?.let {
                        if (uploadedCroppedImage.isBlank()) {
                            uploadedCroppedImage = it
                            if (!originalImageUri.contains(Constants.SERVER_FILE_PREFIX)) {
                                uploadImage(originalImageUri)
                            } else {
                                submitCardFinal(uploadedCroppedImage, originalImageUri)
                            }
                        } else {
                            submitCardFinal(uploadedCroppedImage, it)
                        }
                    }
                }
            }
        }

        cardsViewModel.cardResubmitData.observe(this) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    response.data?.let {
                        if (it.status == Constants.STATUS_SUCCESS) {
                            deleteAllImages()
                            finishActAfterSubmit()
                        } else {
                            showToast(it.message)
                        }
                    }
                }
            }
        }

        cardsViewModel.cardSubmitData.observe(this) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    response.data?.let {
                        if (it.status == Constants.STATUS_SUCCESS) {
                            deleteCard()
                        } else {
                            showToast(it.message)
                        }
                    }
                }
            }
        }

        cardsViewModel.incompleteCardDeleteData.observe(this) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this@AddCard)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    if (isSubmittedCard) {
                        finishActAfterSubmit()
                    } else {
                        RedirectionHelper.refreshCards = true
                        finish()
                    }
                }
            }
        }

        cardsViewModel.cardDeleteData.observe(this) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    showToast(response.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this@AddCard)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    finishActAfterSubmit()
                }
            }
        }

        cardsViewModel.cardDetailsData.observe(this) { response ->
            when (response) {
                is ApiResponse.Error -> {
                    showToast(response.errorMessage)
                    finish()
                }

                is ApiResponse.Loading -> {
                    progressVisible()
                }

                is ApiResponse.Success -> {
                    response.data?.let {
                        currentCard = it.data
                        setCardData()
                    }
                }
            }
        }
    }

    private fun silentlySaveCardDetails() {
        saveCardDetails(CardSaveType.SAVE_ONLY, true)
    }

    private fun moveFocusToNextEligibleField() {
        if (binding.mobileNoEditTxt.text!!.length == 10) {
            if (isFamilyPlanSelected()) {
                binding.emergencyNoEditTxt.requestFocus()
                binding.emergencyNoEditTxt.showKeyboard()
            } else {
                binding.fatherHusbandNameEditTxt.requestFocus()
                binding.fatherHusbandNameEditTxt.showKeyboard()
            }
        } else {
            binding.mobileNoEditTxt.requestFocus()
            binding.mobileNoEditTxt.showKeyboard()
        }
    }

    private fun setupFamilyMembersRv() {
        familyMembersListAdapter = FamilyMembersListAdapter(this)
        binding.layoutMembers.rvFamilyMembers.adapter = familyMembersListAdapter

        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.START or ItemTouchHelper.END,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder,
            ): Boolean {
                if (viewHolder.itemViewType == FamilyMembersListAdapter.VIEW_TYPE_MAIN) {
                    familyMembersListAdapter.onMove(recyclerView, viewHolder, target)
                    return true
                }
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {

            }
        })

        itemTouchHelper.attachToRecyclerView(binding.layoutMembers.rvFamilyMembers)
    }

    private fun familyPlanSelected() {
        binding.bloodGroupEditTxtLayout.gone()
        binding.fatherHusbandEditTxtLayout.gone()

        binding.layoutMembers.root.visible()

        binding.rb1yearPlan.text = String.format(
            "1 year (%s)",
            Constants.FAMILY_CARD_ONE_YEAR_PLAN_PRICE.toString() + Constants.CURRENCY_SYMBOL
        )
        binding.rb2yearPlan.text = String.format(
            "2 years (%s)",
            Constants.FAMILY_CARD_TWO_YEAR_PLAN_PRICE.toString() + Constants.CURRENCY_SYMBOL
        )
        binding.cbPwd.isChecked = false
        binding.cbPwd.gone()

        binding.emergencyNoEditTxtLayout.setColoredHint(getString(R.string.emergency_contact_no_required), "*")

        calculateMinimumAmount()
    }

    private fun singlePlanSelected() {
        binding.bloodGroupEditTxtLayout.visible()
        binding.fatherHusbandEditTxtLayout.visible()

        binding.layoutMembers.root.gone()

        binding.rb1yearPlan.text = String.format(
            "1 year (%s)",
            Constants.SINGLE_CARD_ONE_YEAR_PLAN_PRICE.toString() + Constants.CURRENCY_SYMBOL
        )
        binding.rb2yearPlan.text = String.format(
            "2 years (%s)",
            Constants.SINGLE_CARD_TWO_YEAR_PLAN_PRICE.toString() + Constants.CURRENCY_SYMBOL
        )
        binding.cbPwd.visible()

        binding.emergencyNoEditTxtLayout.hint = getString(R.string.emergency_contact_no)

        calculateMinimumAmount()
    }

    fun calculateMinimumAmount() {
        val minAmountPerPerson = Constants.SINGLE_CARD_MINIMUM_RECEIVE_AMOUNT

        val updateReceiveAmount = if (minimumReceiveAmount == 0) {
            true
        } else {
            binding.etAmount.text.toString().toInt() <= minimumReceiveAmount
        }

        minimumReceiveAmount = if (isFamilyPlanSelected()) {
            minAmountPerPerson + (familyMembersListAdapter.getMembers().size * minAmountPerPerson)
        } else {
            minAmountPerPerson
        }
        if (updateReceiveAmount) {
            binding.etAmount.setText(minimumReceiveAmount.toString())
        }
        calculateTotalPrice()
    }

    private fun isFamilyPlanSelected(): Boolean {
        return binding.rgCardType.checkedRadioButtonId == R.id.rbFamily
    }

    private fun getCardDetails(cardId: String) {
        cardsViewModel.getCardById(cardId)
    }

    private fun userDataCall() {
        userViewModel.getMyLocationLocal {
            setMyLocationData(it)
            mainLayoutVisible()
        }
    }

    private fun setMyLocationData(myLocation: MyLocation?) {
        this.myLocation = myLocation
        myLocation?.let {
            binding.addressEditTxt.setText(it.toAddress())
        }
    }

    private fun shouldSave(saveType: CardSaveType) {
        val mobileNo = binding.mobileNoEditTxt.text.toString()
        val emergencyNo = binding.emergencyNoEditTxt.text.toString()
        val fullName = binding.fullNameEditTxt.text.toString().trim { it <= ' ' }
        val fatherName = binding.fatherHusbandNameEditTxt.text.toString().trim { it <= ' ' }
        val tokenNo = binding.tokenNoEditTxt.text.toString().trim { it <= ' ' }
        val yob = binding.yearOfBirthEditTxt.text.toString().trim()

        val isValidMobile = mobileNo.length == 10 && "6789".contains(mobileNo[0].toString())
        val isValidEmergencyNo = if (isFamilyPlanSelected()) {
            (emergencyNo.length == 10 && "6789".contains(
                emergencyNo[0].toString()
            ))
        } else {
            emergencyNo.isEmpty() || (emergencyNo.length == 10 && "6789".contains(
                emergencyNo[0].toString()
            ))
        }

        if (selectedImageUri.isBlank()) {
            showToast("Select image to continue")
            return
        }

        if (myLocation == null || myLocation?.isAddressSelected() == false) {
            showToast("Select address to continue")
            return
        }

        if (!isValidMobile) {
            showToast("Enter a valid mobile no.")
            return
        }

        if (tokenNo == "") {
            showToast("Enter token no. to continue")
            return
        }

        if (tokenNo.length > 3) {
            showToast("Token no. cannot be more than 3 digits")
            return
        }

        if (!isValidEmergencyNo) {
            showToast("Enter a valid emergency mobile no.")
            return
        }

        if (!isFamilyPlanSelected() && !Common.containOnlyLetters(fatherName)) {
            showToast("Father/Husband name should only contain letters")
            return
        }

        if (!isFamilyPlanSelected() && fatherName.length < 3) {
            showToast("Father/Husband name should be more than 3 characters")
            return
        }

        if (fullName != "" && fullName.length < 3) {
            showToast("Name should be more than 3 characters")
            return
        }

        if (yob.isNotBlank() && !Common.containsOnlyNumbers(yob) && yob.toInt() < minYear) {
            showToast("Year of birth should be more than $minYear")
            return
        }

        if (yob.isNotBlank() && yob.toInt() > currentYear) {
            showToast("Year of birth should be less than $currentYear")
            return
        }

        if (isFamilyPlanSelected() && familyMembersListAdapter.getMembersCount() < 2) {
            showToast("Add minimum 2 family members")
            return
        }

        if (receivedAmount.value == null || receivedAmount.value!! < minimumReceiveAmount) {
            showToast("Received amount cannot be less than minimum amount specified")
            return
        }

        if (receivedAmount.value!! > finalPrice.value!!) {
            showToast("Received amount cannot be more than total price")
            return
        }

        if (binding.etAbhaIdLayout.error != null) {
            showToast(binding.etAbhaIdLayout.error.toString())
            return
        }

        Common.showLoading(this)
        saveCardDetails(saveType)
    }

    private fun validateAndAddFamilyMember() {
        if (familyMembersListAdapter.getMembers().size >= 4) {
            showToast("Maximum 4 members are allowed")
            return
        }

        val fullName = binding.layoutMembers.etMemberName.text.toString().trim { it <= ' ' }
        val yob = binding.layoutMembers.etMemberYob.text.toString().trim()
        val relation = binding.layoutMembers.etMemberRelation.text.toString().trim()

        if (fullName.length < 3) {
            showToast("Name should be more than 3 characters")
            return
        }

        val nameError = binding.layoutMembers.etMemberNameLayout.error
        if (nameError != null) {
            showToast(nameError.toString())
            return
        }

        if (familyMembersListAdapter.isFirstNameSame(fullName)) {
            showToast("Member with this first name is already added")
            return
        }

        if (yob.isBlank()) {
            showToast("Year of birth is required")
            return
        }

        if (!Common.containsOnlyNumbers(yob)) {
            showToast("Year of birth should only contain numbers")
            return
        }

        if (yob.toInt() < minYear) {
            showToast("Year of birth should be more than $minYear")
            return
        }

        if (yob.toInt() > currentYear) {
            showToast("Year of birth should not be more than $currentYear")
            return
        }

        if (binding.layoutMembers.rgMemberGender.checkedRadioButtonId == -1) {
            showToast("Gender selection is required")
            return
        }

        val member = CardFamilyMember(
            fullName.capitalizeEachWord(),
            yob,
            getMemberSelectedGender(),
            relation
        )

        familyMembersListAdapter.addMember(member)

        clearMemberEnterForm()
        binding.layoutMembers.etMemberName.requestFocus()
    }

    private fun clearMemberEnterForm() {
        binding.layoutMembers.etMemberName.clearText()
        binding.layoutMembers.etMemberYob.clearText()
        binding.layoutMembers.rgMemberGender.clearCheck()
        binding.layoutMembers.etMemberRelation.clearText()
    }

    private fun saveCardDetails(saveType: CardSaveType, silentSave: Boolean = false) {
        if (isSavingCardInLocal) {
            return
        }
        isSavingCardInLocal = true

        try {
            val idProof = CardIdProof(
                type = binding.verificationIdSpinner.selectedItem.toString().lowercase(
                    Locale.getDefault()
                ),
                value = binding.verificationIdEditTxt.text.toString()
            )

            val planValidity = CardPlanValidity(
                Constants.VALIDITY_TYPE_YEAR,
                if (binding.rb1yearPlan.isChecked) 1 else 2
            )

            val card = Card(
                s_no = binding.tokenNoEditTxt.text.toString(),
                image = selectedImageUri,
                uncropped_adhar_image = originalImageUri,
                name = binding.fullNameEditTxt.text.toString().capitalizeEachWord(),
                gender = getSelectedGender(),
                id_proof = idProof,
                state = Location(_id = myLocation?.current_state.toString()),
                district = myLocation?.current_district,
                tehsil = myLocation?.current_tehsil,
                gramPanchayat = myLocation?.current_gram_panchayat,
                gram = myLocation?.current_gram,
                area = myLocation?.current_area,
                status = "INCOMPLETE",
                address = myLocation?.toAddress().toString(),
                janpad = myLocation?.current_janpad,
                phone = binding.mobileNoEditTxt.text.toString(),
                father_husband_name = binding.fatherHusbandNameEditTxt.text.toString().capitalizeEachWord(),
                blood_group = binding.bloodGroupEditTxt.text.toString(),
                emergency_contact = binding.emergencyNoEditTxt.text.toString(),
                birth_year = binding.yearOfBirthEditTxt.text.toString(),
                villOrCity = myLocation?.current_location_type,
                created_at = if (isEditingCard()) currentCard!!.created_at else System.currentTimeMillis(),
                issue_date = Common.getCurrentDate(),
                __v = 0,
                created_by_uid = "",
                discard_reason = "",
                _id = "",
                expiry = "",
                expiry_years = 0,
                expiry_date = 0,
                unique_number = "",
                total_price_before_discount = totalPrice.value,
                total_price_after_discount = finalPrice.value,
                received_amount = receivedAmount.value,
                remaining_amount = remainingAmount,
                abha_id = binding.etAbhaId.text.toString().trim(),
                pwd = binding.cbPwd.isChecked,
                card_type = if (isFamilyPlanSelected()) Constants.CARD_TYPE_FAMILY else Constants.CARD_TYPE_SINGLE,
                plan_validity = planValidity,
                family_members = if (isFamilyPlanSelected()) familyMembersListAdapter.getMembers() else null,
                notes = binding.etNotes.text.toString().trim(),
            )

            card.delivery_date = binding.tvDeliveryDate.text.toString().trim()

//            if (cardsViewModel.isIncompleteCardExists(card)) {
//                Toast.makeText(this, "Card already exist with this ID#", Toast.LENGTH_SHORT)
//                    .show()
//                Common.closeLoading()
//                return
//            }

            if (isEditingCard()) {
                cardsViewModel.updateIncompleteCard(card)
            } else {
                cardsViewModel.insertIncompleteCard(card)
            }

            val newTokenNumber = binding.tokenNoEditTxt.text.toString().trim()

            var updatedTokenNo = newTokenNumber
            var updateTokenNoInDb = true

            if (isEditingCard()) {
                if (currentCard!!.s_no != newTokenNumber) {
                    updatedTokenNo = if (newTokenNumber.endsWith("00")) {
                        ""
                    } else {
                        (binding.tokenNoEditTxt.text.toString().toInt() + 1).toString()
                    }
                } else {
                    updateTokenNoInDb = false
                }
            } else {
                updatedTokenNo = if (newTokenNumber.endsWith("00")) {
                    ""
                } else {
                    (binding.tokenNoEditTxt.text.toString().toInt() + 1).toString()
                }
            }

            if (updateTokenNoInDb) {
                Paper.book().write(
                    getString(R.string.tokenNo),
                    updatedTokenNo
                )
            }

            if (!silentSave) {
                Common.copyText(this, binding.mobileNoEditTxt.text.toString())
                showToast("Card saved successfully", FancyToast.SUCCESS)
            }
            Common.closeLoading()

            RedirectionHelper.refreshCards = true
            if (!isEditingCard()) {
                RedirectionHelper.currentCardsDataType = CardsDataType.INCOMPLETE
                if (saveType == CardSaveType.SAVE_AND_PRINT) {
                    RedirectionHelper.printReceipt = true
                    RedirectionHelper.cardToPrint = card
                }
                if (!silentSave) finish()
            } else {
                if (saveType == CardSaveType.SAVE_AND_PRINT) {
                    RedirectionHelper.printReceipt = true
                    RedirectionHelper.cardToPrint = card
                }
                if (!silentSave) finish()
            }
            isSavingCardInLocal = false
        } catch (e: JSONException) {
            showToast("Something went wrong!")
            Common.closeLoading()
            e.printStackTrace()
            isSavingCardInLocal = false
        }
    }

    private fun getMemberSelectedGender(): String {
        return if (binding.layoutMembers.radioMemberFemale.isChecked) "Female" else if (binding.layoutMembers.radioMemberOther.isChecked) "Other" else if (binding.layoutMembers.radioMemberMale.isChecked) "Male" else ""
    }

    private fun getSelectedGender(): String {
        return if (binding.radioFemale.isChecked) "Female" else if (binding.radioOther.isChecked) "Other" else if (binding.radioMale.isChecked) "Male" else ""
    }

    private fun uploadImage(image: String) {
        val file = File(image)
        filesViewModel.uploadFile(file, this, false)
    }

    private fun submitCardFinal(croppedImage: String, uncroppedImage: String) {
        val postParam = JSONObject()
        val idProof = JSONObject()
        idProof.put("type", binding.verificationIdSpinner.selectedItem.toString())
        idProof.put("value", binding.verificationIdEditTxt.text.toString())

        val membersList = JSONArray()
        if (isFamilyPlanSelected()) {
            for (item in familyMembersListAdapter.getMembers()) {
                val member = JSONObject()
                member.put("name", item.name)
                member.put("gender", item.gender)
                member.put("birth_year", item.birth_year)
                member.put("relation", item.relation)
                membersList.put(member)
            }
        }

        postParam.put("image", croppedImage)
        postParam.put("name", binding.fullNameEditTxt.text.toString().capitalizeEachWord())
        postParam.put("s_no", currentCard!!.s_no)
        postParam.put("birth_year", binding.yearOfBirthEditTxt.text.toString())
        postParam.put(
            "gender",
            if (binding.radioFemale.isChecked) "Female" else if (binding.radioOther.isChecked) "Other" else "Male"
        )
        postParam.put("id_proof", idProof)

        postParam.put("state", Constants.STATE_MP_ID)
        postParam.put("district", myLocation?.current_district?._id.toString())
        postParam.put("janpad", myLocation?.current_janpad?._id.toString())
        postParam.put("gramPanchayat", myLocation?.current_gram_panchayat?._id.toString())
        postParam.put("gram", myLocation?.current_gram?._id.toString())
        postParam.put("tehsil", myLocation?.current_tehsil?._id.toString())

//        if (myLocation?.current_location_type != LocationType.Village) {
//            postParam.put("area", myLocation?.current_area)
//        }

        postParam.put("phone", binding.mobileNoEditTxt.text.toString())
        if (!isFamilyPlanSelected()) {
            postParam.put(
                "father_husband_name",
                binding.fatherHusbandNameEditTxt.text.toString().capitalizeEachWord()
            )
        }
        postParam.put("emergency_contact", binding.emergencyNoEditTxt.text.toString())

        val planValidity = JSONObject()
        planValidity.put("type", Constants.VALIDITY_TYPE_YEAR)
        planValidity.put("value", if (binding.rb1yearPlan.isChecked) 1 else 2)

        if (!isEditingDiscardedCard()) {
//            postParam.put("address", myLocation?.toAddress().toString())
            postParam.put("total_price_before_discount", totalPrice.value)
            postParam.put("total_price_after_discount", finalPrice.value)
            postParam.put("received_amount", receivedAmount.value)
            postParam.put("remaining_amount", remainingAmount)
            postParam.put("pwd", binding.cbPwd.isChecked)
            postParam.put("plan_validity", planValidity)
            postParam.put("uncropped_adhar_image", uncroppedImage)
        }

        postParam.put("card_type", if (isFamilyPlanSelected()) Constants.CARD_TYPE_FAMILY else Constants.CARD_TYPE_SINGLE)

        if (isFamilyPlanSelected()) {
            postParam.put("family_members", membersList)
        }

        val bloodGroup = binding.bloodGroupEditTxt.text.toString()
        if (bloodGroup.isNotBlank()) {
            postParam.put("blood_group", bloodGroup)
        }

        val abhaId = binding.etAbhaId.text.toString().trim()
        if (abhaId.isNotBlank() && !isEditingDiscardedCard()) {
            postParam.put("abha_id", abhaId)
        }

        val notes = binding.etNotes.text.toString().trim()
        if (notes.isNotBlank() && !isEditingDiscardedCard()) {
            postParam.put("notes", notes)
        }

        if (isEditingDiscardedCard()) {
            if (!isEditingSubmittedCard()) {
                postParam.put("reSubmit", true)
            }
            postParam.put("id", currentCard?._id)
        }

        val body: RequestBody = postParam.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

        MaterialAlertDialogBuilder(this)
            .setMessage(postParam.toString() + "\n\n\n" + "CardId: ${currentCard?._id}")
            .setPositiveButton("Copy"
            ) { _, _ -> Common.copyText(this@AddCard, postParam.toString() + "\n\n\n" + "CardId: ${currentCard?._id}") }
            .show()

        if (isEditingDiscardedCard()) {
            cardsViewModel.resubmitCard(body)
        } else {
            cardsViewModel.submitCard(body)
        }
    }

    private fun deleteCard() {
        deleteAllImages()
        if (isEditingDiscardedCard()) {
            currentCard?.let { cardsViewModel.deleteCard(it) }
        } else {
            currentCard?.let {
                isSubmittedCard = true
                cardsViewModel.deleteIncompleteCard(it)
            }
        }
    }

    private fun shouldSubmit(cardSaveType: CardSaveType) {
        if (!isEditingDiscardedCard()) {
            silentlySaveCardDetails()
        }

        val fullName = binding.fullNameEditTxt.text.toString().trim { it <= ' ' }

        val letterPattern = Pattern.compile("[a-zA-Z ]+")
        val letterMatcher = letterPattern.matcher(fullName)
        val isValidName = letterMatcher.matches()

        val yob = binding.yearOfBirthEditTxt.text.toString()
        val numberPattern = Pattern.compile("\\d+")
        val numberMatcher = numberPattern.matcher(yob)
        val isValidYob = numberMatcher.matches()

        if (selectedImageUri.isBlank()) {
            showToast("Select image to continue")
            return
        }

        if (fullName == "") {
            showToast("Enter name to submit")
            return
        }

        if (!Common.isValidName(fullName)) {
            showToast("Name not accepted, please edit")
            return
        }

        if (fullName.length < 3) {
            showToast("Name should be more than 3 characters")
            return
        }

        if (!isValidName) {
            showToast("Name should only contain letters")
            return
        }

        if ((binding.yearOfBirthEditTxt.text?.length ?: 0) != 4) {
            showToast("Enter valid year of birth")
            return
        }

        if (!isValidYob) {
            showToast("Enter valid year of birth")
            return
        }

        if (yob.toInt() < minYear) {
            showToast("Year of birth should be more than $minYear")
            return
        }

        if (binding.verificationIdSpinner.selectedItem.toString() != "Other" && binding.verificationIdEditTxt.length() != lengthFilter!!.max) {
            showToast("Enter valid ID#")
            return
        }

        if (myLocation == null || myLocation?.isAddressSelected() == false && !isEditingDiscardedCard()) {
            showToast("Select address to continue")
            return
        }

        if (binding.mobileNoEditTxt.text?.length != 10) {
            showToast("Enter a valid mobile no.")
            return
        }

        val mNoFirstDigit = binding.mobileNoEditTxt.text.toString()[0]

        if ((mNoFirstDigit != '6') && (mNoFirstDigit != '7') && (mNoFirstDigit != '8') && (mNoFirstDigit != '9')) {
            showToast("Mobile no. should start with 6,7,8,9")
            return
        }

        val fatherName = binding.fatherHusbandNameEditTxt.text.toString().trim()

        if (!isFamilyPlanSelected() && !Common.containOnlyLetters(fatherName)) {
            showToast("Father/Husband name should only contain letters")
            return
        }

        if (!isFamilyPlanSelected() && fatherName.length < 3) {
            showToast("Father/Husband name should be more than 3 characters")
            return
        }

        if (binding.fatherHusbandEditTxtLayout.error != null) {
            showToast("Fix F/H Name errors to continue")
            return
        }

        if (!isFamilyPlanSelected()) {
            var fhFirstName = fatherName
            var userFirstName = fullName

            if (fatherName.contains(" ")) {
                fhFirstName = fatherName.split(" ")[0]
            }

            if (fullName.contains(" ")) {
                userFirstName = fullName.split(" ")[0]
            }

            if (fhFirstName.equals(userFirstName, true)) {
                showToast("F/H Name and Full Name cannot be same")
                return
            }
        }

        if (isFamilyPlanSelected()) {
            if (familyMembersListAdapter.isFirstNameSame(fullName)) {
                showToast("Primary and family members first name can't be same")
                return
            }
        }

        if (binding.rgGender.checkedRadioButtonId == -1) {
            showToast("Select gender to continue")
            return
        }

        val tokenNo = binding.tokenNoEditTxt.text.toString().trim()

        if (tokenNo.isBlank()) {
            showToast("Enter token no. to continue")
            return
        }

        if (tokenNo.length > 5) {
            showToast("Token no. cannot be more than 5 digits")
            return
        }

        val emgNo = binding.emergencyNoEditTxt.text.toString().trim()

        if (isFamilyPlanSelected() && emgNo.length != 10) {
            showToast("Enter a valid emergency mobile no.")
            return
        }

        if (emgNo.isNotBlank()) {
            val emgNoFirstDigit = emgNo[0]

            if ((emgNoFirstDigit != '6') && (emgNoFirstDigit != '7') && (emgNoFirstDigit != '8') && (emgNoFirstDigit != '9')) {
                showToast("Emergency mobile no. should start with 6,7,8,9")
                return
            }
        }

        if (cardSaveType == CardSaveType.SUBMIT) {
            if (!intent.hasExtra("Other") && !isImageCropped) {
                openImageCropperForPersonPic()
                showToast("Crop image at least one time")
                return
            }
        }

        val year = binding.yearOfBirthEditTxt.text.toString().toInt()

        if (year > currentYear || year < minYear) {
            showToast("Enter valid year of birth")
            return
        }

        if (isFamilyPlanSelected() && familyMembersListAdapter.getMembersCount() < 2) {
            showToast("Add minimum 2 family members")
            return
        }

        if (receivedAmount.value == null || receivedAmount.value!! < minimumReceiveAmount) {
            showToast("Received amount cannot be less than minimum amount specified")
            return
        }

        if (receivedAmount.value!! > finalPrice.value!!) {
            showToast("Received amount cannot be more than total price")
            return
        }

        if (binding.etAbhaIdLayout.error != null) {
            showToast(binding.etAbhaIdLayout.error.toString())
            return
        }

        if (cardSaveType == CardSaveType.SUBMIT) {
            if (selectedImageUri.contains(Constants.SERVER_FILE_PREFIX)) {
                submitCardFinal(selectedImageUri, originalImageUri)
            } else {
                uploadImage(selectedImageUri)
            }
        } else if (cardSaveType == CardSaveType.SAVE_AND_PRINT) {
            saveCardDetails(cardSaveType)
        }
    }

    private fun finishActAfterSubmit() {
        showToast("Card submitted successfully", FancyToast.SUCCESS)
        RedirectionHelper.refreshCards = true
        RedirectionHelper.refreshLeaderboardData = true
        RedirectionHelper.currentCardsDataType = CardsDataType.SUBMITTED
        finish()
    }

    private fun openImageCropperForPersonPic() {
        Common.showLoading(this@AddCard)

        CoroutineScope(Dispatchers.IO).launch {
            if (selectedImageUri.contains(Constants.SERVER_FILE_PREFIX)) {
                val url = URL(selectedImageUri)
                val image = BitmapFactory.decodeStream(url.openStream())
                selectedImageUri = Common.getImageUri(this@AddCard, image).toString()
            }

            withContext(Dispatchers.Main) {
                Common.closeLoading()
                val outputFile = File(File(selectedImageUri).parent!! + "/" + System.currentTimeMillis() + ".png")
                val sourceFile = File(selectedImageUri)
                UCrop.of(Uri.fromFile(sourceFile), Uri.fromFile(outputFile))
                    .withAspectRatio(1.5f, 2f)
                    .start(this@AddCard)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
//        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK) {
//            binding.pickImageTxtBtn.visibility = View.VISIBLE
//            isNewPhoto = true
//            binding.cropBtn.visibility = View.VISIBLE
//            binding.pickImageCenterBtn.visibility = View.GONE
//            val uri = data!!.data
//            pickiT!!.getPath(uri, Build.VERSION.SDK_INT)
//        } else

        if (requestCode == IMAGE_WHAT_PICK_CODE && resultCode == 400) {
            binding.pickImageTxtBtn.visibility = View.VISIBLE
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
            val uri = Uri.parse(data!!.getStringExtra("path"))
            pickiT!!.getPath(uri, Build.VERSION.SDK_INT)
        } else if (requestCode == UCrop.REQUEST_CROP && resultCode == RESULT_OK) {
            val resultUri = UCrop.getOutput((data)!!)
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
            pickiT!!.getPath(resultUri, Build.VERSION.SDK_INT)
        }
    }

    private fun resetCardData() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Are you sure?")
            .setMessage("Are you sure you want to reset this form?")

        val customButtonView =
            LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null)
        val noBtn = customButtonView.findViewById<Button>(R.id.noBtn)
        val yesBtn = customButtonView.findViewById<Button>(R.id.yesBtn)
        builder.setView(customButtonView)
        val dialog = builder.show()

        yesBtn.text = "Reset"

        yesBtn.setOnClickListener {
            dialog.dismiss()
            binding.fullNameEditTxt.setText("")
            binding.yearOfBirthEditTxt.setText("")
            binding.rgGender.clearCheck()
            binding.verificationIdEditTxt.setText("")
        }

        noBtn.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun deleteCardFromLocal() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Are you sure?")
            .setMessage("Are you sure you want to delete this card?")

        val customButtonView =
            LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null)
        val noBtn = customButtonView.findViewById<Button>(R.id.noBtn)
        val yesBtn = customButtonView.findViewById<Button>(R.id.yesBtn)

        yesBtn.text = "Delete"

        builder.setView(customButtonView)
        val dialog = builder.show()

        yesBtn.setOnClickListener {
            dialog.dismiss()
            currentCard?.let { it1 ->
                isSubmittedCard = false
                cardsViewModel.deleteIncompleteCard(it1)
            }
        }

        noBtn.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun runTextRecognition(imgUri: Uri) {
        try {
            val image = InputImage.fromFilePath(this, imgUri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            recognizer.process(image).addOnSuccessListener { text ->
                try {
                    val map = TreeMap<String, String>()

                    for (textBlock: Text.TextBlock in text.textBlocks) {
                        for (line: Text.Line in textBlock.lines) {
                            val rect = line.boundingBox
                            val y = rect!!.exactCenterY().toString()
                            val lineText = line.text.lowercase(Locale.getDefault())
                            map[y] = lineText
                        }
                    }

                    val orderedData: List<String> = ArrayList(map.values)
                    val dataMap = HashMap<String, String>()
                    val regex = "\\d\\d\\d\\d([,\\s])?\\d\\d\\d\\d.*"

                    var i = 0
                    while (i < orderedData.size) {
                        if (orderedData[i].matches(regex.toRegex())) {
                            dataMap["aadhaar"] = orderedData[i]
                        }
                        i++
                    }

                    //Set Gender
                    i = 0
                    while (i < orderedData.size) {
                        if (orderedData[i].contains("female")) {
                            dataMap["gender"] = "Female"
                            break
                        } else if (orderedData[i].contains("male")) {
                            dataMap["gender"] = "Male"
                            break
                        }
                        i++
                    }

                    if (!dataMap.containsKey("aadhaar")) {
                        if (i + 1 < orderedData.size) {
                            dataMap["aadhaar"] = orderedData[i + 1]
                        }
                    }

                    //Set Father
                    i = 0
                    while (i < orderedData.size) {
                        if (orderedData[i].contains("father")) {
                            dataMap["fatherName"] = capitalizeWords(
                                orderedData[i].replace("father", "").replace(":", "")
                                    .trim { it <= ' ' })
                            break
                        }
                        i++
                    }

                    if (dataMap.containsKey("fatherName")) {
                        if (i - 2 > -1) {
                            dataMap["name"] = orderedData[i - 2]
                        }
                    }

                    //Set year of birth
                    i = 0
                    while (i < orderedData.size) {
                        if (orderedData[i].contains("dob") || orderedData[i].contains("birth")) {
                            dataMap["yob"] =
                                orderedData[i].substring(orderedData[i].length - 4)
                            break
                        }
                        i++
                    }

                    if (i - 1 > -1 && !orderedData[i - 1].contains("father")) {
                        dataMap["name"] = orderedData[i - 1]
                    }

                    //                        if (!dataMap.containsKey("name") && orderedData.size() >= 4) {
                    //                            dataMap.put("name", orderedData.get(3));
                    //                        }
                    userIsInteracting = false
                    binding.fullNameEditTxt.setText(dataMap["name"])
                    binding.yearOfBirthEditTxt.setText(dataMap["yob"])
                    binding.fatherHusbandNameEditTxt.setText(dataMap["fatherName"])
                    binding.verificationIdEditTxt.filters =
                        arrayOf<InputFilter>(LengthFilter(4).also { lengthFilter = it })
                    binding.verificationIdSpinner.setSelection(0)
                    binding.verificationIdEditTxt.setText(
                        dataMap["aadhaar"]!!.replace(" ", "").takeLast(4)
                    )

                    if ((dataMap["gender"] == "Female")) {
                        binding.radioFemale.isChecked = true
                    } else if ((dataMap["gender"] == "Male")) {
                        binding.radioMale.isChecked = true
                    } else {
                        binding.radioOther.isChecked = true
                    }

                    if (!isFamilyPlanSelected()) {
                        binding.mobileNoEditTxt.requestFocus()
                        binding.mobileNoEditTxt.showKeyboard()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.addOnFailureListener { e -> Log.d("TAG_MLKIT", "onFailure: " + e.message) }
        } catch (e: IOException) {
            throw RuntimeException(e)
        }
    }

    private fun showExtraItemsOnScrollDown() {
        if (binding.llEditCardBtns.visibility == View.GONE) {
            binding.llEditCardBtns.visibility = View.VISIBLE
            binding.llEditCardBtns.startAnimation(bottomBtnsShowAnim)
        }
    }

    private fun hideExtraItemsOnScrollUp() {
        if (binding.llEditCardBtns.visibility == View.VISIBLE) {
            binding.llEditCardBtns.startAnimation(bottomBtnsHideAnim)
        }
    }

    private fun progressVisible() {
        binding.progressBar.visibility = View.VISIBLE
        binding.mainLayout.visibility = View.GONE
    }

    private fun mainLayoutVisible() {
        binding.progressBar.visibility = View.GONE
        binding.mainLayout.visibility = View.VISIBLE
    }

    private fun setupHeader(title: String, subtitle: String? = null, backgroundColor: Int? = null) {
        binding.tvTitle.text = title
        if (subtitle.isNullOrBlank()) {
            binding.tvSubtitle.gone()
        } else {
            binding.tvSubtitle.text = subtitle
            binding.tvSubtitle.visible()
        }
        if (backgroundColor != null) {
            binding.llHeader.setBackgroundColor(backgroundColor)
            if (binding.llHeader.isViewBackgroundDark()) {
                makeHeaderViewsLight()
            } else {
                makeHeaderViewsDark()
            }
        } else {
            binding.llHeader.setBackgroundColor(getColorFromId(android.R.color.background_light))
            makeHeaderViewsDark()
        }
    }

    private fun makeHeaderViewsDark() {
        val color = getColorFromId(R.color.black)
        binding.backBtn.imageTintList = ColorStateList.valueOf(color)
        binding.deleteBtn.imageTintList = ColorStateList.valueOf(color)
        binding.tvTitle.setTextColor(color)
        binding.tvSubtitle.setTextColor(color)
    }

    private fun makeHeaderViewsLight() {
        val color = getColorFromId(R.color.white)
        binding.backBtn.imageTintList = ColorStateList.valueOf(color)
        binding.deleteBtn.imageTintList = ColorStateList.valueOf(color)
        binding.tvTitle.setTextColor(color)
        binding.tvSubtitle.setTextColor(color)
    }

    private fun locationSetDialogShow() {
        OneTimeLocationDialog.newInstance(myLocation).show(supportFragmentManager, OneTimeLocationDialog.TAG)
        return

//        val locationSetDialog: LocationSetDialog = if (janpad != "") {
//            LocationSetDialog(
//                this@AddCard,
//                this@AddCard,
//                if ((selectedAddress == "")) "" else "$selectedAddress, $villOrCity, $janpad"
//            )
//        } else {
//            LocationSetDialog(
//                this@AddCard,
//                this@AddCard,
//                if ((selectedAddress == "")) "" else "$selectedAddress, $villOrCity, -1"
//            )
//        }
//        locationSetDialog.setOnDismissListener {
//            if (locationSetDialog.isSubmitClicked) {
//                villOrCity = locationSetDialog.villOrCity
//                stateId = locationSetDialog.state
//                districtId = locationSetDialog.district
//                tehsilId = locationSetDialog.tehsil
//                janpad = locationSetDialog.janpad
//
//                if (locationSetDialog.gram != "") {
//                    areaId = locationSetDialog.gram
//                    binding.addressEditTxt.setText(locationSetDialog.gram + ", \n" + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state)
//                    selectedAddress =
//                        locationSetDialog.gram + ", " + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state
//                } else {
//                    if ((locationSetDialog.city == "")) {
//                        areaId = locationSetDialog.tehsil
//                        binding.addressEditTxt.setText(locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state)
//                    } else {
//                        areaId = locationSetDialog.city
//                        binding.addressEditTxt.setText(locationSetDialog.city + ", \n" + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state)
//                    }
//                    selectedAddress =
//                        locationSetDialog.city + ", " + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state
//                }
//            }
//        }
//        locationSetDialog.show()
    }

    override fun PickiTonUriReturned() {
    }

    override fun PickiTonStartListener() {
    }

    override fun PickiTonProgressUpdate(progress: Int) {
    }

    override fun PickiTonCompleteListener(
        path: String,
        wasDriveFile: Boolean,
        wasUnknownProvider: Boolean,
        wasSuccessful: Boolean,
        Reason: String,
    ) {
        if (wasSuccessful) {
            isImageCropped = true
            selectedImageUri = path
            if (!isEditingCard()) {
                originalImageUri = selectedImageUri
            }
            Glide.with(this).load(path).into(binding.imageView)
            if (!isEditingCard()) {
                val file = File(path)
                runTextRecognition(Uri.fromFile(file))
            }
        } else {
            showToast("Something went wrong!")
        }
    }

    override fun PickiTonMultipleCompleteListener(
        paths: ArrayList<String>,
        wasSuccessful: Boolean,
        Reason: String,
    ) {
    }

    private fun getDeliveryDate(): String {
        val calendar = Calendar.getInstance()
        calendar.firstDayOfWeek = Calendar.MONDAY // Set Monday as the first day of the week
        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)

        // Format for the required output
        val dateFormat = SimpleDateFormat("E, dd MMM", Locale.getDefault())

        if (currentDay in Calendar.MONDAY..Calendar.THURSDAY) {
            // If it's Monday to Thursday, calculate this week's Sunday
            val daysToSunday = (Calendar.SUNDAY - currentDay + 7) % 7
            calendar.add(Calendar.DAY_OF_YEAR, daysToSunday)
        } else {
            // If it's Friday to Sunday, calculate next week's Sunday
            val daysToNextSunday = (Calendar.SUNDAY - currentDay + 7) % 7
            calendar.add(Calendar.DAY_OF_YEAR, daysToNextSunday + 7)
        }

        // Return the formatted delivery date
        return String.format("Delivery by: %s", dateFormat.format(calendar.time))
    }

    override fun onOneTimeLocationSelected(myLocation: MyLocation) {
        setMyLocationData(myLocation)
    }
}