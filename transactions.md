# Transactions Service — Plan d'Implémentation Complet

**Service :** bank-platform-transactions  
**Port :** 8083  
**Base de données :** MongoDB  
**Langage :** Java 17 / Spring Boot 3.x  
**Phases plan :** P1.12 → P1.17

---

## Table des Matières

1. [T1 — Initialisation](#t1--initialisation)
2. [T2 — Modélisation MongoDB](#t2--modélisation-mongodb)
3. [T3 — Endpoints REST](#t3--endpoints-rest)
4. [T4 — Logique de Commission](#t4--logique-de-commission)
5. [T5 — Publication Kafka](#t5--publication-kafka)
6. [T6 — Tests + Dockerisation](#t6--tests--dockerisation)
7. [Ordre d'implémentation recommandé](#ordre-dimplémentation-recommandé)

---

## T1 — Initialisation

> P1.12 — Spring Boot avec MongoDB et Kafka

- [ ] Générer le projet via Spring Initializr :
  - Java 17, Spring Boot 3.x, Maven
  - Group : `com.bankplatform`, Artifact : `transactions-service`
- [ ] Ajouter les dépendances Maven :
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-mongodb`
  - `spring-kafka`
  - `spring-boot-starter-webflux` (WebClient)
  - `spring-boot-starter-validation`
  - `lombok`
  - `spring-boot-starter-actuator`
  - `resilience4j-spring-boot3`
  - `micrometer-registry-prometheus`
  - `opentelemetry-spring-boot-starter`
- [ ] Configurer `application.yml` :
  - MongoDB URI via `MONGODB_URI` (env var)
  - Kafka bootstrap servers via `KAFKA_BOOTSTRAP_SERVERS`
  - Port : `8083`
  - URL account-service : `ACCOUNT_SERVICE_URL`
  - Logging JSON structuré
- [ ] Vérifier le démarrage : `GET http://localhost:8083/actuator/health` → `{"status":"UP"}`

---

## T2 — Modélisation MongoDB

> P1.13 — Documents et index

- [ ] Créer le document `Transaction` :

  | Champ | Type | Description |
  |-------|------|-------------|
  | `id` | String (ObjectId) | PK MongoDB |
  | `accountId` | String | Compte concerné |
  | `type` | Enum | DEPOSIT / WITHDRAW / TRANSFER_IN / TRANSFER_OUT |
  | `montant` | BigDecimal | **Jamais float/double** |
  | `devise` | String | XAF / EUR / USD |
  | `statut` | Enum | PENDING / COMPLETED / FAILED / REVERSED |
  | `commission` | BigDecimal | Montant commission calculé |
  | `commissionRate` | BigDecimal | Taux appliqué |
  | `operatorId` | String | Opérateur financier |
  | `description` | String | Description libre |
  | `metadata` | Map<String, Object> | Données flexibles |
  | `timestamp` | Instant | Horodatage auto |

- [ ] Créer le document `Transfer` :

  | Champ | Type | Description |
  |-------|------|-------------|
  | `id` | String | PK |
  | `sourceAccountId` | String | Compte source |
  | `destinationAccountId` | String | Compte destination |
  | `montant` | BigDecimal | Montant transféré |
  | `frais` | BigDecimal | Frais de transfert |
  | `statut` | Enum | PENDING / COMPLETED / FAILED |
  | `type` | Enum | INTERNAL / EXTERNAL |
  | `timestamp` | Instant | auto |

- [ ] Créer les **index MongoDB** :
  ```javascript
  db.transactions.createIndex({ accountId: 1 })
  db.transactions.createIndex({ timestamp: -1 })
  db.transactions.createIndex({ statut: 1 })
  db.transactions.createIndex({ accountId: 1, timestamp: -1 })  // index composé
  ```
- [ ] Configurer la création automatique des index au démarrage Spring

---

## T3 — Endpoints REST

> P1.14 — API avec validation des plafonds

- [ ] Créer les DTOs :
  - `DepositRequest`, `WithdrawRequest`, `TransferRequest`
  - `TransactionResponse`, `TransferResponse`
  - `TransactionFilter` (accountId, type, from, to, statut)

- [ ] Implémenter les endpoints :

  | Méthode | Endpoint | Description |
  |---------|----------|-------------|
  | POST | `/api/transactions/deposit` | Dépôt — vérifier solde + plafonds |
  | POST | `/api/transactions/withdraw` | Retrait — vérifier solde suffisant |
  | POST | `/api/transfers/internal` | Transfert interne (même opérateur) |
  | POST | `/api/transfers/external` | Transfert inter-opérateurs |
  | GET | `/api/transactions` | Historique paginé avec filtres |
  | GET | `/api/transactions/{id}` | Détail d'une transaction |

- [ ] **Règle critique** : toujours vérifier solde ET plafonds **avant** d'exécuter → appel vers account-service
- [ ] Utiliser des transactions MongoDB multi-documents pour les transferts (atomicité)

---

## T4 — Logique de Commission

> P1.15 — Strategy Pattern

- [ ] Créer l'interface `CommissionStrategy` :
  ```java
  public interface CommissionStrategy {
      BigDecimal calculate(BigDecimal montant);
      String getOperatorCode();
  }
  ```
- [ ] Créer les implémentations par opérateur :
  - `WaveCommissionStrategy` — taux 1%
  - `OrangeMoneyCommissionStrategy` — taux 2%
  - `MTNCommissionStrategy` — taux 1.5%
- [ ] Créer `CommissionStrategyFactory` : retourne la bonne stratégie selon `operatorId`
- [ ] Stocker dans chaque document `Transaction` : `commission` (montant) + `commissionRate` (taux appliqué)
- [ ] Gérer le cas où l'opérateur est inconnu → taux par défaut ou exception

---

## T5 — Publication Kafka

> P1.16 — Événements asynchrones

- [ ] Configurer `KafkaTemplate<String, String>` dans Spring
- [ ] Créer la classe `TransactionEventPublisher` :
  - Publier `TransactionCreatedEvent` sur le topic `transactions.created` après chaque transaction réussie
  - Publier sur `audit.event` pour la traçabilité
- [ ] Format de l'événement JSON :
  ```json
  {
    "eventId": "uuid",
    "eventType": "TRANSACTION_CREATED",
    "timestamp": "2025-01-01T10:00:00Z",
    "payload": { ...transaction... }
  }
  ```
- [ ] Configurer la sérialisation JSON (Jackson serializer pour les valeurs Kafka)
- [ ] Gérer les erreurs de publication Kafka (log + ne pas bloquer la transaction)
- [ ] Configurer la rétention du topic `transactions.created` : 7 jours (côté Kafka infra)

---

## T6 — Tests + Dockerisation

> P1.17

- [ ] **Tests unitaires** (JUnit 5 + Mockito) :
  - [ ] `CommissionStrategyTest` — tester chaque stratégie (Wave, Orange, MTN)
  - [ ] `CommissionStrategyFactoryTest` — retour de la bonne stratégie
  - [ ] `TransactionServiceTest` — validation solde, logique de dépôt/retrait
  - [ ] `TransactionEventPublisherTest` — publication Kafka mockée

- [ ] **Tests d'intégration** (@SpringBootTest + TestContainers) :
  - [ ] `TransactionRepositoryTest` — CRUD MongoDB réel (TestContainers MongoDB)
  - [ ] `TransactionControllerIT` — test des endpoints avec MongoDB réel
  - [ ] `KafkaIntegrationTest` — vérifier la publication des événements (EmbeddedKafka)

- [ ] **Dockerisation** :
  - [ ] `docker/Dockerfile` multi-stage (maven:3.9 → eclipse-temurin:17-jre)
  - [ ] `docker/docker-compose.yml` : transactions-service + MongoDB + Kafka + ZooKeeper
  - [ ] Tester : `docker compose up` → `GET http://localhost:8083/actuator/health`

---

## Ordre d'implémentation recommandé

| # | Tâche | Dépendance | Durée estimée |
|---|-------|------------|---------------|
| 1 | T1 — Initialisation | — | 1h |
| 2 | T2 — Modélisation MongoDB + index | T1 | 2h |
| 3 | T4 — Strategy Pattern commissions | T1 | 2h |
| 4 | T3 — Endpoints REST + validation | T2, T4 | 3h |
| 5 | T5 — Publication Kafka | T3 | 2h |
| 6 | T6 — Tests unitaires | T3, T4, T5 | 2h |
| 7 | T6 — Tests d'intégration | T3 | 2h |
| 8 | T6 — Dockerisation | Tout | 1h |

**Durée totale estimée : 4–6 jours** (conforme plan P1.12 → P1.17 — le plus complexe des services core)

---

## Critères de validation production

- [ ] Dépôt/retrait vérifient le solde ET les plafonds avant exécution
- [ ] Soldes stockés en `BigDecimal` (jamais float/double)
- [ ] Commission calculée et stockée sur chaque transaction
- [ ] Événement Kafka publié après chaque transaction réussie
- [ ] Transfert inter-opérateurs atomique (annulation si étape échoue)
- [ ] Index MongoDB créés (performances requêtes)
- [ ] Circuit breaker actif sur les appels vers account-service
- [ ] Couverture tests ≥ 70%
- [ ] `docker compose up` démarre sans erreur
