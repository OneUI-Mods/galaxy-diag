package dev.ryuya.galaxydiag

import android.app.job.JobScheduler
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private lateinit var ui: Ui
    private lateinit var title: TextView
    private lateinit var detail: TextView
    private lateinit var badge: TextView
    private lateinit var time: TextView
    private lateinit var progress: LinearProgressIndicator
    private lateinit var automatic: MaterialSwitch
    private lateinit var errorDetails: MaterialButton
    private val actions = mutableListOf<MaterialButton>()
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = Ui(this)
        val content = ui.column().apply { setPadding(ui.dp(20), ui.dp(20), ui.dp(20), ui.dp(28)) }
        val top = ui.horizontal().apply { gravity = android.view.Gravity.CENTER_VERTICAL }
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(ui.iconButton(R.drawable.ic_info, "アプリについて") { showAbout() })
        content.addView(top)
        content.addView(
            ui.text("Galaxy DIAG", 32f, medium = true).apply { isAccessibilityHeading = true },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(16) },
        )
        if (!DeviceSupport.current) {
            val unavailable = ui.card(ui.primaryContainer)
            val unsupportedRow =
                ui.horizontal().apply { setPadding(ui.dp(20), ui.dp(20), ui.dp(20), ui.dp(20)) }
            unsupportedRow.addView(
                ui.icon(R.drawable.ic_info, getColor(R.color.warning), 40).apply {
                    setPadding(ui.dp(8), ui.dp(8), ui.dp(8), ui.dp(8))
                    background = ui.round(getColor(R.color.warning_soft), 12)
                }
            )
            unsupportedRow.addView(
                ui.text(getString(R.string.device_unsupported), 18f, ui.onPrimaryContainer, true).apply {
                    isAccessibilityHeading = true
                },
                LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = ui.dp(16) },
            )
            unavailable.addView(unsupportedRow)
            content.addView(unavailable, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(24) })
            val licenses = ui.card().apply { addView(licenseRow()) }
            content.addView(licenses, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(12) })
            ui.install(content)
            return
        }
        content.addView(
            ui.text("モデム測定の接続準備", 14f, ui.onSurfaceVariant),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = ui.dp(6)
                bottomMargin = ui.dp(20)
            },
        )

        val hero = ui.card(ui.primaryContainer)
        val body = ui.column().apply { setPadding(ui.dp(20), ui.dp(20), ui.dp(20), ui.dp(12)) }
        val stateTop = ui.horizontal()
        val signal =
            ui.icon(R.drawable.ic_signal, ui.onPrimary, 44).apply {
                setPadding(ui.dp(10), ui.dp(10), ui.dp(10), ui.dp(10))
                background = ui.round(ui.primary, 14)
            }
        stateTop.addView(signal)
        stateTop.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        badge =
            ui.text("確認中", 12f, ui.onPrimaryContainer, true).apply {
                setPadding(ui.dp(12), ui.dp(6), ui.dp(12), ui.dp(6))
                gravity = Gravity.CENTER
                minHeight = ui.dp(28)
            }
        stateTop.addView(badge)
        body.addView(stateTop)
        title =
            ui.text("接続を確認しています", 22f, ui.onPrimaryContainer, true).apply {
                isAccessibilityHeading = true
                accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            }
        body.addView(title, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(18) })
        detail = ui.text("", 14f, ui.onPrimaryContainer).apply { setLineSpacing(ui.dp(3).toFloat(), 1f) }
        body.addView(detail, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(6) })
        progress =
            LinearProgressIndicator(this).apply {
                isIndeterminate = true
                setIndicatorColor(ui.primary)
                trackColor = ui.outlineVariant
                trackThickness = ui.dp(2)
                trackCornerRadius = ui.dp(1)
                visibility = View.GONE
            }
        body.addView(
            progress,
            LinearLayout.LayoutParams(-1, ui.dp(2)).apply { topMargin = ui.dp(16) },
        )
        time = ui.text("", 12f, ui.onPrimaryContainer)
        body.addView(
            time,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = ui.dp(12)
                bottomMargin = ui.dp(16)
            },
        )
        val launch = ui.action("NSGを開く", R.drawable.ic_open, true) { operate("enable", true) }
        actions.add(launch)
        body.addView(launch, LinearLayout.LayoutParams(-1, ui.dp(56)))
        val secondary = ui.horizontal()
        val reapply = ui.action("再適用", R.drawable.ic_refresh, textColor = ui.onPrimaryContainer) {
            operate("enable")
        }
        val check = ui.action("状態を確認", R.drawable.ic_check, textColor = ui.onPrimaryContainer) {
            operate("status")
        }
        actions.addAll(listOf(reapply, check))
        secondary.addView(reapply, LinearLayout.LayoutParams(0, ui.dp(48), 1f))
        secondary.addView(check, LinearLayout.LayoutParams(0, ui.dp(48), 1f))
        body.addView(secondary, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(6) })
        errorDetails =
            ui.action("詳細を見る", R.drawable.ic_info, textColor = ui.onPrimaryContainer) {
                    MaterialAlertDialogBuilder(this)
                        .setTitle("接続の詳細")
                        .setMessage(RootRunner.prefs(this).getString("last_message", ""))
                        .setPositiveButton("閉じる", null)
                        .show()
                        .findViewById<android.widget.TextView>(android.R.id.message)
                        ?.apply {
                            setLineSpacing(4 * resources.displayMetrics.density, 1f)
                            setTextIsSelectable(true)
                        }
                }
                .apply { visibility = View.GONE }
        body.addView(errorDetails, LinearLayout.LayoutParams(-1, ui.dp(48)))
        hero.addView(body)
        content.addView(hero)

        ui.section(content, "自動化")
        automatic =
            MaterialSwitch(this).apply {
                contentDescription = "端末起動時に自動適用"
                isChecked = RootRunner.prefs(this@MainActivity).getBoolean("auto_boot", true)
                setOnCheckedChangeListener { _, checked ->
                    RootRunner.prefs(this@MainActivity)
                        .edit()
                        .putBoolean("auto_boot", checked)
                        .apply()
                    if (!checked)
                        getSystemService(JobScheduler::class.java).cancel(BootReceiver.JOB_ID)
                }
            }
        val autoCard = ui.card()
        autoCard.addView(
            ui.row("起動時に自動適用", "端末の起動後に一度だけ適用", R.drawable.ic_auto, trailing = automatic) {
                if (!busy) automatic.isChecked = !automatic.isChecked
            },
        )
        content.addView(autoCard)
        content.addView(
            ui.text("アプリを開いたときも自動で適用します。", 13f, ui.onSurfaceVariant),
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(ui.dp(4), ui.dp(8), ui.dp(4), 0)
            },
        )

        ui.section(content, "その他")
        val other = ui.column()
        other.addView(
            ui.row("DIAG許可を解除", null, R.drawable.ic_power, danger = true) { confirmDisable() },
        )
        other.addView(ui.divider())
        other.addView(licenseRow())
        val otherCard = ui.card()
        otherCard.addView(other)
        content.addView(otherCard)
        content.addView(
            ui.text("Galaxy DIAG  ·  ${BuildConfig.VERSION_NAME}", 11f, ui.onSurfaceVariant).apply {
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(24) },
        )
        ui.install(content)
        showSaved()
        if (savedInstanceState == null) operate("enable")
    }

    private fun licenseRow() = ui.row(getString(R.string.licenses), null, R.drawable.ic_document) {
        startActivity(Intent(this, LicensesActivity::class.java))
    }

    private fun showSaved() {
        val prefs = RootRunner.prefs(this)
        val success = prefs.getBoolean("last_success", false)
        val state = prefs.getString("last_connection", null)
        val legacyOpen =
            state == null && success && prefs.getString("last_operation", "") == "enable"
        val open = success && (state == "true" || legacyOpen)
        val closed =
            success &&
                (state == "false" ||
                    (state == null && prefs.getString("last_operation", "") == "disable"))
        val at = prefs.getLong("last_at", 0)
        title.text =
            when {
                open -> "測定の準備完了"
                closed -> "接続はOFFです"
                at > 0 -> "接続を確認できません"
                else -> "接続を準備します"
            }
        detail.text =
            when {
                open -> "NSGを開いて測定を始められます。"
                closed -> "「NSGを開く」で許可を適用できます。"
                at > 0 -> "root管理アプリの許可をご確認ください。"
                else -> "root権限で測定用の接続を準備します。"
            }
        badge.text =
            when {
                open -> "接続済み"
                closed -> "OFF"
                else -> "要確認"
            }
        badge.setTextColor(
            when {
                open -> getColor(R.color.success)
                closed -> ui.onSurfaceVariant
                else -> getColor(R.color.warning)
            }
        )
        badge.background =
            ui.round(
                when {
                    open -> getColor(R.color.success_soft)
                    closed -> ui.surfaceContainerHighest
                    else -> getColor(R.color.warning_soft)
                },
                20,
            )
        time.text =
            if (at == 0L) ""
            else
                "最終確認  " +
                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                        .format(Date(at))
        errorDetails.visibility = if (!success && at > 0) View.VISIBLE else View.GONE
    }

    private fun showAbout() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Galaxy DIAG ${BuildConfig.VERSION_NAME}")
            .setMessage(
                "GalaxyのDIAG接続を準備するrootアプリです。\n\n初回はKernelSUなどのroot管理アプリでGalaxy DIAGを許可してください。常駐・定期通信は行いません。Samsung側が許可を閉じた場合は再適用できます。",
            )
            .setNeutralButton("外観") { _, _ -> showAppearance() }
            .setPositiveButton("閉じる", null)
            .show()
    }

    private fun showAppearance() {
        val values = intArrayOf(-1, 1, 2)
        val current = RootRunner.prefs(this).getInt("appearance_mode", -1)
        MaterialAlertDialogBuilder(this)
            .setTitle("外観")
            .setView(materialYouCard())
            .setSingleChoiceItems(
                arrayOf("端末の設定に従う", "ライト", "ダーク"),
                values.indexOf(current).coerceAtLeast(0),
            ) { dialog, which ->
                RootRunner.prefs(this).edit().putInt("appearance_mode", values[which]).apply()
                dialog.dismiss()
                AppCompatDelegate.setDefaultNightMode(values[which])
            }
            .setNegativeButton("キャンセル", null)
            .show()
    }

    private fun confirmDisable() {
        if (busy) return
        MaterialAlertDialogBuilder(this)
            .setTitle("DIAG許可を解除しますか？")
            .setMessage("NSGなどのモデム測定が停止します。起動時の自動適用もOFFになります。")
            .setNegativeButton("キャンセル", null)
            .setPositiveButton("解除") { _, _ ->
                automatic.isChecked = false
                operate("disable")
            }
            .show()
    }

    private fun operate(operation: String, launchNsg: Boolean = false) {
        if (busy) return
        busy = true
        title.text = if (operation == "disable") "接続を解除しています" else "接続を準備しています"
        detail.text = "数秒かかる場合があります。"
        badge.text = "処理中"
        badge.setTextColor(ui.onPrimary)
        badge.background = ui.round(ui.primary, 20)
        progress.visibility = View.VISIBLE
        errorDetails.visibility = View.GONE
        actions.forEach { it.isEnabled = false }
        automatic.isEnabled = false
        RootRunner.executor.execute {
            val result = RootRunner.run(applicationContext, operation)
            val prefs = RootRunner.prefs(applicationContext)
            if (result.success && operation == "enable" && !prefs.getBoolean("initialized", false))
                prefs
                    .edit()
                    .apply {
                        if (!prefs.contains("auto_boot")) putBoolean("auto_boot", true)
                        putBoolean("initialized", true)
                    }
                    .apply()
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                busy = false
                actions.forEach { it.isEnabled = true }
                automatic.isEnabled = true
                automatic.isChecked = prefs.getBoolean("auto_boot", true)
                progress.visibility = View.GONE
                showSaved()
                if (launchNsg && result.success && result.open == true) {
                    val intent = packageManager.getLaunchIntentForPackage("com.qtrun.QuickTest")
                    if (intent == null)
                        MaterialAlertDialogBuilder(this)
                            .setMessage("NSGがインストールされていません。")
                            .setPositiveButton("OK", null)
                            .show()
                    else startActivity(intent)
                }
            }
        }
    }
}
