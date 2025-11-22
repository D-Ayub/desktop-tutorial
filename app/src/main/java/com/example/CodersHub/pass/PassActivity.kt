package com.example.CodersHub.pass

import android.os.Bundle
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.CodersHub.R

class PassActivity : AppCompatActivity() {
    private lateinit var card1: CardView
    private lateinit var card3: CardView
    private lateinit var card12: CardView
    private lateinit var btnPass: Button

    private var selectedPlan: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.item_course_pass)

        card1 = findViewById<CardView>(R.id.card1)
        card3 = findViewById<CardView>(R.id.card3)
        card12 = findViewById<CardView>(R.id.card12)
        btnPass = findViewById<Button>(R.id.btnSubscribe)

        card1.setOnClickListener { onPlanClicked(it as CardView, 1) }
        card3.setOnClickListener { onPlanClicked(it as CardView, 3) }
        card12.setOnClickListener { onPlanClicked(it as CardView, 12) }

        btnPass.setOnClickListener {
            when (selectedPlan) {
                1 -> startPurchaseFlow("monthly_sku")
                3 -> startPurchaseFlow("quarter_sku")
                12 -> startPurchaseFlow("year_sku")
                else -> {
                    btnPass.text = "Выбери тариф"
                }
            }
        }
    }
    private fun onPlanClicked(card: CardView, plan: Int) {
        if (selectedPlan == plan) return

        when (selectedPlan) {
            1 -> setCardSelected(card1, false)
            3 -> setCardSelected(card3, false)
            12 -> setCardSelected(card12, false)
        }

        selectedPlan = plan
        setCardSelected(card, true)

        btnPass.text = when (plan) {
            1 -> "Подписаться — 429₽"
            3 -> "Подписаться — 339₽ / мес"
            12 -> "Подписаться — 289₽ / мес"
            else -> "Подписаться"
        }
    }

    private fun setCardSelected(card: CardView, selected: Boolean) {
        card.isSelected = selected

        if (selected) {
            card.animate()
                .scaleX(1.03f)
                .scaleY(1.03f)
                .setDuration(180)
                .setInterpolator(DecelerateInterpolator())
                .withLayer()
                .start()
            card.cardElevation = 8f
        } else {
            card.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(180)
                .setInterpolator(DecelerateInterpolator())
                .withLayer()
                .start()
            card.cardElevation = 2f
        }
    }
    private fun startPurchaseFlow(skuId: String) {
        btnPass.isEnabled = false
        btnPass.text = "Открыть экран оплаты ..."
    }
}