package com.aarogyam7r.test.views

import android.content.Context
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.text.InputFilter
import android.text.InputType
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.widget.FrameLayout
import androidx.core.widget.doOnTextChanged
import com.aarogyam7r.test.R
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class PrimaryTextField @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val textInputLayout: TextInputLayout
    val editText: TextInputEditText
    private var onClicked: (() -> Unit)? = null

    init {
        val view = LayoutInflater.from(context).inflate(R.layout.layout_primary_text_field, this, true)
        textInputLayout = view.findViewById(R.id.customTextInputLayout)
        editText = view.findViewById(R.id.editText)

        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.PrimaryTextField, 0, 0)
            setHint(typedArray.getString(R.styleable.PrimaryTextField_android_hint))
            setInputType(typedArray.getInt(R.styleable.PrimaryTextField_android_inputType, InputType.TYPE_CLASS_TEXT))
            setStartIconDrawable(typedArray.getDrawable(R.styleable.PrimaryTextField_startIconDrawable))
            setReadOnly(typedArray.getBoolean(R.styleable.PrimaryTextField_ptf_readOnly, false))
            setLines(typedArray.getInt(R.styleable.PrimaryTextField_ptf_lines, 1))
            setMaxLength(typedArray.getInt(R.styleable.PrimaryTextField_ptf_maxLength, -1))
            setImeOptions(typedArray.getInt(R.styleable.PrimaryTextField_android_imeOptions, EditorInfo.IME_ACTION_NEXT))
            isEnabled = typedArray.getBoolean(R.styleable.PrimaryTextField_ptf_enabled, true)
            setEndIconMode(typedArray.getInt(R.styleable.PrimaryTextField_endIconMode, TextInputLayout.END_ICON_NONE))
            typedArray.recycle()
        }
    }

    fun setEndIconMode(mode: Int) {
        textInputLayout.endIconMode = mode
    }

    override fun setEnabled(enabled: Boolean) {
        editText.isEnabled = enabled
    }

    fun setImeOptions(option: Int) {
        editText.imeOptions = option
    }

    fun setOnClickListener(onClicked: () -> Unit) {
        this.onClicked = onClicked
    }

    fun setMaxLength(maxLength: Int) {
        if (maxLength >= 0) {
            editText.filters += InputFilter.LengthFilter(maxLength)
        }
    }

    fun setLines(lines: Int) {
        editText.setLines(lines)
    }

    fun setReadOnly(value: Boolean) {
        if (value) {
            editText.isFocusable = false
            editText.isFocusableInTouchMode = false
            editText.isLongClickable = false

            editText.setOnClickListener {
                onClicked?.invoke()
            }
        } else {
            editText.isFocusable = true
            editText.isFocusableInTouchMode = true
            editText.isLongClickable = true

            editText.setOnClickListener(null)
        }
    }

    private fun setStartIconDrawable(drawable: Drawable?) {
        textInputLayout.startIconDrawable = drawable
    }

    fun setHint(text: String?) {
        textInputLayout.hint = text
    }

    fun setInputType(inputType: Int) {
        editText.inputType = inputType
    }

    fun getText(): String = editText.text?.toString()?.trim() ?: ""

    fun setText(value: String) {
        editText.setText(value)
    }

    override fun requestFocus(direction: Int, previouslyFocusedRect: Rect?): Boolean {
        return editText.requestFocus(direction, previouslyFocusedRect)
    }
}
