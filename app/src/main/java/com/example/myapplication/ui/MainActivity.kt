package com.example.myapplication.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.databinding.ActivityMainBinding
import com.example.myapplication.ui.fragment.BerandaFragment
import com.example.myapplication.ui.fragment.DeteksiFragment
import com.example.myapplication.ui.fragment.PanduanFragment
import com.example.myapplication.ui.fragment.RiwayatFragment
import com.example.myapplication.ui.fragment.TentangFragment
import com.example.myapplication.util.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isNavigating = false
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        if (!sessionManager.isLoggedIn()) {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        if (savedInstanceState == null) {
            navigateTo(R.id.nav_beranda)
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (!isNavigating) {
                navigateTo(item.itemId)
            }
            true
        }
    }

    fun navigateTo(itemId: Int) {
        val fragment: Fragment = when (itemId) {
            R.id.nav_beranda -> BerandaFragment()
            R.id.nav_deteksi -> DeteksiFragment()
            R.id.nav_riwayat -> RiwayatFragment()
            R.id.nav_panduan -> PanduanFragment()
            R.id.nav_tentang -> TentangFragment()
            else -> BerandaFragment()
        }

        val title = when (itemId) {
            R.id.nav_beranda -> "Beranda"
            R.id.nav_deteksi -> "Deteksi Label"
            R.id.nav_riwayat -> "Riwayat Deteksi"
            R.id.nav_panduan -> "Panduan Label"
            R.id.nav_tentang -> "Tentang Aplikasi"
            else -> getString(R.string.app_name)
        }
        supportActionBar?.title = title

        if (binding.bottomNav.selectedItemId != itemId) {
            isNavigating = true
            binding.bottomNav.selectedItemId = itemId
            isNavigating = false
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    fun logout() {
        sessionManager.logout()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
