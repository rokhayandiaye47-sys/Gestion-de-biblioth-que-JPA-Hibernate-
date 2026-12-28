# Application de Gestion d'une Bibliothèque

## 1. Présentation du projet

Ce projet consiste à développer une application Java de gestion d'une bibliothèque en utilisant JPA et Hibernate pour assurer la persistance des données dans une base de données MySQL.

L'application permet de gérer les auteurs, les livres et les emprunts à travers une architecture organisée en plusieurs couches.

## 2. Objectifs

- Maîtriser JPA et Hibernate.
- Assurer la connexion entre Java et MySQL.
- Gérer les relations entre les entités.
- Mettre en place un DAO générique.
- Séparer les responsabilités entre les différentes couches.
- Comprendre et éviter le problème N+1.

## 3. Technologies utilisées

- **Java :** 17 ou supérieur
- **Maven :** Gestion des dépendances
- **MySQL :** Gestion de la base de données
- **JPA :** Persistance des données
- **Hibernate :** Implémentation de JPA
- **IntelliJ IDEA :** Environnement de développement

## 4. Fonctionnalités

### Gestion des auteurs
- Ajouter un auteur.
- Consulter la liste des auteurs.
- Rechercher un auteur.
- Modifier un auteur.
- Supprimer un auteur.

### Gestion des livres
- Ajouter un livre.
- Consulter les livres.
- Associer un livre à un auteur.
- Modifier et supprimer un livre.

### Gestion des emprunts
- Enregistrer un emprunt.
- Vérifier la disponibilité d'un livre.
- Enregistrer le retour d'un livre.
- Consulter les emprunts en cours.
- Afficher les emprunts en retard.

## 5. Architecture du projet

Le projet est organisé en plusieurs packages :

- **entity :** Contient les entités Auteur, Livre et Emprunt.
- **dao :** Gère l'accès aux données.
- **service :** Contient les règles métier.
- **ui :** Gère l'interaction avec l'utilisateur.
- **config :** Contient la configuration JPA/Hibernate.

## 6. Base de données

Nom de la base de données : `bibliotheque_db`

Les principales tables sont :
- auteur
- livre
- emprunt

Les relations sont :
- Un auteur peut avoir plusieurs livres.
- Un livre peut être associé à plusieurs emprunts au fil du temps.

## 7. Installation et exécution

### Prérequis
- Installer Java 17 ou supérieur.
- Installer Maven.
- Installer MySQL.
- Disposer d'IntelliJ IDEA.

### Configuration
1. Créer la base de données `bibliotheque_db` dans MySQL.
2. Configurer les paramètres de connexion dans `persistence.xml`.
3. Vérifier les dépendances dans `pom.xml`.
4. Ouvrir le projet dans IntelliJ IDEA.
5. Télécharger les dépendances Maven.
6. Exécuter la classe principale contenant le menu console.

## 8. Gestion des performances

Le projet aborde le problème N+1 rencontré lors du chargement des relations entre les livres et les auteurs.

La solution étudiée consiste à utiliser `JOIN FETCH` afin de charger les données nécessaires dans une requête adaptée.

## 9. Auteur du projet

**Nom :** [Ton nom et prénom]  
**Formation :** Licence 3 – Informatique de Gestion  
**Module :** Java – JPA / Hibernate  
**Année universitaire :** 2026-2027

---

*Projet réalisé dans le cadre des travaux pratiques de Java JPA/Hibernate.*