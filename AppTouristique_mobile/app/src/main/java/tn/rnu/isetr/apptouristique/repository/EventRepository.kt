package tn.rnu.isetr.apptouristique.repository

import android.util.Log
import tn.rnu.isetr.apptouristique.model.Evenement
import tn.rnu.isetr.apptouristique.model.HydraResponse
import tn.rnu.isetr.apptouristique.network.ApiClient
import tn.rnu.isetr.apptouristique.utils.Result

class EventRepository {
    private val api = ApiClient.instance

    companion object {
        private const val TAG = "EventRepository"
    }

    suspend fun getEvenements(): Result<List<Evenement>> {
        return try {
            val response = api.getEvenements()
            if (response.isSuccessful && response.body() != null) {

                val member = response.body()?.member ?: emptyList()
                Log.d(TAG, "Événements reçus : ${member.size}")
                Result.Success(member)
            } else {
                val error = response.errorBody()?.string() ?: "Erreur inconnue"
                Log.e(TAG, "Erreur API : $error")
                Result.Failure(Exception("Impossible de charger les événements"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception réseau : ${e.message}", e)
            Result.Failure(e)
        }
    }

}