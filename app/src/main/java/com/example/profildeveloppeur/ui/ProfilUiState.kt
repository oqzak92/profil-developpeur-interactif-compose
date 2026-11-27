package com.example.profildeveloppeur.ui

import com.example.profildeveloppeur.data.Profil
import com.example.profildeveloppeur.data.Projet
import com.example.profildeveloppeur.data.profilZakariya

// Tout l'état principal de l'écran, regroupé dans une seule classe.
// L'écran est toujours la "photo" d'un ProfilUiState.
data class ProfilUiState(
    val profil: Profil = profilZakariya,
    val recherche: String = "",
    val favorisUniquement: Boolean = false,
    val projetsFavoris: Set<Int> = emptySet(),
    val projetsAffiches: List<Projet> = profil.projets
)
