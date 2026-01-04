# Étude de Cas : Rest-Benchmark (Performance Analysis)

## 📌 Présentation du Projet
Ce laboratoire technique est dédié à l'analyse comparative des performances entre différentes implémentations de services Web REST au sein de l'écosystème JVM. L'objectif est de mesurer la latence, le débit et l'utilisation des ressources (CPU/RAM) sous différentes charges.

Trois approches majeures sont étudiées :
1.  **Jersey Framework** : Implémentation de référence JAX-RS.
2.  **Spring Boot (Web MVC)** : Approche classique basée sur `@RestController`.
3.  **Spring Data REST** : Exposition automatique et performante des répertoires JPA.

## 🏗️ Architecture du Laboratoire
Le projet utilise une stack d'observabilité complète pour capture les métriques :
-   **PostgreSQL** : Stockage persistant des données métier.
-   **Prometheus** : Collecte des métriques d'application via Micrometer.
-   **InfluxDB** : Réceptacle pour les données de séries temporelles issues des tests de charge (JMeter).
-   **Grafana** : Visualisation en temps réel des tableaux de bord de performance.

## 🛠️ Modèle de Données (Refactorisé)
Le domaine métier a été harmonisé pour toutes les implémentations :
-   **Department** : Structure organisationnelle des produits.
-   **Product** : Entité métier principale avec gestion du stock (`availQuantity`) et des prix (`unitPrice`).

## 🚀 Mise en Route rapide
### Prérequis
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### Lancement de l'infrastructure
```bash
docker-compose up -d
```

### Compilation des modules
```bash
mvn clean install
```

## 📊 Scénarios de Test
Les fichiers `.jmx` inclus permettent de simuler :
-   **Read-Heavy** : Prédominance de lectures sur les produits.
-   **Mixed-Load** : Mélange équilibré de lectures et d'écritures.
-   **Join-Filter** : Tests d'optimisation (Join-Fetch) sur les départements.

---
*Projet réalisé dans le cadre d'une étude sur l'optimisation des architectures REST.*
