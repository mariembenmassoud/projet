package tn.rnu.isetr.apptouristique.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.rnu.isetr.apptouristique.databinding.ActivityRegisterBinding
import tn.rnu.isetr.apptouristique.model.User
import tn.rnu.isetr.apptouristique.repository.AuthRepository
import tn.rnu.isetr.apptouristique.utils.Constants
import tn.rnu.isetr.apptouristique.utils.Result
import tn.rnu.isetr.apptouristique.MainActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val repository = AuthRepository()
    private var isRegistering = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            if (isRegistering) return@setOnClickListener

            val nom = binding.nom.text.toString().trim()
            val prenom = binding.prenom.text.toString().trim()
            val email = binding.email.text.toString().trim()
            val password = binding.password.text.toString().trim()

            if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerUser(nom, prenom, email, password)
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser(nom: String, prenom: String, email: String, password: String) {
        isRegistering = true
        binding.btnRegister.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.register(email, password, nom, prenom)
            withContext(Dispatchers.Main) {
                isRegistering = false
                binding.btnRegister.isEnabled = true

                when (result) {
                    is Result.Success -> {
                        val user = result.data
                        if (user != null) {
                            Toast.makeText(
                                this@RegisterActivity,
                                "Inscription réussie ! Bienvenue ${user.nom} !",
                                Toast.LENGTH_LONG
                            ).show()
                            launchMainApp(user)
                        } else {
                            Toast.makeText(this@RegisterActivity, "Erreur interne", Toast.LENGTH_LONG).show()
                        }
                    }
                    is Result.Failure -> {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Échec de l'inscription : ${result.exception.message ?: "Erreur inconnue"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun launchMainApp(user: User) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(Constants.EXTRA_USER, user)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}