# Rapport — Projet DevSecOps : DevNotes

**Nom :** _à compléter_
**Formation / groupe :** _à compléter_
**Date :** _à compléter_
**Dépôt GitHub :** https://github.com/BaayMor/devnotes-devsecops
**Image Docker Hub :** https://hub.docker.com/r/morrseck/devnotes

---

## 1. Objectif

L'objectif de ce projet est de mettre en pratique la chaîne DevSecOps vue dans les TP, sur une application Spring Boot minimaliste appelée **DevNotes** :

- versionner le code avec Git et GitHub ;
- construire et tester l'application avec Maven ;
- construire une image Docker et la publier sur Docker Hub ;
- automatiser le build, les tests et la publication avec GitHub Actions ;
- détecter les secrets avec Gitleaks ;
- scanner l'image avec Trivy ;
- analyser la qualité du code avec SonarCloud ;
- superviser l'application avec Actuator, Prometheus et Grafana.

L'application est un mini carnet de notes en mémoire. Elle expose une page web et une API REST simple.

---

## 2. Architecture

```text
Développeur
   │ git push
   ▼
GitHub ──► GitHub Actions
              ├── Gitleaks
              ├── Maven (build + tests + JaCoCo)
              ├── SonarCloud
              ├── Docker build + test
              ├── Trivy
              └── Docker Hub (push)
                        │
                        ▼
                 Image publiée

Application Spring Boot (port 8080)
   │ /actuator/prometheus
   ▼
Prometheus (port 9090) ──► Grafana (port 3000)
```

### Composants

| Composant | Rôle |
|---|---|
| Spring Boot | Application web et API REST |
| Maven | Compilation, tests, packaging |
| Docker | Image reproductible |
| GitHub Actions | Orchestration CI/CD |
| Gitleaks | Détection de secrets |
| Trivy | Détection de vulnérabilités dans l'image |
| SonarCloud | Analyse statique et Quality Gate |
| Actuator / Micrometer | Exposition des métriques |
| Prometheus | Collecte des métriques |
| Grafana | Visualisation |

---

## 3. Partie 1 — Git et GitHub

### 3.1 Initialisation

Commandes exécutées :

```powershell
git init
git add .
git commit -m "feat: initial DevNotes application"
git branch -M main
git remote add origin <URL_DU_DEPOT>
git push -u origin main
```

### 3.2 Captures à ajouter

<!-- TODO: capture du dépôt GitHub et de l'historique des commits -->

### 3.3 Explication

- `git init` crée le dépôt local.
- `git add .` prépare les fichiers pour le commit.
- `git commit` enregistre un instantané du projet.
- `git branch -M main` renomme la branche principale.
- `git remote add origin` relie le dépôt local au dépôt distant.
- `git push -u origin main` envoie le projet sur GitHub et définit `main` comme branche par défaut.

---

## 4. Partie 2 — Application Spring Boot

### 4.1 Fonctionnalités

| Méthode | URL | Description |
|---|---|---|
| GET | `/` | Page web DevNotes |
| GET | `/api/notes` | Liste des notes |
| POST | `/api/notes` | Création d'une note |
| DELETE | `/api/notes/{id}` | Suppression d'une note |
| GET | `/actuator/health` | État de santé |
| GET | `/actuator/prometheus` | Métriques |

### 4.2 Build et exécution locale

```powershell
mvn clean verify
java -jar target\devnotes-0.0.1-SNAPSHOT.jar
```

### 4.3 Captures à ajouter

<!-- TODO: capture de la page DevNotes sur localhost:8080 -->
<!-- TODO: capture de /actuator/health -->
<!-- TODO: capture de /actuator/prometheus -->
<!-- TODO: capture du BUILD SUCCESS Maven -->

### 4.4 Explication

`mvn clean verify` nettoie le dossier `target`, compile les sources, exécute les tests, produit le jar exécutable et génère le rapport de couverture JaCoCo. Le jar est ensuite lancé avec `java -jar`.

Les notes sont stockées dans une `ConcurrentHashMap`. Aucune base de données n'est nécessaire : le projet reste centré sur la chaîne DevSecOps.

---

## 5. Partie 3 — Docker et Docker Hub

### 5.1 Dockerfile

```dockerfile
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY target/devnotes-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 5.2 Commandes

```powershell
mvn clean package
docker build -t morrseck/devnotes:latest .
docker run --rm -p 8080:8080 morrseck/devnotes:latest
docker login
docker push morrseck/devnotes:latest
```

### 5.3 Captures à ajouter

<!-- TODO: capture de docker build -->
<!-- TODO: capture de docker run et de l'application dans le navigateur -->
<!-- TODO: capture de docker push -->
<!-- TODO: capture de l'image sur Docker Hub -->
<!-- TODO: capture de docker pull -->

### 5.4 Détails de l'image

- Nom : `morrseck/devnotes`
- Tag : `latest`
- Taille : _à compléter après le build_ (commande `docker images`)
- Image de base : `eclipse-temurin:21-jre-jammy`

### 5.5 Explication

- `docker build` construit l'image à partir du `Dockerfile`.
- `-p 8080:8080` mappe le port du conteneur vers le port de la machine.
- `docker push` publie l'image sur Docker Hub.
- `docker pull` permet de vérifier que l'image publiée est bien récupérable.

---

## 6. Partie 4 — Pipeline CI/CD

### 6.1 Secrets GitHub

| Secret | Rôle |
|---|---|
| `DOCKERHUB_USERNAME` | Nom d'utilisateur Docker Hub |
| `DOCKERHUB_TOKEN` | Token d'accès Docker Hub |
| `SONAR_TOKEN` | Token SonarCloud |
| `SONAR_ORGANIZATION` | Organisation SonarCloud |
| `SONAR_PROJECT_KEY` | Clé du projet SonarCloud |

### 6.2 Workflow

Le fichier `.github/workflows/ci.yml` définit les étapes suivantes :

1. Checkout complet ;
2. Gitleaks ;
3. upload du rapport Gitleaks ;
4. installation de Java 21 ;
5. `mvn clean verify` ;
6. SonarCloud ;
7. login Docker Hub ;
8. build Docker ;
9. test du conteneur ;
10. nettoyage ;
11. Trivy ;
12. upload du rapport Trivy ;
13. push Docker.

### 6.3 Captures à ajouter

<!-- TODO: capture du fichier ci.yml -->
<!-- TODO: capture du pipeline vert -->
<!-- TODO: capture des étapes Docker login, build et test -->

### 6.4 Explication

Le pipeline s'exécute à chaque push ou pull request vers `main`. Il installe Java 21, compile et teste le projet, analyse la qualité, construit l'image, vérifie que le conteneur répond, scanne l'image, puis publie l'image sur Docker Hub uniquement depuis la branche `main`.

---

## 7. Partie 5 — Gitleaks

### 7.1 Rôle de Gitleaks

Gitleaks est un outil de détection de secrets dans le code source et l'historique Git. Il recherche des motifs de clés API, tokens, mots de passe, clés privées, etc. Dans le pipeline, il s'exécute avant la compilation : si un secret est détecté, le pipeline échoue immédiatement.

### 7.2 Test avec un faux secret

Créer une branche temporaire :

```powershell
git switch -c test/gitleaks
```

Ajouter volontairement une ligne contenant un faux secret dans un fichier Java (valeur inventée, uniquement sur cette branche de test). Ne pas conserver cette ligne dans `main`.

Puis :

```powershell
git add .
git commit -m "test: inject fake secret"
git push origin test/gitleaks
```

Ouvrir une pull request vers `main` et observer le pipeline.

### 7.3 Captures à ajouter

<!-- TODO: capture du pipeline en échec -->
<!-- TODO: capture du message d'erreur Gitleaks -->
<!-- TODO: capture de l'artefact gitleaks-report -->

### 7.4 Questions du TP

**Que fait Gitleaks ?**

_À compléter : Gitleaks analyse le code et l'historique Git à la recherche de secrets (tokens, clés API, mots de passe, clés privées). Il permet d'empêcher qu'un secret soit publié dans le dépôt._

**Pourquoi le pipeline a-t-il échoué ?**

_À compléter : le pipeline a échoué parce que Gitleaks a détecté un secret dans le code. L'étape Gitleaks retourne un code d'erreur, ce qui arrête le job et empêche la suite du pipeline._

**Pourquoi commenter le secret ne suffit-il pas ?**

_À compléter : Gitleaks scanne tout l'historique Git. Même si le secret est retiré dans un nouveau commit, il reste présent dans l'ancien commit. Il faut réécrire l'historique (par exemple avec `git filter-repo`) ou considérer le secret comme compromis et le révoquer._

**Quel type de problèmes Gitleaks empêche-t-il ?**

_À compléter : la fuite de credentials, l'accès non autorisé à des services, la compromission de comptes cloud, etc._

**Que montre le rapport ?**

_À compléter : le fichier SARIF contient les secrets détectés, le fichier concerné, la ligne, la règle déclenchée et parfois l'extrait de code._

**Quelles actions entreprendre si un secret est détecté ?**

_À compléter : révoquer immédiatement le secret, le retirer du code et de l'historique, remplacer par un secret stocké dans GitHub Secrets, vérifier les journaux d'accès, informer l'équipe si nécessaire._

---

## 8. Partie 6 — Trivy

### 8.1 Paramètres du scan

```yaml
- name: Scan Docker image with Trivy
  uses: aquasecurity/trivy-action@0.28.0
  with:
    image-ref: ${{ env.DOCKER_IMAGE_NAME }}
    format: 'table'
    output: 'trivy-results.txt'
    exit-code: '1'
    severity: 'CRITICAL,HIGH'
    ignore-unfixed: true
```

### 8.2 Captures à ajouter

<!-- TODO: capture du scan Trivy -->
<!-- TODO: capture de l'artefact trivy-report -->

### 8.3 Explication des paramètres

- `image-ref` : image Docker à analyser.
- `format: table` : affichage lisible dans les logs.
- `output` : fichier de rapport réutilisé pour l'artefact.
- `exit-code: 1` : le pipeline échoue si des vulnérabilités sont trouvées.
- `severity: CRITICAL,HIGH` : seules les vulnérabilités critiques et élevées bloquent.
- `ignore-unfixed: true` : ignore les CVE sans correctif disponible, pour éviter un blocage permanent.

### 8.4 Questions du TP

**Que vérifie cette étape ?**

_À compléter : elle vérifie que l'image Docker ne contient pas de vulnérabilités critiques ou élevées dans les paquets OS et les bibliothèques applicatives._

**Pourquoi tester l'image localement avant de la pousser ?**

_À compléter : pour vérifier que le conteneur démarre et que l'application répond avant de publier une image potentiellement cassée ou vulnérable._

---

## 9. Partie 7 — SonarCloud

### 9.1 Configuration

1. Se connecter à SonarCloud avec GitHub.
2. Créer une organisation si nécessaire.
3. Analyser un nouveau projet et sélectionner le dépôt GitHub.
4. Générer un token.
5. Ajouter les secrets GitHub : `SONAR_TOKEN`, `SONAR_ORGANIZATION`, `SONAR_PROJECT_KEY`.

Le pipeline utilise le scanner Maven officiel :

```yaml
- name: SonarCloud scan
  env:
    SONAR_TOKEN: ${{ secrets.SONAR_TOKEN }}
  run: >
    mvn -B sonar:sonar
    -Dsonar.organization=${{ secrets.SONAR_ORGANIZATION }}
    -Dsonar.projectKey=${{ secrets.SONAR_PROJECT_KEY }}
    -Dsonar.host.url=https://sonarcloud.io
```

### 9.2 Captures à ajouter

<!-- TODO: capture de l'analyse SonarCloud -->
<!-- TODO: capture du Quality Gate -->
<!-- TODO: capture des notes Security, Reliability, Maintainability -->

### 9.3 Questions du TP

**Quel est le rôle de SonarCloud dans un pipeline DevSecOps ?**

_À compléter : SonarCloud analyse statiquement le code pour détecter les bugs, les vulnérabilités, les code smells et les hotspots de sécurité. Le Quality Gate permet de bloquer la fusion ou le déploiement si les critères de qualité ne sont pas respectés._

**Quel est le statut final ?**

- Passed / Failed : _à compléter_

**Notes obtenues :**

| Catégorie | Note |
|---|---|
| Security | _à compléter_ |
| Reliability | _à compléter_ |
| Maintainability | _à compléter_ |

**Quelles règles ajouter au Quality Gate ?**

_À compléter : par exemple, aucune vulnérabilité critique, couverture de tests minimale sur le nouveau code, pas de duplication excessive, pas de blocage sur les hotspots de sécurité, etc._

**Différence entre Trivy, Gitleaks et SonarCloud ?**

| Outil | Analyse |
|---|---|
| Gitleaks | Secrets dans le code et l'historique Git |
| Trivy | Vulnérabilités des images Docker et des dépendances |
| SonarCloud | Qualité et sécurité du code source (bugs, code smells, hotspots) |

---

## 10. Partie 8 — Monitoring

### 10.1 Actuator et Micrometer

Dépendances ajoutées :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Configuration :

```properties
management.endpoints.web.exposure.include=health,info,prometheus
management.endpoint.prometheus.enabled=true
management.metrics.tags.application=${spring.application.name}
```

### 10.2 Prometheus

`monitoring/prometheus.yml` :

```yaml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: "devnotes"
    metrics_path: "/actuator/prometheus"
    static_configs:
      - targets: ["host.docker.internal:8080"]
```

### 10.3 Docker Compose

```powershell
cd monitoring
docker compose up -d
```

Services :

- Prometheus : http://localhost:9090
- Grafana : http://localhost:3000 (admin / admin)

### 10.4 Grafana

1. Ajouter Prometheus comme datasource : `http://prometheus:9090`.
2. Importer le dashboard **11378**.
3. Sélectionner la datasource Prometheus.

### 10.5 Captures à ajouter

<!-- TODO: capture de /actuator/prometheus -->
<!-- TODO: capture des cibles Prometheus (UP) -->
<!-- TODO: capture de la datasource Grafana -->
<!-- TODO: capture du dashboard JVM -->
<!-- TODO: capture du dashboard CPU -->
<!-- TODO: capture du dashboard HTTP -->

### 10.6 Explication

Actuator expose les métriques de l'application sur `/actuator/prometheus`. Prometheus les collecte toutes les 15 secondes. Grafana interroge Prometheus et affiche les dashboards. On peut ainsi surveiller la mémoire JVM, l'utilisation CPU, les requêtes HTTP, etc.

---

## 11. Conclusion

_À compléter : résumer ce qui a été appris, les difficultés rencontrées, les améliorations possibles (par exemple : base de données, authentification, tests de charge, déploiement Kubernetes, etc.)._

---

## 12. Annexes

### Commandes utiles

```powershell
mvn clean verify
java -jar target\devnotes-0.0.1-SNAPSHOT.jar
docker build -t morrseck/devnotes:latest .
docker run --rm -p 8080:8080 morrseck/devnotes:latest
docker push morrseck/devnotes:latest
cd monitoring
docker compose up -d
docker compose down
```
