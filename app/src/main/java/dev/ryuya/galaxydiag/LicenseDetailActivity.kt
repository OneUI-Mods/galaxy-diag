package dev.ryuya.galaxydiag

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import java.io.IOException

class LicenseDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = Ui(this)
        val id = intent.getStringExtra(ENTRY_ID)
        val entry = readLicenseEntries().firstOrNull { it.optString("id") == id }
        val content = ui.column().apply { setPadding(ui.dp(20), ui.dp(12), ui.dp(20), ui.dp(28)) }
        val toolbar = ui.horizontal()
        toolbar.addView(ui.iconButton(R.drawable.ic_back, getString(R.string.license_reader_back)) { finish() })
        toolbar.addView(ui.text(getString(R.string.licenses), 14f, ui.onSurfaceVariant))
        content.addView(toolbar)
        if (entry == null) {
            content.addView(ui.text(getString(R.string.license_reader_error), 16f, ui.onSurfaceVariant))
            ui.install(content)
            return
        }
        val title = entry.optString("title", id.orEmpty())
        val version = if (id == "project") BuildConfig.VERSION_NAME else entry.optString("version")
        ui.section(content, title)
        content.addView(ui.text("$version · ${entry.getString("license")}", 14f, ui.onSurfaceVariant))
        val license = try {
            assets.open(entry.getString("asset")).bufferedReader().use { it.readText() }
        } catch (_: IOException) {
            null
        }
        if (license != null) {
            content.addView(ui.action(getString(android.R.string.copy), R.drawable.ic_document) {
                getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(title, license))
            })
        }
        val notice = entry.optString("notice")
        if (notice.isNotBlank()) content.addView(ui.text(notice, 14f, ui.onSurfaceVariant))
        content.addView(ui.text(license ?: getString(R.string.license_reader_error), 16f).apply {
            setTextIsSelectable(license != null)
            setPadding(0, ui.dp(12), 0, 0)
            setLineSpacing(ui.dp(4).toFloat(), 1f)
        })
        ui.install(content)
        val scroll = content.parent as android.widget.ScrollView
        scroll.id = R.id.license_details_scroll
    }

    internal companion object {
        const val ENTRY_ID = "licenseId"
    }
}
