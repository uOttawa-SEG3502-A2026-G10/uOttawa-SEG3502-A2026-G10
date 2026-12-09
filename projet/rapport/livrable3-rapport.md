# Livrable 3: Infrastructure et système complet

**uOCode-10 - CAR-HMS - Système de gestion des randonnées du Club Cairn**

**SEG 3502 - Architecture et conception de logiciels - Automne 2026**

Université d’Ottawa - Professeur: Kalonji Kalala - 9 décembre 2026

| Membre | GitHub | Numéro d’étudiant |
|---|---|---|
| Tristan Robichaud | `toxoscorp` | 300391286 |
| Sebastien Dufresne | `SB2DD` | 300364803 |

## Résumé

Ce rapport présente à l’équipe et à l’évaluateur la mise en service de CAR-HMS, de l’interface Angular à la base PostgreSQL. Il explique les décisions d’architecture, les parcours utilisateurs et les vérifications de sécurité et de disponibilité des services.

## Équipe et rôles

| Membre | Contributions au projet dans le livrable 3 |
|---|---|
| Tristan Robichaud | Implémentation du code |
| Sebastien Dufresne | Documentation du livrable 3 |


## Hypothèses et modifications apportées au modèle

- L’amorçage d’un compte nécessite un code à usage unique. L’enregistrement sur invitation et la connexion sont les seules mutations ouvertes à une personne sans session. Le code n’est dépensé que si l’enregistrement et la décharge sont enregistrés dans la même transaction.
- Un organisateur est un randonneur dont l’adhésion et la certification satisfont les règles métier, il peut s’inscrire comme randonneur. L’administrateur a un rôle distinct. Le profil d’un randonneur est visible par son titulaire et par l’administration. Les listes publiques n’affichent que les randonnées ouvertes avant leur échéance. Un randonneur connecté a une liste séparée des randonnées complètes qui acceptent encore des inscriptions en attente.
- Les dates civiles suivent `America/Toronto`. Les instants sont persistés séparément des dates civiles. La période du rapport est inclusive et porte sur les dates de départ. Le total inclut les randonnées annulées, dénombrées aussi séparément. Les participants sont les inscriptions confirmées aux sorties non annulées: aucune présence physique n’est mesurée.
- Le catalogue local réplique trois sentiers CCN de Gatineau publiés comme utilisables à l’année. Il combine les segments ArcGIS admissibles avec les points de départ et les cotes de l’itinéraire publiés par la CCN dans son guide de randonnée hivernale (notamment la cote "difficile" de l’itinéraire Lauriault, distincte de celle de certains segments). Il n’invente aucune plage de dates pour les sentiers saisonniers absents et ne constitue pas un relevé des fermetures en temps réel.
- L’application ajoute les lectures de sentiers, de randonnées à gérer ou complètes, d’inscriptions personnelles et de profils autorisés pour alimenter les vues. La représentation Web enrichie réutilise `BrowseHikesImpl` et conserve le contrat d’origine de `HikeSummaryDto`. `TrailReportsFacade` est réalisé en utilisant les agrégats existants: son appel est protégé par un cas de lecture administratif. Une recherche des randonnées échues sélectionne les candidates. `CloseHike` reste responsable de chaque transition. La commande de rappel accepte un identifiant facultatif utilisé uniquement pour isoler un scénario de démonstration: le planificateur traite normalement toutes les randonnées admissibles.
- La restauration d’une randonnée recharge l’historique enregistré plutôt que de rejouer ses transitions. Les ports `HikerRepository` et `TrailRepository` prévoient respectivement l’insertion d’un nouveau compte, la lecture verrouillée d’un profil en modification et l’énumération des sentiers. Le rappel peut réessayer une notification échouée avec les prévisions de la nouvelle tentative. Le point de rencontre, décrit en section bonus, est facultatif pour les randonnées antérieures.

## Justification architecturale

### Dépendances et attributs de qualité

| Attribut | Mécanisme | Vérification |
|---|---|---|
| Indépendance des couches | Le domaine et l’application restent du Kotlin indépendant de Spring et de JPA. Les contrôleurs REST et le planificateur appellent les cas d’utilisation. La configuration Spring injecte les adaptateurs; les entités JPA et les dépôts Spring Data sont séparés des objets et des ports métier. | Contrats Cucumber avec `ContractStubs` et utilisation des mêmes commandes dans Compose. |
| Authentification | Session Spring Security côté serveur: Changement d’identifiant à la connexion, invalidation à la déconnexion, délai d’inactivité de 30 minutes. Dérivation PBKDF2 avec sel individuel. Jeton CSRF Angular transmis en en-tête pour les mutations. | Connexion valide et invalide, déconnexion, accès protégé en session anonyme et requête sans jeton. |
| Autorisation | L’identité vient de la session, les règles serveur vérifient le rôle et le propriétaire de la ressource. `SYSTEM` est attribué au planificateur dans son propre contexte. Les déclencheurs manuels n’existent qu’en profil `demo` et exigent un administrateur. | Connexions sous les différents rôles: accès non administrateur au rapport refusé. |
| Confidentialité | Les réponses publiques ne contiennent ni courriel, ni adresse, ni naissance, ni contact d’urgence, ni mot de passe. Les profils sont autorisés au cas par cas. PostgreSQL reste sur le réseau interne. Les cookies de session sont `HttpOnly` et `SameSite=Lax`. Le déploiement de démonstration est local; pour une exposition réseau, configurer HTTPS et le cookie `Secure`. | Consultation anonyme et filtrage des réponses. Refus des accès directs hors rôle. |
| Cohérence et concurrence | Transactions JPA autour des commandes: verrouillage pessimiste de la randonnée pour les mutations d’inscription, de l’invitation pour sa consommation, et du profil pendant sa modification. Flyway conserve le schéma et ses contraintes SQL: une adresse par compte, une inscription active par membre et par randonnée. La liste d’attente départage les heures égales par la séquence d’insertion. Les événements sont publiés après validation de la transaction. | Requêtes simultanées sur la dernière place (une confirmation et une attente) et sur le même code (une seule utilisation): randonnée, point de rencontre et inscriptions conservés après redémarrage du backend. |
| Services externes indisponibles | L’instantané CCN évite de dépendre du réseau au démarrage. Un délai court borne l’appel Open-Meteo. Le rappel part sans avertissement lorsqu’il échoue. Un échec SMTP est persisté sans annuler l’opération métier. Les tuiles cartographiques ne sont pas nécessaires au tracé. | Rappels automatiques vérifiés avec Open-Meteo. Démonstration dans Mailpit avec le fournisseur de test arrêté. Inscription conservée et échec de notification enregistré lorsque Mailpit était arrêté. |

### Concurrence et déploiement

**Style: application monopage, client riche.** Angular gère les formulaires, les transitions de vues, les messages et la carte. Le serveur est l’autorité pour les règles métier, les permissions et les mutations concurrentes. Une origine HTTP commune pour l’interface et `/api` simplifie la gestion de la session. Une seule instance Spring exécute les tâches: un verrou d’instance empêche le planificateur et le déclenchement manuel de se chevaucher. Une livraison SMTP exactement une fois après un arrêt brutal n’est pas garantie.


```mermaid
flowchart LR
    U["Navigateur"] -->|"HTTP local :8080"| F
    U -->|"Boîte de démo :8025"| M
    U -.->|"Tuiles HTTPS (optionnelles)"| OSM["OpenStreetMap"]
    subgraph C["Docker Compose"]
        F["frontend - Nginx + Angular"] -->|"REST /api"| B["backend - Spring Boot + planificateur"]
        B -->|"JPA via JDBC :5432"| D["db - PostgreSQL"]
        D --- V[("Volume db-data")]
        B -->|"SMTP :1025"| M["mailpit"]
    end
    B -->|"HTTPS - séparé du flux SMTP"| O["Open-Meteo"]
    N["Données publiées CCN"] -.->|"Instantané distribué"| B
```

## Conception de l’expérience utilisateur

### Wireframe (consultation)
# TODO: À FAIRE

### Storyboard: connexion

```mermaid
flowchart LR
    A["Liste publique"] -->|"Connexion"| B["Courriel + mot de passe"]
    B -->|"Identifiants valides"| C["Liste - identité et navigation par rôle"]
    B -->|"Identifiants invalides"| D["Même formulaire - message générique"]
    D -->|"Réessayer"| B
```

### Storyboard: déconnexion

```mermaid
flowchart LR
    A["Vue authentifiée"] -->|"Déconnexion"| B["Session invalidée"]
    B --> C["Liste publique - confirmation"]
    C -->|"Demande d'une vue protégée"| D["Connexion requise"]
```

### Storyboard: créer une randonnée

```mermaid
flowchart LR
    A["Menu organisateur"] -->|"Créer une randonnée"| B["Formulaire - titre, sentier, dates, capacité"]
    B -->|"Choisir le sentier"| C["Tracer le sentier - choisir le rendez-vous"]
    C -->|"Publier"| D{"Règles métier valides ?"}
    D -->|"Oui"| E["Gérer les randonnées - créée"]
    D -->|"Non"| F["Formulaire conservé - erreur"]
    F --> B
```

### Storyboard: s’inscrire à une randonnée

```mermaid
flowchart LR
    A["Randonneur connecté - liste"] --> B["Détails et point de rencontre"]
    B -->|"Confirmer"| C{"Inscription autorisée ?"}
    C -->|"Oui, place libre"| D["Mes inscriptions - confirmée"]
    C -->|"Oui, capacité atteinte"| E["Mes inscriptions - liste d’attente et position"]
    C -->|"Non"| F["Détails - erreur"]
```

## Fonctionnalité bonus: Carte de randonnée

- La réplication CCN fournit la géométrie WGS84 publiée des segments. La lecture d’un sentier et le résumé d’une randonnée transportent le tracé jusqu’à l’écran sans imposer de format propre au fournisseur de fond de carte.
- Le domaine stocke un `MeetingPoint` facultatif et valide la latitude et la longitude; `CreateHike` le transmet à `HikeDetails`. PostgreSQL le conserve dans les détails de la randonnée. Les objets antérieurs dépourvus de champ restent lisibles. Le scénario Cucumber vérifie la conservation du point; la démonstration vérifie aussi son affichage à la consultation.
- Le composant adaptateur Angular `trail-map.ts` contient Leaflet, la source des tuiles et l’interaction de la carte. Le fond OpenStreetMap, le tracé CCN et le point ont des rôles distincts: les deux derniers restent lisibles hors ligne. Remplacer le fournisseur de fond n’affecte ni le domaine, ni la couche application.

## Déclaration relative à l’IA générative

OpenCode avec **OpenAI GPT-6.2 Sol** a aidé à planifier puis à produire les adaptateurs Spring et SQL, l’interface Angular et la carte, la configuration Compose et les contrats mis à jour. Les résultats ont été vérifiés par la compilation Kotlin/Angular, les contrats et tests Gradle.

## Démonstration

# TODO: À FAIRE/CHANGER LE LIEN
[Vidéo de démonstration - CAR-HMS](livrable3-demo.mp4)

La capture du navigateur couvre les 12 cas d’utilisation, dont la création et la consultation d’un point de rencontre, puis compare deux courriels ouverts dans Mailpit: le premier avec l’avertissement météo, le second après l’arrêt effectif du conteneur de prévisions.

## Références

- [Livrable 1 - Domaine initial](livrable1-rapport.pdf) et [livrable 2 - Domaine](livrable2-rapport.md).
- [Données CCN - Pistes et sentiers](https://open.canada.ca/data/en/dataset/bbe5770e-a82c-4a8f-a344-0e895f3e2c40) - [Licence du gouvernement ouvert](https://open.canada.ca/en/open-government-licence-canada) - [Randonnée hivernale et points de départ CCN](https://ncc-ccn.gc.ca/places/winter-hiking-and-walking-in-gatineau-park).
- [Spring Security](https://docs.spring.io/spring-security/reference/) - [Angular](https://angular.dev/) - [Open-Meteo](https://open-meteo.com/en/docs) - [Mailpit](https://mailpit.axllent.org/) - [Leaflet](https://leafletjs.com/) - [OpenStreetMap](https://www.openstreetmap.org/copyright).
- [Déclarer l’utilisation de l’IA générative en génie logiciel](https://llm-guidelines.org/guidelines/declare-usage/).
