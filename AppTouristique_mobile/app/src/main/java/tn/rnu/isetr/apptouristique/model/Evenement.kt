package tn.rnu.isetr.apptouristique.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Evenement(
    val id: Int,
    val titre: String,
    val description: String,
    val date: String,
    val image: String?,
    val categorie: String?,
    val lieux: String?,
    val prix: Double?,
    val placesTotales: Int,
    val placesReservees: Int,
    val placesDisponibles: Int
) : Parcelable