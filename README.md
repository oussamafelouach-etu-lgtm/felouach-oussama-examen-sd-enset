# felouach-oussama-examen-sd-enset

POC bancaire avec Spring Boot, Spring Cloud, Axon et React.

## Démarrage

```sh
docker compose up --build -d
```

Ouvrir http://localhost:3000. Pour le modèle conversationnel, définir `OPENAI_API_KEY` dans l'environnement avant le démarrage. Sans clé, l'assistant comprend les demandes de liste et les exécute via MCP.

Le RIB de test `000000000000000000000098` passe la validation simulée. Le compte débité dispose d'un solde simulé de 10 000 DH. Un virement en attente peut être exécuté, rejeté ou annulé. Ces trois états sont définitifs.

```sh
mvn verify
cd frontend
npm ci
npm run build
```

## Architecture

```mermaid
flowchart LR
    Web[React] --> G[Gateway réactive]
    G --> B[Bénéficiaires]
    G --> T[Virements]
    G --> C[Assistant]
    C -->|MCP lecture| B
    C -->|MCP lecture| T
    B --> A[Axon Server]
    T --> A
    B --> BH[(H2 bénéficiaires)]
    T --> TH[(H2 virements)]
    G --> E[Eureka]
    B --> E
    T --> E
    C --> E
    G --> F[Config Server]
    B --> F
    T --> F
    C --> F
```

```mermaid
classDiagram
    BeneficiaryController --> BeneficiaryService
    BeneficiaryService --> CreateBeneficiary
    BeneficiaryAggregate --> BeneficiaryCreated
    BeneficiaryProjection --> BeneficiaryCreated
    BeneficiaryProjection --> BeneficiaryRepository
    BeneficiaryRepository --> BeneficiaryView
    TransferController --> TransferService
    TransferService --> CreateTransfer
    TransferService --> ChangeTransferStatus
    TransferAggregate --> TransferCreated
    TransferAggregate --> TransferStatusChanged
    TransferProjection --> TransferCreated
    TransferProjection --> TransferStatusChanged
    TransferProjection --> TransferRepository
    TransferRepository --> TransferView
    BeneficiaryView "1" <-- "0..*" TransferView : beneficiaryId
    ChatController --> ChatService
    ChatService --> BeneficiaryMcpTools : MCP
    ChatService --> TransferMcpTools : MCP
```

## Sécurité proposée

En production, authentifier les utilisateurs via OpenID Connect et OAuth 2.0 avec Authorization Code et PKCE. Contrôler les jetons JWT au niveau de la passerelle et dans chaque API. Associer chaque bénéficiaire et compte au client connecté, contrôler cette propriété côté serveur et réserver l'exécution et le rejet à un rôle habilité.

Exposer la passerelle en HTTPS et employer le mTLS entre services, y compris pour MCP. Limiter le compte technique du chatbot aux outils de lecture et appliquer les mêmes autorisations métier aux requêtes MCP. Conserver les secrets dans un gestionnaire dédié et journaliser les changements d'état avec l'identité de l'auteur, sans enregistrer les RIB complets.

Dans Compose, le frontend est accessible sur localhost. Les services internes restent sur le réseau Compose.
