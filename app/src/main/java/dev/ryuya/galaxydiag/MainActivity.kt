package dev.ryuya.galaxydiag

import android.app.job.JobScheduler
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.progressindicator.LinearProgressIndicator
import dev.ryuya.galaxydiag.MainViewModel.DialogRequest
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
    private lateinit var model: MainViewModel
    private var shownSupport: DeviceSupport.State? = null
    private var activeDialog: AlertDialog? = null
    private val busy get() = model.state.value?.operation != null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        model = ViewModelProvider(this)[MainViewModel::class.java]
        model.start(savedInstanceState == null)
        model.state.observe(this) { state ->
            if (shownSupport != state.support || state.support == DeviceSupport.State.UNKNOWN) {
                shownSupport = state.support
                buildContent(state)
            }
            if (state.support == DeviceSupport.State.SUPPORTED) render(state)
            deliverPending()
        }
        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) deliverPending()
        })
    }

    override fun onDestroy() {
        activeDialog?.setOnDismissListener(null)
        activeDialog?.dismiss()
        activeDialog = null
        super.onDestroy()
    }

    private fun buildContent(state: MainViewModel.State) {
        actions.clear()
        ui = Ui(this)
        val content = ui.column().apply { setPadding(ui.dp(20), ui.dp(20), ui.dp(20), ui.dp(28)) }
        val top = ui.horizontal().apply { gravity = android.view.Gravity.CENTER_VERTICAL }
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(
            ui.iconButton(R.drawable.ic_info, getString(R.string.about_app)) {
                requestDialog(DialogRequest.ABOUT)
            },
        )
        content.addView(top)
        content.addView(
            ui.text(getString(R.string.app_name), 32f, medium = true).apply { isAccessibilityHeading = true },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(16) },
        )
        if (state.support != DeviceSupport.State.SUPPORTED) {
            val description = when {
                state.support == DeviceSupport.State.UNSUPPORTED -> R.string.device_unsupported
                state.checkingSupport -> R.string.device_checking
                else -> R.string.device_unknown
            }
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
                ui.text(getString(description), 18f, ui.onPrimaryContainer, true).apply {
                    isAccessibilityHeading = true
                },
                LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = ui.dp(16) },
            )
            unavailable.addView(unsupportedRow)
            content.addView(unavailable, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(24) })
            if (state.support == DeviceSupport.State.UNKNOWN && !state.checkingSupport) {
                content.addView(
                    ui.action(getString(R.string.device_retry), R.drawable.ic_refresh, true) {
                        model.retrySupport()
                    },
                    LinearLayout.LayoutParams(-1, ui.dp(56)).apply { topMargin = ui.dp(12) },
                )
            }
            val licenses = ui.card().apply { addView(licenseRow()) }
            content.addView(licenses, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(12) })
            ui.install(content)
            return
        }
        content.addView(
            ui.text(getString(R.string.main_subtitle), 14f, ui.onSurfaceVariant),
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
            ui.text(getString(R.string.badge_checking), 12f, ui.onPrimaryContainer, true).apply {
                setPadding(ui.dp(12), ui.dp(6), ui.dp(12), ui.dp(6))
                gravity = Gravity.CENTER
                minHeight = ui.dp(28)
            }
        stateTop.addView(badge)
        body.addView(stateTop)
        title =
            ui.text(getString(R.string.title_checking), 22f, ui.onPrimaryContainer, true).apply {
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
        val launch = ui.action(getString(R.string.open_nsg), R.drawable.ic_open, true) {
            model.operate("enable", true)
        }
        actions.add(launch)
        body.addView(launch, LinearLayout.LayoutParams(-1, ui.dp(56)))
        val secondary = ui.horizontal()
        val reapply =
            ui.action(getString(R.string.reapply), R.drawable.ic_refresh, textColor = ui.onPrimaryContainer) {
                model.operate("enable")
            }
        val check =
            ui.action(getString(R.string.check_status), R.drawable.ic_check, textColor = ui.onPrimaryContainer) {
                model.operate("status")
            }
        actions.addAll(listOf(reapply, check))
        secondary.addView(reapply, LinearLayout.LayoutParams(0, ui.dp(48), 1f))
        secondary.addView(check, LinearLayout.LayoutParams(0, ui.dp(48), 1f))
        body.addView(secondary, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(6) })
        errorDetails =
            ui.action(getString(R.string.view_details), R.drawable.ic_info, textColor = ui.onPrimaryContainer) {
                requestDialog(DialogRequest.DETAILS)
            }.apply { visibility = View.GONE }
        body.addView(errorDetails, LinearLayout.LayoutParams(-1, ui.dp(48)))
        hero.addView(body)
        content.addView(hero)

        ui.section(content, getString(R.string.automation))
        automatic =
            MaterialSwitch(this).apply {
                contentDescription = getString(R.string.auto_boot_description)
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
            ui.row(
                getString(R.string.auto_boot_title),
                getString(R.string.auto_boot_subtitle),
                R.drawable.ic_auto,
                trailing = automatic,
            ) {
                if (!busy) automatic.isChecked = !automatic.isChecked
            },
        )
        content.addView(autoCard)
        content.addView(
            ui.text(getString(R.string.auto_apply_note), 13f, ui.onSurfaceVariant),
            LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(ui.dp(4), ui.dp(8), ui.dp(4), 0)
            },
        )

        ui.section(content, getString(R.string.other))
        val other = ui.column()
        other.addView(
            ui.row(getString(R.string.revoke_diag), null, R.drawable.ic_power, danger = true) {
                if (!busy) requestDialog(DialogRequest.DISABLE)
            },
        )
        other.addView(ui.divider())
        other.addView(licenseRow())
        val otherCard = ui.card()
        otherCard.addView(other)
        content.addView(otherCard)
        content.addView(
            ui.text(getString(R.string.version_footer, BuildConfig.VERSION_NAME), 11f, ui.onSurfaceVariant).apply {
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(24) },
        )
        ui.install(content)
    }

    private fun licenseRow() = ui.row(getString(R.string.licenses), null, R.drawable.ic_document) {
        startActivity(Intent(this, LicensesActivity::class.java))
    }

    private fun render(state: MainViewModel.State) {
        val running = state.operation != null
        actions.forEach { it.isEnabled = !running }
        automatic.isEnabled = !running
        progress.visibility = if (running) View.VISIBLE else View.GONE
        if (running) {
            title.text = when {
                state.operation == "disable" -> getString(R.string.title_disconnecting)
                state.operation == "status" || state.launchNsg -> getString(R.string.title_checking)
                else -> getString(R.string.title_preparing)
            }
            detail.text = getString(R.string.detail_running)
            badge.text = getString(R.string.badge_running)
            badge.setTextColor(ui.onPrimary)
            badge.background = ui.round(ui.primary, 20)
            errorDetails.visibility = View.GONE
            return
        }

        val result = state.result
        val connection = result?.connectionState ?: ConnectionState.UNKNOWN
        val failed = result?.operationSucceeded == false
        title.text =
            when (connection) {
                ConnectionState.OPEN -> getString(R.string.title_open)
                ConnectionState.CLOSED -> getString(R.string.title_closed)
                ConnectionState.PARTIAL -> getString(R.string.title_partial)
                ConnectionState.UNKNOWN ->
                    if (result == null) getString(R.string.title_initial) else getString(R.string.title_unknown)
            }
        detail.text =
            when {
                result == null -> getString(R.string.detail_initial)
                failed && result.operation == "disable" && connection == ConnectionState.OPEN ->
                    getString(R.string.detail_disable_failed)
                failed && result.operation == "enable" && connection == ConnectionState.CLOSED ->
                    getString(R.string.detail_enable_failed)
                connection == ConnectionState.OPEN -> getString(R.string.detail_open)
                connection == ConnectionState.CLOSED -> getString(R.string.detail_closed)
                connection == ConnectionState.PARTIAL -> getString(R.string.detail_partial)
                else -> getString(R.string.detail_unknown)
            }
        badge.text =
            when (connection) {
                ConnectionState.OPEN -> getString(R.string.badge_open)
                ConnectionState.CLOSED -> getString(R.string.badge_closed)
                ConnectionState.PARTIAL -> getString(R.string.badge_partial)
                ConnectionState.UNKNOWN -> getString(R.string.badge_unknown)
            }
        badge.setTextColor(
            when (connection) {
                ConnectionState.OPEN -> getColor(R.color.success)
                ConnectionState.CLOSED -> ui.onSurfaceVariant
                else -> getColor(R.color.warning)
            }
        )
        badge.background =
            ui.round(
                when (connection) {
                    ConnectionState.OPEN -> getColor(R.color.success_soft)
                    ConnectionState.CLOSED -> ui.surfaceContainerHighest
                    else -> getColor(R.color.warning_soft)
                },
                20,
            )
        time.text =
            if (result == null) ""
            else getString(
                R.string.last_checked,
                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(Date(result.measuredAt)),
            )
        errorDetails.visibility = if (failed) View.VISIBLE else View.GONE
    }

    private fun requestDialog(request: DialogRequest) {
        model.pendingDialog = request
        deliverPending()
    }

    private fun deliverPending() {
        if (lifecycle.currentState != Lifecycle.State.RESUMED || isFinishing || isDestroyed ||
            activeDialog != null
        ) return

        if (model.pendingDialog == null && model.consumeLaunch()) {
            try {
                val intent = packageManager.getLaunchIntentForPackage("com.qtrun.QuickTest")
                if (intent != null) {
                    startActivity(intent)
                    return
                }
                model.pendingDialog = DialogRequest.NSG_MISSING
            } catch (_: ActivityNotFoundException) {
                model.pendingDialog = DialogRequest.NSG_MISSING
            } catch (_: SecurityException) {
                model.pendingDialog = DialogRequest.NSG_UNAVAILABLE
            }
        }
        val request = model.pendingDialog ?: return
        val dialog = dialogBuilder(request).create()
        activeDialog = dialog
        dialog.setOnDismissListener {
            if (activeDialog !== dialog) return@setOnDismissListener
            activeDialog = null
            if (model.pendingDialog == request) model.pendingDialog = null
            deliverPending()
        }
        dialog.show()
        if (request == DialogRequest.DETAILS) {
            dialog.findViewById<TextView>(android.R.id.message)?.apply {
                setLineSpacing(4 * resources.displayMetrics.density, 1f)
                setTextIsSelectable(true)
            }
        }
    }

    private fun dialogBuilder(request: DialogRequest): MaterialAlertDialogBuilder {
        val builder = MaterialAlertDialogBuilder(this)
        when (request) {
            DialogRequest.ABOUT -> builder
                .setTitle(getString(R.string.about_title, BuildConfig.VERSION_NAME))
                .setMessage(getString(R.string.about_message))
                .setNeutralButton(getString(R.string.appearance)) { _, _ ->
                    requestDialog(DialogRequest.APPEARANCE)
                }
                .setPositiveButton(getString(R.string.close), null)
            DialogRequest.APPEARANCE -> {
                val values = intArrayOf(-1, 1, 2)
                val current = RootRunner.prefs(this).getInt("appearance_mode", -1)
                builder
                    .setTitle(getString(R.string.appearance))
                    .setView(materialYouCard())
                    .setSingleChoiceItems(
                        arrayOf(
                            getString(R.string.appearance_system),
                            getString(R.string.appearance_light),
                            getString(R.string.appearance_dark),
                        ),
                        values.indexOf(current).coerceAtLeast(0),
                    ) { dialog, which ->
                        RootRunner.prefs(this).edit().putInt("appearance_mode", values[which]).apply()
                        model.pendingDialog = null
                        dialog.dismiss()
                        AppCompatDelegate.setDefaultNightMode(values[which])
                    }
                    .setNegativeButton(getString(R.string.cancel), null)
            }
            DialogRequest.DISABLE -> builder
                .setTitle(getString(R.string.disable_title))
                .setMessage(getString(R.string.disable_message))
                .setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.revoke)) { _, _ ->
                    automatic.isChecked = false
                    model.operate("disable")
                }
            DialogRequest.DETAILS -> builder
                .setTitle(getString(R.string.details_title))
                .setMessage(model.state.value?.result?.message)
                .setPositiveButton(getString(R.string.close), null)
            DialogRequest.NSG_MISSING -> builder
                .setMessage(getString(R.string.nsg_missing))
                .setPositiveButton(getString(R.string.ok), null)
            DialogRequest.NSG_UNAVAILABLE -> builder
                .setMessage(getString(R.string.nsg_unavailable))
                .setPositiveButton(getString(R.string.ok), null)
        }
        return builder
    }
}
