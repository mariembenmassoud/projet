package tn.rnu.isetr.apptouristique.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.rnu.isetr.apptouristique.auth.AuthManager
import tn.rnu.isetr.apptouristique.databinding.ActivityLoginBinding
import tn.rnu.isetr.apptouristique.model.User
import tn.rnu.isetr.apptouristique.utils.Constants
import tn.rnu.isetr.apptouristique.utils.Result
import tn.rnu.isetr.apptouristique.MainActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()
    private var isProcessing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Magic Link : Connexion/Création avec email seul
        binding.btnLoginEmailOnly.setOnClickListener {
            if (isProcessing) return@setOnClickListener
            val email = binding.email.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer votre email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            sendMagicLink(email)
        }

        // Mot de passe oublié ? (géré en douceur)
        binding.tvForgotPassword.setOnClickListener {
            val email = binding.email.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer votre email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            sendPasswordReset(email)
        }

        // Gestion du lien magique entrant
        handleIncomingLink(intent)
    }

    private fun sendMagicLink(email: String) {
        isProcessing = true
        CoroutineScope(Dispatchers.IO).launch {
            val result = AuthManager.sendMagicLink(email)
            withContext(Dispatchers.Main) {
                isProcessing = false
                when (result) {
                    is Result.Success -> {
                        getSharedPreferences("auth_prefs", MODE_PRIVATE)
                            .edit()
                            .putString("pending_email", email)
                            .apply()
                        Toast.makeText(
                            this@LoginActivity,
                            "Lien magique envoyé ! Vérifiez votre boîte (et les spams).",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    is Result.Failure -> {
                        Toast.makeText(
                            this@LoginActivity,
                            "Erreur réseau. Réessayez.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun sendPasswordReset(email: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = AuthManager.sendPasswordResetEmail(email)
            withContext(Dispatchers.Main) {
                // Message doux même en cas d'erreur reCAPTCHA (dev)
                Toast.makeText(
                    this@LoginActivity,
                    "Si cet email existe, un lien de réinitialisation a été envoyé.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun handleIncomingLink(intent: Intent?) {
        val link = intent?.data?.toString()
        if (link != null && auth.isSignInWithEmailLink(link)) {
            val email = getSharedPreferences("auth_prefs", MODE_PRIVATE)
                .getString("pending_email", null)
            if (email != null) {
                CoroutineScope(Dispatchers.IO).launch {
                    val result = AuthManager.handleMagicLink(email, link)
                    withContext(Dispatchers.Main) {
                        when (result) {
                            is Result.Success -> {
                                Toast.makeText(this@LoginActivity, "Connecté avec succès !", Toast.LENGTH_SHORT).show()
                                launchMainApp(result.data)
                            }
                            is Result.Failure -> {
                                Toast.makeText(this@LoginActivity, "Lien invalide ou expiré.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            } else {
                Toast.makeText(this@LoginActivity, "Email non trouvé pour ce lien.", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleIncomingLink(intent)
    }

    private fun launchMainApp(user: User) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(Constants.EXTRA_USER, user)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}