package com.aarogyam7r.test.recyclerview.viewholders

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.SearchCard
import com.aarogyam7r.test.helpers.Common
import com.aarogyam7r.test.interfaces.CardsAdapterListener
import com.aarogyam7r.test.models.cards.Card
import com.aarogyam7r.test.models.cards.tl_mode.CardCreatedByDetails
import com.aarogyam7r.test.utils.Constants
import com.aarogyam7r.test.utils.Logger
import com.aarogyam7r.test.utils.formatMillisToDayTime
import com.aarogyam7r.test.utils.gone
import com.aarogyam7r.test.utils.loadImage
import com.aarogyam7r.test.utils.setCombinedTextWithBold
import com.aarogyam7r.test.utils.visible
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.util.regex.Pattern
import kotlin.math.min

class CardViewHolder(
    itemView: View,
    private val cardsListener: CardsAdapterListener?,
) : RecyclerView.ViewHolder(itemView) {

    //text views
    private val tvDiscardReason: TextView? = itemView.findViewById(R.id.tvDiscardReason)
    private val textStatus: TextView? = itemView.findViewById(R.id.text_status)
    private val tvCreatedAtTime: TextView? = itemView.findViewById(R.id.tvCreatedAtTime)
    private val tvMemberPrimaryDetails: TextView? = itemView.findViewById(R.id.tvMemberPrimaryDetails)
    private val tvMember1Details: TextView? = itemView.findViewById(R.id.tvMember1Details)
    private val tvMember2Details: TextView? = itemView.findViewById(R.id.tvMember2Details)
    private val tvMember3Details: TextView? = itemView.findViewById(R.id.tvMember3Details)
    private val tvMember4Details: TextView? = itemView.findViewById(R.id.tvMember4Details)
    private val tvPlan: TextView? = itemView.findViewById(R.id.tvPlan)
    private val tvCoinsUsed: TextView? = itemView.findViewById(R.id.tvCoinsUsed)
    private val tvCollectedAmount: TextView? = itemView.findViewById(R.id.tvCollectedAmount)
    private val tvBakayaDue: TextView? = itemView.findViewById(R.id.tvBakayaDue)
    private val tvCounter: TextView? = itemView.findViewById(R.id.tv_counter)
    private val textName: TextView? = itemView.findViewById(R.id.text_name)
    private val textFname: TextView? = itemView.findViewById(R.id.text_fname)
    private val textYob: TextView? = itemView.findViewById(R.id.text_yob)
    private val textGender: TextView? = itemView.findViewById(R.id.text_gender)
    private val textMno: TextView? = itemView.findViewById(R.id.text_mno)
    private val textMnoUnmasked: TextView? = itemView.findViewById(R.id.text_mno_unmasked)
    private val textEngnoUnmasked: TextView? = itemView.findViewById(R.id.text_emgno_unmasked)
    private val textEmgno: TextView? = itemView.findViewById(R.id.text_emgno)
    private val textAddress: TextView? = itemView.findViewById(R.id.text_address)
    private val tvVerificationId: TextView? = itemView.findViewById(R.id.tvVerificationId)
    private val tvCreatedOnDay: TextView? = itemView.findViewById(R.id.tvCreatedOnDay)
    private val tvCreatedBy: TextView? = itemView.findViewById(R.id.tvCreatedBy)

    //linear layouts
    private val llSubmitted: LinearLayout? = itemView.findViewById(R.id.llSubmitted)
    private val llFamilyCardDetails: LinearLayout? = itemView.findViewById(R.id.llFamilyCardDetails)
    private val llSingleCardDetails: LinearLayout? = itemView.findViewById(R.id.llSingleCardDetails)
    private val lvEmgno: LinearLayout? = itemView.findViewById(R.id.lv_emgno)

    //buttons
    private val btnDeliverd: TextView? = itemView.findViewById(R.id.btnDeliverd)
    private val btnOtherDelivered: TextView? = itemView.findViewById(R.id.btnOtherDelivered)
    private val btnSearchLinkedCards: TextView? = itemView.findViewById(R.id.btnSearchLinkedCards)
    private val btnReceived: TextView? = itemView.findViewById(R.id.btnReceived)
    private val editBtn: TextView? = itemView.findViewById(R.id.editBtn)
    private val btnEdit: MaterialButton? = itemView.findViewById(R.id.btnEdit)

    //image views
    private val imgMain: ImageView? = itemView.findViewById(R.id.img_main)
    private val imgOriginal: ImageView? = itemView.findViewById(R.id.img_original)

    //card views
    private val mainCardView: CardView? = itemView.findViewById(R.id.mainCardView)

    fun bindData(data: Card) {
        val searchQuery = SearchCard.currentSearchQuery

        if (searchQuery.isNotBlank()) {
            if (SearchCard.isSearchingLinkedCards()) {
                btnSearchLinkedCards?.visibility = View.GONE
            } else {
                btnSearchLinkedCards?.visibility = View.VISIBLE

                btnSearchLinkedCards?.setOnClickListener {
                    cardsListener?.searchLinkedCards(data.phone)
                }
            }
        } else {
            btnSearchLinkedCards?.visibility = View.GONE
        }

        when (data.status) {
            Constants.CARD_STATUS_SUBMITTED -> {
                tvDiscardReason?.visibility = View.GONE
                btnOtherDelivered?.visibility = View.GONE
                textStatus?.visibility = View.VISIBLE
            }

            else -> {
                llSubmitted?.visibility = View.GONE
                tvDiscardReason?.visibility = View.GONE
                btnOtherDelivered?.visibility = View.GONE
                textStatus?.visibility = View.VISIBLE
            }
        }

        if (data.status == Constants.CARD_STATUS_INCOMPLETE) {
            if (data.created_at != 0L) {
                val createdAtTime = Common.get24hTimeFromMillis(data.created_at)
                tvCreatedAtTime?.visibility = View.VISIBLE
                tvCreatedAtTime?.text = createdAtTime
            } else {
                tvCreatedAtTime?.visibility = View.GONE
            }
        } else {
            tvCreatedAtTime?.visibility = View.GONE
        }

        if (data.status == Constants.CARD_STATUS_DISCARDED) {
            tvDiscardReason?.visibility = View.VISIBLE
            btnOtherDelivered?.visibility = View.GONE
            tvDiscardReason?.text = String.format(
                "(%s)",
                data.discard_reason
            )
        } else if (data.status == Constants.CARD_STATUS_UNDELIVERED) {
            tvDiscardReason?.visibility = View.GONE
            btnOtherDelivered?.visibility = View.VISIBLE
        }

        if (data.card_type == "Family") {
            llFamilyCardDetails?.visibility = View.VISIBLE
            llSingleCardDetails?.visibility = View.GONE
        } else {
            llFamilyCardDetails?.visibility = View.GONE
            llSingleCardDetails?.visibility = View.VISIBLE
        }

        val familyMembersDetailsFormat = "%s %s/%s"

        if (data.card_type == Constants.CARD_TYPE_FAMILY) {
            tvMemberPrimaryDetails?.text = String.format(
                familyMembersDetailsFormat,
                data.name,
                if (data.gender.isNotBlank()) data.gender.first().uppercase() else "NA",
                if (data.birth_year.isNotBlank()) Common.calculateAge(data.birth_year.toInt()) else 0
            )
        }

        data.family_members?.let {
            for (i in it.indices) {
                val member = it[i]
                when (i) {
                    0 -> tvMember1Details?.text = String.format(
                        familyMembersDetailsFormat,
                        member.name,
                        member.gender.first().uppercase(),
                        Common.calculateAge(member.birth_year.toInt())
                    )

                    1 -> tvMember2Details?.text = String.format(
                        familyMembersDetailsFormat,
                        member.name,
                        member.gender.first().uppercase(),
                        Common.calculateAge(member.birth_year.toInt())
                    )

                    2 -> tvMember3Details?.text = String.format(
                        familyMembersDetailsFormat,
                        member.name,
                        member.gender.first().uppercase(),
                        Common.calculateAge(member.birth_year.toInt())
                    )

                    3 -> tvMember4Details?.text = String.format(
                        familyMembersDetailsFormat,
                        member.name,
                        member.gender.first().uppercase(),
                        Common.calculateAge(member.birth_year.toInt())
                    )
                }
            }
        }

        val idProof = data.id_proof
        tvVerificationId?.text = String.format("%s (%s)", idProof?.value, idProof?.type)

        val createdByMap = data.created_by as? Map<*, *>
        if (createdByMap != null) {
            tvCreatedBy?.text = createdByMap["name"].toString()
        } else {
            tvCreatedBy?.visibility = View.GONE
        }

        tvCreatedOnDay?.text = data.created_at.formatMillisToDayTime()

        tvPlan?.text = String.format("%s %s", data.card_type, data.plan_validity?.value.toString() + " " + data.plan_validity?.type)
        tvCoinsUsed?.text = data.total_price_after_discount.toString()
        tvCollectedAmount?.text = String.format(
            "Collected: %s" + Constants.CURRENCY_SYMBOL,
            data.received_amount.toString()
        )
        tvBakayaDue?.setCombinedTextWithBold("Bakaya/Due: ", Constants.CURRENCY_SYMBOL + data.remaining_amount.toString())

        val updatedStatus = if (data.status == Constants.CARD_STATUS_SUBMITTED) {
            if (data.status_history.isNullOrEmpty()) {
                data.status
            } else {
                data.status_history.last().updated_status
            }
        } else if (data.status == Constants.CARD_STATUS_DELIVERED) {
            Constants.CARD_STATUS_ACTIVATED
        } else {
            data.status
        }

//        textStatus.text = String.format("Status: %s", updatedStatus)
        textStatus?.setCombinedTextWithBold("Status: ", updatedStatus)

        llSubmitted?.visibility = View.VISIBLE

        when (updatedStatus) {
            Constants.CARD_STATUS_RECEIVED -> {
                btnDeliverd?.visible()
                btnReceived?.gone()
            }
            Constants.CARD_STATUS_PRINTED -> {
                btnDeliverd?.gone()
                btnReceived?.visible()
            }
            else -> {
                llSubmitted?.visibility = View.GONE
            }
        }

        imgMain?.loadImage(data.image)
        imgOriginal?.loadImage(data.uncropped_adhar_image)

        val trimmedString: String =
            data.s_no.replace("^0+".toRegex(), "")
        tvCounter?.text = trimmedString

        textName?.text = data.name
        textFname?.text = data.father_husband_name
        val inputText: String = data.birth_year
        val numberPattern = Pattern.compile("\\d+")
        val numberMatcher = numberPattern.matcher(inputText)
        val containsOnlyNumbers = numberMatcher.matches()
        val yobAndYears: String = if (containsOnlyNumbers) {
            data.birth_year + " / " + Common.calculateAge(
                data.birth_year.toInt()
            ) + " Years"
        } else {
            data.birth_year
        }
        textYob?.text = yobAndYears
        textGender?.text = data.gender

//        val originalNum: String = data.phone
//        val startIndex = 3
//        val endIndex = 7
//        val replacementText = "XXXX"
//
//        val spannableString = SpannableString(originalNum)
//        spannableString.setSpan(
//            ForegroundColorSpan(Color.TRANSPARENT),
//            startIndex,
//            endIndex,
//            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
//        )
//
//        val modifiedTextBuilder = StringBuilder(spannableString)
//        modifiedTextBuilder.replace(startIndex, endIndex, replacementText)
//        val modifiedText = modifiedTextBuilder.toString()
//
//        textMno?.text = modifiedText

        val originalNum: String = data.phone
        val startIndex = 3
        val endIndex = 7
        val replacementText = "XXXX"

        val safeEnd = min(endIndex, originalNum.length)
        val modifiedText = StringBuilder(originalNum).apply {
            if (length > startIndex) {
                replace(startIndex, safeEnd, replacementText)
            }
        }.toString()

        textMno?.text = modifiedText
        textMnoUnmasked?.text = originalNum

        textAddress?.text = data.address

//                tvStatus.text = data.status

        if (data.emergency_contact != "" && data.emergency_contact != "null") {
            lvEmgno?.visibility = View.VISIBLE

//            val emerNum: String = data.emergency_contact
//
//            val emerSpan = SpannableString(emerNum)
//            spannableString.setSpan(
//                ForegroundColorSpan(Color.TRANSPARENT),
//                startIndex,
//                endIndex,
//                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
//            )
//
//            val emerBuilder = StringBuilder(emerSpan)
//            emerBuilder.replace(startIndex, endIndex, replacementText)
//            val emerFinalTxt = emerBuilder.toString()
//
//            textEmgno?.text = emerFinalTxt

            val emerNum: String = data.emergency_contact
            val startIndex = 3
            val endIndex = 7
            val replacementText = "XXXX"

            val safeEnd = min(endIndex, emerNum.length)
            val emerFinalTxt = StringBuilder(emerNum).apply {
                if (length > startIndex) {
                    replace(startIndex, safeEnd, replacementText)
                }
            }.toString()

            textEmgno?.text = emerFinalTxt
            textEngnoUnmasked?.text = emerNum
        } else {
            lvEmgno?.visibility = View.INVISIBLE
        }

        btnOtherDelivered?.setOnClickListener {
            cardsListener?.updateCardStatus(data, Constants.CARD_STATUS_DELIVERED)
        }

        btnDeliverd?.setOnClickListener {
            cardsListener?.updateCardStatus(data, Constants.CARD_STATUS_DELIVERED)
        }

//        btnUndeliverd.setOnClickListener {
//            cardsListener?.updateCardStatus(data, Constants.CARD_STATUS_UNDELIVERED)
//        }

        btnReceived?.setOnClickListener {
            cardsListener?.updateCardStatus(data, Constants.CARD_STATUS_RECEIVED)
        }

        textMno?.setOnClickListener {
            Common.callNumber(textMno.context, originalNum)
        }

        textEmgno?.setOnClickListener {
            Common.callNumber(
                textEmgno.context,
                data.emergency_contact
            )
        }

        mainCardView?.setOnLongClickListener {
            Common.copyMobileNumber(mainCardView.context, originalNum)
            true
        }

        mainCardView?.setOnClickListener {
            cardsListener?.onEditCard(data)
        }

        editBtn?.setOnClickListener {
            cardsListener?.onEditCard(data)
        }

        btnEdit?.setOnClickListener {
            cardsListener?.onEditCard(data)
        }
    }
}