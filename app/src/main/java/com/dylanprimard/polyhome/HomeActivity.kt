package com.dylanprimard.polyhome

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.accessibility.AccessibilityManagerCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


class HomeActivity: AppCompatActivity() {
    private lateinit var authToken : String
    private lateinit var rvHouses : RecyclerView
    private lateinit var houseAdapter : HouseAdapter //Lien entre les données HouseItem et les cartes
    private lateinit var rvDevices : RecyclerView
    private lateinit var deviceAdapter : DeviceAdapter
    private var selectedHouseId: Int = -1

    private val housesURL = "https://polyhome.lesmoulinsdudev.com/api/houses"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.home_activity)

        val prefs= getSharedPreferences("polyhome_prefs", MODE_PRIVATE)
        authToken = prefs.getString("auth_token", "").orEmpty()
        selectedHouseId = prefs.getInt("selected_house_id", -1)

        //Initialisation de recyclerView en liste verticale
        rvHouses = findViewById(R.id.rvHouses)
        rvHouses.layoutManager = LinearLayoutManager(this)
        rvDevices = findViewById(R.id.rvDevices)
        rvDevices.layoutManager = LinearLayoutManager(this)

        deviceAdapter = DeviceAdapter{device ->
            showDeviceControlDialog(device)
        }

        rvDevices.adapter = deviceAdapter
        //Création de l'adaptateur avec le callback éxécuté au clic sur une maison
        houseAdapter = HouseAdapter{ house ->
            selectedHouseId = house.houseId
            prefs.edit().putInt("selected_house_id", house.houseId).apply()
            Toast.makeText(this, "Maison #${house.houseId} sélectionnée", Toast.LENGTH_SHORT).show()
            selectTab(R.id.tab_devices)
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
                rvDevices.visibility = View.GONE
                loadHouses()
            }
            R.id.tab_devices -> {
                rvHouses.visibility = View.GONE
                rvDevices.visibility = View.VISIBLE
                if(selectedHouseId != -1){
                    loadDevices(selectedHouseId)
                }
                else {
                    Toast.makeText(this, "Sélectionné d'abord une maison", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                rvHouses.visibility = View.GONE
                rvDevices.visibility = View.GONE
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

    private fun showDeviceControlDialog(initialDevice: DeviceItem){
        if (selectedHouseId == -1){
            Toast.makeText(this, "Selectionne d'abord une maison", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_device_control, null)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val tvState = dialogView.findViewById<TextView>(R.id.tvDialogState)
        val layoutShutter = dialogView.findViewById<LinearLayout>(R.id.layoutShutterActions)
        val btnOpenFull = dialogView.findViewById<Button>(R.id.btnOpenFull)
        val btnCloseFull = dialogView.findViewById<Button>(R.id.btnCloseFull)
        val layoutCommands = dialogView.findViewById<LinearLayout>(R.id.layoutCommandButtons)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setNegativeButton("Fermer", null)
            .create()

        fun renderDevice(device: DeviceItem){
            tvTitle.text = "${device.id}"
            val details = buildList{
                device.opening?.let { add("Ouverture : $it")}
                device.power?.let { add("Puissance : $it")}
                if(device.availableCommands.isNotEmpty()){
                    add ("Commandes : ${device.availableCommands.joinToString()}")
                }
            }
            tvState.text = if (details.isNotEmpty()) details.joinToString("\n") else "État indisponible"

            val isShutter = "shutter" in device.type.lowercase() || "shutter" in device.id.lowercase()
            layoutShutter.visibility = if (isShutter) View.VISIBLE else View.GONE

            val openCmd = device.availableCommands.firstOrNull{
                it.equals("OPEN", true) || it.equals("UP", true)
            } ?: "OPEN"
            val closeCmd = device.availableCommands.firstOrNull{
                it.equals("CLOSE", true) || it.equals("DOWN", true)
            } ?: "CLOSE"

            btnOpenFull.setOnClickListener {
                sendDeviceCommand(selectedHouseId, device.id, openCmd){
                    refreshDeviceState(selectedHouseId, device.id, ::renderDevice)
                }
            }

            btnCloseFull.setOnClickListener {
                sendDeviceCommand(selectedHouseId, device.id, closeCmd){
                    refreshDeviceState(selectedHouseId, device.id, ::renderDevice)
                }
            }

            layoutCommands.removeAllViews()
            device.availableCommands.forEach { cmd ->
                val btn = Button(this).apply{
                    text = "Envoyer : $cmd"
                    setOnClickListener{
                        sendDeviceCommand(selectedHouseId, device.id, cmd){
                            refreshDeviceState(selectedHouseId, device.id, ::renderDevice)
                        }
                    }
                }
                layoutCommands.addView(btn)
            }
        }

        renderDevice(initialDevice)
        dialog.show()
        refreshDeviceState(selectedHouseId, initialDevice.id, ::renderDevice)
    }

    private fun refreshDeviceState(
        houseId: Int,
        deviceId: String,
        onUpdated: (DeviceItem) -> Unit
    ){
        val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/$deviceId"
        Api().get<DeviceItem>(
            path = url,
            securityToken = authToken,
            onSuccess = { responseCode, device ->
                runOnUiThread{
                    if (responseCode == 200 && device != null){
                        onUpdated(device)
                    }
                    else if (responseCode == 403){
                        Toast.makeText(this, "Accès refusé (403)", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    private fun sendDeviceCommand(
        houseId: Int,
        deviceID: String,
        command: String,
        onSuccessRefresh:() -> Unit
    ){
        val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices/$deviceID/command"
        Api().post(
            path = url,
            data = DeviceCommandRequest(command = command),
            securityToken = authToken,
            onSuccess = {responseCode ->
                runOnUiThread{
                    when (responseCode){
                        200 -> {
                            Toast.makeText(this, "Command '$command' envoyée", Toast.LENGTH_SHORT).show()
                            loadDevices(houseId)
                            onSuccessRefresh()
                        }
                        403 -> Toast.makeText(this, "Accès refusé (403)", Toast.LENGTH_SHORT).show()
                        else -> Toast.makeText(this, "Errreur commande ($responseCode)", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    private fun loadDevices(houseId: Int){
        if (authToken.isBlank()){
            Toast.makeText(this, "Token manquant, reconnecte toi", Toast.LENGTH_SHORT).show()
            return
        }
        val url = "https://polyhome.lesmoulinsdudev.com/api/houses/$houseId/devices"
        Log.d("POLYHOME_DEBUG", "loadDevices houseId=$houseId")
        Api().get<DevicesResponse>(
            path = url,
            securityToken = authToken,
            onSuccess = {responseCode, response ->
                runOnUiThread {
                    when (responseCode){
                        200 ->{
                            val devices = response?.devices.orEmpty()
                            deviceAdapter.submitDevices(devices)
                            if(devices.isEmpty()) {
                                Toast.makeText(
                                    this,
                                    "Aucun périphériques (instance ouverte ?)",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                        403 -> Toast.makeText(this, "Accèes refusé (403) ou aucune instance ouverte dans le navigateur", Toast.LENGTH_SHORT).show()

                        400 -> Toast.makeText(this, "Requête invalide (400)", Toast.LENGTH_SHORT).show()

                        else -> Toast.makeText(this, "Erreur serveur ($responseCode)", Toast.LENGTH_SHORT).show()
                    }
                }
                Log.d("POLYHOME_DEBUG", "code=$responseCode body=$response")
            }
        )
    }
}