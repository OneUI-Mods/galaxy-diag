package dev.ryuya.galaxydiag

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONArray
import org.json.JSONObject

class LicensesActivity : AppCompatActivity() {
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = Ui(this)
        val content = ui.column().apply { setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(28)) }
        val toolbar = ui.horizontal()
        toolbar.addView(ui.iconButton(R.drawable.ic_back, getString(R.string.license_reader_back)) { finish() })
        toolbar.addView(ui.text("Galaxy DIAG", 14f, ui.onSurfaceVariant))
        content.addView(toolbar)
        content.addView(
            ui.text(getString(R.string.licenses), 32f, medium = true).apply { isAccessibilityHeading = true },
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = ui.dp(24)
                bottomMargin = ui.dp(22)
            },
        )
        val searchBox =
            TextInputLayout(this).apply {
                hint = getString(R.string.license_reader_search)
                boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_FILLED
                boxStrokeWidth = 0
                boxStrokeWidthFocused = 0
                boxBackgroundColor = ui.surfaceContainerLow
                setBoxCornerRadii(
                    ui.dp(16).toFloat(),
                    ui.dp(16).toFloat(),
                    ui.dp(16).toFloat(),
                    ui.dp(16).toFloat(),
                )
                setStartIconDrawable(R.drawable.ic_search)
                endIconMode = TextInputLayout.END_ICON_CLEAR_TEXT
            }
        val search =
            TextInputEditText(searchBox.context).apply {
                setSingleLine()
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_FILTER
                imeOptions = EditorInfo.IME_ACTION_SEARCH or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            }
        searchBox.addView(search)
        content.addView(searchBox)
        val count = ui.text("", 14f, ui.onSurfaceVariant).apply {
            accessibilityLiveRegion = android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        content.addView(
            count,
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(ui.dp(4), ui.dp(18), 0, ui.dp(10))
            },
        )
        val list = ui.column()
        val card = ui.card()
        card.addView(list)
        content.addView(card)
        ui.install(content, ime = true)
        val entries = readLicenseEntries()
        fun render(query: String) {
            list.removeAllViews()
            val matching = entries.filter { item ->
                listOf("id", "title", "version", "license").any {
                    item.optString(it).contains(query, true)
                }
            }
            count.text = resources.getQuantityString(R.plurals.license_reader_count, matching.size, matching.size)
            if (matching.isEmpty())
                list.addView(
                    ui.text(getString(R.string.license_reader_no_results), 14f, ui.onSurfaceVariant).apply {
                        setPadding(ui.dp(20), ui.dp(24), ui.dp(20), ui.dp(24))
                    }
                )
            matching.forEachIndexed { index, item ->
                if (index > 0) list.addView(ui.divider())
                val label = item.optString("title", item.getString("id"))
                val version = if (item.optString("id") == "project") BuildConfig.VERSION_NAME else item.optString("version")
                list.addView(
                    ui.row(
                        label,
                        "$version  ·  ${item.getString("license")}",
                        R.drawable.ic_document,
                    ) {
                        getSystemService(InputMethodManager::class.java)
                            .hideSoftInputFromWindow(search.windowToken, 0)
                        search.clearFocus()
                        startActivity(
                            Intent(this, LicenseDetailActivity::class.java)
                                .putExtra(LicenseDetailActivity.ENTRY_ID, item.getString("id")),
                        )
                    }
                )
            }
        }
        search.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    query = s?.toString().orEmpty()
                    render(query)
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
        query = savedInstanceState?.getString("licenseQuery").orEmpty()
        if (query.isEmpty()) render(query) else search.setText(query)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("licenseQuery", query)
        super.onSaveInstanceState(outState)
    }
}

internal fun Context.readLicenseEntries(): List<JSONObject> {
    val data = assets.open("legal/libraries.json").bufferedReader().use { JSONArray(it.readText()) }
    return List(data.length()) { data.getJSONObject(it) }
}
