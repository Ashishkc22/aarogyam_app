package com.aarogyam7r.test.utils

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity.CLIPBOARD_SERVICE
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.aarogyam7r.test.R
import com.aarogyam7r.test.activities.AddCard
import com.aarogyam7r.test.helpers.UserDetails
import com.aarogyam7r.test.models.cards.Card
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.signature.ObjectKey
import com.google.android.material.textfield.TextInputLayout
import com.shashank.sony.fancytoastlib.FancyToast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Context.getDrawableFromId(id: Int): Drawable? {
    return ContextCompat.getDrawable(this, id)
}

fun Context.getColorFromId(id: Int): Int {
    return ContextCompat.getColor(this, id)
}

fun Resources.getColorFromId(id: Int): Int {
    return ResourcesCompat.getColor(this, id, this.newTheme())
}

fun Context.showToast(text: String?, toastType: Int = FancyToast.ERROR) {
    FancyToast.makeText(this, text, FancyToast.LENGTH_SHORT, toastType, false).show()
}

fun Context.showLongToast(text: String, toastType: Int = FancyToast.ERROR) {
    FancyToast.makeText(this, text, FancyToast.LENGTH_SHORT, toastType, false).show()
}

fun Context.showErrorToast() {
    FancyToast.makeText(this, Constants.ERROR_MSG, FancyToast.LENGTH_SHORT, FancyToast.ERROR, false).show()
}

fun EditText.showKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
}

fun EditText.hideKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(windowToken, 0)
}

fun capitalizeWords(input: String): String {
    val output = StringBuilder()
    var capitalizeNext = true

    for (c in input) {
        if (Character.isWhitespace(c)) {
            capitalizeNext = true
            output.append(c)  // Append whitespace as is
        } else if (capitalizeNext) {
            output.append(c.uppercaseChar())  // Capitalize and append
            capitalizeNext = false
        } else {
            output.append(c)  // Append as is
        }
    }

    return output.toString()
}

fun Context.getCopiedText(): String {
    val clipboard: ClipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager

    if (clipboard.hasPrimaryClip() && clipboard.primaryClipDescription!!.hasMimeType("text/plain")) {
        val pasteData: CharSequence = clipboard.primaryClip!!.getItemAt(0).text
        return pasteData.toString()
    }

    return ""
}

fun View.gone() {
    visibility = View.GONE
}

fun View.visible() {
    visibility = View.VISIBLE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun EditText.clearText() {
    setText("")
}

fun getFormattedDate(millis: Long): String {
    val date = Date(millis)
    val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    return dateFormat.format(date)
}

fun Context.editSubmittedCard(card: Card, isByTL: Boolean = false) {
    val intent: Intent = Intent(this, AddCard::class.java).putExtra("card", card)
        .putExtra("Other", "Other")
        .putExtra("isByTL", isByTL)
        .putExtra(Constants.INTENT_KEY_MODE_EDITING, "")
        .putExtra(Constants.INTENT_KEY_EDITING_SUBMITTED_CARD, "")
    startActivity(intent)
}

fun Context.editDiscardedCard(card: Card) {
    val intent: Intent =
        Intent(this, AddCard::class.java).putExtra("card", card)
            .putExtra("Other", "Other")
            .putExtra(Constants.INTENT_KEY_REASON, card.discard_reason)
            .putExtra(Constants.INTENT_KEY_MODE_EDITING, "")
            .putExtra(Constants.INTENT_KEY_EDITING_DISCARDED_CARD, "")
    startActivity(intent)
}

fun Context.editIncompleteCard(card: Card) {
    val status = UserDetails.status

    if (status == null) {
        showErrorToast()
        return
    }

    if (status.isBlank()) {
        showErrorToast()
        return
    }

    if (status != "Verified") {
        showToast("Only verified users can submit card")
        return
    }

    val intent: Intent =
        Intent(this, AddCard::class.java)
            .putExtra("card", card)
            .putExtra(Constants.INTENT_KEY_MODE_EDITING, "")
            .putExtra(Constants.INTENT_KEY_EDITING_INCOMPLETE_CARD, "")
    startActivity(intent)
}

fun String.maskText(unmaskedChars: Int): String {
    // If text length is less than or equal to unmaskedChars, return text as is.
    if (this.length <= unmaskedChars) return this

    // Calculate the masked part and concatenate with the last `unmaskedChars` characters.
    val maskedPart = "*".repeat(this.length - unmaskedChars)
    val unmaskedPart = this.takeLast(unmaskedChars)

    return maskedPart + unmaskedPart
}


fun TextInputLayout.setColoredHint(hint: String, textToColorRed: String) {
    val spannable = SpannableString(hint)
    val colorSpan = ForegroundColorSpan(Color.RED)

    // Apply color only to the word "code"
    val startIndex = hint.indexOf(textToColorRed)
    val endIndex = startIndex + textToColorRed.length
    spannable.setSpan(colorSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

    // Set the Spannable as the hint
    this.hint = spannable
}

fun getCurrentYear(): Int {
    val calendar = Calendar.getInstance()
    return calendar[Calendar.YEAR]
}

fun String.capitalizeEachWord(): String {
    return this.lowercase().split(" ").joinToString(" ") { string ->
        string.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }
}

fun View.isViewBackgroundDark(): Boolean {
    val background = background

    if (background is ColorDrawable) {
        val color = background.color
        return color.isColorDark()
    }

    return false
}

fun Int.isColorDark(): Boolean {
    val r = Color.red(this)
    val g = Color.green(this)
    val b = Color.blue(this)

    val luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b

    return luminance < 128
}

fun RecyclerView.removeAllItemDecorations() {
    if (itemDecorationCount > 0) {
        for (item in 0..itemDecorationCount) {
            removeItemDecorationAt(item)
        }
    }
}

fun TextView.setCombinedTextWithBold(firstText: String, secondText: String) {
    // Create a SpannableStringBuilder
    val spannable = SpannableStringBuilder()
        .append(firstText) // Add the first text
        .append(" ") // Optional: Add a space between the texts
        .append(secondText) // Add the second text

    // Make the second text bold
    spannable.setSpan(
        StyleSpan(Typeface.BOLD),
        firstText.length + 1, // Start index of the second text
        spannable.length,     // End index of the second text
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
    )

    // Set the combined text to the TextView
    this.text = spannable
}

fun List<String>?.getIndexIgnoreCase(target: String?): Int {
    if (this == null || target == null) {
        return -1 // Return -1 if the list or target is null
    }

    for (i in this.indices) {
        if (this[i].equals(target, ignoreCase = true)) {
            return i // Return the index if match found (ignoring case)
        }
    }
    return -1 // Return -1 if no match found
}

fun ImageView.loadImage(url: String, signature: Any? = null) {
    val options = RequestOptions()
    signature?.let {
        options.signature(ObjectKey(signature))
    }

    Glide.with(this.context.applicationContext)
        .load(url)
        .placeholder(R.color.grey_light)
        .diskCacheStrategy(DiskCacheStrategy.ALL)
        .apply(options)
        .into(this)
}

fun Long.formatMillisToDayTime(): String {
    val sdf = SimpleDateFormat("E, HH:mm:ss", Locale.getDefault())
    val date = Date(this)
    return sdf.format(date)
}