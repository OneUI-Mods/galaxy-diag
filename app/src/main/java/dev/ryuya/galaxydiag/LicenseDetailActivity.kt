package dev.ryuya.galaxydiag

import android.content.ClipData
import android.content.ClipboardManager
import android.content.res.AssetManager
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.MenuItem
import android.widget.LinearLayout.LayoutParams
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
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
    val item = id?.let { catalog.byId[it] }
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
        isVisible = false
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

    var showNotice = item.notice.isNotBlank() && state?.getBoolean("notice") == true
    val texts = LicenseText.load(activity.applicationContext.assets, item)

    fun display() {
        val loaded = texts.value ?: return
        val value = if (showNotice) loaded.notice else loaded.body
        copy.isVisible = value != null
        body.text = value ?: activity.getString(R.string.license_reader_error)
    }

    if (item.notice.isNotBlank()) {
        val actions = activity.layoutInflater.inflate(R.layout.license_actions, content, false) as MaterialButtonToggleGroup
        actions.check(if (showNotice) R.id.license_notice_action else R.id.license_body_action)
        actions.addOnButtonCheckedListener { _, checkedId, checked ->
            if (checked) {
                showNotice = checkedId == R.id.license_notice_action
                display()
            }
        }
        content.addView(actions)
    }
    content.addView(card(body, reader = true), LayoutParams(-1, -2).apply { topMargin = dp(16) })
    texts.observe(activity) { display() }
}

internal object LicenseText {
    private const val APACHE = "legal/APACHE-2.0.txt"
    private const val INCLUDE = "[[INCLUDE:$APACHE]]"
    private val executor = BackgroundExecutors.serial("GalaxyDiagLicenses")

    data class Content(val body: String?, val notice: String?)

    fun expand(text: String, read: (String) -> String): String =
        if (INCLUDE in text) text.replace(INCLUDE, read(APACHE)) else text

    fun load(assets: AssetManager, item: LicenseEntry): LiveData<Content> {
        val texts = MutableLiveData<Content>()
        executor.execute {
            fun read(path: String): String? =
                try {
                    expand(assets.readLicense(path), assets::readLicense)
                } catch (_: IOException) {
                    null
                }

            // 本文と帰属表示をまとめて返し、読み込み中の切り替えにも最新の選択を反映する。
            val notice = if (item.notice.startsWith("legal/")) read(item.notice) else item.notice
            texts.postValue(Content(read(item.asset), notice))
        }
        return texts
    }
}
