package tn.rnu.isetr.apptouristique.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import tn.rnu.isetr.apptouristique.R
import tn.rnu.isetr.apptouristique.databinding.FragmentProfileBinding
import tn.rnu.isetr.apptouristique.model.User
import tn.rnu.isetr.apptouristique.ui.LoginActivity  // Import corrigé
import tn.rnu.isetr.apptouristique.utils.Constants

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var user: User

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Récupération sécurisée de l'utilisateur
        user = arguments?.getParcelable("CURRENT_USER")
            ?: User(nom = "Touriste", prenom = "", email = "exemple@test.com")

        // Affichage du nom
        binding.tvWelcome.text = "Bienvenue, ${user.nom} ${user.prenom} !"

        // Bouton Profil Facebook
        binding.btnFacebook.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/"))
            startActivity(intent)
        }

        // Bouton Envoyer mail au directeur
        binding.btnMail.setOnClickListener {
            sendEmail()
        }

        // Bouton Déconnexion
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    private fun sendEmail() {
        val desti = Constants.DIRECTEUR_EMAIL
        val subject = "Informations de mon compte (${user.email})"
        val body = """
            Bonjour M. le Directeur,
            
            Voici les informations de mon compte :
            - Nom : ${user.nom} ${user.prenom}
            - Email : ${user.email}
            
            Cordialement.
        """.trimIndent()

        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(desti))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }

        try {
            startActivity(Intent.createChooser(emailIntent, "Choisir une application mail"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Aucune application mail installée", Toast.LENGTH_LONG).show()
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Déconnexion")
            .setMessage("Êtes-vous sûr de vouloir vous déconnecter ?")
            .setPositiveButton("Oui") { _, _ ->
                // Retour à LoginActivity avec nettoyage de la pile
                val intent = Intent(requireActivity(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Annuler", null)
            .setIcon(R.drawable.ic_logout)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}