package com.aarogyam7r.test.utils

object Constants {

    //api
    const val BASE_URL = "https://new-repo-upwork.onrender.com"
    const val SERVER_FILE_PREFIX = "storage.googleapis.com"

    //error msg
    const val ERROR_MSG = "Something went wrong!"

    //card status
    const val CARD_STATUS_INCOMPLETE = "INCOMPLETE"
    const val CARD_STATUS_SUBMITTED = "SUBMITTED"
    const val CARD_STATUS_DELIVERED = "DELIVERED"
    const val CARD_STATUS_ACTIVATED = "ACTIVATED"
    const val CARD_STATUS_UNDELIVERED = "UNDELIVERED"
    const val CARD_STATUS_DISCARDED = "DISCARDED"
    const val CARD_STATUS_OTHERS = "OTHERS"
    const val CARD_STATUS_PRINTED = "PRINTED"
    const val CARD_STATUS_RECEIVED = "RECEIVED"

    //api status
    const val STATUS_SUCCESS = "success"
    const val STATUS_FAILED = "failed"

    //card types
    const val CARD_TYPE_FAMILY = "Family"
    const val CARD_TYPE_SINGLE = "Single"

    //card plans
    const val SINGLE_CARD_ONE_YEAR_PLAN_PRICE = 99
    const val SINGLE_CARD_TWO_YEAR_PLAN_PRICE = 149

    const val FAMILY_CARD_ONE_YEAR_PLAN_PRICE = 299
    const val FAMILY_CARD_TWO_YEAR_PLAN_PRICE = 499

    const val SINGLE_CARD_MINIMUM_RECEIVE_AMOUNT = 10
    const val FAMILY_CARD_MINIMUM_RECEIVE_AMOUNT = 50

    const val PWD_DISCOUNT_PRICE_PERCENTAGE = 30
    const val CURRENCY_SYMBOL = "₹"

    const val CONVENIENCE_FEE = 1
//    const val FULL_PAID_DISCOUNT_PERCENTAGE = 10

    //intent keys
    const val INTENT_KEY_MODE_EDITING = "KeyModeEditing"
    const val INTENT_KEY_EDITING_INCOMPLETE_CARD = "EditingIncompleteCard"
    const val INTENT_KEY_EDITING_DISCARDED_CARD = "EditingDiscardedCard"
    const val INTENT_KEY_EDITING_SUBMITTED_CARD = "EditingDiscardedCard"
    const val INTENT_KEY_REASON = "Reason"
    const val INTENT_KEY_LAUNCH_PHOTO_PICKER = "LaunchPhotoPicker"

    //view types
    const val VIEW_TYPE_NO_DATA_FOUND = "no_data_found"
    const val VIEW_TYPE_NO_MORE_DATA = "no_more_cards"

    //state
    const val STATE_MP = "MP"
    const val STATE_MP_ID = "63c681806072b29c2133326e"

    //validity types
    const val VALIDITY_TYPE_YEAR = "Yr"

    //app update link
    const val APP_UPDATE_LINK = "https://7rogyam.com/download"
    const val FACEBOOK_LINK = "https://www.facebook.com/7Rogyam"
    const val INSTAGRAM_LINK = "https://www.instagram.com/7Rogyam"
    const val TWITTER_LINK = "https://x.com/7Rogyam"
}