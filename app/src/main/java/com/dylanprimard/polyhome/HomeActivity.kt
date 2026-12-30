package com.dylanprimard.polyhome

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.format.TextStyle

class HomeActivity: AppCompatActivity() {
    private lateinit var authToken : String

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_activity)

        val prefs= getSharedPreferences("polyhome_prefs", MODE_PRIVATE)
        authToken = prefs.getString("auth_token", "").orEmpty()

        //Branche les clics sur les boutons à la méthode qui met a jour l'onglet actif
        findViewById<View>(R.id.tab_users).setOnClickListener{ selectTab(R.id.tab_users) }
        findViewById<View>(R.id.tab_devices).setOnClickListener { selectTab(R.id.tab_devices) }
        findViewById<View>(R.id.tab_home).setOnClickListener { selectTab(R.id.tab_home) }

        //Au premiers affichage on arrive sur la page de périphériques
        if(savedInstanceState == null){
            selectTab(R.id.tab_devices)
        }
    }

    //Met à jour l'apparence de la liquid bar selon là où on clique
    private fun selectTab(tabId: Int){
        val tabs = listOf(
            R.id.tab_users to Triple(R.id.ivUsers, R.id.tvUsers, R.id.tab_users),
            R.id.tab_devices to Triple(R.id.ivDevices, R.id.tvDevices, R.id.tab_devices),
            R.id.tab_home to Triple(R.id.ivHome, R.id.tvHome, R.id.tab_home)
        )

        //Parcourt de chaque onglet pour appliqué l'état actif ou inactif
        tabs.forEach { (containerId, ids) ->
            val isSelected = containerId == tabId

            //Récupère les vues de l'onglet dans le layout
            val container = findViewById<View>(containerId) //Permet de recupérer le container entier
            val icon = findViewById<ImageView>(ids.first) //Permet de récuperer l'image du container
            val label = findViewById<TextView>(ids.second) //Permet de récuperer le texte du container

            container.isSelected = isSelected
            container.alpha = if(isSelected){
                1.0f
            }
            else {
                0.55f
            }
        }
    }

}