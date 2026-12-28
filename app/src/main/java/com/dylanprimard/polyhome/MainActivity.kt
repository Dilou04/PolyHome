package com.dylanprimard.polyhome

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val authURL = "https://polyhome.lesmoulinsdudev.com/api/users/auth"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_activity)

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener{
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        btnLogin.setOnClickListener{
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Remplis l'identifiant et le mot de passe", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            btnLogin.isEnabled = false
            val body = LoginRequest(login= login, password= password)

            Api().post<LoginRequest, AuthRequest>(
                path = authURL,
                data= body,
                onSuccess = {responseCode, authResponse ->
                    runOnUiThread{
                        btnLogin.isEnabled = true
                        when (responseCode){
                            200 -> {
                                val token = authResponse?.token
                                if(token.isNullOrBlank()){
                                    Toast.makeText(this, "Token manquant dans la réponse", Toast.LENGTH_SHORT).show()
                                    return@runOnUiThread
                                }
                                saveToken(token)
                                Toast.makeText(this, "Connexion réussie", Toast.LENGTH_SHORT).show()

                                //TODO: Rediriger vers la page d'accueil de polyhome
                                val intent = Intent(this, HomeActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                            400 -> {
                                Toast.makeText(this, "LEs données fournies sont incorrectes", Toast.LENGTH_SHORT).show()
                            }
                            404 -> {
                                etLogin.error = "Identifiant ou mot de passe invalide"
                                Toast.makeText(this, "Aucun utilisateur ne correspond aux identifiants données", Toast.LENGTH_SHORT).show()
                            }
                            else ->{
                                Toast.makeText(this, "Erreur serveur ($responseCode)", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )
        }
    }
    private fun saveToken(token: String){
        val prefs = getSharedPreferences("polyhome_prefs", MODE_PRIVATE) //ouvre ou créer un petite zone de stockage que seule l'aaplication peut modifier ou lire
        prefs.edit().putString("auth_token", token).apply() //On ouvre un éditeur pour enregistrer le token sous la clé auth_token puis on sauvegarde
    }
}

data class LoginRequest(
    val login: String,
    val password: String
)

data class AuthRequest(
    val token: String
)