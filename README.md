# DoctoPasLibre

Application web de prise de rendez-vous médicaux, sur le modèle de Doctolib. Projet de développement du M1 MIAGE, mené en Scrum avec les étudiants du M2 Droit du numérique, qui donnent les recommandations juridiques.

## Équipe

- Développement (M1 MIAGE) : Assia Bekraoui, Hiba Faik, David Tran, Sylvain Trouilh, Yanhua
- Conseil juridique (M2 Droit du numérique) : Arthur et Louis

## Calendrier

| Étape | Date |
|---|---|
| Sprint 1 | 14 au 20 décembre |
| Rendu de la phase 1 | dimanche 20 décembre |
| Sprint 2 | 21 au 27 décembre |
| Début de la phase 2 et audit juridique | lundi 4 janvier |

## Releases et livrables

Le projet est découpé en deux releases d'une semaine, une par sprint. Le contenu vient de l'onglet « Backlog sprint » du backlog rendu le 14/12 (`Documents/Livrables/rendu-phase1_14 12/Backlog_DoctoPasLibre_Groupe2_1.xlsx`).

| Release | Période | User stories | Story points | Documents à rendre | Date limite |
|---|---|---|---|---|---|
| Release 1 (Sprint 1) | 14 au 20 décembre | 31 US du backlog de sprint 1 ([jalon Sprint 1](https://github.com/DavidTRANMinhAnh/Projet-Dev1-MIAGE/milestone/1)) | 108 | Lundi 14/12 au soir : backlog produit et backlog de sprint (rendus)<br>Dimanche 20/12 : sources du code, texte de 2 à 3 pages sur les recommandations juridiques retenues et écartées, document sur l'organisation de gestion de projet, traduction des demandes client en user stories, US du backlog de sprint, compte rendu de la rétrospective | 20 décembre, 00h |
| Release 2 (Sprint 2) | 21 au 27 décembre | 26 US restantes du backlog produit ([jalon Sprint 2](https://github.com/DavidTRANMinhAnh/Projet-Dev1-MIAGE/milestone/2)), à arbitrer au sprint planning | 101 | Sources du code mises à jour, backlog de sprint 2, compte rendu de la rétrospective (à confirmer : le sujet ne fixe pas de rendu écrit pour ce sprint) | 27 décembre |

La phase 2 commence le lundi 4 janvier par l'audit juridique avec les M2 Droit du numérique.

### Release 1 : backlog du sprint 1

Vague : 1 = socle à faire en premier, 2 = ensuite, 3 = en dernier. David réalise aussi l'interface graphique.

| ID | User story | Développeur | Vague | Criticité | Difficulté |
|---|---|---|---|---|---|
| US.U.I.1 | Déconnexion | Hiba | 1 | 1 | 1 |
| US.U.NI.1 | Création compte patient | Hiba | 1 | 3 | 3 |
| US.U.NI.2 | Création compte médecin | Hiba | 1 | 3 | 3 |
| US.U.NI.3 | Connexion | Hiba | 1 | 3 | 2 |
| US.P.S.1 | Passage en santé+ | Hiba | 2 | 2 | 5 |
| US.P.S.2 | Consentements par usage | Hiba | 2 | 3 | 3 |
| US.TECH.3 | Service de paiement simulé | Hiba | 2 | 2 | 3 |
| US.U.I.2 | Configuration du compte | Hiba | 2 | 2 | 2 |
| US.M.1 | Activer / désactiver ses spécialités | Assia | 2 | 3 | 3 |
| US.M.3 | Politique d'annulation | Assia | 2 | 2 | 3 |
| US.M.4 | Dépôt des diplômes | Assia | 2 | 3 | 3 |
| US.MOD.1 | Vérifier un médecin | Assia | 2 | 3 | 4 |
| US.P.S.9 | Historique des RDV | Assia | 2 | 2 | 2 |
| US.SP.CHIR.1 | Type de chirurgie | Assia | 2 | 2 | 2 |
| US.SP.DERM.1 | Orientation esthétique / pathologique | Assia | 2 | 2 | 3 |
| US.P.S.11 | Espace documents | Assia | 3 | 2 | 4 |
| US.M.8 | Ordonnance numérique | Yanhua | 2 | 3 | 5 |
| US.P.S+.12 | Valider ou remplacer un praticien | Yanhua | 3 | 2 | 4 |
| US.P.S+.8 | Spécialistes issus de l'ordonnance | Yanhua | 3 | 2 | 4 |
| US.P.S.10 | Annuler un RDV | Yanhua | 3 | 2 | 4 |
| US.TECH.1 | Architecture modulaire des spécialités | Sylvain | 1 | 3 | 5 |
| US.TECH.2 | Persistance des données | Sylvain | 1 | 3 | 5 |
| US.M.2 | Horaires et honoraires par spécialité | Sylvain | 2 | 3 | 5 |
| US.P.S.7 | Recherche autour d'une position | Sylvain | 2 | 3 | 4 |
| US.SP.KINE.1 | Plusieurs RDV sur un même créneau | Sylvain | 2 | 2 | 4 |
| US.M.10 | Voir mes RDV et mes patients | Sylvain | 3 | 3 | 4 |
| US.P.S+.6 | Définir mes disponibilités | David | 2 | 2 | 3 |
| US.U.I.4 | Avertissement urgences | David | 2 | 2 | 1 |
| US.P.S.8 | Prise de RDV avec motif | David | 2 | 3 | 5 |
| US.M.9 | Alerte hors champ de compétence | David | 3 | 2 | 3 |
| US.P.S+.10 | Parcours ordonné | David | 3 | 2 | 6 |

US.LAB.1 (résultats d'analyses) est sortie du sprint : la première personne qui a fini la prend. Si David est en avance, il peut reprendre US.P.S.10 pour soulager Yanhua.

### Release 2 : US restantes pour le sprint 2

Liste provisoire, triée par lot. Les développeurs seront affectés au sprint planning du 21/12, et les US non terminées du sprint 1 y seront ajoutées.

| ID | User story | Lot | Criticité | Difficulté |
|---|---|---|---|---|
| US.U.NI.4 | Mot de passe oublié | 1 - Comptes et paiements | 1 | 3 |
| US.U.I.3 | Double authentification | 1 - Comptes et paiements | 2 | 5 |
| US.P.S.3 | Retrait du consentement | 1 - Comptes et paiements | 2 | 2 |
| US.P.S.4 | Consulter, exporter et corriger mes données | 1 - Comptes et paiements | 2 | 4 |
| US.P.S.5 | Suppression de mes données de santé | 1 - Comptes et paiements | 2 | 4 |
| US.P.S.6 | Compte d'un mineur | 1 - Comptes et paiements | 1 | 5 |
| US.P.S+.1 | Résilier santé+ | 1 - Comptes et paiements | 2 | 2 |
| US.P.S+.2 | Moyen de paiement | 1 - Comptes et paiements | 2 | 3 |
| US.P.S+.3 | Sécurité sociale et mutuelle | 1 - Comptes et paiements | 2 | 3 |
| US.P.S+.4 | Paiement automatique des dépassements | 1 - Comptes et paiements | 2 | 5 |
| US.P.S.12 | Noter un praticien | 2 - Parcours patient | 1 | 3 |
| US.P.S+.5 | Recherche avancée | 2 - Parcours patient | 2 | 6 |
| US.P.S+.7 | Préférences géographiques | 3 - Parcours santé+ | 1 | 2 |
| US.P.S+.9 | Parcours non ordonné | 3 - Parcours santé+ | 2 | 8 |
| US.P.S+.11 | Proposition de parcours | 3 - Parcours santé+ | 2 | 5 |
| US.M.5 | Coordonnées bancaires | 4 - Médecin | 2 | 3 |
| US.M.6 | Recevoir les paiements | 4 - Médecin | 2 | 5 |
| US.M.7 | Abonnement premium | 4 - Médecin | 1 | 4 |
| US.M.11 | Tableau de bord des revenus | 4 - Médecin | 1 | 3 |
| US.SP.CARD.1 | Suivi du rythme cardiaque | 5 - Spécialités et tiers | 1 | 5 |
| US.SP.CARD.2 | Programmer une opération | 5 - Spécialités et tiers | 1 | 4 |
| US.LAB.1 | Envoyer des résultats d'analyses | 5 - Spécialités et tiers | 2 | 5 |
| US.LAB.2 | Notification de résultats | 5 - Spécialités et tiers | 2 | 3 |
| US.INF.1 | Suggérer un cabinet infirmier | 5 - Spécialités et tiers | 1 | 3 |
| US.MOD.2 | Signaler un contenu | 5 - Spécialités et tiers | 1 | 3 |
| US.MOD.3 | Contester une décision | 5 - Spécialités et tiers | 1 | 3 |

Le backlog est suivi dans les issues du dépôt et dans le GitHub Project « Projet-Dev1 » (vues Backlog et Sprint-Backlog). Chaque user story a sa propre issue, avec des labels pour le lot, la criticité, le sprint et le développeur.

## État actuel (18 décembre)

### Application web (`mondocteur/`)

| Fonctionnalité | Pages | Accès |
|---|---|---|
| Accueil, CGU | `/`, `/cgu` | tout le monde |
| Inscription patient et inscription professionnel | `/inscription`, `/inscription/professionnel` | tout le monde |
| Connexion et déconnexion | `/connexion` | tout le monde |
| Espace personnel selon le rôle | `/patient`, `/medecin`, `/moderateur`, `/laboratoire` | rôle correspondant |
| Administration : liste des utilisateurs, modification, changement de rôle, suppression, création d'un administrateur | `/admin/utilisateurs` | administrateur |
| Agenda du médecin : créneaux de consultation et périodes de vacances | `/medecin/agenda` | médecin |
| Disponibilités du patient | `/patient/disponibilites` | patient |

Le premier administrateur est créé au démarrage s'il n'existe pas encore, à partir des variables d'environnement `ADMIN_EMAIL` et `ADMIN_PASSWORD`.

Le moteur de parcours de soins du lot 3 (planification des rendez-vous d'un parcours, recommandations de praticiens) est intégré côté modèle et services, avec ses tests (`model/parcours`, `model/planification`, `service/parcours`). Il n'a pas encore d'écran.

### Prototype console (`src/`)

Avant l'application web, une partie des user stories a été codée en Java simple, sans Spring, dans `src/doctopaslibre` : création des comptes (patient, médecin), connexion, contrôle d'accès, modération et vérification des médecins, historique des rendez-vous et type de chirurgie. Les classes `AppTest*` lancent les scénarios et affichent `[OK]` ou `[KO]` pour chaque critère d'acceptation. Ces fonctionnalités restent à porter dans l'application web.

## Technologies

- Java 21, Spring Boot 4.2, Maven
- Thymeleaf pour les pages HTML
- Spring Data JPA pour la base de données
- Spring Security pour la connexion et les rôles
- PostgreSQL hébergé sur Supabase pour la base partagée, H2 en mémoire pour les tests

## Organisation du dépôt

```
Documents/          sujet, backlog, user stories, livrables, recommandations juridiques (Droit/)
Prototypes/         premiers modèles (inscription)
mondocteur/         l'application Spring Boot
src/doctopaslibre/  le prototype console en Java simple
```

## Lancer l'application

Il faut Java 21. Maven n'a pas besoin d'être installé : le projet contient `mvnw`.

L'application se connecte à la base Supabase partagée. Avant de la lancer, définissez ces variables d'environnement (demandez les valeurs à David, ne les écrivez jamais dans un fichier du dépôt) :

- `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD` : accès à la base
- `ADMIN_EMAIL`, `ADMIN_PASSWORD` : premier administrateur (facultatif)

```bash
git clone https://github.com/DavidTRANMinhAnh/Projet-Dev1-MIAGE.git
cd Projet-Dev1-MIAGE/mondocteur
./mvnw spring-boot:run          # Windows : .\mvnw.cmd spring-boot:run
```

L'application démarre sur http://localhost:8080.

Les tests tournent sur une base H2 en mémoire et n'ont besoin d'aucune variable :

```bash
./mvnw test                     # Windows : .\mvnw.cmd test
```

La marche à suivre complète est dans le [guide Spring Boot](Documents/Aide%20SpringBoot/GUIDE_SPRING_BOOT.md), sections 5 et 6.

### Lancer le prototype console

Depuis la racine du dépôt, avec Java 21 :

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out doctopaslibre.AppTestComptes      # ou AppTestModeration, AppTestChirurgieHistorique
```

## Règles de l'équipe

- On ne commite jamais de mot de passe, de clé ou de fichier `.env`. Les identifiants passent par des variables d'environnement.
- Si un mot de passe part sur GitHub par erreur, prévenez David pour le changer dans Supabase. Supprimer le commit ne suffit pas.
- Les données de santé sont sensibles : suivez les recommandations juridiques de `Documents/Droit` avant d'ajouter un champ ou un traitement sur les patients.

## Documentation

- [Guide Spring Boot pour débutants](Documents/Aide%20SpringBoot/GUIDE_SPRING_BOOT.md) : MVC, structure des packages, exemple CRUD complet, configuration, erreurs fréquentes
- `Documents/SujetM1Miage-Phase1.docx` : sujet du projet
- `Documents/Backlog_14 12_Groupe2.xlsx` : backlog produit
- `Documents/Livrables/User_Stories_14 12_Groupe2.docx` : user stories
- `Documents/Livrables/rendu-phase1_14 12/` : backlogs rendus le 14/12
- `Documents/Droit/` : recommandations juridiques des M2 Droit du numérique
