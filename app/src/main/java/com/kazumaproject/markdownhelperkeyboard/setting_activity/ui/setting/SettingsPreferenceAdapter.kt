package com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.setting

import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroup
import androidx.preference.PreferenceGroupAdapter
import androidx.preference.PreferenceViewHolder
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.google.android.material.R as MaterialR

/** Keep native preference widgets, listeners and accessibility, with one grouped Material 3 presentation. */
@android.annotation.SuppressLint("RestrictedApi")
internal class SettingsPreferenceAdapter(group: PreferenceGroup) : PreferenceGroupAdapter(group) {
    override fun onBindViewHolder(holder: PreferenceViewHolder, position: Int) {
        super.onBindViewHolder(holder, position)
        val view = holder.itemView
        val density = view.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val category = getItem(position) is PreferenceCategory
        val iconView = holder.findViewById(android.R.id.icon) as? ImageView
        val hasIcon = !category && iconView?.drawable != null
        val iconFrame = (holder.findViewById(androidx.preference.R.id.icon_frame)
            ?: holder.findViewById(android.R.id.icon_frame))
        iconFrame?.visibility = if (hasIcon) View.VISIBLE else View.GONE

        val widget = holder.findViewById(android.R.id.widget_frame) as? ViewGroup
        if (widget?.childCount == 0) widget.visibility = View.GONE

        holder.isDividerAllowedAbove = false
        holder.isDividerAllowedBelow = false

        val first = position == 0 || getItem(position - 1) is PreferenceCategory
        val last = position == itemCount - 1 || getItem(position + 1) is PreferenceCategory

        val params = view.layoutParams as RecyclerView.LayoutParams
        params.setMargins(
            dp(16),
            if (category) dp(14) else 0,
            dp(16),
            if (category) dp(4) else if (last) dp(10) else dp(2),
        )
        view.layoutParams = params

        if (category) {
            view.background = null
            view.minimumHeight = 0
            view.setPaddingRelative(dp(4), dp(4), dp(4), dp(2))
            return
        }

        val outerRadius = dp(18).toFloat()
        val innerRadius = dp(4).toFloat()
        val top = if (first) outerRadius else innerRadius
        val bottom = if (last) outerRadius else innerRadius
        val shape = GradientDrawable().apply {
            cornerRadii = floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom)
            setColor(MaterialColors.getColor(view, MaterialR.attr.colorSurfaceContainerLow))
        }
        val ripple = MaterialColors.getColor(view, androidx.appcompat.R.attr.colorControlHighlight)
        view.background = RippleDrawable(ColorStateList.valueOf(ripple), shape, null)
        view.minimumHeight = dp(56)
        view.setPaddingRelative(dp(16), dp(12), dp(16), dp(12))

        (holder.findViewById(android.R.id.title) as? TextView)?.apply {
            isSingleLine = false
            maxLines = Int.MAX_VALUE
        }
    }
}
