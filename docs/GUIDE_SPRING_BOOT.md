# Guide Spring Boot pour débutants (DoctoPasLibre)

Ce guide sert de point de départ à toute l'équipe. Il suppose que vous connaissez Java et la POO (classes, objets, interfaces), rien de plus.

Le projet est dans le dossier `mondocteur/`. Versions utilisées : **Spring Boot 4.2**, **Java 21**, **Maven**.

## Sommaire

1. [Spring Boot en 2 minutes](#1-spring-boot-en-2-minutes)
2. [Le MVC expliqué simplement](#2-le-mvc-expliqué-simplement)
3. [Organisation des packages](#3-organisation-des-packages)
4. [Exemple complet : le CRUD des spécialités](#4-exemple-complet--le-crud-des-spécialités)
5. [Configuration : application.properties, H2 et Supabase](#5-configuration--applicationproperties-h2-et-supabase)
6. [Lancer l'application](#6-lancer-lapplication)
7. [Erreurs fréquentes](#7-erreurs-fréquentes)
8. [Mémo des annotations](#8-mémo-des-annotations)

---

## 1. Spring Boot en 2 minutes

**Spring** est un framework Java : une grosse boîte à outils pour faire des applications web. **Spring Boot** est la version « prête à l'emploi » de Spring : il configure presque tout automatiquement.

Deux idées à retenir :

- **Les beans.** Une classe annotée `@Controller`, `@Service` ou `@Repository` est créée par Spring au démarrage. On ne fait jamais `new SpecialiteService()` soi-même. Ces objets gérés par Spring s'appellent des *beans*.
- **L'injection de dépendances.** Quand une classe a besoin d'une autre, elle la demande dans son constructeur. Spring la lui fournit automatiquement.

```java
@Service
public class SpecialiteService {
    private final SpecialiteRepository repository;

    // Spring voit ce constructeur et passe lui-même le repository
    public SpecialiteService(SpecialiteRepository repository) {
        this.repository = repository;
    }
}
```

Les modules (« starters ») déjà présents dans le `pom.xml` :

| Starter | À quoi il sert |
|---|---|
| `webmvc` | Recevoir des requêtes HTTP (les controllers) |
| `thymeleaf` | Générer les pages HTML |
| `data-jpa` | Lire et écrire en base de données sans écrire de SQL |
| `validation` | Vérifier les formulaires (`@NotBlank`, `@Email`…) |
| `security` | Connexion, mots de passe, droits d'accès |
| `mail` | Envoyer des e-mails (confirmation de RDV…) |
| `devtools` | Redémarrage automatique quand on modifie le code |
| `h2` / `h2console` | Base de données en mémoire pour développer |
| `postgresql` | Pilote pour la vraie base Supabase |

## 2. Le MVC expliqué simplement

MVC = **Modèle, Vue, Contrôleur**. On sépare le code en couches qui ont chacune un seul rôle.

Analogie du restaurant :

- Le **client** (navigateur) passe commande : « je veux la liste des spécialités ».
- Le **serveur** (Controller) prend la commande et la transmet en cuisine. Il ne cuisine pas.
- Le **chef** (Service) applique les recettes, c'est-à-dire les règles métier.
- Le **garde-manger** (Repository) va chercher les ingrédients en base de données.
- Les **ingrédients** (Entity, le Modèle) sont les données : un médecin, un RDV…
- L'**assiette** (Vue, le template Thymeleaf) est ce qu'on présente au client : une page HTML.

Le trajet d'une requête :

```
Navigateur ──GET /specialites──▶ Controller ──▶ Service ──▶ Repository ──▶ Base de données
     ▲                              │
     └────── page HTML ◀── Template Thymeleaf ◀── données placées dans le "Model"
```

Règles simples :

- Le Controller **ne parle jamais** directement au Repository. Il passe par le Service.
- Les règles métier (« un patient ne peut pas avoir 2 RDV au même créneau ») vont **dans le Service**.
- Le template ne fait **que de l'affichage**.

## 3. Organisation des packages

Tout le code Java vit sous le package racine `com.doctopaslibre.mondocteur`. Les sous-packages doivent être **sous** ce package, sinon Spring ne les trouve pas.

```
mondocteur/
├── pom.xml                                ← dépendances Maven
└── src/main/
    ├── java/com/doctopaslibre/mondocteur/
    │   ├── MondocteurApplication.java     ← point d'entrée (main)
    │   ├── entity/                        ← classes @Entity (Medecin, Patient, RendezVous…)
    │   ├── repository/                    ← interfaces d'accès à la base
    │   ├── service/                       ← logique métier
    │   ├── controller/                    ← reçoit les requêtes HTTP
    │   └── config/                        ← configuration (sécurité…)
    └── resources/
        ├── application.properties         ← configuration commune
        ├── application-dev.properties     ← configuration H2 (développement)
        ├── application-supabase.properties← configuration PostgreSQL Supabase
        ├── templates/                     ← pages HTML Thymeleaf
        │   └── specialites/
        │       ├── liste.html
        │       └── formulaire.html
        └── static/                        ← CSS, images, JS
```

Convention de nommage : pour une entité `Specialite`, on crée `SpecialiteRepository`, `SpecialiteService` et `SpecialiteController`.

## 4. Exemple complet : le CRUD des spécialités

CRUD = **C**reate, **R**ead, **U**pdate, **D**elete. On va gérer la liste des spécialités médicales (Cardiologie, Dermatologie…). Ce code a été testé avec la version de Spring Boot du projet. Copiez-le, puis refaites le même schéma pour `Medecin`, `Patient`, etc.

### 4.1 L'entité (le Modèle)

Une entité est une classe Java qui correspond à une **table** en base. Chaque attribut devient une **colonne**.

`entity/Specialite.java`

```java
package com.doctopaslibre.mondocteur.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity                                     // cette classe = une table "specialite"
public class Specialite {

    @Id                                     // clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // auto-incrémentée par la base
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100, message = "100 caractères maximum")
    private String nom;

    private String description;

    public Specialite() { }                 // constructeur vide OBLIGATOIRE pour JPA

    public Specialite(String nom, String description) {
        this.nom = nom;
        this.description = description;
    }

    // Getters et setters OBLIGATOIRES (JPA et Thymeleaf s'en servent)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
```

Pour lier deux entités (un médecin a une spécialité) :

```java
@Entity
public class Medecin {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @ManyToOne                // plusieurs médecins pour une même spécialité
    private Specialite specialite;   // crée une colonne specialite_id
    // + constructeur vide, getters, setters
}
```

### 4.2 Le Repository

On écrit seulement une **interface**. Spring génère le code à notre place.

`repository/SpecialiteRepository.java`

```java
package com.doctopaslibre.mondocteur.repository;

import com.doctopaslibre.mondocteur.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialiteRepository extends JpaRepository<Specialite, Long> {
    //                                               entité ↑      ↑ type de l'id

    // Spring écrit la requête tout seul à partir du nom de la méthode
    List<Specialite> findByNomContainingIgnoreCase(String morceauDeNom);
}
```

`JpaRepository` fournit déjà : `findAll()`, `findById(id)`, `save(objet)`, `deleteById(id)`, `count()`…

Les méthodes « dérivées » se lisent comme une phrase : `findByNom`, `findByVille`, `findBySpecialiteNom`, `findByDateAfter`…

### 4.3 Le Service

`service/SpecialiteService.java`

```java
package com.doctopaslibre.mondocteur.service;

import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.repository.SpecialiteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpecialiteService {

    private final SpecialiteRepository specialiteRepository;

    public SpecialiteService(SpecialiteRepository specialiteRepository) {
        this.specialiteRepository = specialiteRepository;
    }

    public List<Specialite> listerToutes() {
        return specialiteRepository.findAll();
    }

    public Specialite trouverParId(Long id) {
        return specialiteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Spécialité introuvable : " + id));
    }

    public Specialite enregistrer(Specialite specialite) {
        // C'est ici qu'on met les règles métier (ex : refuser un doublon)
        return specialiteRepository.save(specialite);  // save = INSERT si id null, sinon UPDATE
    }

    public void supprimer(Long id) {
        specialiteRepository.deleteById(id);
    }
}
```

### 4.4 Le Controller

Chaque méthode répond à une URL. Elle remplit le `Model` (les données pour la page) et renvoie le **nom du template** à afficher.

`controller/SpecialiteController.java`

```java
package com.doctopaslibre.mondocteur.controller;

import com.doctopaslibre.mondocteur.entity.Specialite;
import com.doctopaslibre.mondocteur.service.SpecialiteService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/specialites")       // toutes les URL de cette classe commencent par /specialites
public class SpecialiteController {

    private final SpecialiteService specialiteService;

    public SpecialiteController(SpecialiteService specialiteService) {
        this.specialiteService = specialiteService;
    }

    // READ : GET /specialites -> affiche la liste
    @GetMapping
    public String liste(Model model) {
        model.addAttribute("specialites", specialiteService.listerToutes());
        return "specialites/liste";   // -> templates/specialites/liste.html
    }

    // CREATE (1/2) : GET /specialites/nouvelle -> formulaire vide
    @GetMapping("/nouvelle")
    public String formulaireCreation(Model model) {
        model.addAttribute("specialite", new Specialite());
        return "specialites/formulaire";
    }

    // UPDATE (1/2) : GET /specialites/3/modifier -> formulaire pré-rempli
    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable Long id, Model model) {
        model.addAttribute("specialite", specialiteService.trouverParId(id));
        return "specialites/formulaire";
    }

    // CREATE / UPDATE (2/2) : POST /specialites -> enregistre
    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("specialite") Specialite specialite,
                              BindingResult erreurs) {
        if (erreurs.hasErrors()) {
            return "specialites/formulaire";   // on réaffiche le formulaire avec les erreurs
        }
        specialiteService.enregistrer(specialite);
        return "redirect:/specialites";        // toujours rediriger après un POST
    }

    // DELETE : POST /specialites/3/supprimer
    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        specialiteService.supprimer(id);
        return "redirect:/specialites";
    }
}
```

> **Attention :** `BindingResult` doit être placé **juste après** le paramètre `@Valid`. Sinon Spring renvoie une erreur 400 au lieu de réafficher le formulaire.

### 4.5 Les templates Thymeleaf (la Vue)

Thymeleaf, c'est du HTML normal avec des attributs `th:` en plus. Les plus utiles :

| Attribut | Rôle | Exemple |
|---|---|---|
| `th:text` | Afficher une valeur | `th:text="${s.nom}"` |
| `th:each` | Boucle | `th:each="s : ${specialites}"` |
| `th:if` / `th:unless` | Condition | `th:if="${specialites.isEmpty()}"` |
| `th:href` / `th:action` | Construire une URL | `th:href="@{/specialites/{id}/modifier(id=${s.id})}"` |
| `th:object` + `th:field` | Lier un formulaire à un objet | `th:field="*{nom}"` |
| `th:errors` | Afficher les erreurs de validation | `th:errors="*{nom}"` |

`${...}` lit une donnée du Model. `@{...}` construit une URL. `*{...}` lit un champ de l'objet du formulaire (`th:object`).

`templates/specialites/liste.html`

```html
<!DOCTYPE html>
<html lang="fr" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Spécialités</title>
</head>
<body>
<h1>Spécialités</h1>

<a th:href="@{/specialites/nouvelle}">+ Nouvelle spécialité</a>

<p th:if="${specialites.isEmpty()}">Aucune spécialité pour l'instant.</p>

<table th:unless="${specialites.isEmpty()}">
    <tr><th>Nom</th><th>Description</th><th>Actions</th></tr>
    <tr th:each="s : ${specialites}">
        <td th:text="${s.nom}">Cardiologie</td>
        <td th:text="${s.description}">Cœur et vaisseaux</td>
        <td>
            <a th:href="@{/specialites/{id}/modifier(id=${s.id})}">Modifier</a>
            <form th:action="@{/specialites/{id}/supprimer(id=${s.id})}" method="post" style="display:inline">
                <button type="submit">Supprimer</button>
            </form>
        </td>
    </tr>
</table>
</body>
</html>
```

`templates/specialites/formulaire.html`

```html
<!DOCTYPE html>
<html lang="fr" xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Spécialité</title>
</head>
<body>
<h1 th:text="${specialite.id == null} ? 'Nouvelle spécialité' : 'Modifier la spécialité'">Spécialité</h1>

<form th:action="@{/specialites}" th:object="${specialite}" method="post">
    <input type="hidden" th:field="*{id}">   <!-- vide = création, rempli = modification -->

    <label>Nom :
        <input type="text" th:field="*{nom}">
    </label>
    <span th:if="${#fields.hasErrors('nom')}" th:errors="*{nom}" style="color:red"></span>
    <br>

    <label>Description :
        <textarea th:field="*{description}"></textarea>
    </label>
    <br>

    <button type="submit">Enregistrer</button>
    <a th:href="@{/specialites}">Annuler</a>
</form>
</body>
</html>
```

> On utilise un `<form method="post">` pour supprimer, jamais un simple lien. Spring Security ajoute alors automatiquement le jeton CSRF (protection contre les attaques par formulaire piégé) dans les formulaires construits avec `th:action`.

### 4.6 La configuration de sécurité (provisoire)

Dès que Spring Security est présent, **toutes les pages demandent un mot de passe**. Pour développer tranquillement, on ouvre tout pour l'instant. On sécurisera plus tard (connexion patient / médecin, rôles).

`config/SecurityConfig.java`

```java
package com.doctopaslibre.mondocteur.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Config de DÉVELOPPEMENT : tout est ouvert. À durcir avant la démo.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll())
            // la console H2 n'envoie pas de jeton CSRF et s'affiche dans une iframe
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
```

Plus tard, on remplacera `anyRequest().permitAll()` par des règles du type :

```java
.requestMatchers("/medecin/**").hasRole("MEDECIN")
.requestMatchers("/", "/inscription", "/css/**").permitAll()
.anyRequest().authenticated()
```

## 5. Configuration : application.properties, H2 et Supabase

On utilise deux **profils** :

- `dev` : base **H2 en mémoire**. Rien à installer, mais la base est vidée à chaque redémarrage. C'est le profil par défaut.
- `supabase` : la vraie base **PostgreSQL** hébergée sur Supabase, partagée par toute l'équipe.

`src/main/resources/application.properties` (commun à tous)

```properties
spring.application.name=mondocteur
# Profil utilisé si on n'en précise pas
spring.profiles.active=dev
spring.jpa.open-in-view=false
```

`src/main/resources/application-dev.properties`

```properties
spring.datasource.url=jdbc:h2:mem:doctopaslibre
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true
# Crée les tables au démarrage et les supprime à l'arrêt
spring.jpa.hibernate.ddl-auto=create-drop
# Affiche le SQL généré dans la console (pratique pour comprendre)
spring.jpa.show-sql=true
```

`src/main/resources/application-supabase.properties`

```properties
spring.datasource.url=${SUPABASE_DB_URL}
spring.datasource.username=${SUPABASE_DB_USER}
spring.datasource.password=${SUPABASE_DB_PASSWORD}
# Met à jour les tables sans les effacer
spring.jpa.hibernate.ddl-auto=update
```

Les `${...}` sont des **variables d'environnement**. Les identifiants restent sur votre PC et ne vont jamais sur GitHub.

> **🔒 Règle d'or : on ne commite JAMAIS un mot de passe.** Si un mot de passe part sur GitHub par erreur, prévenez David : il faudra le changer dans Supabase. Supprimer le commit ne suffit pas.

**Où trouver les valeurs Supabase :** projet Supabase > bouton **Connect** > onglet **JDBC**. Choisissez **Session pooler** : la connexion directe ne marche souvent pas sur les réseaux IPv4 (box, wifi de la fac). Vous obtenez quelque chose comme :

| Variable | Exemple de valeur |
|---|---|
| `SUPABASE_DB_URL` | `jdbc:postgresql://aws-0-eu-west-3.pooler.supabase.com:5432/postgres` (copiez l'hôte exact affiché par Supabase) |
| `SUPABASE_DB_USER` | `postgres.qczaeedikvnkkbzosqtl` |
| `SUPABASE_DB_PASSWORD` | demandez-le à David |

**Définir les variables :**

- **IntelliJ :** *Run* > *Edit Configurations…* > votre config Spring Boot > champ *Environment variables*. Mettez aussi `supabase` dans *Active profiles*.
- **PowerShell (Windows), pour la session en cours :**

  ```powershell
  $env:SUPABASE_DB_URL="jdbc:postgresql://...pooler.supabase.com:5432/postgres"
  $env:SUPABASE_DB_USER="postgres.qczaeedikvnkkbzosqtl"
  $env:SUPABASE_DB_PASSWORD="le-mot-de-passe"
  ```

- **macOS / Linux :** même chose avec `export SUPABASE_DB_URL="..."`.

## 6. Lancer l'application

Prérequis : **Java 21** (vérifier avec `java -version`). Maven n'est pas nécessaire : le projet contient `mvnw`, qui le télécharge tout seul.

Depuis le dossier `mondocteur/` :

| Action | Windows | macOS / Linux |
|---|---|---|
| Lancer (profil dev, H2) | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Lancer sur Supabase | `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=supabase"` | `./mvnw spring-boot:run -Dspring-boot.run.profiles=supabase` |
| Lancer les tests | `.\mvnw.cmd test` | `./mvnw test` |

Dans IntelliJ : ouvrez le dossier `mondocteur/` (pas la racine du repo), puis clic sur le ▶ vert à côté de `main` dans `MondocteurApplication`.

Quand la console affiche `Started MondocteurApplication`, ouvrez :

- http://localhost:8080/specialites : la page de l'exemple.
- http://localhost:8080/h2-console : la console de la base H2 (profil dev). JDBC URL : `jdbc:h2:mem:doctopaslibre`, utilisateur `sa`, mot de passe vide.

Avec DevTools, l'application redémarre seule quand on recompile. Dans IntelliJ : *Build* > *Build Project* (Ctrl+F9), ou activez *Settings* > *Advanced Settings* > *Allow auto-make to start even if developed application is currently running*.

## 7. Erreurs fréquentes

| Symptôme | Cause probable | Solution |
|---|---|---|
| Une page de login inattendue s'affiche | Spring Security bloque tout par défaut | Ajouter le `SecurityConfig` de la section 4.6 |
| `Whitelabel Error Page` 404 | Mauvaise URL, ou le controller n'est pas trouvé | Vérifier l'URL du `@GetMapping`. Vérifier que le controller est **sous** `com.doctopaslibre.mondocteur` |
| `TemplateInputException: Error resolving template [specialites/liste]` | Le fichier HTML n'existe pas à cet endroit | Le `return "specialites/liste"` doit correspondre à `templates/specialites/liste.html` (attention aux majuscules) |
| `Port 8080 was already in use` | L'appli tourne déjà (autre fenêtre, ancien lancement) | Arrêter l'autre instance, ou ajouter `server.port=8081` |
| 403 Forbidden sur un POST | Jeton CSRF absent | Utiliser `th:action="@{...}"` dans le formulaire, pas `action="..."` |
| `No default constructor for entity` | Constructeur vide manquant dans l'entité | Ajouter `public MaClasse() { }` |
| `Property or field 'nom' cannot be found` | Getter manquant ou mal nommé | Ajouter `getNom()`. Le nom du champ dans le template doit correspondre |
| Erreur 400 en envoyant un formulaire invalide | `BindingResult` absent ou mal placé | Le mettre juste après le paramètre `@Valid` |
| `Failed to configure a DataSource` | Profil supabase sans variables d'environnement | Définir `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD`, ou lancer en profil dev |
| `Connection refused` / `UnknownHost` vers Supabase | Connexion directe IPv6 non supportée par le réseau | Utiliser l'URL du **Session pooler** (section 5) |
| `password authentication failed` | Mauvais utilisateur ou mot de passe | Avec le pooler, l'utilisateur est `postgres.qczaeedikvnkkbzosqtl`, pas `postgres` |
| Les données disparaissent au redémarrage | Normal en profil dev (H2 en mémoire + `create-drop`) | Utiliser le profil supabase pour garder les données |
| `LazyInitializationException` | Accès à une relation (`@OneToMany`…) hors transaction | Charger les données dans le Service (méthode annotée `@Transactional`) avant de les passer à la vue |
| `java: release version 21 not supported` | Mauvaise version de Java dans IntelliJ | *File* > *Project Structure* > SDK = 21 |

Astuce : en cas d'erreur, lisez la console **de bas en haut** et cherchez la première ligne `Caused by:`. C'est presque toujours la vraie cause.

## 8. Mémo des annotations

| Annotation | Où | Rôle |
|---|---|---|
| `@SpringBootApplication` | Classe principale | Démarre Spring Boot |
| `@Entity` | Modèle | La classe devient une table |
| `@Id`, `@GeneratedValue` | Attribut | Clé primaire auto-incrémentée |
| `@ManyToOne`, `@OneToMany` | Attribut | Relations entre tables |
| `@NotBlank`, `@Email`, `@Size`, `@Past` | Attribut | Règles de validation |
| `@Service` | Service | Classe de logique métier |
| `@Transactional` | Méthode de Service | Tout réussit ou tout est annulé |
| `@Controller` | Controller | Classe qui renvoie des pages HTML |
| `@RequestMapping("/x")` | Classe controller | Préfixe d'URL commun |
| `@GetMapping`, `@PostMapping` | Méthode | Répond à un GET / POST |
| `@PathVariable` | Paramètre | Lit `{id}` dans l'URL |
| `@RequestParam` | Paramètre | Lit `?ville=Paris` dans l'URL |
| `@ModelAttribute` + `@Valid` | Paramètre | Récupère et valide un formulaire |
| `@Configuration`, `@Bean` | Config | Déclare de la configuration |

## Pour aller plus loin

- Guide officiel « Serving Web Content with Spring MVC » : https://spring.io/guides/gs/serving-web-content
- Guide officiel « Accessing Data with JPA » : https://spring.io/guides/gs/accessing-data-jpa
- Documentation Thymeleaf (en anglais) : https://www.thymeleaf.org/doc/tutorials/3.1/usingthymeleaf.html
