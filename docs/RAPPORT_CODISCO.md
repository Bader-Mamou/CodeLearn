# Rapport complet — CODISCO

**Projet :** CodeLearn / CODISCO  
**Version :** 2.0.0  
**Type :** application de bureau JavaFX (prototype)  
**Date du rapport :** 14 décembre 2026  
**Périmètre analysé :** code source `src/`, `pom.xml`, scripts de lancement, `README.md` et dossier `docs/`.

---

## 1. Synthèse exécutive

CODISCO est une plateforme d'apprentissage de la programmation par niveaux, développée en **Java 21** avec **JavaFX 21.0.5**, selon une architecture **MVC**. L'application est un prototype fonctionnel de bout en bout : elle couvre l'inscription étudiante, l'onboarding, les espaces **étudiant**, **enseignant** et **administrateur**, ainsi que la gestion complète des cours, exercices, tests QCM, cœurs, révisions et progression.

Le projet comporte **62 fichiers Java**, **2 feuilles de style CSS** et environ **12 800 lignes** de code (Java + CSS). La compilation Maven a été vérifiée avec succès (`mvnw.cmd -DskipTests compile` → **BUILD OK**).

Les données sont **entièrement en mémoire** : comptes, cours, exercices, questions, configurations et progression sont perdus au redémarrage. Les mots de passe sont stockés **en clair**. Aucune base de données, API externe ou exécution réelle de code n'est utilisée. Il s'agit donc d'un excellent prototype de démonstration, mais qui nécessiterait un durcissement important pour une mise en production.

---

## 2. Fiche technique

| Élément | Valeur |
|---|---|
| Langage | Java 21 |
| Interface | JavaFX 21.0.5 (`javafx-controls`) |
| Build | Maven 3.9+ / wrapper `mvnw` |
| Nom Maven | `tn.codelearn:codelearn:2.0.0` |
| Point d'entrée | `src/Main.java` |
| Fenêtre | 1320 × 840 px, minimum 1100 × 720 px |
| Stockage | En mémoire uniquement |
| Base de données | Aucune |
| Tests automatisés | Aucun dossier de tests |
| CSS | `style.css` (thème clair, ~25 Ko) et `dark.css` (~6 Ko) |
| Lancement Windows | `run.bat` ou `mvnw.cmd javafx:run` |
| Lancement Linux/macOS | `./run.sh` ou `./mvnw javafx:run` |

### Comptes de démonstration

| Rôle | Identifiant | Mot de passe | Parcours / langages |
|---|---|---|---|
| Étudiant | `etudiant` | `1234` | Java |
| Étudiant | `amine01` | `1234` | Python |
| Enseignant | `sara02` | `1234` | Java, Python, C++ |
| Enseignant | `karim03` | `1234` | JavaScript |
| Administrateur | `admin` | `1234` | — |

> Les comptes de démonstration sont créés directement dans le code et échappent à la règle des 8 caractères appliquée aux nouveaux comptes.

---

## 3. Architecture

### 3.1 Organisation MVC

```
Main
└── ApplicationController          (Stage, session, navigation, onboarding)
    ├── LoginController            → LoginModel + LoginView
    ├── StudentController          → StudentModel + StudentView
    ├── TeacherController          → TeacherModel + TeacherView
    └── AdminController            → AdminModel + AdminView
```

- **Modèle** (`src/model/`) : état applicatif et règles métier. Aucune dépendance JavaFX. On y trouve `AppState`, `UserAccount`, `StudentProgress`, `StudentModel`, `TeacherModel`, `AdminModel`, les records (`CourseItem`, `ExerciseItem`, `TestQuestion`, `TestConfig`, etc.) et les énumérations (`Role`, `Tone`).
- **Vue** (`src/view/`) : composants JavaFX. Les vues affichent les données fournies par les contrôleurs et exposent une interface `Listener` pour remonter les actions utilisateur. Les composants partagés sont dans `src/view/components/` : `TopBar`, `Ui`, `Icons`, `HeartsBar`, `Alerts`, `Theme`.
- **Contrôleur** (`src/controller/`) : implémente le `Listener` de sa vue, interroge le modèle, valide les saisies et renvoie les données à afficher. `ApplicationController` coordonne la connexion, l'inscription, la session et la navigation entre les espaces.

### 3.2 État partagé

`ApplicationController` crée une instance unique d'`AppState` partagée par tous les modèles. `AppState` contient :

- la liste des comptes ;
- les cours et exercices ;
- les questions indexées par `enseignant|langage` ;
- la progression indexée par nom d'utilisateur ;
- les noms, descriptions et seuils des niveaux ;
- les configurations de test par `enseignant|langage|niveau` ;
- la session courante.

### 3.3 Séparation des responsabilités

La séparation est globalement respectée : les vues ne prennent pas de décision métier et les contrôleurs font le lien. On note toutefois quelques accès directs de vues au modèle (`SignUpView` appelle `AppState.isEmail`, `AdminView` appelle `ProgrammingLanguages`), ce qui reste acceptable pour un prototype mais fragilise légèrement la frontière MVC.

---

## 4. Modèle de données

### 4.1 Comptes

`UserAccount` contient :

- `username` (identifiant / email, immuable) ;
- `password` (en clair) ;
- `name` ;
- `role` (`STUDENT`, `TEACHER`, `ADMIN`) ;
- `status` (`Actif` / `Inactif`) ;
- `language` (langue de l'interface, `fr` ou `en`) ;
- `track` (langage de programmation choisi) ;
- `languages` (langages enseignés, pour un enseignant).

### 4.2 Progression étudiante

`StudentProgress` mémorise :

- les cours terminés et les exercices réussis (clés `langage|id`) ;
- les meilleurs scores par niveau ;
- les jours d'activité (pour la série) ;
- les 8 dernières activités ;
- les questions à réviser ;
- les cœurs restants et la date de dernière perte.

### 4.3 Contenus pédagogiques

- `CourseItem` : id, langage, niveau 1–3, titre, description, contenu, propriétaire.
- `ExerciseItem` : id, langage, niveau, titre, description, difficulté, mot-clé attendu, sortie attendue, indices, cours lié, propriétaire.
- `TestQuestion` : niveau, énoncé, indice, options, index de la bonne réponse.
- `TestConfig` : durée, seuil de réussite, nombre de cœurs, délai de recharge.
- `ReviewEntry` : question ratée, échéance de révision, contexte enseignant/langage/niveau.

### 4.4 Données de démonstration

Le jeu de données initial comprend :

- **4 langages** : Java, Python, JavaScript, C++ ;
- **24 cours** (2 cours par langage et par niveau) ;
- **24 exercices** (2 par langage et par niveau) ;
- **24 questions QCM** (2 par langage et par niveau) ;
- **5 comptes** de démonstration.

Les cours Java, Python et C++ appartiennent à `sara02` ; les cours JavaScript appartiennent à `karim03`.

---

## 5. Fonctionnalités détaillées

### 5.1 Page d'accueil, connexion et inscription

- **Landing page** : présentation de la plateforme, aperçu de code, fonctionnalités, étapes, rôles et appel à l'action.
- **Connexion** : identifiant/email + mot de passe, rôle déduit automatiquement du compte, bouton de visibilité du mot de passe, validation en temps réel du formulaire.
- **Comptes inactifs** : refusés à la connexion.
- **Inscription** : réservée aux étudiants. Champs : nom, email, mot de passe (8 caractères minimum) et confirmation. Le compte est créé avec le rôle Étudiant, puis l'utilisateur est connecté automatiquement.
- **Onboarding** : choix de la langue de l'interface (Français / English), puis choix du langage de programmation parmi ceux enseignés par au moins un enseignant. Si aucun langage n'est disponible, Java est utilisé par défaut.

### 5.2 Espace étudiant

L'espace étudiant propose 6 pages : **Accueil**, **Mes cours**, **Exercices**, **Tests**, **Ma progression**, **Mon profil**.

#### Tableau de bord

- Message de bienvenue, niveau courant, barre de progression globale.
- Statistiques : score moyen, tests réussis, temps total.
- Carte « prochaine étape » : révision, cours, exercice ou test selon l'état réel du parcours.
- Série d'apprentissage : jours actifs de la semaine, série courante, record.
- Dernières activités (8 maximum).

#### Cours

- Liste des cours du langage choisi, filtres par recherche et par niveau.
- Ouverture d'un cours avec contenu réel (variables, conditions, boucles, POO selon le langage et le niveau).
- Blocs de contenu dépliables, cases « compris », exercices liés au cours.
- Bouton **Terminer ce cours** : enregistre la complétion et met à jour la progression.
- Les cours des niveaux verrouillés ne sont pas accessibles.

#### Exercices

- Liste filtrable par recherche, niveau et difficulté.
- Éditeur de code avec consigne, indices et sortie attendue.
- Validation par **mot-clé attendu** et, si renseignée, par présence de la **sortie attendue** dans le code.
- Les commentaires et chaînes de caractères sont ignorés lors de la recherche du mot-clé : un mot-clé présent uniquement dans un commentaire ne valide pas l'exercice.
- Page de résultat avec possibilité de réessayer.
- Un exercice réussi est enregistré dans la progression.

> Important : l'exercice n'est **pas réellement exécuté**. La validation est textuelle et peut être contournée par un code qui contient le mot-clé attendu sans résoudre le problème.

#### Tests

- Tests QCM par niveau, avec durée, seuil de réussite, cœurs et recharge configurables par l'enseignant.
- Navigation question précédente / suivante, barre de progression, compte à rebours.
- Toutes les réponses sont obligatoires, sauf expiration du temps.
- Score en pourcentage, correction détaillée question par question, meilleur score conservé.
- En cas d'échec : perte d'un cœur. En cas de réussite : le niveau est validé.
- Les questions ratées sont ajoutées à la file de révision.

#### Cœurs et révisions

- **3 cœurs** par défaut, **recharge en 8 h** par défaut (valeurs configurables).
- Un clic sur un cœur vide affiche le temps restant.
- À zéro cœur, le test du niveau est bloqué ; le niveau lui-même est considéré comme non accessible.
- Les questions ratées sont proposées dans les révisions. Une bonne réponse les retire ; une mauvaise réponse les reporte de 24 h.
- Une question ratée puis réussie dans un test est automatiquement retirée des révisions.

#### Progression et niveaux

- 3 niveaux : débutant, intermédiaire, avancé.
- Le niveau 1 est accessible par défaut.
- Le niveau suivant est débloqué lorsque **le test du niveau précédent est réussi** (et qu'il reste au moins un cœur).
- La progression d'un niveau vaut 100 % si son test est réussi ; sinon elle est calculée à partir des cours et exercices terminés, plafonnée à 99 %.
- La progression globale est la moyenne des 3 niveaux.
- La page **Ma progression** affiche le pourcentage, le niveau courant, le nombre de cours terminés et des conseils personnalisés.

#### Profil

- Modification du nom, de la langue de l'interface et du langage de programmation.
- Le langage choisi doit être enseigné par au moins un enseignant.
- L'enseignant responsable du parcours est affiché.
- Après modification, l'espace étudiant est rechargé.

### 5.3 Espace enseignant

L'enseignant ne voit et ne gère que **son propre contenu** et les étudiants qui apprennent l'un de ses langages. Un langage ne peut être enseigné que par un seul enseignant.

Pages et fonctions :

- **Tableau de bord** : nombre d'étudiants concernés, cours, langages, questions, activités récentes, langages attribués, aperçu des cours et actions rapides.
- **Niveaux** : vue par langage puis par niveau, avec compteurs (cours, exercices, questions, étudiants), statut « Complet / À compléter » et 4 onglets :
  - **Cours** : création, modification, suppression ;
  - **Exercices** : création, modification, suppression ;
  - **Test** : gestion des questions QCM et des critères du test ;
  - **Paramètres** : titre et description du niveau.
- **Gestion des cours** : langage, niveau 1–3, titre, description et contenu. La suppression d'un cours supprime les exercices liés. La modification d'un cours réaligne le langage et le niveau des exercices liés.
- **Exercices** : titre, consigne, niveau, difficulté, mot-clé attendu, sortie attendue, indices et cours lié. Un exercice lié à un cours hérite de son langage et de son niveau.
- **Évaluations** : énoncé, indice, options, bonne réponse et niveau. Au moins deux options sont exigées.
- **Critères du test** : durée 1–120 min, seuil 10–100 %, cœurs 1–10, recharge 1–24 h.
- **Suivi des apprenants** : tableau des étudiants de ses langages, progression en pourcentage, dernière activité, filtres par recherche et langage.
- **Profil** : nom, identifiant/email, langages enseignés et nombre d'étudiants.

La barre de navigation principale regroupe **Accueil**, **Niveaux**, **Suivi** et **Profil**. Les écrans Cours / Exercices / Tests sont accessibles depuis l'onglet **Niveaux** ; les méthodes plein écran correspondantes existent dans le contrôleur, mais la navigation principale passe par les sous-sections de Niveaux.

### 5.4 Espace administrateur

L'administrateur dispose de 4 pages : **Tableau de bord**, **Utilisateurs**, **Enseignants**, **Supervision**.

- **Tableau de bord** : nombre d'utilisateurs, enseignants, étudiants et administrateurs, derniers comptes, état de la plateforme, langages enseignés, actions rapides.
- **Utilisateurs** : création, modification et suppression de comptes.
  - Champs : nom, email, mot de passe, rôle, statut, parcours (étudiant), langages enseignés (enseignant).
  - Le rôle et l'email sont immuables après création.
  - Filtres : recherche, rôle, statut.
  - Le dernier administrateur ne peut pas être supprimé.
  - La suppression d'un étudiant supprime sa progression ; la suppression d'un enseignant supprime ses cours, exercices et questions.
- **Enseignants** : création, modification et suppression avec affectation des langages. Un langage déjà enseigné par un autre enseignant est refusé. Un nouvel enseignant démarre sans contenu.
- **Supervision** : comptes actifs, nombre de cours, langages enseignés et ajout d'un langage au catalogue (code et libellé uniques).

> La vue possède une page **Rôles et droits** (`showRoles`), mais elle n'est reliée ni à la navigation ni au contrôleur : elle n'est donc pas accessible dans l'application actuelle.

### 5.5 Thème et localisation

- Thème clair/sombre activable à chaud, valable pour la session uniquement.
- Palette : café, mousse, herbe des prairies, sable, blé et papier.
- Logo dessiné en JavaFX (`CodiscoLogo`), décorations de code, icônes vectorielles.
- L'espace étudiant est réellement bilingue **français / anglais** (textes, navigation, niveaux, messages). Les espaces enseignant et administrateur restent majoritairement en français, ainsi que les écrans de connexion et d'inscription.
- Dialogues de confirmation, alertes et info-bulles personnalisés.

---

## 6. Règles métier principales

### Authentification et comptes

- Connexion refusée si le compte est introuvable, inactif ou si le mot de passe est incorrect.
- Email obligatoire et syntaxiquement valide pour tout nouveau compte.
- Mot de passe de 8 caractères minimum pour les nouveaux comptes.
- Un étudiant s'inscrit lui-même ; enseignants et administrateurs sont créés par l'administrateur.
- Un enseignant doit avoir au moins un langage.
- Un langage ne peut être attribué qu'à un seul enseignant.

### Déverrouillage

- Niveau 1 accessible si l'étudiant a au moins un cœur.
- Niveau N accessible si le niveau N−1 est réussi et qu'il reste au moins un cœur.
- Un niveau est considéré comme réussi dès que le test du niveau atteint le seuil configuré.

### Tests

- Score = nombre de bonnes réponses / nombre de questions, arrondi au pourcentage.
- Réussite si score ≥ seuil du niveau.
- Échec : perte d'un cœur.
- Temps écoulé : soumission automatique, les questions sans réponse sont comptées fausses.
- Meilleur score conservé par niveau.

### Exercices

- Le code vide est refusé.
- Le code doit contenir une véritable instruction (un commentaire seul ne suffit pas).
- Le mot-clé attendu est cherché hors commentaires et hors chaînes.
- Si une sortie attendue est définie, elle doit apparaître dans le code hors commentaires.
- Mot-clé par défaut selon le langage : `System.out.println` (Java), `print` (Python), `console.log` (JavaScript), `cout` (C++).

### Progression et temps

- Progression d'un niveau : 100 % si test réussi, sinon proportion de cours/exercices terminés, plafonnée à 99 %.
- Progression globale : moyenne des 3 niveaux.
- Temps total : estimation heuristique (45 min par cours, 20 min par exercice, 15 min par test), et non temps réellement mesuré.

---

## 7. Sécurité, limites et points d'attention

### Limites structurelles

1. **Aucune persistance** : tout est perdu à la fermeture de l'application.
2. **Mots de passe en clair** : aucun hachage, aucun sel, aucune politique de complexité au-delà de la longueur.
3. **Pas de vraie exécution de code** : la validation des exercices est textuelle.
4. **Contrôle d'accès applicatif uniquement** : pas de couche serveur, pas de token, pas d'audit.
5. **Aucun test automatisé** : pas de tests unitaires, d'intégration ou d'interface.
6. **Timer côté client** : le compte à rebours est géré par l'interface JavaFX locale.
7. **Localisation partielle** : seuls les écrans étudiants sont réellement bilingues.

### Écarts entre le README et le code

- Le README indique une inscription avec mot de passe de **4 caractères minimum** ; le code exige **8 caractères**.
- Le README décrit un déverrouillage nécessitant **tous les cours + tous les exercices + le test** ; le code déverrouille dès que **le test est réussi**.
- Le README mentionne parfois un mot de passe initial `1234` pour un enseignant créé, alors que le formulaire administrateur demande de choisir un mot de passe.
- Les identifiants de démonstration ne respectent pas le format email imposé aux nouveaux comptes.

### Autres points d'attention

- La page **Rôles et droits** n'est pas accessible.
- La suppression d'un enseignant ne réaffecte pas les étudiants qui suivaient son langage : leur parcours peut devenir orphelin (plus de test disponible, changement de langage refusé si aucun autre enseignant).
- Les étudiants à zéro cœur perdent l'accès à tous les niveaux, y compris au niveau courant, jusqu'à la recharge.
- Les questions ratées sont programmées avec une échéance immédiate, alors que la constante de délai de 24 h ne s'applique qu'aux erreurs lors d'une révision.
- Les méthodes plein écran de l'enseignant (`showCourses`, `showExercises`, `showEvaluations`) et la page des rôles de l'administrateur sont du code disponible mais non atteignable par la navigation actuelle.
- Le temps total affiché est une estimation, pas une mesure réelle du temps passé.

---

## 8. Qualité et validation

### Points forts

- Architecture MVC claire et cohérente.
- Séparation nette entre modèles, vues et contrôleurs.
- Records Java modernes pour les données immuables.
- Interfaces `Listener` explicites pour les actions des vues.
- Validation centralisée dans `AppState` et les modèles.
- Contenu pédagogique réel pour les 4 langages et les 3 niveaux.
- Interface soignée : thème clair/sombre, composants réutilisables, filtres, dialogues, icônes, logo personnalisé.
- Gestion fine des droits : chaque enseignant ne gère que ses langages et son contenu.
- Fonctionnalités transverses abouties : cœurs, révisions, série, prochaine étape, progression par niveau.

### Validation technique

- Compilation Maven vérifiée : **succès**.
- Aucun test automatisé présent dans le dépôt.
- Aucun pipeline CI/CD applicatif détecté.
- Le dossier `target/` contient les classes compilées mais est ignoré par Git.

---

## 9. Recommandations

### Priorité haute

1. **Persister les données** dans une base (SQLite pour un prototype, PostgreSQL/MySQL pour une version serveur).
2. **Hacher les mots de passe** (BCrypt, Argon2) et ne jamais les stocker en clair.
3. **Exécuter réellement le code** des exercices dans un environnement isolé (conteneur, sandbox, service type Judge0) avec limite de temps et de mémoire.
4. **Ajouter des tests** : tests unitaires JUnit sur les modèles, tests d'intégration des contrôleurs, tests d'interface avec TestFX.
5. **Mettre à jour le README** pour aligner les règles de mot de passe, de déverrouillage et de création des enseignants avec le code.

### Priorité moyenne

6. Rendre la page **Rôles et droits** accessible ou la supprimer.
7. Gérer proprement la suppression d'un enseignant (réaffectation ou blocage des étudiants orphelins).
8. Rendre tous les écrans bilingues ou assumer une interface uniquement française.
9. Ajouter une gestion de session (expiration, déconnexion automatique).
10. Ajouter une journalisation des actions administratives.
11. Corriger la sémantique des révisions (échéance initiale à 24 h si c'est le comportement souhaité).
12. Découpler davantage les vues du modèle (`AppState`, `ProgrammingLanguages`).

### Priorité basse

13. Pagination et tri avancé des tableaux.
14. Accessibilité : navigation clavier complète, libellés ARIA équivalents JavaFX, contraste vérifié.
15. Export des résultats ou des progressions (CSV/PDF).
16. Mode hors ligne avec cache local.
17. Statistiques plus fines pour l'enseignant (temps réel, taux de réussite par question).

---

## 10. Conclusion

CODISCO est un **prototype JavaFX complet, cohérent et démontrable**. Il couvre l'ensemble du parcours attendu : inscription, onboarding, apprentissage par niveaux, cours, exercices, tests, cœurs, révisions, suivi de progression, gestion pédagogique par l'enseignant et administration de la plateforme. L'architecture MVC, la qualité de l'interface et la richesse du jeu de données en font une base solide pour une démonstration ou un projet académique.

En revanche, il ne s'agit pas encore d'un produit de production : absence de persistance, mots de passe en clair, validation textuelle des exercices, absence de tests automatisés et quelques incohérences de documentation doivent être traités avant tout déploiement réel.

---

## 11. Vérification et correction du PDF des diagrammes

Le fichier `docs/Diagrammes – Plateforme d'apprentissage d'un langage de programmation par niveau.pdf` a été relu et vérifié par rapport au code source, puis régénéré en **version 2.1 (7 pages)**. La version d'origine (6 pages) est conservée dans le même dossier sous le nom `… (version originale).pdf`.

Corrections apportées :

- **Framework** : JavaFX 21 (Stage, StackPane, TopBar, listeners) et non Java Swing / CardLayout.
- **Cas d'utilisation** : 3 acteurs et **16 cas** (8 apprenant, 5 enseignant, 3 administrateur), au lieu de 15.
- **Déverrouillage** : le test seul débloque le niveau suivant (score ≥ seuil) ; le meilleur score est conservé.
- **Mot de passe étudiant** : 8 caractères minimum, conformément au contrôleur et à `AppState`.
- **Compte enseignant** : créé par l'administrateur avec un mot de passe choisi, et non `1234`.
- **Rôles et droits** : `AdminView.showRoles` existe mais n'est relié à aucune entrée de navigation.
- **Persistance** : données en mémoire ; le MCD décrit la cible à implémenter.
- **Exercices** : contrôle par mot-clé et sortie attendue, sans exécution réelle du code.
- **Navigation enseignant** : les sous-écrans sont ouverts depuis l'onglet `Niveaux`.
- **Page 7 ajoutée** : tableau récapitulatif de la vérification et des écarts corrigés.

Les six diagrammes (cas d'utilisation, classes, états, navigation, activités, MCD) ont été redessinés pour refléter l'architecture et les règles métier réelles.

---

## Annexe — Structure des sources

```
src/
├── Main.java
├── controller/
│   ├── ApplicationController.java
│   ├── LoginController.java
│   ├── StudentController.java
│   ├── TeacherController.java
│   └── AdminController.java
├── model/
│   ├── AppState.java
│   ├── StudentModel.java
│   ├── TeacherModel.java
│   ├── AdminModel.java
│   ├── StudentProgress.java
│   ├── UserAccount.java
│   ├── ProgrammingLanguages.java
│   ├── Role.java
│   ├── Tone.java
│   └── … records et énumérations
├── view/
│   ├── LandingView.java
│   ├── LoginView.java
│   ├── SignUpView.java
│   ├── LanguageView.java
│   ├── StudentView.java
│   ├── TeacherView.java
│   ├── AdminView.java
│   ├── CodiscoLogo.java
│   └── components/
│       ├── Ui.java
│       ├── TopBar.java
│       ├── Theme.java
│       ├── Icons.java
│       ├── HeartsBar.java
│       └── Alerts.java
└── resources/
    ├── style.css
    └── dark.css
```
