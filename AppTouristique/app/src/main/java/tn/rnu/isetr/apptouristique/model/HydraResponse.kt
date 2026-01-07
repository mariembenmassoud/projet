package tn.rnu.isetr.apptouristique.model

data class HydraResponse<T>(
    val member: List<T>? = emptyList(),
    val totalItems: Int? = 0
)
