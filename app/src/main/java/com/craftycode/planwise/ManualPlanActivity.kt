package com.craftycode.planwise

import android.graphics.Typeface
import android.os.Bundle
import android.text.Html
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.craftycode.planwise.data.Plan
import com.craftycode.planwise.data.PlanDatabase
import com.google.android.material.button.MaterialButtonToggleGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManualPlanActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var planInput: EditText
    private lateinit var roleToggleGroup: MaterialButtonToggleGroup
    private var selectedRole = "student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_plan)

        titleInput = findViewById(R.id.manual_plan_title)
        planInput = findViewById(R.id.manual_plan_input)
        roleToggleGroup = findViewById(R.id.manual_role_toggle_group)

        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        roleToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                selectedRole = when (checkedId) {
                    R.id.manual_btn_general -> "general"
                    R.id.manual_btn_professional -> "professional"
                    else -> "student"
                }
            }
        }

        findViewById<ImageButton>(R.id.btn_bold).setOnClickListener { toggleStyle(Typeface.BOLD) }
        findViewById<ImageButton>(R.id.btn_italic).setOnClickListener { toggleStyle(Typeface.ITALIC) }
        findViewById<ImageButton>(R.id.btn_underline).setOnClickListener { toggleUnderline() }
        
        findViewById<TextView>(R.id.btn_style_heading).setOnClickListener { applyParagraphStyle(1.5f, Typeface.BOLD) }
        findViewById<TextView>(R.id.btn_style_subheading).setOnClickListener { applyParagraphStyle(1.25f, Typeface.BOLD) }
        findViewById<TextView>(R.id.btn_style_normal).setOnClickListener { applyParagraphStyle(1.0f, Typeface.NORMAL) }
        
        findViewById<ImageButton>(R.id.btn_bullet).setOnClickListener { applyBullet() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_save_manual_plan).setOnClickListener {
            savePlan()
        }
    }

    private fun savePlan() {
        val title = titleInput.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a title for your plan.", Toast.LENGTH_SHORT).show()
            return
        }

        val htmlString = Html.toHtml(planInput.text, Html.TO_HTML_PARAGRAPH_LINES_CONSECUTIVE).trim()
        
        if (htmlString.isEmpty() || htmlString == "<p><br></p>") {
            Toast.makeText(this, "Please write something before saving.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val plan = Plan(
                    goal = title, // Save the title as the goal
                    deadline = 1,
                    dailyHours = 1,
                    role = selectedRole,
                    topics = "",
                    planText = htmlString,
                    createdAt = System.currentTimeMillis()
                )
                
                withContext(Dispatchers.IO) {
                    PlanDatabase.getDatabase(this@ManualPlanActivity).planDao().insertPlan(plan)
                }
                
                Toast.makeText(this@ManualPlanActivity, "✅ Plan saved successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@ManualPlanActivity, "❌ Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleStyle(style: Int) {
        val start = planInput.selectionStart
        val end = planInput.selectionEnd
        if (start == end) return 

        val text = planInput.text as Spannable
        val spans = text.getSpans(start, end, StyleSpan::class.java)
        
        var hasStyle = false
        for (span in spans) {
            if (span.style == style) {
                text.removeSpan(span)
                hasStyle = true
                break
            }
        }
        if (!hasStyle) {
            text.setSpan(StyleSpan(style), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun toggleUnderline() {
        val start = planInput.selectionStart
        val end = planInput.selectionEnd
        if (start == end) return

        val text = planInput.text as Spannable
        val spans = text.getSpans(start, end, UnderlineSpan::class.java)
        if (spans.isNotEmpty()) {
            text.removeSpan(spans[0])
        } else {
            text.setSpan(UnderlineSpan(), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun applyParagraphStyle(sizeMultiplier: Float, typefaceStyle: Int) {
        val text = planInput.text as SpannableStringBuilder
        val selection = planInput.selectionStart
        
        var lineStart = selection
        var lineEnd = selection
        while (lineStart > 0 && text[lineStart - 1] != '\n') lineStart--
        while (lineEnd < text.length && text[lineEnd] != '\n') lineEnd++
        
        val sizeSpans = text.getSpans(lineStart, lineEnd, RelativeSizeSpan::class.java)
        val styleSpans = text.getSpans(lineStart, lineEnd, StyleSpan::class.java)
        for (span in sizeSpans) text.removeSpan(span)
        for (span in styleSpans) text.removeSpan(span)
        
        if (sizeMultiplier != 1.0f) {
            text.setSpan(RelativeSizeSpan(sizeMultiplier), lineStart, lineEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        if (typefaceStyle != Typeface.NORMAL) {
            text.setSpan(StyleSpan(typefaceStyle), lineStart, lineEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun applyBullet() {
        val text = planInput.text as SpannableStringBuilder
        val selection = planInput.selectionStart
        
        var lineStart = selection
        while (lineStart > 0 && text[lineStart - 1] != '\n') lineStart--
        
        if (lineStart < text.length && (lineStart == 0 || text[lineStart - 1] == '\n')) {
            text.insert(lineStart, "• ")
            planInput.setSelection(selection + 2)
        }
    }
}