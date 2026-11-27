package com.example.profildeveloppeur.ui

import androidx.lifecycle.ViewModel
import com.example.profildeveloppeur.data.Projet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Gère l'état principal de l'écran profil.
// Il ne connaît pas Compose : il reçoit des événements et publie un nouvel état.
class ProfilViewModel : ViewModel() {

    // État modifiable : privé, seul le ViewModel peut le changer
    private val _uiState = MutableStateFlow(ProfilUiState())

    // Version publique en lecture seule, observée par l'interface
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    fun onRechercheChange(texte: String) {
        _uiState.update { it.copy(recherche = texte).avecProjetsFiltres() }
    }

    fun onFavoriClick(idProjet: Int) {
        _uiState.update { etat ->
            val favoris = if (idProjet in etat.projetsFavoris) {
                etat.projetsFavoris - idProjet
            } else {
                etat.projetsFavoris + idProjet
            }
            etat.copy(projetsFavoris = favoris).avecProjetsFiltres()
        }
    }

    fun onFiltreFavorisClick() {
        _uiState.update { it.copy(favorisUniquement = !it.favorisUniquement).avecProjetsFiltres() }
    }

    fun onEffacerRecherche() {
        onRechercheChange("")
    }

    // Recalcule la liste affichée à partir de la recherche et du filtre favoris
    private fun ProfilUiState.avecProjetsFiltres(): ProfilUiState {
        val texte = recherche.trim()
        val projets = profil.projets
            .filter { projet -> texte.isEmpty() || projet.correspondA(texte) }
            .filter { projet -> !favorisUniquement || projet.id in projetsFavoris }
        return copy(projetsAffiches = projets)
    }

    // Recherche dans le titre, les technologies, la description et l'année
    private fun Projet.correspondA(texte: String): Boolean =
        titre.contains(texte, ignoreCase = true) ||
            technologies.any { it.contains(texte, ignoreCase = true) } ||
            description.contains(texte, ignoreCase = true) ||
            annee.contains(texte, ignoreCase = true)
}
