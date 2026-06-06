package com.aarogyam7r.test.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.aarogyam7r.test.R
import com.aarogyam7r.test.adapters.cards.CardsListAdapter
import com.aarogyam7r.test.databinding.ActivitySearchCardBinding
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.CardsData
import com.aarogyam7r.test.models.cards.CardsDataList
import com.aarogyam7r.test.repository.ApiResponse
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.editDiscardedCard
import com.aarogyam7r.test.utils.editIncompleteCard
import com.aarogyam7r.test.utils.getCopiedText
import com.aarogyam7r.test.utils.showToast
import com.aarogyam7r.test.viewmodels.CardsViewModel
import com.shashank.sony.fancytoastlib.FancyToast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import java.util.Locale

@AndroidEntryPoint
class SearchCard : BaseActivity() {
    private lateinit var binding: ActivitySearchCardBinding
    var query: String = ""
    private var isEditCardScreen: Boolean = false
    private var searchDigits: Int = 0

    private lateinit var cardsListAdapter: CardsListAdapter
    private val cardsViewModel: CardsViewModel by viewModels()

    override fun onResume() {
        super.onResume()
        if (isEditCardScreen) {
            Common.showLoading(this@SearchCard)
            getAllCards()
            isEditCardScreen = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        currentSearchQuery = ""
    }

    private fun getMyDrawable(id: Int): Drawable? {
        return ResourcesCompat.getDrawable(resources, id, theme)
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyPaddingForSystemViews()

        setObservers()
        setAdapter()

        nothingVisible()

        binding.cardSearchLayout.contentDescription = "Paste"
        binding.cardSearchLayout.endIconDrawable =
            getDrawable(R.drawable.baseline_content_paste_24)

        binding.searchEditTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
            }

            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {
                if (binding.searchEditTxt.text.toString() == "") {
                    nothingVisible()
                    binding.cardSearchLayout.endIconDrawable =
                        getMyDrawable(R.drawable.baseline_content_paste_24)
                    binding.cardSearchLayout.contentDescription = "Paste"
                } else {
                    binding.cardSearchLayout.endIconDrawable =
                        getMyDrawable(R.drawable.baseline_cancel_24)
                    binding.cardSearchLayout.contentDescription = "Clear"
                }
            }

            override fun afterTextChanged(editable: Editable) {
            }
        })

        binding.searchByQrBtn.setOnClickListener {
            openBarcodeScanner()
        }

        binding.cardSearchLayout.setEndIconOnClickListener {
            if (binding.cardSearchLayout.contentDescription.toString() == "Paste") {
                val text = getCopiedText()
                if (text.isNotBlank()) {
                    binding.searchEditTxt.setText(getCopiedText())
                    binding.searchBtn.performClick()
                }
            } else {
                binding.searchEditTxt.setText("")
            }
        }

        binding.searchEditTxt.setOnEditorActionListener { _: TextView?, _: Int, _: KeyEvent? ->
            initSearch()
            true
        }

        binding.searchBtn.setOnClickListener { initSearch() }

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.refreshLayout.setOnRefreshListener {
            getAllCards()
            binding.refreshLayout.isRefreshing = false
        }

        val query = intent.getStringExtra("Query")
        binding.searchEditTxt.setText(query)
        binding.searchBtn.performClick()
    }

    private fun openBarcodeScanner() {
        finish()
    }

    private fun initSearch() {
        if (binding.searchEditTxt.text.toString().trim { it <= ' ' } != "") {
            searchDigits = binding.searchEditTxt.text!!.length
            query = binding.searchEditTxt.text.toString().trim { it <= ' ' }
            currentSearchQuery = query
            loadingVisible()
            getAllCards()
        }
        Common.hideKeyboardFrom(this, binding.searchEditTxt)
    }

    private fun getAllCards() {
        cardsViewModel.getAllCards()
    }

    private fun setObservers() {
        cardsViewModel.allCardsData.observe(this) {
            when (it) {
                is ApiResponse.Error -> {
                    showToast(it.errorMessage)
                }

                is ApiResponse.Loading -> {
                    loadingVisible()
                }

                is ApiResponse.Success -> {
                    it.data?.let { it1 -> searchFromAllCards(it1) }
                }
            }
        }

        cardsViewModel.cardStatusUpdateData.observe(this) {
            when (it) {
                is ApiResponse.Error -> {
                    Common.closeLoading()
                    showToast(it.errorMessage)
                }

                is ApiResponse.Loading -> {
                    Common.showLoading(this)
                }

                is ApiResponse.Success -> {
                    Common.closeLoading()
                    it.data?.let { data ->
                        if (data.status == Constants.STATUS_SUCCESS) {
                            if (data.data.status == Constants.CARD_STATUS_DELIVERED) {
                                showToast(getString(R.string.card_activated), FancyToast.SUCCESS)
                            } else {
                                showToast(data.message, FancyToast.SUCCESS)
                            }
                            getAllCards()
                        } else {
                            showToast(data.message, FancyToast.ERROR)
                        }
                    }
                }
            }
        }
    }

    private fun searchFromAllCards(dataList: CardsDataList) {
        CoroutineScope(Dispatchers.Default).launch {
            val cardsDataList = dataList.data
            val cardsToRemove = ArrayList<Int>()

            for (i in cardsDataList.indices) {
                val cardsData = cardsDataList[i]

                if (cardsData.data.isEmpty()) {
                    cardsToRemove.add(i)
                    continue
                }

                val filteredCards = mutableListOf<Card>()

                for (card in cardsData.data) {
                    val uid = card.unique_number

                    if (searchDigits <= 3) {
                        if (Common.containsOnlyNumbers(query)) {
                            if ((card.s_no).lowercase() != query) {
                                continue
                            }
                        } else {
                            if (!(card.name + " " + card.s_no).lowercase(Locale.getDefault())
                                    .contains(query.lowercase(Locale.getDefault()))
                            ) {
                                continue
                            }
                        }
                    } else {
                        if (!(uid + " " + card.name + " " + card.phone + " " + card.s_no).lowercase(Locale.getDefault())
                                .contains(query.lowercase(Locale.getDefault()))
                        ) {
                            continue
                        }
                    }

                    filteredCards.add(card)
                }

                if (filteredCards.isNotEmpty()) {
                    cardsDataList[i] = cardsData.copy(data = filteredCards, count = filteredCards.size)
                } else {
                    cardsToRemove.add(i)
                }
            }

            for (i in cardsToRemove.sortedDescending()) {
                cardsDataList.removeAt(i)
            }

            for (data in cardsDataList) {
                val cards = data.data
                data.data = cards.sortedByDescending { it.status != Constants.CARD_STATUS_DELIVERED }
            }

            withContext(Dispatchers.Main) {
                setCardsData(cardsDataList)
            }
        }
    }

    private fun setCardsData(dataList: ArrayList<CardsData>) {
        if (dataList.isEmpty()) {
            noDataVisible()
            return
        }

        cardsListAdapter.setData(dataList)
        mainLayoutVisible()
    }

    private fun updateCardStatus(cardId: String, newStatus: String) {
        cardsViewModel.updateCardStatus(cardId, newStatus)
    }

    private fun setAdapter() {
        cardsListAdapter = CardsListAdapter(this)
        cardsListAdapter.setCardsListener(object : CardsAdapterListener {
            override fun onEditCard(card: Card) {
                when (card.status) {
                    Constants.CARD_STATUS_INCOMPLETE -> {
                        editIncompleteCard(card)
                    }

                    Constants.CARD_STATUS_DISCARDED -> {
                        editDiscardedCard(card)
                    }
                }
            }

            override fun updateCardStatus(card: Card, newStatus: String) {
                updateCardStatus(card._id, newStatus)
            }

            override fun searchLinkedCards(query: String) {
                binding.searchEditTxt.setText(query)
                binding.searchBtn.performClick()
            }
        })

        binding.cardsRecyclerView.apply {
            adapter = cardsListAdapter
            layoutManager = LinearLayoutManager(this@SearchCard)
        }
    }

    private fun loadingVisible() {
        binding.progressBar.visibility = View.VISIBLE
        binding.cardsRecyclerView.visibility = View.GONE
        binding.noDataFoundLayout.visibility = View.GONE
    }

    private fun nothingVisible() {
        binding.progressBar.visibility = View.GONE
        binding.cardsRecyclerView.visibility = View.GONE
        binding.noDataFoundLayout.visibility = View.GONE
    }

    private fun mainLayoutVisible() {
        binding.progressBar.visibility = View.GONE
        binding.cardsRecyclerView.visibility = View.VISIBLE
        binding.noDataFoundLayout.visibility = View.GONE
    }

    private fun noDataVisible() {
        binding.progressBar.visibility = View.GONE
        binding.cardsRecyclerView.visibility = View.GONE
        binding.noDataFoundLayout.visibility = View.VISIBLE
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_QR_SCAN) {
            if (resultCode == 123) {
                if (data!!.hasExtra("SCAN_RESULT")) {
                    val result = data.getStringExtra("SCAN_RESULT")
                    binding.searchEditTxt.setText(result)
                    binding.searchBtn.performClick()
                }
            }
        }
    }

    companion object {
        var currentSearchQuery = ""

        fun isSearchingLinkedCards(): Boolean {
            return currentSearchQuery.isNotBlank() && currentSearchQuery.length == 10 && Common.containsOnlyNumbers(currentSearchQuery)
        }

        private const val REQUEST_CODE_QR_SCAN = 101

        fun getAllDates(jsonArray: JSONArray): ArrayList<String> {
            val dates = ArrayList<String>()
            try {
                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)
                    if (!dates.contains(jsonObject.getString("date"))) {
                        dates.add(jsonObject.getString("date"))
                    }
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return dates
        }

        fun getCardsDataFromDate(jsonArray: JSONArray, date: String): JSONArray {
            val output = JSONArray()
            try {
                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)
                    if (jsonObject.getString("date") == date) {
                        output.put(jsonObject)
                    }
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            }
            return output
        }
    }
}