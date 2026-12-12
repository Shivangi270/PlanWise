package com.craftycode.planwise

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class PlanChoiceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plan_choice)

        // Add a back button in the XML with ID btn_back
        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }

        findViewById<CardView>(R.id.card_manual).setOnClickListener {
            startActivity(Intent(this, ManualPlanActivity::class.java))
        }

        findViewById<CardView>(R.id.card_ai).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }
}