package com.aarogyam7r.test.views

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.InputType
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Filter
import android.widget.FrameLayout
import android.widget.TextView
import com.aarogyam7r.test.R
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputLayout

class PrimaryDropdown @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val textInputLayout: TextInputLayout
    val autoCompleteTxtView: MaterialAutoCompleteTextView

    init {
        val view = LayoutInflater.from(context).inflate(R.layout.layout_primary_dropdown, this, true)
        textInputLayout = view.findViewById(R.id.customTextInputLayout)
        autoCompleteTxtView = view.findViewById(R.id.autoCompleteTxtView)

        attrs?.let { attr ->
            val typedArray = context.obtainStyledAttributes(attr, R.styleable.PrimaryDropdown, 0, 0)
            setHint(typedArray.getString(R.styleable.PrimaryDropdown_android_hint))
            setInputType(typedArray.getInt(R.styleable.PrimaryDropdown_android_inputType, InputType.TYPE_CLASS_TEXT))
            setStartIconDrawable(typedArray.getDrawable(R.styleable.PrimaryDropdown_startIconDrawable))
            setAllowManualInput(typedArray.getBoolean(R.styleable.PrimaryDropdown_pd_allowManualInput, true))
            isEnabled = typedArray.getBoolean(R.styleable.PrimaryTextField_ptf_enabled, true)

            val itemsList = typedArray.getTextArray(R.styleable.PrimaryDropdown_simpleItems)

            if (itemsList != null) {
                setSimpleItems(itemsList.map { it.toString() }
                    .toTypedArray())
            }

            typedArray.recycle()
        }
    }

    fun isManualInputAllowed(): Boolean {
        return autoCompleteTxtView.isFocusable && autoCompleteTxtView.isLongClickable
    }

    override fun setEnabled(enabled: Boolean) {
        textInputLayout.isEnabled = enabled
    }

    fun setAllowManualInput(value: Boolean) {
        if (value) {
            autoCompleteTxtView.isFocusable = true
            autoCompleteTxtView.isLongClickable = true
        } else {
            autoCompleteTxtView.isFocusable = false
            autoCompleteTxtView.isLongClickable = false
        }
    }

    fun setSimpleItems(items: Array<String>) {
        (textInputLayout.editText as? MaterialAutoCompleteTextView)?.setSimpleItems(
            items
        )
    }

    fun <T> setCustomItems(
        items: List<T>,
        itemToString: (T) -> String,
        onItemSelected: ((T) -> Unit)? = null,
        filter: Boolean = true
    ): AutoCompleteHandler<T> {
        val originalItems = items.toList()

        val adapter = object : ArrayAdapter<T>(context, com.google.android.material.R.layout.m3_auto_complete_simple_item, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.text = itemToString(getItem(position)!!)
                return view
            }

            override fun getFilter(): Filter {
                return object : Filter() {
                    override fun performFiltering(constraint: CharSequence?): FilterResults {
                        val results = FilterResults()

                        if (isManualInputAllowed() && filter) {
                            val filteredList = if (constraint.isNullOrBlank()) {
                                originalItems
                            } else {
                                originalItems.filter {
                                    itemToString(it).contains(constraint, ignoreCase = true)
                                }
                            }

                            results.values = filteredList
                            results.count = filteredList.size
                        } else {
                            results.values = originalItems
                            results.count = originalItems.size
                        }
                        return results
                    }

                    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                        clear()
                        addAll(results?.values as List<T>)
                        notifyDataSetChanged()
                    }

                    override fun convertResultToString(resultValue: Any?): CharSequence {
                        return itemToString(resultValue as T)
                    }
                }
            }
        }

        autoCompleteTxtView.apply {
            setAdapter(adapter)
            setOnItemClickListener { _, _, position, _ ->
                val selectedItem = adapter.getItem(position)
                selectedItem?.let {
                    adapter.filter.filter(itemToString(selectedItem))
                    onItemSelected?.invoke(it)
                }
            }

            return AutoCompleteHandler(
                autoCompleteTextView = this,
                items = originalItems,
                itemToString = itemToString,
                onItemSelected = onItemSelected
            )
        }
    }

    private fun setStartIconDrawable(drawable: Drawable?) {
        textInputLayout.startIconDrawable = drawable
    }

    private fun setHint(text: String?) {
        textInputLayout.hint = text
    }

    private fun setInputType(inputType: Int) {
        autoCompleteTxtView.inputType = inputType
    }

    fun getText(): String = autoCompleteTxtView.text?.toString() ?: ""

    fun setText(value: String, filter: Boolean = false) {
        autoCompleteTxtView.setText(value, filter)
    }

    class AutoCompleteHandler<T>(
        private val autoCompleteTextView: AutoCompleteTextView,
        private val items: List<T>,
        private val itemToString: (T) -> String,
        private val onItemSelected: ((T) -> Unit)?
    ) {
        fun selectItemByIndex(index: Int) {
            if (index in items.indices) {
                val item = items[index]
                autoCompleteTextView.setText(itemToString(item), false)
                onItemSelected?.invoke(item)
            }
        }

        fun selectItemByText(text: String) {
            val item = items.find { itemToString(it).equals(text, ignoreCase = true) }
            item?.let {
                autoCompleteTextView.setText(itemToString(it), false)
                onItemSelected?.invoke(it)
            }
        }

        fun selectItem(item: T?) {
            item?.let {
                autoCompleteTextView.setText(itemToString(it), false)
                onItemSelected?.invoke(it)
            }
        }

        fun getSelectedItem(): T? {
            val currentText = autoCompleteTextView.text.toString()
            return items.find { itemToString(it).equals(currentText, ignoreCase = true) }
        }

        fun clearSelection() {
            autoCompleteTextView.setText("", false)
        }
    }

    fun setEndIconMode(mode: Int) {
        textInputLayout.endIconMode = mode
    }
}
