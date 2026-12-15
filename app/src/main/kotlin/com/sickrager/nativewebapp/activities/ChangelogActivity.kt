package com.sickrager.nativewebapp.activities

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.sickrager.nativewebapp.R
import com.sickrager.nativewebapp.databinding.ActivityChangelogBinding

// In-app changelog screen, opened from the About page (analogous to the
// used-libraries screen). The content comes from assets/changelog.md, which
// the CI workflow copies from the repository root changelog.md before every
// build, so the in-app changelog always matches the published changelog.
class ChangelogActivity : ToolbarBaseActivity<ActivityChangelogBinding>() {

    override fun inflateBinding(layoutInflater: LayoutInflater): ActivityChangelogBinding =
        ActivityChangelogBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setToolbarTitle(getString(R.string.changelog))

        val container = binding.changelogContainer
        val dp = resources.displayMetrics.density
        val typedArray = obtainStyledAttributes(intArrayOf(android.R.attr.textColorPrimary))
        val textColor = typedArray.getColor(0, Color.BLACK)
        typedArray.recycle()

        val lines = try {
            assets.open("changelog.md").bufferedReader().readLines()
        } catch (e: Exception) {
            emptyList()
        }

        for (rawLine in lines) {
            val line = rawLine.trim()
            when {
                line.startsWith("## Version") ->
                    container.addView(sectionHeader(line.removePrefix("## "), textColor, dp))
                line.startsWith("* ") ->
                    container.addView(bulletEntry(line.removePrefix("* "), textColor, dp))
            }
        }

        if (container.childCount == 0) {
            container.addView(bulletEntry(getString(R.string.changelog_unavailable), textColor, dp))
        }
    }

    private fun sectionHeader(title: String, textColor: Int, dp: Float): TextView {
        val tv = TextView(this)
        tv.text = title
        tv.textSize = 18f
        tv.typeface = Typeface.DEFAULT_BOLD
        tv.setTextColor(textColor)
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = (14 * dp).toInt()
        tv.layoutParams = lp
        return tv
    }

    private fun bulletEntry(text: String, textColor: Int, dp: Float): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 15f
        tv.setTextColor(textColor)
        tv.setLineSpacing(2 * dp, 1f)
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = (4 * dp).toInt()
        tv.layoutParams = lp
        return tv
    }
}
