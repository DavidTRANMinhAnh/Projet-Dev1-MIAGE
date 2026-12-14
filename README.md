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
| Rendu de la phase 2 et audit juridique | lundi 4 janvier |

Le backlog est suivi dans les issues du dépôt et dans le GitHub Project « Projet-Dev1 » (vues Backlog et Sprint-Backlog). Chaque user story a sa propre issue, avec des labels pour le lot, la criticité, le sprint et le développeur.

## Technologies

- Java 21, Spring Boot 4.2, Maven
- Thymeleaf pour les pages HTML
- Spring Data JPA pour la base de données
- Spring Security pour la connexion et les rôles
- H2 en mémoire pour développer, PostgreSQL hébergé sur Supabase pour la base partagée

## Organisation du dépôt

```
Documents/          sujet, backlog, user stories, recommandations juridiques
docs/               documentation technique (dont le guide Spring Boot)
mondocteur/         l'application Spring Boot
```

## Lancer l'application

Il faut Java 21. Maven n'a pas besoin d'être installé : le projet contient `mvnw`.

```bash
git clone https://github.com/DavidTRANMinhAnh/Projet-Dev1-MIAGE.git
cd Projet-Dev1-MIAGE/mondocteur
./mvnw spring-boot:run          # Windows : .\mvnw.cmd spring-boot:run
```

L'application démarre sur http://localhost:8080 avec le profil `dev`, qui utilise une base H2 en mémoire. La console H2 est sur http://localhost:8080/h2-console.

Pour travailler sur la base Supabase, définissez les variables d'environnement `SUPABASE_DB_URL`, `SUPABASE_DB_USER` et `SUPABASE_DB_PASSWORD`, puis lancez avec le profil `supabase` :

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=supabase
```

La marche à suivre complète est dans le [guide Spring Boot](docs/GUIDE_SPRING_BOOT.md), section 5.

## Règles de l'équipe

- On ne commite jamais de mot de passe, de clé ou de fichier `.env`. Les identifiants passent par des variables d'environnement.
- Si un mot de passe part sur GitHub par erreur, prévenez David pour le changer dans Supabase. Supprimer le commit ne suffit pas.
- Les données de santé sont sensibles : suivez les recommandations juridiques de `Documents/Droit` avant d'ajouter un champ ou un traitement sur les patients.

## Documentation

- [Guide Spring Boot pour débutants](Documents/Aide%20SpringBoot/GUIDE_SPRING_BOOT.md) : MVC, structure des packages, exemple CRUD complet, configuration, erreurs fréquentes
- `Documents/SujetM1Miage-Phase1.docx` : sujet du projet
- `Documents/Backlog_DoctoPasLibre_Groupe2.xlsx` : backlog produit
- `Documents/User_Stories_DoctoPasLibre_Groupe2.docx` : user stories
