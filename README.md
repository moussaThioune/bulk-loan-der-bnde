# 📘 Architecture Technique - Plateforme BNDE

Ce document décrit l'architecture de la plateforme BNDE basée sur des microservices, une interface web Angular, une gestion de l’authentification avec Keycloak, et un déploiement Kubernetes.

---

## 🧱 Composants Principaux

### 1. 🔐 Authentification - **Keycloak**
- Gère l'authentification des utilisateurs via OAuth2/OpenID Connect.
- Intégré avec Spring Security sur tous les microservices.
- Permet le Single Sign-On (SSO) entre les services.

### 2. 🧩 Microservices Spring Boot
Chacun de ces services est conteneurisé avec Docker et enregistré auprès d’Eureka.

| Service                      | Description                                        |
|-----------------------------|----------------------------------------------------|
| `fiche-transmission-service`| Gère les fiches de transmission                    |
| `workflow-dynamique-service`| Gère les processus BPMN dynamiques (Camunda)       |
| `ged-service`               | Interagit avec OpenKM pour la gestion documentaire |
| `gateway-server`           | Point d'entrée unique via Spring Cloud Gateway     |

Chaque service a sa propre base de données PostgreSQL.

### 3. 🌐 Gateway - **Spring Cloud Gateway**
- Route les requêtes vers les bons microservices.
- Applique des règles de sécurité (CORS, auth, etc.).
- Utilise les routes dynamiques et le discovery via Eureka.

### 4. 🛰️ **Eureka - Service Discovery**
- Permet aux microservices de se découvrir mutuellement sans hardcoding.
- Simplifie le scaling et la résilience.

### 5. 📁 GED - **OpenKM**
- Système de gestion électronique de documents.
- Le service `ged-service` agit comme wrapper API REST pour interagir avec OpenKM.

### 6. 🧑‍💻 UI Front-End - **Angular**
- Interface web moderne pour les agents de la BNDE.
- Connecté via le `gateway-server`.
- Utilise Keycloak pour l’authentification.

### 7. ⚙️ Config Server - **Spring Cloud Config**
- Centralise la configuration des microservices.
- Lecture des fichiers `.yml` depuis un repo Git `config-repo`.

### 8. ☸️ Déploiement Kubernetes
- Chaque service dispose de ses fichiers de déploiement et de service Kubernetes.
- Intégration facile dans un cluster K8s avec auto-scaling.

---

## 🔄 Flux de Données

1. L'utilisateur externe ou l'agent BNDE accède via VPN.
2. Il s'authentifie avec Keycloak.
3. Angular communique via le `gateway-server`.
4. Le gateway route vers le bon microservice.
5. Les microservices accèdent à leurs propres bases de données et interagissent si nécessaire via Eureka.
6. Le service GED interagit avec OpenKM.
7. L’ensemble est orchestré par Kubernetes.

---

## 🗃️ Technologies Utilisées

- Spring Boot, Spring Cloud Gateway, Spring Security, Eureka
- PostgreSQL
- Angular
- Keycloak
- OpenKM
- Docker & Kubernetes


---

## 📦 Structure du projet

```bash
bnde-architecture/
├── config-repo/
├── config-server/
├── discovery-server/
├── gateway-server/
├── fiche-transmission-service/
├── workflow-dynamique-service/
├── ged-service/
├── keycloak/
├── angular-backoffice/
├── k8s/
└── docker-compose.yml
