package com.kazumaproject.markdownhelperkeyboard.setting_activity.ui.setting

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.card.MaterialCardView
import com.kazumaproject.markdownhelperkeyboard.R
import androidx.appcompat.R as AppCompatR
import com.google.android.material.R as MaterialR

/**
 * 6カテゴリ統合後の大カテゴリから配下の各設定画面へ遷移するハブ画面。
 */
class SettingCategoryHubFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val context = requireContext()
        val groupKey = arguments?.getString(CommonPreferenceFragment.ARG_HIGHLIGHT_PREFERENCE_KEY)
            ?: SettingDestinations.GROUP_LANGUAGE_LAYOUT
        val items = SettingDestinations.hubGroupItems(context, groupKey)

        val listContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(24))
        }

        items.forEach { destination ->
            listContainer.addView(createRowCard(destination))
        }

        return ScrollView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )
            addView(listContainer)
        }
    }

    override fun onResume() {
        super.onResume()
        val groupKey = arguments?.getString(CommonPreferenceFragment.ARG_HIGHLIGHT_PREFERENCE_KEY)
            ?: SettingDestinations.GROUP_LANGUAGE_LAYOUT
        (activity as? AppCompatActivity)?.supportActionBar?.title =
            SettingDestinations.hubGroupTitle(requireContext(), groupKey)
    }

    private fun createRowCard(destination: SettingDestination): View {
        val context = requireContext()
        val card = MaterialCardView(context).apply {
            radius = dp(12).toFloat()
            strokeWidth = 0
            setCardBackgroundColor(resolveColor(MaterialR.attr.colorSurfaceContainerLow))
            isClickable = true
            isFocusable = true
            contentDescription = "${destination.title}. ${destination.summary}"
            setOnClickListener { navigateTo(destination) }
        }

        val row = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(14), dp(12), dp(12), dp(12))
            minimumHeight = resources.getDimensionPixelSize(R.dimen.settings_row_min_height)
        }

        row.addView(
            ImageView(context).apply {
                setImageResource(destination.iconRes)
                imageTintList = ColorStateList.valueOf(resolveColor(AppCompatR.attr.colorPrimary))
            },
            LinearLayout.LayoutParams(dp(28), dp(28)),
        )

        val textColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        textColumn.addView(
            TextView(context).apply {
                text = destination.title
                setTextColor(resolveColor(MaterialR.attr.colorOnSurface))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 2
            },
        )
        if (destination.summary.isNotBlank()) {
            textColumn.addView(
                TextView(context).apply {
                    text = destination.summary
                    setTextColor(resolveColor(MaterialR.attr.colorOnSurfaceVariant))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    maxLines = 2
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    topMargin = dp(3)
                },
            )
        }

        row.addView(
            textColumn,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(14)
            },
        )
        card.addView(row)
        card.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            bottomMargin = dp(8)
        }
        return card
    }

    private fun navigateTo(destination: SettingDestination) {
        val destinationId = SettingDestinations.destinationId(destination.destination) ?: return
        val args = SettingDestinations.highlightPreferenceKey(destination.destination)?.let { key ->
            bundleOf(CommonPreferenceFragment.ARG_HIGHLIGHT_PREFERENCE_KEY to key)
        }
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.settingCategoryHubFragment) {
            navController.navigate(destinationId, args)
        }
    }

    private fun resolveColor(@AttrRes attrRes: Int): Int {
        val typedValue = TypedValue()
        requireContext().theme.resolveAttribute(attrRes, typedValue, true)
        return typedValue.data
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
