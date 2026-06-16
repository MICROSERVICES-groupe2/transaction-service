# bank-platform-transactions

Service de transactions et transferts pour la plateforme bancaire distribuée. Ce service gère les dépôts, retraits et transferts, en s'assurant que les règles de gestion (comme les commissions et les vérifications de solde) sont appliquées.

## Technologies
- Java 17
- Spring Boot 3.x
- Spring Data MongoDB (Base de données principale)
- Spring Kafka (Messagerie asynchrone pour la traçabilité)
- Maven
- Docker & Docker Compose

## Port
Le service écoute par défaut sur le port `8083`.

## Structure du Projet
- `src/main/java/com/inf462/transaction/` : Code source principal.
  - `model/` : Entités métier (Transaction, Transfer, etc.).
  - `repository/` : Interfaces d'accès aux données MongoDB.
  - `service/` : Logique métier (calcul de commission, vérification de solde, etc.).
  - `controller/` : Points d'entrée de l'API REST.
  - `config/` : Configurations (Kafka, WebClient, etc.).
- `src/test/` : Tests unitaires et d'intégration.
- `docker/` : Dockerfile et configurations Docker Compose pour l'environnement de développement.
- `docs/` : Documentation détaillée du service.

---



### Prérequis
Pour faire tourner ce projet, nous aurons besoin de :
- **Java 17** ou supérieur.
- **Maven** installé.
- **Docker** et **Docker Compose** pour lancer les dépendances (Base de données et Kafka).

### 1. Démarrer l'infrastructure de base
Le service dépend de MongoDB et de Kafka. Vous pouvez les démarrer facilement avec Docker Compose :
```bash
cd docker
./docker-compose up -d mongodb zookeeper kafka
```
*Note : Cela démarre la base de données et le système de messagerie en arrière-plan.*

### 2. Démarrer l'application (Service de Transactions)
Une fois l'infrastructure prête, lancez le service avec Maven à la racine du projet (`transaction-service`) :
```bash
mvn spring-boot:run
```
L'application sera accessible à l'adresse : `http://localhost:8083`.



### 3. Vérifier que tout fonctionne (Health Check)
nous pouvons tester si le service est bien en ligne en ouvrant un terminal ou un navigateur :
```bash
curl http://localhost:8083/actuator/health
```
Si le service est opérationnel, vous devriez voir la réponse `{"status":"UP"}`.

---

## 🧪 Comment exécuter les tests ?

Tester l'application est crucial pour vérifier que les règles métiers fonctionnent.

- **Lancer tous les tests (unitaires et intégration)** :
  ```bash
  mvn test
  ```
  Cela va compiler le code et lancer l'ensemble des tests automatisés situés dans le dossier `src/test/`. Si tout est au vert ("BUILD SUCCESS"), le code fonctionne correctement !

---

## 📖 Comment ça marche (Architecture) ?

1. **API REST** : Le client (ou une interface web) envoie une requête HTTP (ex: `POST /api/v1/transactions/deposit`) au contrôleur du service.
2. **Logique Métier** : Le service (ex: `TransactionService`) reçoit la requête et applique la logique métier (calculer la commission, vérifier que le compte existe, etc.).
3. **Communication Externe** : Si besoin, le service interroge le `account-service` via HTTP (`WebClient`) pour vérifier le solde du compte.
4. **Persistance** : La transaction est sauvegardée dans **MongoDB**.
5. **Événements** : Une fois la transaction validée, un événement est publié sur **Kafka** pour informer les autres services (ex: pour la mise à jour asynchrone des comptes ou la traçabilité).
