package tn.rnu.isetr.apptouristique.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import tn.rnu.isetr.apptouristique.databinding.ItemEventBinding
import tn.rnu.isetr.apptouristique.model.Evenement
import java.text.SimpleDateFormat
import java.util.*

class EventAdapter(
    private val onEventClick: (Evenement) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    private var evenements = listOf<Evenement>()

    fun submitList(newList: List<Evenement>) {
        evenements = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(evenements[position])
    }

    override fun getItemCount() = evenements.size

    inner class EventViewHolder(private val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(event: Evenement) {
            binding.tvEventTitre.text = event.titre
            binding.tvEventCategorie.text = event.categorie ?: "Non classé"

            // Prix
            val prixText = if (event.prix != null && event.prix > 0) "${event.prix} €" else "Gratuit"
            binding.tvPlaces.text = "$prixText • ${event.placesDisponibles} places dispo"

            // Date formatée
            val formattedDate = try {
                val input = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val output = SimpleDateFormat("dd MMMM yyyy • HH:mm", Locale.FRENCH)
                val dateParsed = input.parse(event.date)
                output.format(dateParsed ?: Date())
            } catch (e: Exception) {
                event.date
            }
            binding.tvEventDate.text = formattedDate

            // Image
            val imageUrl = if (event.image?.startsWith("http") == true) {
                event.image
            } else {
                "http://10.0.2.2:8000${event.image ?: ""}"
            }

            Glide.with(binding.root.context)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .centerCrop()
                .into(binding.ivEventImage)

            binding.root.setOnClickListener { onEventClick(event) }
        }
    }
}