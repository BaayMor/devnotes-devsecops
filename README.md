# DevNotes — Projet DevSecOps

[![CI/CD - DevNotes](https://github.com/BaayMor/devnotes-devsecops/actions/workflows/ci.yml/badge.svg)](https://github.com/BaayMor/devnotes-devsecops/actions/workflows/ci.yml)

Mini carnet de notes en mémoire, utilisé comme application fil rouge pour reproduire la logique des TP DevSecOps : Git/GitHub, Maven, Docker, GitHub Actions, Gitleaks, Trivy, SonarCloud, Prometheus et Grafana.

## Statut du projet

- **Dépôt** : https://github.com/BaayMor/devnotes-devsecops
- **Image Docker Hub** : https://hub.docker.com/r/morrseck/devnotes
- **Pipeline** : vert (Gitleaks, Maven, SonarCloud, Docker, Trivy, push)
- **SonarCloud** : Quality Gate OK — Security A, Reliability A, Maintainability A, couverture 91,9 %
- **Trivy** : 0 vulnérabilité `CRITICAL`/`HIGH` (voir `.trivyignore` pour les exceptions documentées)

## 1. Stack technique

- Java 21
- Spring Boot 3.5.16
- Maven 3.10
- Docker / Docker Compose
- GitHub Actions
- Gitleaks, Trivy, SonarCloud
- Spring Boot Actuator + Micrometer + Prometheus + Grafana

## 2. Fonctionnalités

| Méthode | URL | Description |
|---|---|---|
| GET | `/` | Page web DevNotes (liste, ajout, suppression) |
| GET | `/api/notes` | Liste des notes au format JSON |
| POST | `/api/notes` | Crée une note — body `{"text":"..."}` |
| DELETE | `/api/notes/{id}` | Supprime une note |
| GET | `/actuator/health` | État de santé de l'application |
| GET | `/actuator/prometheus` | Métriques Prometheus |

Les données sont stockées en mémoire : elles sont perdues au redémarrage. C'est volontaire pour rester minimaliste et éviter une base de données.

## 3. Structure du projet

```text
devnotes-devsecops/
├── .github/workflows/ci.yml
├── .gitignore
├── .dockerignore
├── .trivyignore
├── Dockerfile
├── pom.xml
├── README.md
├── RAPPORT.md
├── DEMO.md
├── docs/captures/            # captures d'écran intégrées au rapport
├── src/main/java/com/example/devnotes/
│   ├── DevNotesApplication.java
│   ├── Note.java
│   ├── NoteService.java
│   └── NoteController.java
├── src/main/resources/
│   ├── application.properties
│   └── static/index.html
├── src/test/java/com/example/devnotes/
│   └── NoteControllerTest.java
└── monitoring/
    ├── docker-compose.yml
    ├── prometheus.yml
    └── grafana/
        ├── dashboards/jvm-micrometer-11378.json
        └── provisioning/
            ├── datasources/prometheus.yml
            └── dashboards/dashboards.yml
```

## 4. Prérequis

Vérifier les versions :

```powershell
git --version
java -version
mvn -version
docker --version
docker info
```

`docker info` doit répondre sans erreur. Si ce n'est pas le cas, démarrer **Docker Desktop** et attendre que le moteur soit prêt.

## 5. Lancer l'application en local

Depuis la racine du projet :

```powershell
mvn clean verify
java -jar target\devnotes-0.0.1-SNAPSHOT.jar
```

Ouvrir ensuite :

- http://localhost:8081
- http://localhost:8081/api/notes
- http://localhost:8081/actuator/health
- http://localhost:8081/actuator/prometheus

Pour arrêter l'application : `Ctrl + C` dans le terminal.

### Tester l'API avec curl

PowerShell peut confondre `curl` avec `Invoke-WebRequest` ; utiliser `curl.exe` :

```powershell
curl.exe http://localhost:8081/api/notes

curl.exe -X POST http://localhost:8081/api/notes `
  -H "Content-Type: application/json" `
  -d '{\"text\":\"Première note\"}'

curl.exe -X DELETE http://localhost:8081/api/notes/1
```

## 6. Tests

```powershell
mvn test
```

Les tests couvrent :

- l'affichage de la page d'accueil ;
- la liste vide au démarrage ;
- la création, la lecture et la suppression d'une note ;
- le rejet d'un texte vide ;
- le code 404 lors de la suppression d'une note inexistante.

Le rapport de couverture JaCoCo est généré dans :

```text
target/site/jacoco/index.html
```

## 7. Construire et tester l'image Docker

Le jar doit d'abord être construit :

```powershell
mvn clean package
docker build -t morrseck/devnotes:latest .
```

Lancer le conteneur :

```powershell
docker run --rm -p 8081:8081 morrseck/devnotes:latest
```

Vérifier dans le navigateur : http://localhost:8081

Publier l'image :

```powershell
docker login
docker push morrseck/devnotes:latest
```

## 8. GitHub Actions — secrets à configurer

Dans GitHub : **Settings → Secrets and variables → Actions → New repository secret**.

| Secret | Valeur |
|---|---|
| `DOCKERHUB_USERNAME` | Ton username Docker Hub |
| `DOCKERHUB_TOKEN` | Ton token personnel Docker Hub (Read & Write) |
| `SONAR_TOKEN` | Token généré dans SonarCloud |
| `SONAR_ORGANIZATION` | Clé de ton organisation SonarCloud |
| `SONAR_PROJECT_KEY` | Clé du projet SonarCloud |

Ne jamais mettre ces valeurs dans le code ou dans un fichier commité.

## 9. Pipeline CI/CD

Le workflow `.github/workflows/ci.yml` s'exécute sur chaque push et pull request vers `main`.

Étapes :

1. Checkout complet de l'historique Git.
2. Gitleaks : détection de secrets.
3. Upload du rapport Gitleaks (`gitleaks-report`).
4. Installation de Java 21.
5. `mvn clean verify` : compilation, tests, couverture.
6. SonarCloud : analyse qualité.
7. Login Docker Hub.
8. Build de l'image Docker.
9. Test du conteneur avec `curl`.
10. Nettoyage du conteneur.
11. Trivy : scan des vulnérabilités `CRITICAL` et `HIGH`.
12. Upload du rapport Trivy (`trivy-report`).
13. Push de l'image, uniquement sur `main`.

Le pipeline a été validé le 9 décembre 2026 : toutes les étapes passent. SonarCloud relève 0 bug, 0 vulnérabilité et 0 code smell, avec 91,9 % de couverture. Trivy ne remonte plus aucune vulnérabilité `CRITICAL`/`HIGH`.

Les actions tierces sont épinglées par SHA complet et les secrets SonarCloud sont passés par des variables d'environnement, conformément aux règles de sécurité SonarCloud sur les workflows.

### Exception Trivy

`.trivyignore` contient deux CVE `spring-webmvc` (`CVE-2026-47884`, `CVE-2026-47890`) :

- `XsltView` n'est pas utilisé par DevNotes (API JSON + page statique) ;
- aucun correctif n'existe sur Spring Framework 6.2.x, la correction étant publiée en 7.0.9 (Spring Boot 4.x) ;
- l'exception est documentée et à revoir lors de la migration vers Spring Boot 4.

## 10. Monitoring avec Prometheus et Grafana

Démarrer d'abord l'application Spring Boot sur le port 8081.

Puis, dans un autre terminal :

```powershell
cd monitoring
docker compose up -d
```

Services :

- Prometheus : http://localhost:9090
- Grafana : http://localhost:3000 (admin / admin)

Grafana est **provisionné automatiquement** : la datasource Prometheus (`http://prometheus:9090`) et le dashboard **11378** sont chargés depuis `monitoring/grafana/`. Ouvrir directement :

```text
http://localhost:3000/d/spring_boot_21/spring-boot-2-1-system-monitor
```

Sélectionner `application = devnotes` et la plage **Last 15 minutes**.

Vérifier que Prometheus voit l'application :

- http://localhost:9090/targets
- La cible `devnotes` doit être **UP**.

Pour arrêter le monitoring :

```powershell
cd monitoring
docker compose down
```

## 11. Dépannage

### Le port 8081 est déjà utilisé

```powershell
netstat -ano | findstr :8081
```

Arrêter le processus concerné ou changer `server.port` dans `application.properties`.

### Docker ne démarre pas

- Ouvrir Docker Desktop.
- Attendre l'état « Engine running ».
- Relancer `docker info`.

### Prometheus ne voit pas l'application

- Vérifier que l'application tourne sur `http://localhost:8081/actuator/prometheus`.
- Vérifier `monitoring/prometheus.yml` : la cible doit être `host.docker.internal:8081`.
- Sur Linux, conserver `extra_hosts: host.docker.internal:host-gateway`.
- Redémarrer : `docker compose restart prometheus`.

### Le pipeline échoue à l'étape SonarCloud

- Vérifier que le dépôt GitHub est **public** (offre gratuite SonarCloud).
- Vérifier `SONAR_TOKEN`, `SONAR_ORGANIZATION` et `SONAR_PROJECT_KEY`.
- Vérifier que le projet existe bien dans SonarCloud.

### Le pipeline échoue à l'étape Trivy

- Consulter l'artefact `trivy-report`.
- Corriger les CVE corrigeables ou mettre à jour l'image de base.
- Les versions de Tomcat et Jackson peuvent être forcées dans `pom.xml` via `<tomcat.version>` et `<jackson-bom.version>`.
- `ignore-unfixed: true` évite de bloquer sur des CVE sans correctif disponible.
- Une exception réellement non applicable peut être documentée dans `.trivyignore`, avec justification et date de revue.

## 12. Démonstration pas à pas

Le fichier **[DEMO.md](DEMO.md)** contient le script complet de démonstration pour le professeur : préparation, commandes, résultats attendus, phrase à dire à chaque étape, questions probables et plan B.

## 13. Commandes Git utiles

```powershell
git status
git add .
git commit -m "feat: ajout de la fonctionnalité"
git push origin main
```

Convention de commits utilisée dans les TP :

- `feat:` nouvelle fonctionnalité
- `fix:` correction de bug
- `test:` ajout ou modification de tests
- `chore:` maintenance ou configuration
- `docs:` documentation

## 14. Sécurité

- Ne jamais committer de token, mot de passe ou clé.
- Utiliser les GitHub Secrets pour les identifiants.
- Gitleaks doit rester la première étape du pipeline.
- Le token Docker Hub doit être un token dédié, révocable, avec le minimum de permissions.
- Épingler les actions tierces par SHA complet pour éviter une modification silencieuse du code exécuté.
- Passer les secrets par `env` plutôt que de les injecter directement dans un bloc `run`.
- Maintenir les dépendances à jour : la mise à jour Spring Boot 3.3.5 → 3.5.16, Tomcat 10.1.59 et Jackson 2.21.7 a supprimé 40 CVE de l'image initiale.
- Toute exception `.trivyignore` doit être justifiée, limitée dans le temps et revue.
