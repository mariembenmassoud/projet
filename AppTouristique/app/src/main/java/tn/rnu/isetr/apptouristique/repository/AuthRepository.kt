package tn.rnu.isetr.apptouristique.repository

import android.util.Log
import retrofit2.Response
import tn.rnu.isetr.apptouristique.model.User
import tn.rnu.isetr.apptouristique.network.ApiClient
import tn.rnu.isetr.apptouristique.utils.Result

class AuthRepository {

    companion object {
        private const val TAG = "AuthRepository"
    }

    suspend fun register(email: String, password: String, nom: String, prenom: String): Result<User> {
        return try {
            val body = mapOf(
                "email" to email,
                "password" to password,
                "nom" to nom,
                "prenom" to prenom
            )
            val response: Response<User> = ApiClient.instance.register(body)

            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Erreur ${response.code()}"
                Log.e(TAG, "Register failed: $errorMsg")
                Result.Failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Register exception: ${e.localizedMessage}", e)
            Result.Failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val body = mapOf("email" to email, "password" to password)
            val response: Response<Map<String, Any>> = ApiClient.instance.login(body)

            if (response.isSuccessful && response.body() != null) {
                val data = response.body()!!
                val userMap = data["user"] as? Map<String, Any>
                    ?: return Result.Failure(Exception("Format de réponse invalide"))

                val user = User(
                    id = (userMap["id"] as? Number)?.toInt(),
                    email = userMap["email"] as? String ?: "",
                    nom = userMap["nom"] as? String ?: "",
                    prenom = userMap["prenom"] as? String ?: ""
                )
                Result.Success(user)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Erreur ${response.code()}"
                Log.e(TAG, "Login failed: $errorMsg")
                Result.Failure(Exception("Identifiants incorrects"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Login exception: ${e.localizedMessage}", e)
            Result.Failure(e)
        }
    }
}