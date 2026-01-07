package tn.rnu.isetr.apptouristique.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: Int? = null,
    val email: String = "",
    val nom: String = "",
    val prenom: String = "",
) : Parcelable