# 1. Retour d’expérience

## 1.1 Organisation de l’équipe

Nous nous sommes organisés autour de rencontres hebdomadaires, principalement chaque mercredi à 17h30, afin de discuter des idées, répartir les tâches et résoudre les problèmes techniques rencontrés.

Nous avons aussi utilisé Discord comme plateforme de communication centrale. Cela nous a permis de :
- Partager des fichiers ;
- Suivre la division des tâches ;
- Coordonner les merges ;
- Communiquer en continu pendant les périodes critiques.

Chaque membre travaillait sur sa propre branche GitHub, puis fusionnait dans la branche stable lorsque les fonctionnalités étaient prêtes.

## 1.2 Difficultés rencontrées et solutions apportées

Nous avons rencontré plusieurs difficultés durant le développement :

**Manque de temps et horaires conflictuels**
> Certains membres avaient des emplois du temps chargés, rendant difficile l’avancement régulier.
> **Solution :** redistribution temporaire des tâches pour équilibrer la charge.

**Problème de README non pris en compte**
> Nous avions deux fichiers README, dont un vide. L’AE avait noté celui vide.
> **Solution :** communication avec l’AE, explication du problème, réévaluation obtenue.

**Problèmes liés aux tests sur QR codes**
> L’émulateur Android ne permet pas de scanner des QR codes correctement.
> **Solution :** tests réalisés sur téléphone physique lorsque possible.

**Compréhension du système de pourcentages d’ingrédients**
> Le pourcentage est plus difficile à interpréter que des mesures en grammes.
> **Suggestion pour futur projet :** utiliser un système basé sur le poids réel.

## 1.3 Leçons retenues pour les futurs projets

### Points positifs :
- Excellente organisation via Discord avec chats séparés par livrable.
- Membres responsables, fiables et compétents.
- Bonne communication générale.
- Projet globalement clair à implémenter.

### Points à améliorer :
- Consacrer plus de temps pour poser des questions au “client” (TA).
- Mieux anticiper les limitations techniques de l’émulateur Android.
- Mieux définir les unités de mesure pour éviter les confusions.
- Multiplier les tests sur appareil physique plus tôt dans le projet.

# 2. Tableau de synthèse des contributions

*Données issues du fichier « Tâches + branches GitHub updated ».*

| Nom + Numéro étudiant | Tâches complétées                                                                                                                                                                                                                          | Heures travaillées |
|-----------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------|
| **Evan – 300303602**  | Livrable 1 : implémentation du rôle Admin (ajout / retrait / modification de Waiter).<br>Livrable 2 : boutons Reset Password pour Chef et Admin, mise à jour des UML et README.<br>Livrable 3 : Test Case User.<br>Livrable 4 : Rapport final. | 42h                |
| **Jehanne – XXXXXXXX**| Livrable 1 : UML, changement de mot de passe, identification des fonctionnalités non implémentées.<br>Livrable 2 : classes Ingredient et RecipeIngredient, intégration DB/ViewModel/Repo, validation, UI des ingrédients.<br>Livrable 3 : Test case Recipe, mise à jour UML et README.<br>Livrable 4 : UML, fonctionnalités Waiter, base de données pour les reviews, ViewModel (moyenne, count). | (heures à insérer) |
| **Mathys – XXXXXXXX** | Livrable 1 : documentation (commentaires + README), UML.<br>Livrable 2 : CRUD des recettes (titre, description, image, delete), vidéo du livrable 2.<br>Livrable 3 : API OpenFoodFacts, mise à jour README, JSON des nutriments, tests Espresso, vidéo livrable 3.<br>Livrable 4 : listing des recettes avec moyenne + reviews, navigation vers détails + ajout review, confirmation du Waiter, mise à jour README, vidéo finale. | (heures à insérer) |
| **Nassim – XXXXXXXX** | Livrable 1 : vidéo de démonstration.<br>Livrable 2 : CRUD ingrédients, ajout via QR code, import DB.<br>Livrable 3 : données nutritionnelles dans les recettes.<br>Livrable 4 : rapport final. | (heures à insérer) |

# 3. Estimation du temps global passé par livrable


### Livrable 1
- **Temps total :** 35 h
- **Tâches :** mise en place GitHub, authentification, rôles de base.

### Livrable 2
- **Temps total :** 58 h
- **Tâches :** CRUD recettes, QR codes, DB reset, réinitialisation mots de passe.

### Livrable 3
- **Temps total :** 30 h
- **Tâches :** informations nutritionnelles, API OpenFoodFacts, calculs nutritionnels, tests unitaires.

### Livrable 4
- **Temps total :** 28 h
- **Tâches :** fonctionnalités complètes du rôle Vendeur, reviews, calculs, UI, UML, README, rapport final, vidéo.
