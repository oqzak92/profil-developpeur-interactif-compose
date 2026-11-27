# Profil développeur interactif

Troisième version de mon application **Profil développeur** (Kotlin + Jetpack Compose), rendue
interactive avec la gestion de l'état : `remember`, State Hoisting, `ViewModel` et `StateFlow`.

> Versions précédentes (dépôts conservés pour la notation) :
> [profil-developpeur-compose](https://github.com/oqzak92/profil-developpeur-compose) et
> [profil-developpeur-ui-compose](https://github.com/oqzak92/profil-developpeur-ui-compose)

## Captures d'écran

| Projets et favoris | Recherche + favoris uniquement (sombre) | Contact affiché (état local) |
|---|---|---|
| ![Favoris](screenshots/profil-favoris.png) | ![Recherche](screenshots/recherche-favoris-sombre.png) | ![Contact](screenshots/contact-affiche.png) |

## Description de l'application

L'application affiche mon profil (en-tête, compétences, projets, contact) et devient un petit
portfolio interactif. L'utilisateur peut maintenant :

- **rechercher un projet** par titre, technologie, description ou année ; la liste se met à jour à
  chaque lettre tapée (bouton ✕ pour effacer la recherche) ;
- **ajouter ou retirer un projet des favoris** avec le cœur de chaque carte (cœur plein = favori) ;
- **afficher uniquement les favoris** avec le filtre « Favoris uniquement » ;
- voir le **nombre de projets affichés** (« 1 projet affiché », « 5 projets affichés »), qui suit la
  recherche et le filtre ; un message s'affiche si aucun projet ne correspond ;
- **afficher ou masquer les informations de contact** (email, localisation, portfolio).

Les données restent locales (`data/Profil.kt`). Chaque projet a maintenant un `id`.

## États gérés par l'application

État principal, dans `ProfilUiState` (géré par le ViewModel) :

| État | Type | Rôle |
|---|---|---|
| `profil` | `Profil` | données du développeur (locales) |
| `recherche` | `String` | texte du champ de recherche |
| `favorisUniquement` | `Boolean` | filtre « favoris uniquement » actif ou non |
| `projetsFavoris` | `Set<Int>` | identifiants des projets favoris |
| `projetsAffiches` | `List<Projet>` | liste filtrée réellement affichée |

État local, dans `ZoneContact` : `afficherContact` (`Boolean`).

## État local

> Quel état avez-vous conservé directement dans un composable et pourquoi ?

J'ai gardé `afficherContact` dans le composable `ZoneContact`, avec
`rememberSaveable { mutableStateOf(false) }`. Il sert seulement à afficher ou masquer les
coordonnées dans cette carte : aucune autre partie de l'écran n'en a besoin et il ne change pas les
données de l'application. C'est un simple état d'interface, donc il n'a pas sa place dans le
ViewModel. J'utilise `rememberSaveable` plutôt que `remember` pour que la carte reste ouverte après
une rotation de l'écran.

## State Hoisting

> Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?

`EcranProfil` ne crée aucun état principal : il ne contient ni `remember` pour la recherche ou les
favoris, ni référence au ViewModel. Il reçoit tout en paramètres (`recherche`, `favorisUniquement`,
`projetsFavoris`, `projetsAffiches`…) et signale chaque action avec un callback
(`onRechercheChange`, `onFiltreFavorisClick`, `onFavoriClick`, `onEffacerRecherche`). L'état a été
« remonté » au-dessus de lui : les données descendent, les événements remontent. C'est pour ça que
les previews peuvent l'afficher dans n'importe quel état, juste en changeant les paramètres.

## ViewModel

> Quel est le rôle de votre ViewModel dans cette application ?

`ProfilViewModel` gère l'état principal de l'écran et les actions associées. Il contient le
`ProfilUiState`, et une fonction par action de l'utilisateur : `onRechercheChange`, `onFavoriClick`,
`onFiltreFavorisClick`, `onEffacerRecherche`. Après chaque action, il recalcule la liste des projets
affichés (fonction privée `avecProjetsFiltres()`, qui combine recherche et filtre favoris). Il ne
dépend pas de Compose, et son état survit à la rotation de l'écran.

## StateFlow

> Comment l'interface est-elle informée lorsqu'un état change ?

Dans le ViewModel, l'état est dans un `MutableStateFlow` **privé** (`_uiState`) : lui seul peut le
modifier. Il expose une version **publique en lecture seule** : `uiState = _uiState.asStateFlow()`.
Quand l'utilisateur fait une action, le ViewModel crée un nouvel état avec
`_uiState.update { it.copy(...) }`. Le `StateFlow` publie alors cette nouvelle valeur. Dans
`ProfilContainer`, `viewModel.uiState.collectAsState()` observe ce flux : à chaque nouvelle valeur,
Compose recompose l'écran avec le nouvel état, et l'interface se met à jour toute seule.

```
EcranProfil --(événement)--> ProfilViewModel --(nouvel état, StateFlow)--> ProfilContainer --> EcranProfil
```

## Organisation du code

```
app/src/main/java/com/example/profildeveloppeur/
├── MainActivity.kt                    // Scaffold + ProfilContainer
├── data/Profil.kt                     // data classes Profil, Competence, Projet (avec id) + données locales
├── ui/ProfilUiState.kt                // état de l'écran
├── ui/ProfilViewModel.kt              // ViewModel + StateFlow
├── ui/EcranProfil.kt                  // ProfilContainer, EcranProfil (stateless), previews
├── ui/components/ProfilComposants.kt  // composables réutilisables
└── ui/theme/                          // Color.kt, Theme.kt, Type.kt, Shape.kt
```

| Élément | Rôle |
|---|---|
| `ProfilViewModel` | gère l'état principal et les actions (recherche, favoris, filtre) |
| `ProfilUiState` | regroupe tout l'état principal de l'écran dans une `data class` |
| `ProfilContainer` | récupère le ViewModel (`viewModel()`), collecte le `StateFlow` et passe valeurs et callbacks à l'écran |
| `EcranProfil` | écran principal stateless (une `LazyColumn`) |
| `ProjectCard` | carte d'un projet, avec le bouton favori (stateless) |
| `BarreRecherche` | champ de recherche avec bouton pour l'effacer |
| `BarreFiltres` | `FilterChip` « Favoris uniquement » + nombre de projets affichés |
| `MessageAucunProjet` | message quand aucun projet ne correspond |
| `ZoneContact` | coordonnées avec l'état local afficher / masquer |
| `EnTeteProfil`, `SkillCard`, `TechnologyChip`, `TitreSection` | composants repris de la version précédente |

## Previews

Les previews utilisent directement `EcranProfil` (stateless), sans ViewModel :

- `PreviewEcranTousLesProjets` : recherche vide, tous les projets affichés, aucun favori (clair) ;
- `PreviewEcranRechercheFavoris` : recherche « Compose », filtre favoris activé, plusieurs favoris
  (sombre) ;
- `PreviewEcranAucunResultat` : recherche sans résultat, avec le message de liste vide.

## Tests réalisés (émulateur)

- recherche « kotlin » → seuls les projets Kotlin restent, le compteur se met à jour ;
- ajout puis retrait d'un favori (le cœur change) ;
- filtre « Favoris uniquement » : 5 → 2 projets ; retirer un favori avec le filtre actif le fait
  disparaître (message « Aucun projet favori… ») ;
- bouton ✕ : la recherche est effacée, 5 projets affichés ;
- « Afficher les informations de contact » puis « Masquer » ;
- thème clair et sombre.

## Lancer le projet

Ouvrir le dossier dans Android Studio et lancer la configuration `app` (ou `./gradlew assembleDebug`).
Aucune API, base de données ni navigation : les données sont locales.
