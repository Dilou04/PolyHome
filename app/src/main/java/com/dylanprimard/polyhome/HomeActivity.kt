package com.dylanprimard.polyhome

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.time.format.TextStyle

class HomeActivity: AppCompatActivity() {
    private lateinit var authToken : String
    private lateinit var rvHouses : RecyclerView
    private lateinit var houseAdapter: HouseAdapter //Lien entre les données HouseItem et les cartes

    private val housesURL = "https://polyhome.lesmoulinsdudev.com/api/houses"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_activity)

        val prefs= getSharedPreferences("polyhome_prefs", MODE_PRIVATE)
        authToken = prefs.getString("auth_token", "").orEmpty()

        //Initialisation de recyclerView en liste verticale
        rvHouses = findViewById(R.id.rvHouses)
        rvHouses.layoutManager = LinearLayoutManager(this)

        //Création de l'adaptateur avec le callback éxécuté au clic sur une maison
        houseAdapter = HouseAdapter{ house ->
            prefs.edit().putInt("selected_house_id", house.houseId).apply()
            Toast.makeText(this, "Maison #${house.houseId} sélectionnée", Toast.LENGTH_SHORT).show()
            //Ici on connectera la page des périphériques
        }
        rvHouses.adapter = houseAdapter
        //Branche les clics sur les boutons à la méthode qui met a jour l'onglet actif
        findViewById<View>(R.id.tab_users).setOnClickListener{ selectTab(R.id.tab_users) }
        findViewById<View>(R.id.tab_devices).setOnClickListener { selectTab(R.id.tab_devices) }
        findViewById<View>(R.id.tab_home).setOnClickListener { selectTab(R.id.tab_home) }

        //Au premiers affichage on arrive sur la page des maisons
        if(savedInstanceState == null){
            selectTab(R.id.tab_home)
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
            icon.alpha = 1.0f
            label.alpha = 1.0f
        }
        //Gère l'affichage du contenu selon l'onglet actif
        when (tabId){
            R.id.tab_home -> {
                rvHouses.visibility = View.VISIBLE
                loadHouses()
            }
            else -> {
                rvHouses.visibility = View.GONE
            }
        }
    }

    //Appel l'API et met a jour l'adaptateur
    private fun loadHouses(){
        if (authToken.isBlank()){
            Toast.makeText(this, "Token manquant, reconnecte toi", Toast.LENGTH_SHORT).show()
            return
        }

        Api().get<List<HouseItem>>(
            path = housesURL,
            securityToken = authToken,
            onSuccess = {responseCode, house ->
                runOnUiThread {
                    when(responseCode){
                        200 -> houseAdapter.submitList(house.orEmpty())
                        403 -> Toast.makeText(this, "Token invalide (403)", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this, "Erreur serveur ($responseCode)",Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}