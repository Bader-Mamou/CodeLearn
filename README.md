# CODISCO JavaFX — Prototype fonctionnel (architecture MVC)

Prototype JavaFX pour une plateforme d'apprentissage d'un langage de
programmation par niveaux.

## Périmètre
- Application de bureau complète : connexion, inscription étudiante, espaces
  étudiant, enseignant et administrateur.
- Toutes les actions de l'interface sont fonctionnelles (pas de messages « zone
  de démonstration »).
- Les données (comptes, cours, questions, progression) sont conservées **en
  mémoire** pendant l'exécution, puis réinitialisées au redémarrage.
- Aucune API externe, base de données ni stockage persistant.
- Les mots de passe sont stockés en clair : il s'agit d'un prototype, pas d'un
  système sécurisé.

## Prérequis
- JDK 21 ou supérieur (JavaFX 21 est fourni par Maven).
- Maven 3.9+ **ou** le wrapper fourni (`mvnw` / `mvnw.cmd`).
- Connexion Internet au premier lancement pour télécharger les dépendances.

## Exécution

### Méthode recommandée : `mvn javafx:run`

Depuis le dossier du projet :

```bash
mvn javafx:run
```

Sous Windows, double-cliquez sur `run.bat` (ou lancez `mvnw.cmd javafx:run`).
Sous Linux/macOS, `./run.sh` (ou `./mvnw javafx:run`) compile et lance
l'application.

### Compilation seule

```bash
mvn -DskipTests compile
```

### Comptes de démonstration

Le rôle est déduit automatiquement du compte : il n'y a plus de sélecteur de
rôle sur l'écran de connexion.

| Rôle | Identifiant | Mot de passe | Parcours / langages |
| --- | --- | --- | --- |
| Étudiant | `etudiant` | `1234` | Java |
| Étudiant | `amine01` | `1234` | Python |
| Enseignant | `sara02` | `1234` | Java, Python, C++ |
| Enseignant | `karim03` | `1234` | JavaScript |
| Administrateur | `admin` | `1234` | — |

Le compte `amine01` est déjà abonné à `sara02` (offre gratuite), pour illustrer
l'accès aux cours, exercices et tests. Le compte `etudiant` n'a aucun abonnement :
ces pages restent verrouillées jusqu'à la souscription.

Lorsqu'un administrateur crée un enseignant, il choisit son mot de passe. Le
nouveau compte ne contient aucun cours, exercice ou test : chaque enseignant
construit son propre catalogue, séparé de celui des autres.

## Inscription en ligne

Le lien **« Créer un compte étudiant »** de l'écran de connexion ouvre un
formulaire d'inscription réservé aux étudiants :

1. Nom complet, identifiant et mot de passe (4 caractères minimum).
2. Le compte est créé avec le rôle **Étudiant** et l'étudiant est connecté
   automatiquement.
3. Il choisit la langue de l'interface puis le langage de programmation à
   apprendre.

Les comptes **enseignant** et **administrateur** ne peuvent pas être créés
depuis ce formulaire : ils restent créés par l'administrateur dans son espace de
travail.

## Parcours étudiant

1. Se connecter avec un compte **Étudiant** (ou s'inscrire).
2. Choisir la langue de l'interface (**Français** ou **English**).
3. Choisir le langage de programmation à apprendre parmi ceux enseignés par au
   moins un enseignant (Java, Python, JavaScript, C++, selon les affectations).
4. S'abonner à un enseignant depuis **Mon profil** : l'offre peut être gratuite
   ou payante, avec un prix affiché en dinars algériens (DA). Les pages
   **Mes cours**, **Exercices** et **Tests** restent verrouillées tant qu'aucun
   abonnement n'est actif.
5. Le tableau de bord affiche la progression réelle : score moyen, tests
   réussis, temps total, niveau et activités.

### Niveaux 1 à 3 et déverrouillage

- Le parcours est découpé en **3 niveaux** : débutant, intermédiaire, avancé.
- Chaque niveau est composé de cours, d'exercices et d'un test.
- Le **niveau 1** est toujours accessible ; le niveau suivant n'est débloqué que
  lorsque le niveau précédent est **terminé** :
  - tous les cours du niveau sont terminés,
  - tous les exercices du niveau sont réussis,
  - le test du niveau est réussi (score ≥ 60 %).
- Les pages **Cours**, **Exercices** et **Tests** ne affichent le contenu du
  niveau suivant qu'une fois le niveau actuel terminé.
- Le tableau de bord et la page **Niveaux** indiquent le niveau actuel, le statut
  (en cours, terminé, verrouillé) et le meilleur score par niveau.

Pages disponibles :

- **Mes cours** : liste des cours du parcours (un par niveau). **Ouvrir** affiche
  le détail et **Terminer ce cours** enregistre la complétion et met à jour la
  progression.
- **Exercices** : éditeur de code, validation par le mot-clé attendu défini par
  l'enseignant, page de résultat et possibilité de réessayer. Les exercices sont
  rattachés à un niveau (facile / moyen / difficile) et visibles dès que le niveau
  correspondant est débloqué.
- **Tests** : tests par niveau. Chaque test regroupe les questions de QCM du
  niveau (2 questions par défaut), toutes les réponses sont obligatoires, score
  en pourcentage (60 % requis pour réussir) et corrigé des erreurs sur la page de
  résultat. Le meilleur score par niveau est conservé.
- **Ma progression** : pourcentage, niveau et nombre de cours terminés.
- **Mon profil** : modification du nom, de la langue de l'interface et du
  langage de programmation (limité aux langages de l'enseignant choisi). Choix
  d'un enseignant et d'un langage, souscription à l'offre gratuite ou payante,
  affichage du tarif en dinars algériens et résiliation de l'abonnement.

## Parcours enseignant

- **Tableau de bord** : statistiques calculées à partir des étudiants abonnés
  (étudiants, cours, langages, offre d'abonnement, taux de réussite), activités
  récentes, progression des étudiants, actions rapides, aperçu des cours et
  langages attribués.
- **Gestion des cours** : ajout, modification et suppression de cours (langage,
  niveau 1 à 3 et description), limités aux langages attribués à l'enseignant.
  Chaque enseignant ne voit et ne gère que son propre contenu.
- **Niveaux** : niveaux disponibles pour chaque langage enseigné.
- **Exercices** : création, modification et suppression d'exercices (titre,
  consigne, niveau 1 à 3, difficulté et mot-clé attendu), limités aux langages
  attribués.
- **Évaluations** : création, modification et suppression des questions de test
  (énoncé, indice, quatre options et bonne réponse, niveau 1 à 3) pour chaque
  langage.
- **Suivi des étudiants** : tableau de progression, parcours et dernière
  activité des étudiants abonnés.
- **Mon profil** : configuration de l'offre d'abonnement (gratuite ou payante)
  et du prix en dinars algériens, avec aperçu du nombre d'abonnés et des
  langages enseignés.

## Parcours administrateur

- **Tableau de bord** : nombre d'utilisateurs, enseignants, étudiants et
  administrateurs, derniers inscrits avec rôle et statut, état de la plateforme,
  langages enseignés et actions rapides.
- **Utilisateurs** : ajout, modification et suppression réels des comptes
  (nom, identifiant, mot de passe, rôle, statut, parcours, langages enseignés).
  Le dernier administrateur ne peut pas être supprimé.
- **Enseignants** : création, modification et suppression des enseignants avec
  affectation des langages enseignés. Un enseignant créé reçoit le mot de passe
  initial `1234`. Les langages proposés aux étudiants sont recalculés
  automatiquement : un langage qu'aucun enseignant n'enseigne n'est plus
  proposé.
- **Rôles et droits** et **Supervision** : synthèse des droits et état de la
  plateforme (comptes actifs, cours, langages enseignés).

## Architecture MVC

L'application est organisée selon le patron Modèle–Vue–Contrôleur.

```
ApplicationController             (session, fenêtre principale, navigation)
├── LoginController               (LoginModel + LoginView)
├── StudentController             (StudentModel + StudentView)
├── TeacherController             (TeacherModel + TeacherView)
└── AdminController               (AdminModel + AdminView)
```

- **Model** : état applicatif et règles métier (`AppState`, `UserAccount`,
  `StudentProgress`, `StudentModel`, `TeacherModel`, `AdminModel`, `CourseItem`,
  `TestQuestion`, `Session`, `Role`, etc.). Aucune dépendance à JavaFX. Les
  couleurs sont exprimées sémantiquement via `Tone`.
- **View** : composants JavaFX. Ils affichent les données fournies par le
  contrôleur et exposent une interface `Listener` pour signaler les actions de
  l'utilisateur. Aucune logique métier.
- **Controller** : implémente le `Listener` de sa vue, interroge le modèle,
  valide les saisies et fournit les données à afficher. `ApplicationController`
  coordonne la connexion, l'inscription, la session et la navigation entre les
  tableaux de bord.

### Structure des sources
- `src/Main.java` : point d'entrée JavaFX, lance `ApplicationController`.
- `src/controller/ApplicationController.java` : contrôleur racine, `Stage`,
  session, inscription et navigation.
- `src/controller/{Login,Student,Teacher,Admin}Controller.java` : contrôleurs
  des écrans.
- `src/view/` : vues (`LoginView`, `SignUpView`, `LanguageView`, `StudentView`,
  `TeacherView`, `AdminView`).
- `src/view/components/` : composants partagés (`Theme`, `TopBar`, `Ui`,
  `Icons`, `Alerts`).
- `src/resources/style.css` : thème visuel (palette mousse, herbe des prairies,
  café, sable et blé).
- `src/model/` : état en mémoire, modèles, records et énumérations.
- `pom.xml` : build Maven et configuration JavaFX.
- `run.bat` / `run.sh` : lancement rapide de l'application.

### Dans un IDE

Importer le dossier comme **projet Maven**, puis exécuter la classe
`src/Main.java`. Les dépendances JavaFX sont résolues par Maven ; il n'est plus
nécessaire de compiler manuellement dans `out/`.
