# Démonstration DevNotes — guide pas à pas pour le prof

> **Durée totale : 20 à 25 minutes.**
> Version courte (10 minutes) : étapes 3, 6, 8, 9 et 10.

Ce guide donne, pour chaque étape :

- ce qu'il faut **faire** (commandes ou clics) ;
- ce qui doit **s'afficher** ;
- ce qu'il faut **dire** au professeur.

---

## 0. Préparation — 10 minutes avant

### 0.1 Vérifier Docker

```powershell
docker info
```

Si erreur : ouvrir **Docker Desktop** et attendre « Engine running ».

### 0.2 Démarrer le monitoring (sans l'application)

```powershell
cd C:\Users\Dell\Desktop\devnotes-devsecops
docker compose -f monitoring/docker-compose.yml up -d
```

Vérifier :

```powershell
curl.exe -s http://localhost:9090/-/ready
curl.exe -s http://localhost:3000/api/health
```

Résultats attendus :

```text
Prometheus Server is Ready.
{"database":"ok","version":"11.3.0",...}
```

> L'application n'est pas encore démarrée : la cible Prometheus sera **DOWN**.
> C'est normal, elle passera **UP** à l'étape 10. C'est même une bonne démonstration.

### 0.3 Ouvrir les onglets du navigateur, dans cet ordre

1. Dépôt GitHub : https://github.com/BaayMor/devnotes-devsecops
2. Pipeline vert : https://github.com/BaayMor/devnotes-devsecops/actions (ouvrir le run le plus récent marqué d'une coche verte)
3. Docker Hub : https://hub.docker.com/r/morrseck/devnotes
4. SonarCloud : https://sonarcloud.io/project/overview?id=BaayMor_devnotes-devsecops
5. Application : http://localhost:8081 (sera démarrée à l'étape 4)
6. Prometheus : http://localhost:9090/targets
7. Grafana : http://localhost:3000/d/spring_boot_21/spring-boot-2-1-system-monitor

Identifiants Grafana : **admin / admin**.

### 0.4 Préparer le terminal

- Ouvrir VS Code sur le dossier `devnotes-devsecops`.
- Ouvrir un terminal PowerShell **à la racine du projet**.
- Agrandir la police (Ctrl + molette).
- Fermer les notifications Windows.

### 0.5 Vérifier que tout est propre

```powershell
git status
git log --oneline -5
```

Le dépôt doit être **propre** et la branche `main` à jour avec `origin/main`.

Libérer le port 8081 si un ancien conteneur de démonstration tourne encore (nécessaire pour l'étape 4, `java -jar`) :

```powershell
docker rm -f devnotes-demo
```

> Tu peux aussi garder ce conteneur et sauter l'étape 4 : l'application sera montrée directement via Docker. Mais le parcours complet est plus convaincant.

---

## 1. Introduction — 1 minute

### Ce que tu montres

Le `README.md` du dépôt, en particulier le schéma d'architecture et le tableau de la stack.

### Ce que tu dis

> « Je vais vous présenter **DevNotes**, une application Spring Boot minimaliste que j'ai utilisée comme fil rouge pour mettre en place une chaîne **DevSecOps** complète.
>
> L'application est un petit carnet de notes en mémoire, avec une page web et une API REST. Le but n'est pas l'application elle-même, mais tout ce qu'il y a autour : Git, tests automatisés, Docker, GitHub Actions, détection de secrets, scan de vulnérabilités, analyse de qualité et supervision.
>
> Le pipeline final enchaîne : **Gitleaks → Maven → SonarCloud → Docker → test du conteneur → Trivy → push Docker Hub**. »

### Astuce

Montre le schéma du `RAPPORT.md` section 2 : il résume toute la chaîne en une image.

---

## 2. Git et GitHub — 1 minute

### Commandes

```powershell
git log --oneline -10
git status
```

### Ce que tu montres

- L'historique des commits sur GitHub.
- Les fichiers : `pom.xml`, `src/`, `Dockerfile`, `.github/workflows/ci.yml`, `monitoring/`, `.trivyignore`, `RAPPORT.md`.
- Un commit en particulier : clique sur `ci: pin third-party actions by SHA...`.

### Ce que tu dis

> « Le projet est versionné sur GitHub, branche `main`. J'ai utilisé des commits conventionnels : `feat` pour l'application, `ci` pour le pipeline, `fix` pour les corrections de sécurité, `docs` pour la documentation.
>
> Le dépôt est **public**, ce qui permet d'utiliser SonarCloud gratuitement et de montrer le pipeline au professeur. Les secrets ne sont jamais dans le dépôt : ils sont dans **GitHub Secrets**. »

---

## 3. Compiler et tester — 2 minutes

### Commande

```powershell
mvn clean verify
```

### Résultat attendu

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Ce que tu montres ensuite

Ouvrir le rapport de couverture :

```powershell
start target\site\jacoco\index.html
```

Résultat : **93,1 % des lignes** couvertes (27/29), **87,5 % des branches**.

### Ce que tu dis

> « Maven nettoie le dossier `target`, compile le code, exécute les tests, produit le jar exécutable et génère le rapport de couverture JaCoCo.
>
> Les 5 tests sont des tests MockMvc : ils vérifient la page d'accueil, la liste vide, la création d'une note, le rejet d'un texte vide et le 404 lors de la suppression d'une note inexistante.
>
> La couverture locale est de **93,1 % des lignes**. SonarCloud affichera 91,9 %, car le périmètre de calcul n'est pas exactement le même. »

### Explication du `pom.xml`

- `spring-boot-starter-parent` : versions cohérentes des dépendances.
- `spring-boot-starter-web` : page web et API REST.
- `spring-boot-starter-actuator` : endpoints de supervision.
- `micrometer-registry-prometheus` : métriques au format Prometheus.
- `jacoco-maven-plugin` : couverture.
- `spring-boot-maven-plugin` : jar exécutable.
- `sonar-maven-plugin` : analyse SonarCloud.
- Propriétés `<tomcat.version>` et `<jackson-bom.version>` : versions corrigées après le scan Trivy.

---

## 4. Lancer l'application en local — 2 minutes

### Commande

```powershell
java -jar target\devnotes-0.0.1-SNAPSHOT.jar
```

Laisser le terminal tourner.

### Ce que tu montres

1. Page web : http://localhost:8081
   - ajouter une note « Démo » ;
   - la voir apparaître ;
   - la supprimer.
2. API :

```powershell
curl.exe http://localhost:8081/api/notes
curl.exe -X POST http://localhost:8081/api/notes -H "Content-Type: application/json" -d '{\"text\":\"Note de demo\"}'
```

3. Santé :

```powershell
curl.exe http://localhost:8081/actuator/health
```

Résultat attendu : `{"status":"UP",...}`.

### Ce que tu dis

> « L'application expose une page web, une API REST et les endpoints Actuator.
>
> Les notes sont stockées dans une `ConcurrentHashMap`, en mémoire. Elles sont donc perdues au redémarrage. C'est un choix assumé : je voulais rester concentré sur la chaîne DevSecOps, pas sur une base de données.
>
> `/actuator/health` sert au test du conteneur dans le pipeline. `/actuator/prometheus` servira à Prometheus. »

### Ensuite

Revenir au terminal et faire **Ctrl + C** pour arrêter l'application avant l'étape Docker.

---

## 5. Docker et Docker Hub — 2 minutes

### Commandes

```powershell
docker build -t morrseck/devnotes:latest .
docker images morrseck/devnotes
docker run -d --name devnotes-demo -p 8081:8081 morrseck/devnotes:latest
```

Vérifier :

```powershell
curl.exe -s http://localhost:8081/actuator/health
curl.exe -s -o NUL -w "%{http_code}" http://localhost:8081/
```

Résultats : `UP` et `200`.

### Ce que tu montres

- Le `Dockerfile` : image de base `eclipse-temurin:21-jre-jammy`, copie du jar, port 8081, `ENTRYPOINT`.
- Sur Docker Hub : le tag `latest`, la taille compressée (**117,3 Mo**) et le digest.
- Le pull depuis le Hub :

```powershell
docker pull morrseck/devnotes:latest
```

### Ce que tu dis

> « Le `Dockerfile` part d'un JRE 21 léger, copie le jar produit par Maven et le lance.
>
> L'image publiée sur Docker Hub est celle construite par la CI. Le pipeline la teste avant de la pousser : il démarre un conteneur, appelle `/actuator/health`, la page d'accueil et l'API. Si le conteneur ne répond pas, le push est bloqué.
>
> En local, l'image fait 454 Mo décompressée ; Docker Hub affiche 117 Mo car les couches sont compressées. »

### Important pour la suite

Laisser le conteneur **tourner** : il servira à Prometheus et Grafana à l'étape 10.

---

## 6. Le pipeline GitHub Actions — 3 minutes

### Ce que tu montres

Ouvrir le run vert :

```text
https://github.com/BaayMor/devnotes-devsecops/actions/runs/48237327833
```

Cliquer sur le job **build-and-deploy**, puis dérouler les étapes.

### Ce que tu dis, étape par étape

| Étape | Ce qu'elle fait | Pourquoi |
|---|---|---|
| **Checkout** (`fetch-depth: 0`) | Récupère tout l'historique Git | Gitleaks doit scanner les anciens commits, pas seulement le dernier |
| **Gitleaks** | Cherche des secrets | Un secret doit être bloqué avant tout build |
| **Upload Gitleaks report** | Archive le rapport SARIF | Preuve et analyse |
| **Set up JDK 21** | Installe Java + cache Maven | Build reproductible |
| **Maven** | `mvn clean verify` | Compile, teste, couverture |
| **SonarCloud** | Analyse statique | Qualité et sécurité du code |
| **Login Docker Hub** | Authentification | Nécessaire pour pousser |
| **Build Docker** | Construit l'image | Artefact livrable |
| **Test Docker** | Démarre le conteneur et vérifie health + page + API | On ne publie pas une image cassée |
| **Stop test container** | Nettoie | Évite les fuites de ressources |
| **Trivy** | Scanne l'image | Bloque les CVE CRITICAL/HIGH corrigeables |
| **Upload Trivy report** | Archive le rapport | Preuve |
| **Push Docker** | Publie l'image, uniquement sur `main` | On ne publie pas depuis une PR |

### Ce que tu dis

> « Le pipeline est découpé en **étapes de sécurité successives**. Gitleaks passe en premier : inutile de compiler si un secret a déjà fuité.
>
> Ensuite Maven construit et teste. SonarCloud analyse le code. Docker construit l'image et la teste. Trivy la scanne. Ce n'est qu'à la fin, si tout est vert et si on est sur `main`, que l'image est poussée sur Docker Hub.
>
> Ce pipeline m'a permis de trouver de vrais problèmes : d'abord un conflit entre l'analyse automatique SonarCloud et l'analyse CI, puis **40 CVE** dans l'image initiale, et enfin **5 vulnérabilités** dans le workflow lui-même. »

### Montrer les artefacts

En bas du run : `gitleaks-report`, `gitleaks-results.sarif`, `trivy-report`.

---

## 7. Gitleaks — 2 minutes

### 7.1 Expliquer

> « Gitleaks cherche des secrets dans le code et **tout l'historique Git** : tokens, clés API, clés privées, mots de passe. Dans le pipeline, il tourne avant Maven. S'il trouve quelque chose, le pipeline s'arrête immédiatement.
>
> Pourquoi l'historique complet ? Parce qu'un secret retiré par un commit ultérieur reste présent dans l'ancien commit. Il faut alors **révoquer** le secret et **réécrire l'historique** avec `git filter-repo`, pas simplement le supprimer du fichier. »

### 7.2 Démonstration locale sécurisée

Cette démo utilise une **fausse clé privée**, dans un dossier temporaire, jamais commitée.

```powershell
$d = "$env:TEMP\gitleaks-demo"
New-Item -ItemType Directory -Force -Path $d | Out-Null

# Le motif est concaténé pour ne pas apparaître en clair dans ce guide.
# Sinon, Gitleaks le détecterait dans le dépôt lui-même (voir la note ci-dessous).
$header = "-----BEGIN " + "RSA PRIVATE KEY-----"
$footer = "-----END " + "RSA PRIVATE KEY-----"
@"
$header
MIIEowIBAAKCAQEA0fakefakefakefakefakefakefakefakefakefakefakefake
$footer
"@ | Set-Content "$d\id_rsa" -Encoding ascii

docker run --rm -v "$d`:/repo" zricethezav/gitleaks:latest detect --source /repo --no-git --verbose

Remove-Item $d -Recurse -Force
```

### Résultat attendu

```text
Finding: -----BEGIN RSA PRIVATE KEY-----
RuleID:  private-key
File:    /repo/id_rsa
leaks found: 1
```

### Ce que tu dis

> « Gitleaks détecte la fausse clé privée et retourne le code 1. Dans la CI, ce code ferait échouer le job avant le build et avant le push.
>
> Le fichier est dans un dossier temporaire, supprimé juste après : aucun secret réel n'a été créé ni commité. Le rapport de la CI est conservé dans l'artefact `gitleaks-report`. »

### 7.3 Incident réel arrivé pendant la rédaction

La première version de ce guide contenait la fausse clé privée **en clair**. Au push, Gitleaks a scanné `DEMO.md`, détecté le motif `private-key` et fait échouer le pipeline **avant le build**.

Pour corriger :

1. le motif a été reconstruit par concaténation dans le guide, pour qu'il n'apparaisse plus en clair ;
2. le commit a été réécrit avec `git commit --amend` ;
3. le push a été forcé avec `git push --force-with-lease`.

C'est la démonstration concrète de la règle : **retirer le secret dans un nouveau commit ne suffit pas**, car l'ancien commit reste dans l'historique. Il faut réécrire l'historique (ou révoquer le secret s'il est réel).

### 7.4 Si le professeur demande le pipeline en échec

### 7.3 Si le professeur demande le pipeline en échec

> « Je peux le montrer sur une branche de test, mais je ne le fais pas devant vous pour ne pas laisser un faux secret dans l'historique du dépôt. La procédure est dans le `RAPPORT.md` : branche `test/gitleaks`, ajout d'un faux secret, push, pipeline rouge, puis suppression de la branche et explication de la réécriture d'historique. »

---

## 8. SonarCloud — 2 minutes

### Ce que tu montres

Ouvrir :

```text
https://sonarcloud.io/project/overview?id=BaayMor_devnotes-devsecops
```

### Résultats actuels

| Indicateur | Valeur |
|---|---|
| Quality Gate | **OK** |
| Security | **A (1.0)** — 0 vulnérabilité |
| Reliability | **A (1.0)** — 0 bug |
| Maintainability | **A (1.0)** — 0 code smell |
| Couverture | **91,9 %** |
| Duplication | **0,0 %** |

### Ce que tu dis

> « SonarCloud fait de l'analyse statique : il lit le code source et le workflow, sans exécuter l'application. Il calcule des notes de sécurité, fiabilité et maintenabilité, et applique un **Quality Gate**.
>
> Au départ, il a signalé **5 vulnérabilités**, toutes dans le workflow : trois actions tierces non épinglées et deux secrets injectés directement dans un bloc `run`. Je les ai corrigées en épinglant les actions par **SHA complet** et en passant les secrets par des variables d'environnement. Le score Security est passé de **C à A**.
>
> SonarCloud ne remplace pas Trivy : Sonar analyse le **code source**, Trivy analyse l'**image Docker et les dépendances**, Gitleaks cherche les **secrets**. »

### Si le professeur demande pourquoi 91,9 % et pas 93,1 %

> « JaCoCo mesure la couverture des lignes de nos classes Java. SonarCloud recalcule une couverture globale sur son propre périmètre d'analyse, avec des arrondis différents. Les deux montrent une très bonne couverture ; l'écart est normal. »

---

## 9. Trivy — 2 minutes

### Ce que tu montres

1. L'étape **Scan Docker image with Trivy** dans le pipeline.
2. L'artefact **trivy-report**.
3. Le fichier `.trivyignore` dans le dépôt.
4. Les propriétés de versions dans `pom.xml`.

### Paramètres à expliquer

```yaml
exit-code: '1'
severity: 'CRITICAL,HIGH'
ignore-unfixed: true
trivyignores: '.trivyignore'
timeout: '10m'
```

> « Trivy scanne l'image Docker : paquets système et bibliothèques Java.
>
> `exit-code: 1` transforme le scan en **barrière** : si une CVE CRITICAL ou HIGH corrigeable est trouvée, le pipeline échoue et l'image n'est pas poussée.
>
> `ignore-unfixed: true` évite de bloquer sur des CVE pour lesquelles aucun correctif n'existe. Les CVE corrigeables restent bloquantes.
>
> `trivyignores` charge les exceptions **documentées**. »

### Ce que tu dis sur la remédiation

> « Le premier scan a trouvé **40 CVE** : Tomcat, Spring Boot, Spring Framework, Jackson.
>
> J'ai corrigé :
> - Spring Boot 3.3.5 → **3.5.16** ;
> - Tomcat 10.1.55 → **10.1.59** ;
> - Jackson 2.21.4 → **2.21.7**.
>
> Il restait deux CVE `spring-webmvc` sans correctif sur Spring Framework 6.2.x. Je les ai documentées dans `.trivyignore` : elles concernent `XsltView`, que DevNotes n'utilise pas, et le correctif n'existe qu'en Spring Framework 7.0.9, donc Spring Boot 4. L'exception est justifiée et à revoir lors de la migration.
>
> Résultat final : **0 vulnérabilité CRITICAL/HIGH**. »

### Question piège : « Pourquoi ne pas mettre `exit-code: 0` ? »

> « Ce serait désactiver la barrière. Le pipeline serait vert même avec une image vulnérable. Une exception doit être ciblée, justifiée et datée, pas globale. »

---

## 10. Monitoring — 2 minutes

### Ce que tu montres

1. Les métriques brutes :

```text
http://localhost:8081/actuator/prometheus
```

Chercher `jvm_memory_used_bytes` et `http_server_requests_seconds_count`.

2. Les cibles Prometheus :

```text
http://localhost:9090/targets
```

La cible `devnotes` doit être **UP**.

3. Le dashboard Grafana :

```text
http://localhost:3000/d/spring_boot_21/spring-boot-2-1-system-monitor
```

- sélectionner `application = devnotes` ;
- plage de temps : **Last 15 minutes**.

### Ce que tu dis

> « Actuator et Micrometer exposent les métriques de l'application sur `/actuator/prometheus`.
>
> Prometheus scrape cette URL toutes les 15 secondes. Il stocke les séries temporelles. Grafana interroge Prometheus et affiche les dashboards.
>
> La datasource et le dashboard **11378** sont provisionnés automatiquement dans `monitoring/grafana/`, donc il n'y a pas de configuration manuelle à refaire. On y voit la mémoire JVM, le CPU et les requêtes HTTP.
>
> C'est utile en DevSecOps : une chute de disponibilité, une saturation mémoire ou une erreur HTTP anormale peut être le signe d'une attaque ou d'une régression. »

---

## 11. Conclusion — 1 minute

### Ce que tu dis

> « Ce projet m'a permis de mettre en pratique toute la chaîne DevSecOps sur une application simple : Git, tests, Docker, CI/CD, Gitleaks, Trivy, SonarCloud, Prometheus et Grafana.
>
> Le pipeline est vert, l'image est publiée sur Docker Hub, SonarCloud est en Quality Gate OK avec 0 vulnérabilité, Trivy ne remonte plus aucune CVE CRITICAL/HIGH, et le monitoring est opérationnel.
>
> Les difficultés principales ont été le conflit d'analyse SonarCloud, la remédiation des 40 CVE et les règles de sécurité sur le workflow lui-même. La suite serait : une base de données, une authentification, des tests de charge, un déploiement Kubernetes et la migration vers Spring Boot 4 pour supprimer l'exception Trivy. »

---

## 12. Questions probables du professeur

### « Pourquoi Gitleaks avant Maven ? »

> « Pour appliquer le principe **shift left** : plus un problème est détecté tôt, moins il coûte cher. Un secret détecté avant le build n'est jamais copié dans un jar, une image ou un cache. »

### « Pourquoi `fetch-depth: 0` ? »

> « Par défaut, `actions/checkout` ne récupère que le dernier commit. Gitleaks doit scanner tout l'historique, donc on récupère toutes les commits de la branche. »

### « Différence entre Gitleaks, Trivy et SonarCloud ? »

| Outil | Ce qu'il analyse |
|---|---|
| Gitleaks | Secrets dans le code et l'historique Git |
| Trivy | Vulnérabilités de l'image Docker et des dépendances |
| SonarCloud | Qualité et sécurité du code source |

### « Pourquoi ignorer deux CVE ? »

> « Elles concernent `XsltView`, que l'application n'utilise pas. Aucun correctif n'existe sur Spring Framework 6.2.x : il faut passer à Spring Framework 7.0.9, donc Spring Boot 4. L'exception est dans `.trivyignore`, justifiée, et sera revue lors de la migration. »

### « Pourquoi Spring Boot 3.5.16 et pas 4 ? »

> « 3.5.16 est la dernière version de maintenance de la branche 3.x, compatible avec le stack du TP. La migration vers Spring Boot 4 est une évolution séparée, qui supprimera l'exception Trivy. »

### « Où sont stockés les secrets ? »

> « Dans **GitHub Secrets**, jamais dans le dépôt. Le workflow les lit via `${{ secrets.NOM }}`. Les tokens sont dédiés, révocables et à permissions minimales. Gitleaks vérifie qu'aucun secret n'est commité. »

### « Que faire si un secret est poussé ? »

> « Le considérer comme compromis : le révoquer immédiatement, le remplacer, puis nettoyer l'historique avec `git filter-repo` et forcer le push. Si le dépôt est public, supposer qu'il a déjà été lu. »

### « Pourquoi pousser l'image seulement depuis `main` ? »

> « Pour ne pas publier une image depuis une branche ou une pull request non validée. Le push est conditionné à `github.ref == 'refs/heads/main'`. »

### « Pourquoi tester le conteneur avant de le pousser ? »

> « Pour vérifier que l'image démarre réellement et que l'application répond : health, page d'accueil et API. Une image qui build mais ne démarre pas ne doit pas être publiée. »

### « Que se passe-t-il si Trivy trouve une CVE ? »

> « Le pipeline échoue avant le push. On lit l'artefact, on met à jour la dépendance ou l'image de base. Si la CVE n'est pas applicable, on documente une exception ciblée dans `.trivyignore`. On ne désactive pas le gate. »

### « Pourquoi l'image fait 454 Mo et Docker Hub affiche 117 Mo ? »

> « 454 Mo est la taille décompressée des couches sur la machine. Docker Hub affiche la taille compressée transférée lors du pull. »

### « Pourquoi pas de base de données ? »

> « Choix volontaire de minimalisme : `ConcurrentHashMap` en mémoire. Les données sont perdues au redémarrage, ce qui est acceptable pour un fil rouge DevSecOps. Une base serait la prochaine évolution. »

### « Comment fonctionne le monitoring ? »

> « Micrometer expose les métriques au format Prometheus via Actuator. Prometheus scrape toutes les 15 secondes. Grafana interroge Prometheus et affiche le dashboard 11378, provisionné automatiquement. »

---

## 13. Plan B si un problème survient

### Docker ne démarre pas

- Montrer l'application avec `java -jar`.
- Montrer le pipeline, Docker Hub, SonarCloud et Grafana (qui tourne peut-être déjà).
- Ne pas perdre de temps à réparer devant le professeur.

### Le port 8081 est occupé

```powershell
netstat -ano | findstr :8081
docker ps
```

Arrêter le conteneur :

```powershell
docker rm -f devnotes-demo
```

### Grafana affiche « No data »

- Vérifier que l'application tourne : `curl.exe http://localhost:8081/actuator/health`.
- Vérifier la cible Prometheus : http://localhost:9090/targets → `devnotes` **UP**.
- Dans le dashboard : `application = devnotes`, plage **Last 15 minutes**.
- Tester la requête dans Prometheus : `jvm_memory_used_bytes{application="devnotes"}`.

### Le dashboard Grafana n'apparaît pas

```powershell
docker logs devnotes-grafana --tail 30
docker compose -f monitoring/docker-compose.yml restart grafana
```

Attendre 30 secondes, puis rouvrir :

```text
http://localhost:3000/d/spring_boot_21/spring-boot-2-1-system-monitor
```

### Pas de réseau

- Utiliser les images locales déjà téléchargées.
- Montrer les captures d'écran préparées à l'avance.
- Le pipeline et SonarCloud peuvent être montrés depuis les onglets déjà ouverts.

---

## 14. Nettoyage après la démonstration

```powershell
docker rm -f devnotes-demo
docker compose -f monitoring/docker-compose.yml down
```

---

## 15. Captures dans le rapport

Les captures sont intégrées dans `RAPPORT.md` et stockées dans `docs/captures/` :

1. Page DevNotes
2. `/actuator/health`
3. API `/api/notes`
4. Pipeline vert
5. SonarCloud — Quality Gate
6. SonarCloud — Security rating A
7. Docker Hub — tag `latest`
8. Prometheus — cible `devnotes` UP
9. Grafana — dashboard
10. Grafana — mémoire JVM
11. `/actuator/prometheus`
12. Dépôt GitHub
13. Historique des commits
14. Artefacts du pipeline
15. Run Gitleaks en échec
16. Workflow `ci.yml`
17. Étapes du job (Gitleaks, Maven, Sonar)
18. Datasource Grafana
19. Étapes Docker et Trivy

> Les seules captures non automatisables sont les sorties terminal (`mvn`, `docker build/push/pull`, `trivy image`) : elles peuvent être ajoutées en complément si le format papier l'exige.
