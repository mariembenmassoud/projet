package tn.rnu.isetr.apptouristique.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tn.rnu.isetr.apptouristique.databinding.FragmentHomeBinding
import tn.rnu.isetr.apptouristique.repository.EventRepository
import tn.rnu.isetr.apptouristique.utils.Result
import android.util.Log

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val repository = EventRepository()
    private lateinit var adapter: EventAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadEvenements()
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter { event ->
            Toast.makeText(requireContext(), "Détail : ${event.titre}", Toast.LENGTH_SHORT).show()
            // TODO : navigation vers fragment détail plus tard
        }
        binding.recyclerEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    private fun loadEvenements() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            val result = repository.getEvenements()
            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE

                when (result) {
                    is Result.Success -> {
                        val list = result.data
                        Log.d("HomeFragment", "Nombre d'événements reçus : ${list.size}")

                        if (list.isEmpty()) {
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.tvEmpty.text = "Aucun événement validé pour le moment"
                        } else {
                            // Force une nouvelle liste pour éviter les problèmes de référence
                            adapter.submitList(list.toList())
                            adapter.notifyDataSetChanged()
                        }
                    }
                    is Result.Failure -> {
                        Log.e("HomeFragment", "Erreur réseau : ${result.exception.message}")
                        Toast.makeText(
                            requireContext(),
                            "Erreur de chargement des événements",
                            Toast.LENGTH_LONG
                        ).show()
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = "Erreur de connexion"
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}