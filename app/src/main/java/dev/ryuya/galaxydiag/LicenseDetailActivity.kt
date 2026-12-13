package dev.ryuya.galaxydiag

import android.content.ClipData
import android.content.ClipboardManager
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.MenuItem
import android.widget.LinearLayout.LayoutParams
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.google.android.material.R as M
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import java.io.IOException

class LicenseDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LicensePage(this, detail = true).showDetail(intent.getStringExtra(ENTRY_ID), savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("notice", findViewById<MaterialButton>(R.id.license_notice_action)?.isChecked == true)
        super.onSaveInstanceState(outState)
    }

    internal companion object {
        const val ENTRY_ID = "licenseId"
    }
}

private fun LicensePage.showDetail(id: String?, state: Bundle?) {
    val item = entries.firstOrNull { it.id == id }
    if (item == null) {
        content.addView(error())
        return
    }
    toolbar.title = item.title
    val meta = column().apply { setPadding(dp(16), dp(16), dp(16), dp(16)) }
    meta.addView(label(item.title, M.style.TextAppearance_Material3_TitleLarge, M.attr.colorOnSurface).apply {
        isAccessibilityHeading = true
    })
    meta.addView(metadata(item, true), LayoutParams(-1, -2).apply { topMargin = dp(8) })
    if (item.id != "project" && item.id != "notices") {
        meta.addView(label(item.id, M.style.TextAppearance_Material3_BodySmall).apply {
            setPadding(0, dp(8), 0, 0)
        })
    }
    if (item.reference) {
        meta.addView(label(activity.getString(R.string.legal_reference_only), M.style.TextAppearance_Material3_BodySmall))
    }
    content.addView(card(meta))

    val body = label("", M.style.TextAppearance_Material3_BodyMedium, M.attr.colorOnSurface).apply {
        this.id = R.id.license_text
        setTextIsSelectable(true)
        textSize = 14f
        setLineSpacing(dp(4).toFloat(), 1f)
        setPadding(dp(16), dp(16), dp(16), dp(16))
    }
    val copy = toolbar.menu.add(android.R.string.copy).apply {
        setIcon(R.drawable.ic_license_copy)
        iconTintList = ColorStateList.valueOf(color(M.attr.colorOnSurface))
        setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        setOnMenuItemClickListener {
            val clipboard = activity.getSystemService(ClipboardManager::class.java)
            clipboard.setPrimaryClip(ClipData.newPlainText(item.title, body.text.toString()))
            Toast.makeText(activity, R.string.license_copied, Toast.LENGTH_SHORT).show()
            true
        }
    }

    fun display(notice: Boolean) {
        val value = try {
            when {
                !notice -> read(item.asset)
                item.notice.startsWith("legal/") -> read(item.notice)
                else -> item.notice
            }
        } catch (_: IOException) {
            null
        }
        copy.isVisible = value != null
        body.text = value ?: activity.getString(R.string.license_reader_error)
    }

    if (item.notice.isNotBlank()) {
        val actions = activity.layoutInflater.inflate(R.layout.license_actions, content, false) as MaterialButtonToggleGroup
        val notice = state?.getBoolean("notice") == true
        actions.check(if (notice) R.id.license_notice_action else R.id.license_body_action)
        actions.addOnButtonCheckedListener { _, checkedId, checked ->
            if (checked) display(checkedId == R.id.license_notice_action)
        }
        content.addView(actions)
        display(notice)
    } else {
        display(false)
    }
    content.addView(card(body, reader = true), LayoutParams(-1, -2).apply { topMargin = dp(16) })
}
