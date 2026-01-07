package tn.rnu.isetr.apptouristique.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import tn.rnu.isetr.apptouristique.model.Evenement
import tn.rnu.isetr.apptouristique.model.HydraResponse
import tn.rnu.isetr.apptouristique.model.User

interface ApiService {

    // AUTH
    @POST("api/register")
    suspend fun register(@Body body: Map<String, String>): Response<User>

    @POST("api/login")
    suspend fun login(@Body body: Map<String, String>): Response<Map<String, Any>>  // ← CORRIGÉ ICI

    // ÉVÉNEMENTS
    @GET("api/evenements")
    suspend fun getEvenements(): Response<HydraResponse<Evenement>>

    @GET("api/evenements/{id}")
    suspend fun getEvenement(@Path("id") id: Int): Response<Evenement>

    // RÉSERVATION
    @POST("api/evenements/{id}/reserve")
    suspend fun reserverPlaces(
        @Path("id") id: Int,
        @Body body: Map<String, Int>
    ): Response<Any>
}