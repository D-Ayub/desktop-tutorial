package com.example.CodersHub

import android.content.Intent
import android.os.Bundle
import androidx.annotation.IdRes
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.CodersHub.chatbot.SupportFragment
import com.example.CodersHub.ui.HomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bottomNav = findViewById(R.id.bottomNavigation)

        openFragment(HomeFragment()) // стартовый экран

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> openFragment(HomeFragment())
                R.id.nav_learn -> openFragment(LearnFragment())
                R.id.nav_support -> openFragment(SupportFragment())
                R.id.nav_profile -> openFragment(ProfileFragment())
            }
            true
        }

        // Проверяем, нужно ли переключиться на вкладку "Обучение"
        if (intent.getBooleanExtra("select_learn_tab", false)) {
            selectLearnTab()
        }
    }



    fun selectLearnTab() {
        selectTab(R.id.nav_learn)
    }

    fun selectHomeTab() {
        selectTab(R.id.nav_home)
    }

    fun selectSupportTab() {
        selectTab(R.id.nav_support)
    }

    private fun openFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun selectTab(@IdRes tabId: Int) {
        if (::bottomNav.isInitialized) {
            bottomNav.selectedItemId = tabId
        }
    }
}
