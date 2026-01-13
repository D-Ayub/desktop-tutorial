package com.example.CodersHub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.CodersHub.pass.PassActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProSubscriptionActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pro_subscription)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarPro)
        val getProButton = findViewById<Button>(R.id.btnGetPro)
        val manageSubscription = findViewById<TextView>(R.id.tvManageSubscription)

        toolbar.setNavigationOnClickListener { finish() }

        getProButton.setOnClickListener {
            startActivity(Intent(this, PassActivity::class.java))
            finish()
        }

        manageSubscription.setOnClickListener {
            Toast.makeText(this, R.string.profile_pro_success, Toast.LENGTH_SHORT).show()
        }
    }
}

