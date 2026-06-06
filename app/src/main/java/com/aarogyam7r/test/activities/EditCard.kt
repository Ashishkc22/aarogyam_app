package com.aarogyam7r.test.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.CustomSpinnerAdapter
import com.aarogyam7r.test.databinding.ActivityEditCardBinding
import com.aarogyam7r.test.dialogs.LocationSetDialog
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardIdProof
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.RedirectionHelper
import com.aarogyam7r.test.utils.capitalizeWords
import com.aarogyam7r.test.utils.enums.CardsDataType
import com.aarogyam7r.test.utils.getCopiedText
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.aarogyam7r.test.viewmodels.FilesViewModel
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.hbisoft.pickit.PickiT
import com.hbisoft.pickit.PickiTCallbacks
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.AndroidEntryPoint
import io.paperdb.Paper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.Locale
import java.util.regex.Pattern
import kotlin.math.min

@AndroidEntryPoint
@SuppressLint("SetTextI18n")
class EditCard : BaseActivity(), PickiTCallbacks {

    companion object {
        private const val IMAGE_PICK_CODE: Int = 19394
        private const val IMAGE_WHAT_PICK_CODE: Int = 4857574
        private const val VERIFICATION_ID_ERROR_TOAST: String = "Card already exist with this ID#"
    }

    private var villOrCity: String = "Village"
    var janpad: String = ""
    private var isNewPhoto: Boolean = true
    private var selectedAddress: String = ""
    var selectedImageOutputUri: String = ""
    var lengthFilter: LengthFilter? = null
    var recognizedText: String = ""
    private var pickedImageUri: String = ""
    private var croppedImageUri: String = ""
    private var pickiT: PickiT? = null
    private var stateId: String = ""
    private var districtId: String = ""
    private var tehsilId: String = ""
    private var areaId: String = ""
    private lateinit var currentCard: Card
    var userIsInteracting: Boolean = false
    private var isImageCropped: Boolean = false
    private lateinit var binding: ActivityEditCardBinding

    private val cardsViewModel: CardsViewModel by viewModels()
    private val filesViewModel: FilesViewModel by viewModels()

    override fun onBackPressed() {
        val builder = MaterialAlertDialogBuilder(this)
        builder.setTitle("Are you sure?")
            .setMessage("Are you sure you want to go back?")

        val customButtonView =
            LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null)
        val noBtn = customButtonView.findViewById<Button>(R.id.noBtn)
        val yesBtn = customButtonView.findViewById<Button>(R.id.yesBtn)
        builder.setView(customButtonView)
        val dialog = builder.show()

        yesBtn.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        noBtn.setOnClickListener {
            dialog.dismiss()
        }
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        userIsInteracting = true
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()

        setObservers()

        binding.backBtn.setOnClickListener {
            val builder = MaterialAlertDialogBuilder(
                this
            )
            builder.setTitle("Are you sure?")
                .setMessage("Are you sure you want to go back?")

            val customButtonView: View =
                LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null)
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

        currentCard = intent.getSerializableExtra("card") as Card

        if (intent.hasExtra("Other")) {
            binding.saveBtn.visibility = View.GONE
            binding.deleteBtn.visibility = View.GONE
            binding.cropBtn.visibility = View.GONE
            binding.submitBtn.text = "Re-Submit"
        } else {
            binding.submitBtn.text = "SUBMIT"
        }

        if (intent.hasExtra("Reason")) {
            binding.reasonTxtView.text = "Reason : " + intent.getStringExtra("Reason")
            binding.reasonTxtView.visibility = View.VISIBLE
        } else {
            binding.reasonTxtView.visibility = View.GONE
        }

        mainLayoutVisible()


        //        progressVisible();
//        userDataCall();
        pickiT = PickiT(this, this, this)

        binding.bloodGroupEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor)

        val adapter = CustomSpinnerAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listOf<String>(*resources.getStringArray(R.array.verificationIdOptionList))
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.verificationIdSpinner.adapter = adapter

        binding.verificationIdEditTxt.hint =
            binding.verificationIdSpinner.selectedItem.toString()

        setData()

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
                                binding.verificationIdEditTxt.setText("")
                                binding.verificationIdEditTxt.inputType =
                                    InputType.TYPE_CLASS_TEXT
                            }

                            0 -> {
                                binding.verificationIdEditTxt.hint = "Aadhaar number"
                                binding.verificationIdEditTxt.filters =
                                    arrayOf<InputFilter>(LengthFilter(12).also {
                                        lengthFilter = it
                                    })
                                binding.verificationIdEditTxt.setText("")
                                binding.verificationIdEditTxt.inputType =
                                    InputType.TYPE_CLASS_NUMBER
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
        }

        binding.yearOfBirthEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                binding.yearOfBirthTextLayout.isEndIconVisible =
                    binding.yearOfBirthEditTxt.text.toString() != ""
                if (binding.yearOfBirthEditTxt.text!!.length == 4) {
                    binding.yearOfBirthEditTxt.clearFocus()
                    if (binding.mobileNoEditTxt.text!!.length == 10) {
                        binding.fatherHusbandNameEditTxt.requestFocus()
                    } else {
                        binding.mobileNoEditTxt.requestFocus()
                    }
                }

                val text = charSequence.toString().trim { it <= ' ' }
                if (text != "") {
                    if (!Common.containsOnlyNumbers(text)) {
                        binding.yearOfBirthTextLayout.error = "Invalid YOB, please edit"
                    } else {
                        binding.yearOfBirthTextLayout.error = null
                    }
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
                    binding.mobileNoEditTxt.requestFocus()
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

            override fun afterTextChanged(editable: Editable) {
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
                    binding.fatherHusbandNameEditTxt.requestFocus()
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
        }

        binding.fatherHusbandEditTxtLayout.endIconDrawable =
            getDrawable(R.drawable.baseline_cancel_24)

        binding.fatherHusbandEditTxtLayout.setEndIconOnClickListener {
            binding.fatherHusbandNameEditTxt.setText("")
            binding.fatherHusbandEditTxtLayout.isEndIconVisible = false
        }

        binding.fatherHusbandNameEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                binding.fatherHusbandEditTxtLayout.isEndIconVisible =
                    binding.fatherHusbandNameEditTxt.text.toString() != ""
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
            val intent: Intent =
                Intent(this@EditCard, PhotoSelect::class.java).putExtra("isFirstPick", "false")
                    .putExtra("profileCrop", "pjd")
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE)
        }

        binding.pickImageTxtBtn.setOnClickListener {
            val intent: Intent =
                Intent(this@EditCard, PhotoSelect::class.java).putExtra("isFirstPick", "false")
                    .putExtra("profileCrop", "pjd")
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE)
        }

        binding.cropBtn.setOnClickListener {
            openImageCropper()
        }

        binding.imageView.setOnClickListener {
            if (binding.pickImageCenterBtn.visibility == View.VISIBLE) {
                val intent: Intent =
                    Intent(this@EditCard, PhotoSelect::class.java).putExtra("isFirstPick", "false")
                        .putExtra("profileCrop", "pjd")
                startActivityForResult(intent, IMAGE_WHAT_PICK_CODE)
            } else {
                selectedImageOutputUri =
                    getExternalFilesDir(null).toString() + "/" + System.currentTimeMillis() + ".png"
                val file2 = File(selectedImageOutputUri)
                val file = File(pickedImageUri)
                UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                    .withAspectRatio(1.5f, 2f)
                    .start(this)
            }
        }

        binding.emergencyNoEditTxtLayout.endIconDrawable =
            getDrawable(R.drawable.baseline_cancel_24)

        binding.emergencyNoEditTxtLayout.setEndIconOnClickListener {
            binding.emergencyNoEditTxt.setText("")
            binding.emergencyNoEditTxtLayout.isEndIconVisible = false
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
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        binding.additionalDetailsLayout.visibility = View.GONE

        binding.additionalDetailsOpenBtn.setOnClickListener {
            if (binding.additionalDetailsLayout.visibility == View.VISIBLE) {
                binding.additionalDetailsLayout.visibility = View.GONE
            } else {
                binding.additionalDetailsLayout.visibility = View.VISIBLE
                binding.emergencyNoEditTxt.requestFocus()
            }
        }

        binding.tokenNoEditTxtLayout.endIconDrawable = getDrawable(R.drawable.baseline_cancel_24)

        binding.tokenNoEditTxtLayout.setEndIconOnClickListener {
            binding.tokenNoEditTxt.setText("")
            binding.tokenNoEditTxtLayout.isEndIconVisible = false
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

        //        if (Paper.book().contains(getString(R.string.tokenNo))) {
//            binding.tokenNoEditTxt.setText(Paper.book().read(getString(R.string.tokenNo)));
//        } else {
//            binding.tokenNoEditTxt.setText("1");
//        }

        binding.emgNoPasteBtnLayout.setOnClickListener {
            binding.emergencyNoEditTxt.setText(getCopiedText())
        }

        binding.pasteBtnLayout.setOnClickListener {
            binding.mobileNoEditTxt.setText(getCopiedText())
        }

        binding.deleteBtn.setOnClickListener {
            resetData()
        }

        binding.submitBtn.setOnClickListener {
            shouldSubmit()
        }

        binding.saveBtn.setOnClickListener {
            shouldSaveInLocal()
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
    }

    private fun openImageCropper() {
        selectedImageOutputUri =
            getExternalFilesDir(null).toString() + "/" + System.currentTimeMillis() + ".png"
        val file2 = File(selectedImageOutputUri)
        val file = File(pickedImageUri)
        UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
            .withAspectRatio(1.5f, 2f)
            .start(this)
    }

    private fun setData() {
        binding.pickImageTxtBtn.visibility = View.VISIBLE
        isNewPhoto = false
        if (intent.hasExtra("Other")) {
            binding.cropBtn.visibility = View.GONE
            binding.pickImageCenterBtn.visibility = View.VISIBLE
        } else {
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
        }

        Glide.with(this).load(currentCard.image).into(binding.imageView)
        selectedImageOutputUri = currentCard.image
        pickedImageUri = currentCard.image
        croppedImageUri = currentCard.image
        binding.fullNameEditTxt.setText(currentCard.name)
        binding.yearOfBirthEditTxt.setText(currentCard.birth_year)

        if ((currentCard.gender == "Female")) {
            binding.radioFemale.isChecked = true
        } else if ((currentCard.gender == "Male")) {
            binding.radioMale.isChecked = true
        } else {
            binding.radioOther.isChecked = true
        }

//        if (currentCard.villOrCity != null && currentCard.villOrCity!!.isNotBlank()) {
//            villOrCity = currentCard.villOrCity!!
//        }
//
//        areaId = currentCard.area
//        districtId = currentCard.district
//        stateId = currentCard.state
//        tehsilId = currentCard.tehsil
//
//        if (currentCard.janpad != null) {
//            janpad = currentCard.janpad!!
//        }

        if (currentCard.id_proof!!.type.equals(
                binding.verificationIdSpinner.getItemAtPosition(1).toString().lowercase(
                    Locale.getDefault()
                ), ignoreCase = true
            )
        ) {
            binding.verificationIdSpinner.setSelection(1)
            binding.verificationIdEditTxt.filters =
                arrayOf<InputFilter>(LengthFilter(10).also { lengthFilter = it })
            binding.verificationIdEditTxt.hint = "Voter Id"
        } else if (currentCard.id_proof!!.type.equals(
                binding.verificationIdSpinner.getItemAtPosition(0).toString(),
                ignoreCase = true
            )
        ) {
            binding.verificationIdSpinner.setSelection(0)
            binding.verificationIdEditTxt.filters =
                arrayOf<InputFilter>(LengthFilter(12).also { lengthFilter = it })
            binding.verificationIdEditTxt.hint = "Aadhaar number"
        } else {
            binding.verificationIdSpinner.setSelection(2)
            binding.verificationIdEditTxt.filters =
                arrayOf<InputFilter>(LengthFilter(1000).also { lengthFilter = it })
            binding.verificationIdEditTxt.hint = "Enter"
        }

        binding.verificationIdEditTxt.setText(
            currentCard.id_proof!!.value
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

        selectedAddress = currentCard.address
        if ((selectedAddress.split(", ".toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray()[0] == "")) {
            val list =
                selectedAddress.split(", ".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
            val arrayList = ArrayList(listOf(*list))
            arrayList.removeAt(0)
            val stringBuilder = StringBuilder()

            for (i in arrayList.indices) {
                if (i == arrayList.size - 1) {
                    stringBuilder.append(arrayList[i])
                } else {
                    stringBuilder.append(arrayList[i]).append(", ")
                }
            }
            binding.addressEditTxt.setText(stringBuilder)
        } else {
            binding.addressEditTxt.setText(selectedAddress)
        }

        binding.mobileNoEditTxt.setText(currentCard.phone)
        binding.fatherHusbandNameEditTxt.setText(currentCard.father_husband_name)
        binding.tokenNoEditTxt.setText(currentCard.s_no)
        binding.bloodGroupEditTxt.setText(currentCard.blood_group)
        binding.emergencyNoEditTxt.setText(currentCard.emergency_contact)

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
    }

    private fun uploadImage(image: String) {
        val file = File(image)
        filesViewModel.uploadFile(file, this, true)
    }

    private fun submitCardFinal(fileUrl: String) {
        val postParam = JSONObject()
        val idProof = JSONObject()
        idProof.put("type", binding.verificationIdSpinner.selectedItem.toString())
        idProof.put("value", binding.verificationIdEditTxt.text.toString())

        postParam.put("image", fileUrl)
        postParam.put("name", binding.fullNameEditTxt.text.toString())
        postParam.put("s_no", currentCard.s_no)
        postParam.put("birth_year", binding.yearOfBirthEditTxt.text.toString())
        postParam.put(
            "gender",
            if (binding.radioFemale.isChecked) "Female" else if (binding.radioOther.isChecked) "Other" else "Male"
        )
        postParam.put("id_proof", idProof)
        postParam.put("state", stateId)
        postParam.put("district", districtId)
        postParam.put("tehsil", tehsilId)
        postParam.put("area", areaId)
        postParam.put("address", selectedAddress)
        postParam.put("phone", binding.mobileNoEditTxt.text.toString())
        postParam.put(
            "father_husband_name",
            binding.fatherHusbandNameEditTxt.text.toString()
        )
        postParam.put("blood_group", binding.bloodGroupEditTxt.text.toString())
        postParam.put("emergency_contact", binding.emergencyNoEditTxt.text.toString())

        val JSON: MediaType = "application/json; charset=utf-8".toMediaType()

        val body: RequestBody = postParam.toString().toRequestBody(JSON)

        cardsViewModel.submitCard(body)
    }

    private fun deleteCard() {
        if (intent.hasExtra("Other")) {
            cardsViewModel.deleteCard(currentCard)
        } else {
            cardsViewModel.deleteIncompleteCard(currentCard)
        }
    }

    private fun setObservers() {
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
                    response.data?.path?.let { submitCardFinal(it) }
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
                    deleteCard()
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
                    Common.showLoading(this@EditCard)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    finishActAfterSubmit()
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
                    Common.showLoading(this@EditCard)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    finishActAfterSubmit()
                }
            }
        }
    }

    private fun finishActAfterSubmit() {
        showToast("Card submitted successfully")
        RedirectionHelper.refreshCards = true
        RedirectionHelper.refreshLeaderboardData = true
        RedirectionHelper.currentCardsDataType = CardsDataType.SUBMITTED
        finish()
    }

    private fun finishActAfterSave() {
        RedirectionHelper.refreshCards = true
        finish()
    }

    private fun shouldSubmit() {
        val fullName = binding.fullNameEditTxt.text.toString().trim { it <= ' ' }

        val letterPattern = Pattern.compile("[a-zA-Z ]+")
        val letterMatcher = letterPattern.matcher(fullName)
        val isValidName = letterMatcher.matches()

        val yob = binding.yearOfBirthEditTxt.text.toString()
        val numberPattern = Pattern.compile("\\d+")
        val numberMatcher = numberPattern.matcher(yob)
        val isValidYob = numberMatcher.matches()

        if (pickedImageUri == "" && croppedImageUri == "") {
            Toast.makeText(this, "Select image to continue", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedImageOutputUri == "") {
            Toast.makeText(this, "Select image to continue", Toast.LENGTH_SHORT).show()
            return
        }

        if (fullName == "") {
            Toast.makeText(this, "Enter name to submit", Toast.LENGTH_LONG).show()
            return
        }

        if (!Common.isValidName(fullName)) {
            Toast.makeText(this, "Name not accepted, please edit", Toast.LENGTH_SHORT)
                .show()
            return
        }

        if (fullName.length < 3) {
            Toast.makeText(
                this,
                "Name should be more than 3 characters",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (!isValidName) {
            Toast.makeText(this, "Name should only contain letters", Toast.LENGTH_SHORT)
                .show()
            return
        }

        if ((binding.yearOfBirthEditTxt.text?.length ?: 0) != 4) {
            Toast.makeText(this, "Enter valid year of birth", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidYob) {
            Toast.makeText(this, "Enter valid year of birth", Toast.LENGTH_SHORT).show()
            return
        }

        if (yob.toInt() < 1920) {
            showToast("Year of birth should be more than 1920")
            return
        }

//        if (binding.verificationIdSpinner.selectedItem.toString() != "Other" && binding.verificationIdEditTxt.length() != lengthFilter!!.max) {
//            Toast.makeText(this, "Enter valid ID#", Toast.LENGTH_SHORT)
//                .show()
//            return
//        }

        if (selectedAddress == "") {
            Toast.makeText(
                this,
                "Select address to continue",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (binding.mobileNoEditTxt.text?.length != 10) {
            Toast.makeText(
                this,
                "Enter a valid mobile no.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val mNoFirstDigit = binding.mobileNoEditTxt.text.toString()[0]

        if ((mNoFirstDigit != '6') && (mNoFirstDigit != '7') && (mNoFirstDigit != '8') && (mNoFirstDigit != '9')) {
            Toast.makeText(
                this,
                "Mobile no. should start with 6,7,8,9",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val fatherName = binding.fatherHusbandNameEditTxt.text.toString().trim { it <= ' ' }

        if (!Common.containOnlyLetters(fatherName)) {
            Toast.makeText(
                this,
                "Father/Husband name should only contain letters",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val tokenNo = binding.tokenNoEditTxt.text.toString().trim()

        if (tokenNo.isBlank()) {
            Toast.makeText(
                this,
                "Enter token no. to continue",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (tokenNo.length > 3) {
            showToast("Token no. cannot be more than 3 digits")
            return
        }

        val emgNo = binding.emergencyNoEditTxt.text.toString().trim()

        if (emgNo.length != 10) {
            Toast.makeText(
                this,
                "Enter a valid emergency mobile no.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val emgNoFirstDigit = emgNo[0]

        if ((emgNoFirstDigit != '6') && (emgNoFirstDigit != '7') && (emgNoFirstDigit != '8') && (emgNoFirstDigit != '9')) {
            Toast.makeText(
                this,
                "Emergency mobile no. should start with 6,7,8,9",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!intent.hasExtra("Other") && !isImageCropped) {
            openImageCropper()
            Toast.makeText(
                this,
                "Crop image at least one time",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val year = binding.yearOfBirthEditTxt.text.toString().toInt()
        val calendar = Calendar.getInstance()
        val currentYear = calendar[Calendar.YEAR]
        val minYear = 1920

        if (year > currentYear || year < minYear) {
            Toast.makeText(
                this,
                "Enter valid year of birth",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
//            if (!intent.hasExtra("Other")) {
//                val exists = cardsViewModel.isIncompleteCardExists(binding.verificationIdEditTxt.text.toString().trim())
//                if (exists) {
//                    showToast(VERIFICATION_ID_ERROR_TOAST)
//                    return@launch
//                }
//            }

            if (selectedImageOutputUri.contains("storage.googleapis.com")) {
                submitCardFinal(selectedImageOutputUri)
            } else {
                uploadImage(selectedImageOutputUri)
//                compressImage()
            }
        }
    }

//    private fun compressImage() {
//        Common.showLoading(this)
//
//        val file = File(selectedImageOutputUri)
//        ImageCompressor.compressImage(
//            file,
//            System.currentTimeMillis().toString() + ".png",
//            object : OnCompressionListener {
//                override fun onCompressionComplete(file: File) {
//                    Common.closeLoading()
//                    uploadImage(file.path)
//                }
//
//                override fun onCompressionFailed(error: String) {
//                    Common.closeLoading()
//                    uploadImage(selectedImageOutputUri)
//                }
//            })
//    }

    private fun shouldSaveInLocal() {
        val mobileNo = binding.mobileNoEditTxt.text.toString()
        val emergencyNo = binding.emergencyNoEditTxt.text.toString()
        val fullName = binding.fullNameEditTxt.text.toString().trim { it <= ' ' }
        val fatherName = binding.fatherHusbandNameEditTxt.text.toString().trim { it <= ' ' }
        val tokenNo = binding.tokenNoEditTxt.text.toString().trim { it <= ' ' }
        val yob = binding.yearOfBirthEditTxt.text.toString().trim()

        val isValidMobile = mobileNo.length == 10 && "6789".contains(mobileNo[0].toString())
        val isValidEmergencyNo =
            emergencyNo.isEmpty() || (emergencyNo.length == 10 && "6789".contains(
                emergencyNo[0].toString()
            ))

        if (pickedImageUri == "" && croppedImageUri == "") {
            showToast("Select image to continue")
            return
        }

        if (selectedImageOutputUri == "") {
            showToast("Select image to continue")
            return
        }

        if (selectedAddress == "") {
            showToast("Select address to continue")
            return
        }

        if (!isValidMobile) {
            showToast("Enter a valid mobile no.")
            return
        }

        if (!Common.containOnlyLetters(fatherName)) {
            showToast("Father/Husband name should only contain letters")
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

        if ((emergencyNo != "") && !isValidEmergencyNo) {
            showToast("Enter a valid emergency mobile no.")
            return
        }

        if (fatherName.length < 3) {
            showToast("Father/Husband name should be more than 3 characters")
            return
        }

        if (fullName != "" && fullName.length < 3) {
            showToast("Name should be more than 3 characters")
            return
        }

        if (yob.toInt() < 1920) {
            showToast("Year of birth should be more than 1920")
            return
        }

        Common.showLoading(this)
        saveCardDetails()
    }

    private fun saveCardDetails() {
        try {
            val idProof = CardIdProof(
                type = binding.verificationIdSpinner.selectedItem.toString().lowercase(
                    Locale.getDefault()
                ),
                value = binding.verificationIdEditTxt.text.toString()
            )

//            val card = Card(
//                s_no = binding.tokenNoEditTxt.text.toString(),
//                image = selectedImageOutputUri,
//                name = binding.fullNameEditTxt.text.toString(),
//                gender = if (binding.radioFemale.isChecked) "Female" else if (binding.radioOther.isChecked) "Other" else "Male",
//                id_proof = idProof,
//                state = stateId,
//                district = districtId,
//                tehsil = tehsilId,
//                area = areaId,
//                status = "INCOMPLETE",
//                address = selectedAddress,
//                janpad = janpad,
//                phone = binding.mobileNoEditTxt.text.toString(),
//                father_husband_name = binding.fatherHusbandNameEditTxt.text.toString(),
//                blood_group = binding.bloodGroupEditTxt.text.toString(),
//                emergency_contact = binding.emergencyNoEditTxt.text.toString(),
//                birth_year = binding.yearOfBirthEditTxt.text.toString(),
//                villOrCity = villOrCity,
//                created_at = currentCard.created_at,
//                issue_date = Common.getCurrentDate(),
//                __v = 0,
////                created_by = "",
//                created_by_uid = "",
//                discard_reason = "",
//                _id = "",
//                expiry = "",
//                expiry_years = 0,
//                expiry_date = 0,
//                unique_number = ""
//            )

//            cardsViewModel.updateIncompleteCard(card)

            Paper.book().write(
                getString(R.string.tokenNo),
                (binding.tokenNoEditTxt.text.toString().toInt() + 1).toString()
            )

            Toast.makeText(this, "Card saved successfully", Toast.LENGTH_SHORT).show()
            Common.closeLoading()
            finishActAfterSave()
        } catch (e: JSONException) {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT).show()
            Common.closeLoading()
            e.printStackTrace()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK) {
            binding.pickImageTxtBtn.visibility = View.VISIBLE
            isNewPhoto = true
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
            val uri = data!!.data
            pickiT!!.getPath(uri, Build.VERSION.SDK_INT)
        } else if (requestCode == IMAGE_WHAT_PICK_CODE && resultCode == 400) {
            binding.pickImageTxtBtn.visibility = View.VISIBLE
            isNewPhoto = true
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
            val uri = Uri.parse(data!!.getStringExtra("path"))
            pickiT!!.getPath(uri, Build.VERSION.SDK_INT)
        } else if (requestCode == UCrop.REQUEST_CROP && resultCode == RESULT_OK) {
            isNewPhoto = false
            val resultUri = UCrop.getOutput((data)!!)
            binding.cropBtn.visibility = View.VISIBLE
            binding.pickImageCenterBtn.visibility = View.GONE
            pickiT!!.getPath(resultUri, Build.VERSION.SDK_INT)
        } else {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetData() {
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
            cardsViewModel.deleteIncompleteCard(currentCard)
        }

        noBtn.setOnClickListener {
            dialog.dismiss()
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

    private fun locationSetDialogShow() {
        val locationSetDialog: LocationSetDialog = if (janpad != "") {
            LocationSetDialog(
                this@EditCard,
                this@EditCard,
                if ((selectedAddress == "")) "" else "$selectedAddress, $villOrCity, $janpad"
            )
        } else {
            LocationSetDialog(
                this@EditCard,
                this@EditCard,
                if ((selectedAddress == "")) "" else "$selectedAddress, $villOrCity, -1"
            )
        }
        locationSetDialog.setOnDismissListener {
            if (locationSetDialog.isSubmitClicked) {
                villOrCity = locationSetDialog.villOrCity
                stateId = locationSetDialog.state
                districtId = locationSetDialog.district
                tehsilId = locationSetDialog.tehsil
                janpad = locationSetDialog.janpad

                if (locationSetDialog.gram != "") {
                    areaId = locationSetDialog.gram
                    binding.addressEditTxt.setText(locationSetDialog.gram + ", " + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state)
                    selectedAddress =
                        locationSetDialog.gram + ", " + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state
                } else {
                    if ((locationSetDialog.city == "")) {
                        areaId = locationSetDialog.tehsil
                        binding.addressEditTxt.setText(locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state)
                    } else {
                        areaId = locationSetDialog.city
                        binding.addressEditTxt.setText(locationSetDialog.city + ", " + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state)
                    }
                    selectedAddress =
                        locationSetDialog.city + ", " + locationSetDialog.tehsil + ", " + locationSetDialog.district + ", " + locationSetDialog.state
                }
            }
        }
        locationSetDialog.show()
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
            if (isNewPhoto) {
                selectedImageOutputUri = path
                pickedImageUri = path
            } else {
                croppedImageUri = path
            }
            Glide.with(this).load(path).into(binding.imageView)
            //            runTextRecognition(Uri.fromFile(file));
        } else {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun PickiTonMultipleCompleteListener(
        paths: ArrayList<String>,
        wasSuccessful: Boolean,
        Reason: String,
    ) {
    }
}