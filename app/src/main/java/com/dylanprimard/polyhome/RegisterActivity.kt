package com.dylanprimard.polyhome

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity: AppCompatActivity() {
    private val registerURL = "https://polyhome.lesmoulinsdudev.com/api/users/register"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.register_activity)

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnCreateAccount = findViewById<Button>(R.id.btnRegister)

        btnCreateAccount.setOnClickListener{
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if(login.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Rempli l'identifiant et le mot de passe", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnCreateAccount.isEnabled = false
            val body = RegisterRequest(login = login, password = password)

            Api().post<RegisterRequest>(
                path = registerURL,
                data = body,
                onSuccess = { responseCode -> runOnUiThread{
                    btnCreateAccount.isEnabled = true
                    when (responseCode){
                        200 -> {
                            Toast.makeText(this, "Compte créé avec succès", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                        409 -> {
                            etLogin.error = "Lees identifiants doivent être différents"
                            Toast.makeText(this, "Cet identifiant existe déjà: les identifiants doivent être différents", Toast.LENGTH_SHORT).show()
                        }
                        400 -> {
                            Toast.makeText(this, "Données fournies incorectes", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            Toast.makeText(this, "Erreur serveur ($responseCode)", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                }
            )
        }
    }
}

data class RegisterRequest(
    val login: String,
    val password: String
)