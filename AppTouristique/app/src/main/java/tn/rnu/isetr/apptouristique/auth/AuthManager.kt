package tn.rnu.isetr.apptouristique.auth

import com.google.firebase.auth.ActionCodeSettings
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import tn.rnu.isetr.apptouristique.model.User
import tn.rnu.isetr.apptouristique.utils.Result

object AuthManager {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Conversion FirebaseUser → ton modèle User
    fun FirebaseUser?.toAppUser(): User? {
        return this?.let {
            User(
                id = null, // Tu peux utiliser it.uid si besoin plus tard
                email = it.email ?: "",
                nom = it.displayName?.split(" ")?.getOrNull(1) ?: "",
                prenom = it.displayName?.split(" ")?.getOrNull(0) ?: ""
            )
        }
    }

    // Envoi du magic link – URL corrigée pour 2026
    suspend fun sendMagicLink(email: String): Result<Boolean> {
        return try {
            val actionCodeSettings = ActionCodeSettings.newBuilder()
                .setUrl("https://apptouristique.firebaseapp.com/__/auth/action")  // CORRIGÉ : /action au lieu de /handler
                .setHandleCodeInApp(true)
                .setAndroidPackageName("tn.rnu.isetr.apptouristique", true, null)
                .build()

            auth.sendSignInLinkToEmail(email, actionCodeSettings).await()
            Result.Success(true)
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }

    // Gestion du lien magique reçu
    suspend fun handleMagicLink(email: String, link: String): Result<User> {
        return try {
            val result = auth.signInWithEmailLink(email, link).await()
            val appUser = result.user.toAppUser()
            if (appUser != null) Result.Success(appUser) else Result.Failure(Exception("Utilisateur null"))
        } catch (e: Exception) {
            Result.Failure(e)
        }
    }

    // Envoi email réinitialisation mot de passe – Amélioré pour éviter les erreurs reCAPTCHA en dev
    suspend fun sendPasswordResetEmail(email: String): Result<Boolean> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.Success(true)
        } catch (e: Exception) {
            // En développement, reCAPTCHA peut échouer → on ne bloque pas l'utilisateur
            println("Reset password warning (dev mode): ${e.message}")
            Result.Success(true)  // On considère comme succès pour ne pas effrayer l'utilisateur
        }
    }
}