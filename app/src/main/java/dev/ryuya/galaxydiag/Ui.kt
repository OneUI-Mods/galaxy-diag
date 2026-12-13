package dev.ryuya.galaxydiag

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.appcompat.R as AppCompatR
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.android.material.R as MaterialR
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors

/** 画面ごとに壁紙色と明暗設定を反映した色を取得する。 */
class Ui(val activity: AppCompatActivity) {
    fun dp(value: Int) = (value * activity.resources.displayMetrics.density).toInt()

    private fun themeColor(attr: Int) = MaterialColors.getColor(activity, attr, "GalaxyDiag")

    val primary = themeColor(AppCompatR.attr.colorPrimary)
    val onPrimary = themeColor(MaterialR.attr.colorOnPrimary)
    val primaryContainer = themeColor(MaterialR.attr.colorPrimaryContainer)
    val onPrimaryContainer = themeColor(MaterialR.attr.colorOnPrimaryContainer)
    private val surface = themeColor(MaterialR.attr.colorSurface)
    val surfaceContainerLow = themeColor(MaterialR.attr.colorSurfaceContainerLow)
    val surfaceContainerHighest = themeColor(MaterialR.attr.colorSurfaceContainerHighest)
    private val onSurface = themeColor(MaterialR.attr.colorOnSurface)
    val onSurfaceVariant = themeColor(MaterialR.attr.colorOnSurfaceVariant)
    val outlineVariant = themeColor(MaterialR.attr.colorOutlineVariant)
    private val errorColor = themeColor(AppCompatR.attr.colorError)

    fun column() = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }

    fun horizontal() =
        LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

    fun text(value: String, size: Float, @ColorInt tone: Int = onSurface, medium: Boolean = false) =
        TextView(activity).apply {
            text = value
            textSize = size
            setTextColor(tone)
            includeFontPadding = false
            if (medium) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

    fun round(@ColorInt tone: Int, radius: Int) =
        GradientDrawable().apply {
            setColor(tone)
            cornerRadius = dp(radius).toFloat()
        }

    fun icon(drawable: Int, @ColorInt tone: Int = onSurfaceVariant, size: Int = 24) =
        ImageView(activity).apply {
            setImageResource(drawable)
            imageTintList = ColorStateList.valueOf(tone)
            layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }

    fun iconButton(drawable: Int, label: String, action: () -> Unit) =
        MaterialButton(activity).apply {
            icon = ContextCompat.getDrawable(activity, drawable)
            iconSize = dp(22)
            iconPadding = 0
            iconTint = ColorStateList.valueOf(onSurfaceVariant)
            contentDescription = label
            setPadding(0, 0, 0, 0)
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            insetTop = 0
            insetBottom = 0
            cornerRadius = dp(24)
            backgroundTintList = ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            setOnClickListener { action() }
        }

    fun action(
        label: String,
        drawable: Int,
        filled: Boolean = false,
        @ColorInt textColor: Int = if (filled) onPrimary else primary,
        action: () -> Unit,
    ) =
        MaterialButton(activity).apply {
            text = label
            textSize = if (filled) 16f else 14f
            isAllCaps = false
            icon = ContextCompat.getDrawable(activity, drawable)
            iconSize = dp(20)
            iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
            iconPadding = dp(8)
            cornerRadius = dp(16)
            insetTop = 0
            insetBottom = 0
            minHeight = 0
            minimumHeight = 0
            backgroundTintList =
                if (filled)
                    ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_enabled), intArrayOf()),
                        intArrayOf(primary, surfaceContainerHighest),
                    )
                else ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
            val tones =
                ColorStateList(
                    arrayOf(intArrayOf(android.R.attr.state_enabled), intArrayOf()),
                    intArrayOf(textColor, onSurfaceVariant),
                )
            setTextColor(tones)
            iconTint = tones
            setOnClickListener { action() }
        }

    fun card(@ColorInt tone: Int = surfaceContainerLow) =
        MaterialCardView(activity).apply {
            radius = dp(24).toFloat()
            cardElevation = 0f
            strokeWidth = 0
            setCardBackgroundColor(tone)
        }

    fun divider() =
        View(activity).apply {
            setBackgroundColor(outlineVariant)
            layoutParams =
                LinearLayout.LayoutParams(-1, dp(1)).apply {
                    marginStart = dp(64)
                    marginEnd = dp(20)
                }
        }

    fun section(parent: LinearLayout, title: String) {
        parent.addView(
            text(title, 14f, primary, true).apply { isAccessibilityHeading = true },
            LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(4), dp(24), 0, dp(8)) },
        )
    }

    fun row(
        title: String,
        subtitle: String?,
        drawable: Int,
        danger: Boolean = false,
        trailing: View? = null,
        onClick: (() -> Unit)? = null,
    ): LinearLayout {
        val row =
            horizontal().apply {
                minimumHeight = dp(if (subtitle == null) 56 else 72)
                setPadding(dp(20), dp(12), dp(16), dp(12))
            }
        val leading = icon(drawable, if (danger) errorColor else onSurfaceVariant, 22)
        row.addView(leading)
        val labels = column().apply { setPadding(dp(16), 0, dp(12), 0) }
        labels.addView(text(title, 16f, if (danger) errorColor else onSurface, true))
        if (subtitle != null)
            labels.addView(
                text(subtitle, 13f, onSurfaceVariant),
                LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) },
            )
        row.addView(labels, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(trailing ?: icon(R.drawable.ic_chevron, onSurfaceVariant, 18))
        if (onClick != null) {
            val ripple = android.util.TypedValue()
            activity.theme.resolveAttribute(android.R.attr.selectableItemBackground, ripple, true)
            row.setBackgroundResource(ripple.resourceId)
            row.isClickable = true
            row.isFocusable = true
            row.setOnClickListener { onClick() }
        }
        return row
    }

    fun install(content: View, ime: Boolean = false) {
        val scroll =
            ScrollView(activity).apply {
                isFillViewport = true
                clipToPadding = false
                setBackgroundColor(surface)
                addView(
                    content,
                    android.widget.FrameLayout.LayoutParams(
                        -1, -2, android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL,
                    ),
                )
                addOnLayoutChangeListener { view, left, _, right, _, _, _, _, _ ->
                    val available = right - left - view.paddingLeft - view.paddingRight
                    val width = if (available > dp(640)) dp(640) else -1
                    val params = content.layoutParams
                    if (params.width != width) {
                        params.width = width
                        content.requestLayout()
                    }
                }
            }
        activity.setContentView(scroll)
        WindowInsetsControllerCompat(activity.window, scroll).apply {
            val light = ColorUtils.calculateLuminance(surface) > .5
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val mask =
                WindowInsetsCompat.Type.systemBars() or
                    if (ime) WindowInsetsCompat.Type.ime() else 0
            val bars = insets.getInsets(mask)
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }
}
