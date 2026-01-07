package tn.rnu.isetr.apptouristique

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import tn.rnu.isetr.apptouristique.databinding.ActivityMainBinding
import tn.rnu.isetr.apptouristique.ui.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Récupération sécurisée du NavHostFragment
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as? NavHostFragment

        if (navHostFragment != null) {
            val navController = navHostFragment.navController

            // Liaison de la BottomNavigationView avec le NavController
            binding.bottomNav.setupWithNavController(navController)

            Toast.makeText(this, "Bienvenue dans l'application touristique !", Toast.LENGTH_SHORT).show()
        } else {
            // Fallback en cas d'erreur critique (très rare, mais sécurité maximale)
            Toast.makeText(this, "Erreur de navigation. Chargement du fragment principal...", Toast.LENGTH_LONG).show()

            supportFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, HomeFragment())
                .commit()
        }
    }
}