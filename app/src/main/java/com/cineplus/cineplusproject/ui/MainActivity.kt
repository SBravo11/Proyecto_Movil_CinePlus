package com.cineplus.cineplusproject.ui

import android.os.Bundle
import android.view.LayoutInflater
//import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.cineplus.cineplusproject.R
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
import com.cineplus.cineplusproject.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Desde Activity
        val navHostFragments:NavHostFragment = supportFragmentManager //administrador de fragmentos
            .findFragmentById(R.id.navHostFragment) as NavHostFragment //encontramos el fragmento donde esta el hostNav
                                                                        //y lo converitmos a
        val controladorNav = navHostFragments.navController

        binding.bnFragments.setupWithNavController(controladorNav)

    }
}