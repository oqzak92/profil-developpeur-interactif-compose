package com.example.profildeveloppeur.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.profildeveloppeur.data.Profil
import com.example.profildeveloppeur.data.Projet
import com.example.profildeveloppeur.data.profilZakariya
import com.example.profildeveloppeur.ui.components.BarreFiltres
import com.example.profildeveloppeur.ui.components.BarreRecherche
import com.example.profildeveloppeur.ui.components.EnTeteProfil
import com.example.profildeveloppeur.ui.components.MessageAucunProjet
import com.example.profildeveloppeur.ui.components.ProjectCard
import com.example.profildeveloppeur.ui.components.SkillCard
import com.example.profildeveloppeur.ui.components.TitreSection
import com.example.profildeveloppeur.ui.components.ZoneContact
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme

// Container : fait le lien entre le ViewModel et Compose.
// 1. récupère le ViewModel  2. collecte le StateFlow
// 3. passe les valeurs à l'écran  4. passe les fonctions du ViewModel comme callbacks
@Composable
fun ProfilContainer(
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    EcranProfil(
        profil = uiState.profil,
        recherche = uiState.recherche,
        onRechercheChange = viewModel::onRechercheChange,
        onEffacerRecherche = viewModel::onEffacerRecherche,
        favorisUniquement = uiState.favorisUniquement,
        onFiltreFavorisClick = viewModel::onFiltreFavorisClick,
        projetsFavoris = uiState.projetsFavoris,
        onFavoriClick = viewModel::onFavoriClick,
        projetsAffiches = uiState.projetsAffiches,
        onContactClick = onContactClick,
        onPortfolioClick = onPortfolioClick,
        modifier = modifier,
        contentPadding = contentPadding
    )
}

// Écran principal, stateless : il reçoit toutes ses valeurs en paramètres
// et signale les actions de l'utilisateur avec des callbacks.
@Composable
fun EcranProfil(
    profil: Profil,
    recherche: String,
    onRechercheChange: (String) -> Unit,
    onEffacerRecherche: () -> Unit,
    favorisUniquement: Boolean,
    onFiltreFavorisClick: () -> Unit,
    projetsFavoris: Set<Int>,
    onFavoriClick: (Int) -> Unit,
    projetsAffiches: List<Projet>,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { EnTeteProfil(profil = profil) }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                TitreSection(titre = "Compétences", icone = Icons.Filled.Build)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(profil.competences, key = { it.nom }) { competence ->
                        SkillCard(competence = competence)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                TitreSection(titre = "Projets & expériences", icone = Icons.Filled.Star)
            }
            item {
                BarreRecherche(
                    recherche = recherche,
                    onRechercheChange = onRechercheChange,
                    onEffacerRecherche = onEffacerRecherche
                )
            }
            item {
                BarreFiltres(
                    favorisUniquement = favorisUniquement,
                    onFiltreFavorisClick = onFiltreFavorisClick,
                    nombreProjets = projetsAffiches.size
                )
            }
            if (projetsAffiches.isEmpty()) {
                item { MessageAucunProjet(favorisUniquement = favorisUniquement) }
            }
            items(projetsAffiches, key = { it.id }) { projet ->
                ProjectCard(
                    projet = projet,
                    estFavori = projet.id in projetsFavoris,
                    onFavoriClick = { onFavoriClick(projet.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                TitreSection(titre = "Contact", icone = Icons.Filled.Email)
            }
            item {
                ZoneContact(
                    profil = profil,
                    onContactClick = onContactClick,
                    onPortfolioClick = onPortfolioClick
                )
            }
        }
    }
}

// ---------- Previews de l'écran (stateless, sans ViewModel) ----------

// Preview 1 : recherche vide, tous les projets affichés, aucun favori
@Preview(name = "1 - Tous les projets", showBackground = true, widthDp = 380, heightDp = 1700)
@Composable
fun PreviewEcranTousLesProjets() {
    ProfilDeveloppeurTheme(darkTheme = false) {
        EcranProfil(
            profil = profilZakariya,
            recherche = "",
            onRechercheChange = {},
            onEffacerRecherche = {},
            favorisUniquement = false,
            onFiltreFavorisClick = {},
            projetsFavoris = emptySet(),
            onFavoriClick = {},
            projetsAffiches = profilZakariya.projets,
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}

// Preview 2 : recherche active, filtre favoris activé, plusieurs favoris (thème sombre)
@Preview(
    name = "2 - Recherche + favoris (sombre)",
    showBackground = true,
    widthDp = 380,
    heightDp = 1200,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun PreviewEcranRechercheFavoris() {
    val favoris = setOf(2, 3, 5)
    val recherche = "Compose"
    val affiches = profilZakariya.projets.filter { projet ->
        projet.id in favoris && projet.technologies.any { it.contains(recherche, ignoreCase = true) }
    }
    ProfilDeveloppeurTheme(darkTheme = true) {
        EcranProfil(
            profil = profilZakariya,
            recherche = recherche,
            onRechercheChange = {},
            onEffacerRecherche = {},
            favorisUniquement = true,
            onFiltreFavorisClick = {},
            projetsFavoris = favoris,
            onFavoriClick = {},
            projetsAffiches = affiches,
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}

// Preview 3 : aucun résultat (message de liste vide)
@Preview(name = "3 - Aucun résultat", showBackground = true, widthDp = 380, heightDp = 1100)
@Composable
fun PreviewEcranAucunResultat() {
    ProfilDeveloppeurTheme(darkTheme = false) {
        EcranProfil(
            profil = profilZakariya,
            recherche = "Swift",
            onRechercheChange = {},
            onEffacerRecherche = {},
            favorisUniquement = false,
            onFiltreFavorisClick = {},
            projetsFavoris = setOf(1),
            onFavoriClick = {},
            projetsAffiches = emptyList(),
            onContactClick = {},
            onPortfolioClick = {}
        )
    }
}
