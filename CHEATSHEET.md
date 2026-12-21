# Cheatsheet – Onlineshop auf k3d

Befehle laufen aus `~/Dokumente/phase2-vorbereitung/app`, sofern nicht anders angegeben.

---

## 1. Erstes Setup (frischer Cluster)

```bash
# Cluster anlegen – Port 80/443 des Rechners -> Traefik im Cluster
k3d cluster create onlineshop -p "80:80@loadbalancer" -p "443:443@loadbalancer"

# Image bauen und in den Cluster importieren (k3d sieht lokale Docker-Images NICHT)
docker build -t onlineshop:1.0 .
k3d image import onlineshop:1.0 --cluster onlineshop

# Namespace + Secret (Secret ist NICHT in k8s/ – früher von Ansible Vault erzeugt)
kubectl apply -f k8s/namespace.yaml
kubectl create secret generic onlineshop-secret -n onlineshop \
  --from-literal=DATABASE_PASSWORD="$(grep '^DATABASE_PASSWORD=' .env | cut -d= -f2-)"

# Restliche Manifeste
kubectl apply -f k8s/configmap.yaml -f k8s/postgres.yaml
kubectl rollout status deployment/postgres -n onlineshop
kubectl apply -f k8s/onlineshop.yaml -f k8s/ingress.yaml
kubectl rollout status deployment/onlineshop -n onlineshop

# Test über den Ingress (erwartet: HTTP 200)
curl -i -H "Host: onlineshop.test" http://127.0.0.1/products
```

Optional für den Browser: `127.0.0.1 onlineshop.test` in `/etc/hosts` eintragen.

```bash
grep onlineshop /etc/hosts                       # vorhandene Einträge prüfen (erster Treffer gewinnt!)
sudo cp /etc/hosts /etc/hosts.bak                # Backup
# alten Phase-1-Eintrag (VM 192.168.56.10) auf lokal umbiegen:
sudo sed -i 's/^192\.168\.56\.10 onlineshop\.test$/127.0.0.1 onlineshop.test/' /etc/hosts
curl -i http://onlineshop.test/products          # Test ohne -H "Host: ..."
sudo cp /etc/hosts.bak /etc/hosts                # zurück zur alten VM
```

---

## 2. Nach jeder Code-Änderung

```bash
docker build -t onlineshop:1.0 .
k3d image import onlineshop:1.0 --cluster onlineshop
kubectl rollout restart deployment/onlineshop -n onlineshop
kubectl rollout status deployment/onlineshop -n onlineshop
```

---

## 3. Secret

```bash
# Anlegen (scheitert, wenn es schon existiert)
kubectl create secret generic onlineshop-secret -n onlineshop --from-literal=DATABASE_PASSWORD='...'

# Passwort ohne Shell-History eingeben
read -s -p "DB-Passwort: " PW; echo
kubectl create secret generic onlineshop-secret -n onlineshop --from-literal=DATABASE_PASSWORD="$PW"
unset PW

# Idempotent anlegen/aktualisieren
kubectl create secret generic onlineshop-secret -n onlineshop \
  --from-literal=DATABASE_PASSWORD="$PW" --dry-run=client -o yaml | kubectl apply -f -

# Wert auslesen (Base64 ist KEINE Verschlüsselung)
kubectl get secret onlineshop-secret -n onlineshop -o jsonpath='{.data.DATABASE_PASSWORD}' | base64 -d
```

Varianten: `--from-literal` (Wert direkt), `--from-file` (Dateiinhalt), `--from-env-file` (jede Zeile = ein Key).

⚠️ Postgres übernimmt das Passwort nur beim **ersten** Start (leeres Volume). Später ändern → PVC löschen oder Passwort in Postgres ändern.

---

## 4. Status & Debugging

```bash
kubectl config current-context                     # richtiger Cluster? (k3d-onlineshop)
kubectl get pods -n onlineshop                     # STATUS zeigt den Fehler
kubectl get all,ingress,secret,configmap -n onlineshop
kubectl describe pod <pod> -n onlineshop           # unten "Events" = Ursache
kubectl logs <pod> -n onlineshop                   # App-Logs
kubectl logs -f deployment/onlineshop -n onlineshop
kubectl get events -n onlineshop --sort-by=.lastTimestamp
kubectl get endpointslices -n onlineshop           # leer = kein Pod ready

# Liegt das Image im Cluster?
k3d node list                                                  # Node-Namen herausfinden
docker exec k3d-<cluster>-server-0 crictl images | grep onlineshop   # crictl = "docker images" für containerd im Node
```

### Fehlerbilder

| Symptom | Bedeutung | Lösung |
|---|---|---|
| Traefik `503 no available server` | Service hat keinen Ready-Pod | Pods prüfen |
| `502 Bad Gateway` direkt nach Restart | alter Pod beendet sich gerade | ein paar Sekunden warten |
| `ImagePullBackOff` / `pull access denied … docker.io/library/onlineshop` | Image nicht in k3d importiert | `k3d image import …` + `rollout restart` |
| `CreateContainerConfigError` | Secret/ConfigMap fehlt | `kubectl get secret,configmap -n onlineshop` |
| `ImagePullBackOff` + `401` / `denied` | Pull-Secret fehlt / Token falsch | `imagePullSecrets` + Secret prüfen |
| `ImagePullBackOff` + `not found` / `manifest unknown` | Tag/Digest existiert nicht | `docker buildx imagetools inspect …` |
| `ImagePullBackOff` + `lookup ghcr.io: Try again` | **DNS im Node** veraltet (z. B. WLAN gewechselt) | `k3d cluster stop` + `start` |
| ArgoCD: alle Apps `Sync: Unknown`, `lookup github.com … server misbehaving` | gleiche Ursache: DNS veraltet nach Netzwerkwechsel | `k3d cluster stop` + `start`, prüfen mit `docker ps` (Status muss `Up … seconds` sein) |
| `rollout status` hängt | neuer Pod wird nicht ready (alter läuft dank `maxUnavailable: 0` weiter) | `describe pod` → Events |

---

## 5. Direkt zugreifen (ohne Ingress)

```bash
kubectl port-forward svc/onlineshop 8080:8080 -n onlineshop   # dann http://localhost:8080/products
kubectl port-forward svc/postgres 5432:5432 -n onlineshop
kubectl exec -it deployment/postgres -n onlineshop -- psql -U onlineshop -d onlineshop
```

Swagger: `http://localhost:8080/swagger-ui.html` (bei Port-Forward)

**Schema:** `kubectl port-forward -n <ns> <ziel> LOKAL:ENTFERNT`

```bash
kubectl get deploy,svc -n <ns>            # Name + Port herausfinden (oder NOTES des Charts lesen)
```

| Ziel | Rechter Port meint | Hinweis |
|---|---|---|
| `pod/<name>` | Container-Port | Pod-Name ändert sich bei jedem Neustart |
| `deploy/<name>` | Container-Port | kubectl wählt **einen** Pod |
| `svc/<name>` | Service-Port | trotzdem nur **ein** Pod, kein Load Balancing |

Weg: Browser → `kubectl` (lokal) → Tunnel über API-Server → Kubelet → **ein** Pod. Kein Service, kein Ingress, kein Traefik.
Vergleich Ingress: Browser → `:80` → k3d-serverlb → Traefik → Service → einer von N Pods.
→ Port-Forward für Debugging / Dinge ohne Ingress (z. B. DB), Ingress für echten Zugriff.

---

## 6. Cluster verwalten

```bash
k3d cluster list
k3d cluster stop onlineshop        # pausieren, Daten bleiben
k3d cluster start onlineshop
k3d cluster delete onlineshop      # alles weg, inkl. DB-Daten
kubectl config use-context k3d-onlineshop
```

---

## 7. Docker Compose (Alternative ohne Cluster, nutzt `.env`)

```bash
docker build -t onlineshop:1.0 .
docker compose up -d
docker compose ps
docker compose logs -f onlineshop
docker compose down        # -v löscht zusätzlich das DB-Volume
```

`.env` wird **nur** von Compose gelesen – nicht von Kubernetes, nicht vom Dockerfile, nicht von Spring.

---

## 8. Kustomize

Ablauf immer: **rendern → vergleichen → anwenden → prüfen**

```bash
kubectl kustomize <dir>                          # nur rendern (nichts im Cluster)
kubectl kustomize <dir> | grep -E '^kind:|namespace:'   # landet alles im richtigen Namespace?
kubectl diff -k <dir>                            # Unterschied Dateien ↔ Cluster (leer = gleich, nicht = richtig!)
kubectl apply -k <dir> --dry-run=server          # API-Server prüft (z. B. immutable Felder)
kubectl apply -k <dir>

# Prüfen nach dem Apply
kubectl get pods -n <ns>                         # alle READY 1/1?
kubectl get endpointslices -n <ns>               # Services finden Pods? (<unset> = nein)
kubectl get svc -n <ns> -o custom-columns=NAME:.metadata.name,SELECTOR:.spec.selector
kubectl get pods -n <ns> --show-labels
```

### secretGenerator

```yaml
# kustomization.yaml
secretGenerator:
  - name: onlineshop-secret      # Name, auf den secretRef/secretKeyRef verweisen
    envs:
      - .env.secret              # Zeilen KEY=wert, per .gitignore (.env.*) ausgeschlossen
```

- Erzeugter Name bekommt Hash: `onlineshop-secret-<hash>` – Verweise in den Manifesten werden automatisch angepasst
- Gerendertes Manifest enthält das Passwort (nur base64!) → gerenderte Secrets nie committen
- Für echte Umgebungen: Sealed Secrets, SOPS oder External Secrets Operator
- `git check-ignore -v .env.secret` vor jedem Commit

```bash
kubectl get secret -n <ns>                                     # Name mit Hash
kubectl get pods -n <ns> -o jsonpath='{..secretRef.name}'      # welches Secret nutzt der Pod?
```

### Base & Overlays

```
kustomize/k8s/
├── base/                    # was überall gleich ist – wird nie direkt deployt
│   └── kustomization.yaml   # Pflicht! Overlays verweisen auf den Ordner
└── overlays/
    ├── dev/                 # nur die Unterschiede: namespace, secret, host, ...
    └── prod/
```

```yaml
# overlays/dev/kustomization.yaml
resources:
  - ../../base
namespace: onlineshop-dev     # überschreibt Base, benennt auch das Namespace-Objekt um
```

```bash
for env in dev prod; do kubectl apply -k overlays/$env; done   # Umgebungen getrennt deployen
```

### Patches

**Strategic Merge** – sieht aus wie ein verkürztes Manifest. `apiVersion`/`kind`/`metadata.name` = Adresse (nicht umbenennen!)
- Maps werden zusammengeführt
- Listen werden **ersetzt**, außer sie haben einen Merge-Key (z. B. `containers` → `name`, `env` → `name`)
- ⚠️ Ingress `rules` hat keinen Merge-Key → nur `host` patchen löscht `http`/`backend`

**JSON6902** – exakter Pfad, für Listen ohne Merge-Key oder zum Entfernen

```yaml
patches:
  - target:
      kind: Ingress
      name: onlineshop
    patch: |-
      - op: replace            # replace | add | remove
        path: /spec/rules/0/host
        value: dev.onlineshop.test
```

⚠️ Index-basiert (`rules/0`) – bricht, wenn sich die Reihenfolge in der Base ändert.

```yaml
- op: add                      # ans Listenende anhängen
  path: /spec/rules/-
- op: remove                   # entfernen (mit Strategic Merge umständlich)
  path: /spec/template/spec/containers/0/resources/limits/cpu
```

| Situation | Werkzeug | Beispiel |
|---|---|---|
| Feld in einer Map | Strategic Merge | `resources.limits.memory` |
| Liste **mit** Merge-Key | Strategic Merge | Container / Env-Variable per `name` |
| Liste **ohne** Merge-Key | JSON6902 | Ingress `rules[0].host` |
| Etwas entfernen | JSON6902 | `remove` auf `limits/cpu` |

Standard = Strategic Merge (lesbar, robust). JSON6902 nur, wenn SM nicht kann. Immer rendern & prüfen – ein falscher Patch gibt keine Fehlermeldung.

```bash
# Hat eine Liste einen Merge-Key? (kubectl explain zeigt das NICHT an)
kubectl get --raw /openapi/v2 | yq -p json '.definitions["io.k8s.api.core.v1.PodSpec"].properties.containers."x-kubernetes-patch-merge-key"'          # → name
kubectl get --raw /openapi/v2 | yq -p json '.definitions["io.k8s.api.networking.v1.IngressSpec"].properties.rules."x-kubernetes-patch-merge-key"'     # → null = keiner
```

### Transformer (ändern ALLE passenden Felder)

```yaml
labels:
  - pairs:
      environment: dev
    includeSelectors: false    # Default; Selectors nie anfassen (immutable!)
    includeTemplates: true     # Label auch an die Pods → löst Rollout aus

replicas:
  - name: onlineshop           # Name des DEPLOYMENTS – nur zustandslose Apps, nie Postgres
    count: 2

images:
  - name: onlineshop           # Name des IMAGES (wie in der Base, ohne Tag)
    newTag: "1.1"              # Tag pro Overlay pinnen → Promotion = 1 Zeile im prod-Overlay
```

```bash
docker tag onlineshop:1.0 onlineshop:1.1 && k3d image import onlineshop:1.1 --cluster <cluster>
kustomize edit set image onlineshop:1.1         # in CI: setzt newTag im Overlay
kubectl get deploy onlineshop -n <ns> -o jsonpath='{..image}'
kubectl get pods -A -l environment -L environment
```

| Änderung | Pod-Template? | Folge |
|---|---|---|
| `replicas` | nein | nur zusätzliche Pods, kein Neustart |
| `images` / Label mit `includeTemplates` / Secret-Hash | ja | Rollout aller Pods |

`namePrefix`/`nameSuffix`: benennt Ressourcen + Verweise um, aber **keine Strings** (z. B. `DATABASE_URL` → `postgres` bleibt) → bricht die DB-Verbindung.

### Gerenderte Manifeste & Promotion per PR

```bash
# Rendern OHNE Secret (immer beide Umgebungen – ändert sich dev unerwartet, wurde die Base angefasst)
for env in dev prod; do
  kubectl kustomize overlays/$env | yq 'select(.kind != "Secret")' > rendered/$env.yaml
done
grep -c 'kind: Secret' rendered/*.yaml          # muss 0 sein, VOR jedem Commit
```

Ablauf Promotion (z. B. prod auf 1.1):
1. `git switch -c promote-prod-1.1`
2. `newTag` im prod-Overlay ändern
3. neu rendern (s. o.) → `git diff` zeigt nur Overlay + `rendered/prod.yaml`
4. `git add …` → `git commit` → `git push -u origin promote-prod-1.1`
5. PR auf GitHub (base `main` ← compare Branch), „Files changed“ reviewen
6. Merge → `git switch main && git pull` → `kubectl diff -k overlays/prod` → `kubectl apply -k overlays/prod`
7. Branch löschen: `git branch -d <branch>` + `git push origin --delete <branch>`

- Overlay-Diff = **Absicht**, Rendered-Diff = **Wirkung**
- Deployt wird nur von `main` (main = Wahrheit → später ArgoCD)
- `rendered/` ist ohne Secret noch nicht direkt deploybar → Lösung im Kapitel Secrets Management (Sealed Secrets)
- Vergessenes Rendern → Overlay und `rendered/` widersprechen sich → in CI automatisch prüfen

⚠️ snap-`yq` darf keine Dateien unter `/tmp` lesen → per stdin (`yq … < datei`) oder im Home arbeiten.

### Stolperfallen

| Fehler | Folge |
|---|---|
| `namespace:` unter `metadata:` statt top-level | wird ignoriert → Ressourcen landen in `default` |
| `commonLabels` mit Key `app` | überschreibt Selectors aller Komponenten → Services finden falsche/keine Pods |
| Deployment-Selector ändern | `field is immutable` – Services werden trotzdem geändert (apply ist nicht atomar) |
| `kubectl delete -k` mit `namespace.yaml` in den Resources | löscht den ganzen Namespace inkl. Secret und PVC |
| Shop hat nach `apply -k` ein paar `RESTARTS` | Kustomize kennt keine Reihenfolge – Shop startet vor Postgres, pendelt sich ein |
| Patch mit falschem `metadata.name` | `no matches for Id …` – Patch findet sein Ziel nicht |
| Secret-Wert geändert, DB existiert schon | neuer Hash → Rollout, aber Postgres behält altes Passwort → `password authentication failed`; alter Pod bleibt dank `maxUnavailable: 0` |
| `.dev` als lokale Domain | echte TLD mit HSTS → Browser erzwingt HTTPS; lokal immer `.test` |

---

## 9. Helm

Werte-Priorität: **Chart-Default (`values.yaml`) < Werte-Datei (`-f`) < `--set`**

```bash
# Finden & anschauen
helm search hub <begriff>                        # sucht auf artifacthub.io
helm show values <chart>                         # Standardwerte des Charts
helm show chart <chart> [--version x.y.z]        # Chart.yaml (Version) – lokal ./pfad oder oci://…

# Vorher prüfen – nichts geht an den Cluster
helm lint ./<chart>                              # eigenes Chart auf Fehler prüfen
helm template <release> <chart> -n <ns> -f values-<env>.yaml   # nur rendern
helm template <release> <chart> -s templates/<datei>.yaml       # nur ein Template – lint prüft nur Syntax, nicht Sinn!
helm install <release> <chart> -n <ns> --set key=wert --dry-run=client --debug   # + USER-SUPPLIED/COMPUTED VALUES

# Installieren & verwalten
helm install <release> <chart> -n <ns> --create-namespace --set key=wert
helm list -A
helm get values <release> -n <ns>                # nur gesetzte Werte (--all = alle)
helm history <release> -n <ns>                   # Revisionen
helm upgrade <release> <chart> -n <ns> --set key=wert
helm upgrade ... --rollback-on-failure --timeout 2m   # wartet auf Ready, rollt sonst selbst zurück (Helm 3: --atomic)
helm rollback <release> <revision> -n <ns>       # erzeugt NEUE Revision mit altem Stand
helm uninstall <release> -n <ns>
```

- Upgrade rechnet immer neu: **Chart-Default + diesmal übergebene Werte** – weggelassene Werte fallen auf Default zurück (kein Gedächtnis für alte `--set`)
- Ohne `--wait` meldet Helm `deployed`, auch wenn Pods nicht hochkommen
- Secrets nicht ins Chart: Secret vorab anlegen, Chart verweist per `existingSecret`-Wert darauf
- `<chart>` = `oci://ghcr.io/…/podinfo` (OCI) · `repo/chart` (nach `helm repo add`) · `./pfad` (lokal)
- Ressourcennamen werden aus dem Release-Namen gebaut → mehrere Releases kollidieren nicht
- Helm speichert jede Revision als Secret `sh.helm.release.v1.<release>.v<n>` im Namespace – **inkl. aller Values** (auch Passwörter!)

---

## 10. Registry (GHCR)

```bash
# Login – Token (classic) nie als Argument, sondern per stdin
read -s GHCR_TOKEN
echo "$GHCR_TOKEN" | docker login ghcr.io -u alpaygoekce-HC --password-stdin
docker logout ghcr.io

# Push (Name = Registry/Owner/Image, nur Kleinbuchstaben)
docker tag onlineshop:1.1 ghcr.io/alpaygoekce-hc/onlineshop:1.1
docker push ghcr.io/alpaygoekce-hc/onlineshop:1.1
docker buildx imagetools inspect ghcr.io/alpaygoekce-hc/onlineshop:1.1   # Index + Plattform-Digests

# Helm-Chart per OCI (eigener Login!)
echo "$GHCR_TOKEN" | helm registry login ghcr.io -u alpaygoekce-HC --password-stdin
helm package ./onlineshop && helm push onlineshop-<version>.tgz oci://ghcr.io/alpaygoekce-hc/charts
helm install <rel> oci://ghcr.io/alpaygoekce-hc/charts/onlineshop --version <version> -n <ns> -f values-<env>.yaml

# Cluster darf privat pullen (eigener Token nur mit read:packages)
kubectl create secret docker-registry ghcr-pull -n <ns> \
  --docker-server=ghcr.io --docker-username=alpaygoekce-HC --docker-password="$GHCR_PULL_TOKEN"
```

- Token-Scopes: Push `write:packages`, Cluster nur `read:packages` (Least Privilege) – immer mit Ablaufdatum
- `permission_denied: … expected scopes` → Fine-grained statt classic Token oder `write:packages` fehlt
- `postgres:16` = Kurzform für `docker.io/library/postgres:16`; gezogen wird vom **Kubelet/containerd**, nicht von Helm
- Tag = umklebbares Etikett · **Digest** = Inhalts-Hash. Zum Pinnen den **Index-Digest** nehmen (`Image ID` im Pod)
- Tags sind **mutable**: Push auf existierenden Tag läuft ohne Warnung → `helm rollback` bringt mit Tag nichts zurück
- Strategie: SemVer (`1.1.0`) + Commit-SHA (`sha-bd47ac3`), nie überschreiben, kein `latest` in prod; deployt wird per **Digest** (`image.digest` in values-<env>.yaml → `repo@sha256:…`)
- Angefordertes Image im Pod: `kubectl get pods -n <ns> -o jsonpath='{range .items[*]}{.spec.containers[*].image}{"\n"}{end}'`

### Scanning & SBOM (Trivy)

```bash
trivy image --severity CRITICAL --ignore-unfixed --exit-code 1 <image>   # Gate VOR dem Push (Exit 1 = Pipeline stoppt)
trivy image --format cyclonedx --output sbom.cdx.json <image>            # SBOM erzeugen
trivy sbom --severity CRITICAL,HIGH sbom.cdx.json                       # später neu prüfen – ohne Image
```

- Befunde in Bibliotheken → meist **Framework-Version** anheben (Spring-Boot-Parent), nicht einzeln · manuell gepinnte Versionen (`<jackson.version>`) überstimmen das!
- Ubuntu-Befunde kommen vom Basis-Image → neu bauen / kleineres Image / `--ignore-unfixed`
- Gleiches Image, später neue CVEs → regelmäßig nachscannen (SBOM reicht)

### Signieren (cosign v3) & Durchsetzen (Kyverno)

```bash
cosign generate-key-pair                         # cosign.key (NIE ins Git!) + cosign.pub
echo "$GHCR_TOKEN" | cosign login ghcr.io -u alpaygoekce-HC --password-stdin   # Snap-Docker-Login sieht cosign nicht
cosign signing-config create --with-default-services --out /tmp/sc.json
jq 'del(.rekorTlogUrls, .tsaUrls)' /tmp/sc.json > signing-config-private.json # ohne öffentliches Rekor-Log

cosign sign   --key cosign.key --signing-config signing-config-private.json <repo>@sha256:…   # immer DIGEST signieren
cosign attest --key cosign.key --signing-config signing-config-private.json --type cyclonedx --predicate sbom.cdx.json <repo>@sha256:…
cosign verify --key cosign.pub --insecure-ignore-tlog=true <repo>@sha256:…   # Exit 0 = ok, 10 = keine Signatur
cosign tree <repo>@sha256:…                      # was hängt am Image?

# Kyverno (ImageValidatingPolicy) – braucht Pull-Secret im Namespace kyverno
helm install kyverno kyverno/kyverno -n kyverno --create-namespace
kubectl run test -n <ns> --dry-run=server --image=<repo>@sha256:…   # Policy testen, ohne etwas anzulegen
```

- Signatur/SBOM sind eigene OCI-Artefakte; GHCR zeigt zusätzlich einen Tag `sha256-<digest>` = **Liste der Anhänge** (kein Image)
- CEL: Namen ohne `-` (= Minus!), Groß/Klein muss stimmen · Datei geändert ≠ Policy geändert → `kubectl apply`
- `matchImageReferences` eng halten (nur eigene Registry), sonst blockiert man Traefik/Postgres/Kyverno
- Immer 3 Tests: unsigniert → abgelehnt · signiert → erlaubt · fremdes Image → erlaubt

---

## 11. CI (Maven & GitHub Actions)

```bash
# Lokal das ausführen, was die Pipeline später tut (in app/)
mvn verify                         # compile → Unit-Tests (Surefire) → package → ITs (Failsafe)
mvn verify > build.log 2>&1; echo "Exit: $?"
grep -E "Tests run:|BUILD|Caused by" build.log | tail -20
# Details zu Testfehlern: target/surefire-reports/ (Unit), target/failsafe-reports/ (*IT)
```

- Tests, die nirgends automatisch laufen, gehen unbemerkt kaputt (Dockerfile: `-DskipTests`)
- Test-Abhängigkeiten (z. B. H2) mit `<scope>test</scope>` → nicht im Image
- Unit-Tests `*Test.java` → Surefire (Phase `test`), Integrationstests `*IT.java` → Failsafe (`integration-test`)
- Coverage-Gate: JaCoCo-Execution mit Goal `check` + `<minimum>0.80</minimum>` → Build rot bei zu wenig Coverage

```yaml
# GitHub Actions – Bausteine (.github/workflows/ci.yml im Repo-Root)
on: [push, pull_request]              # Trigger
runs-on: ubuntu-latest                # Runner = frische VM pro Lauf
- uses: actions/setup-java@v5         # fertige Action (= GitHub-Repo @ Tag)
  with: { distribution: temurin, java-version: 25, cache: maven }
- run: mvn -B verify                  # eigener Befehl; -B = Batch-Mode fürs Log
  working-directory: app
- if: always()                        # Step läuft auch nach rotem Step (Reports!)
  uses: actions/upload-artifact@v4    # Dateien → "Artifacts" auf der Lauf-Seite
```

```yaml
# Image-Job – weitere Bausteine
needs: test                                  # erst nach grünem Job "test"
permissions: { contents: read, packages: write }   # Rechte des automatischen GITHUB_TOKEN
env:
  TAG: sha-${{ github.sha }}                 # Kontext github.* (sha, ref, event_name, actor)
  PUBLISH: ${{ github.event_name == 'push' && github.ref == 'refs/heads/main' }}
if: env.PUBLISH == 'true'                    # Step nur auf main (PR: nur build + scan)
echo "${{ secrets.GITHUB_TOKEN }}" | docker login ghcr.io -u "${{ github.actor }}" --password-stdin
echo "VAR=wert" >> "$GITHUB_ENV"             # Variable an spätere Steps weitergeben
echo "### Text" >> "$GITHUB_STEP_SUMMARY"    # Markdown auf die Summary-Seite des Laufs
cosign sign --yes --key env://COSIGN_PRIVATE_KEY ...   # Key aus Secret (+ COSIGN_PASSWORD)

# Trivy: offizielle Action (Standardweg, kein docker run + docker.sock)
- uses: aquasecurity/trivy-action@v0.36.0
  with: { scan-type: image, image-ref: "${{ env.IMAGE }}:${{ env.TAG }}", severity: CRITICAL,
          ignore-unfixed: true, exit-code: '1', version: v0.76.2 }
# SBOM: dieselbe Action mit format: cyclonedx, output: sbom.cdx.json
# In with:/if: → ${{ env.X }} (GitHub ersetzt) · in run: → "$X" (Bash ersetzt)
```

- Ruleset (Settings → Rules): PR-Pflicht + Required Checks. Check-Name = `name:` des Jobs (sonst Job-ID) → Job umbenennen = Ruleset anpassen, sonst PR hängt auf „Expected"
- Rulesets werden bei GitHub Free nur in **public** Repos durchgesetzt
- GHCR-Package per PAT angelegt → Package settings → Manage Actions access → Repo mit **Write** freigeben, sonst `permission_denied` beim Push
- Gegenprobe: `cosign verify --key cosign.pub --insecure-ignore-tlog=true <repo>@sha256:…` und `cosign verify-attestation --type cyclonedx ...`

```yaml
on: { push: { branches: [main] }, pull_request: , workflow_dispatch: }   # keine Doppelläufe, manueller Start
concurrency: { group: "ci-${{ github.ref }}", cancel-in-progress: true }  # alten PR-Lauf abbrechen
if: failure() && github.ref == 'refs/heads/main'   # Job "notify": nur bei rotem main
curl -sS -X POST -H 'Content-type: application/json' --data '{"text":"…"}' "$SLACK_WEBHOOK_URL"
```

- `.github/dependabot.yml`: Ecosystems `maven` (groups minor/patch), `docker` (`ignore` für Java-Basis-Images), `github-actions`
- Dependabot schlägt vor, CI entscheidet: roter Dependabot-PR → schließen, ggf. `ignore`-Regel
- Java-Version steht an 3 Stellen (ci.yml, pom.xml, Dockerfile) → nur gemeinsam ändern
- Secrets (Webhook-URLs, Keys) nie in Chat/Repo; geleakt → sofort rotieren
- `git diff` vor jedem Commit → Copy-Paste-Unfälle in YAML erkennen

---

## 12. CD (Umgebungen, Zero-Downtime, Rollback, Deploy-Pipeline)

```bash
# Umgebungen: gleiches Chart + gleicher Digest, nur values unterschiedlich
helm upgrade --install shop-dev  cd/onlineshop -n onlineshop-dev  -f cd/values-dev.yaml  --wait
helm upgrade --install shop-prod cd/onlineshop -n onlineshop-prod -f cd/values-prod.yaml --wait

# Zero-Downtime beweisen: Lastschleife während des Rollouts
while true; do curl -s -o /dev/null -w "$(date +%T) %{http_code}\n" http://prod.onlineshop.test/products; sleep 0.2; done | tee ~/rollout.log
kubectl rollout restart deployment onlineshop -n onlineshop-prod   # Rollout ohne neues Image
sort ~/rollout.log | awk '{print $2}' | uniq -c                    # nur 200 erwartet

# Rollback
helm history shop-prod -n onlineshop-prod
helm rollback shop-prod <REVISION> -n onlineshop-prod --wait       # erzeugt NEUE Revision
helm upgrade ... --wait --timeout 90s --rollback-on-failure        # automatisch (Helm 4; Helm 3: --atomic)
```

- Zero-Downtime = `maxSurge: 1` + `maxUnavailable: 0` + `readinessProbe` + `preStop: sleep` (Pod verlässt erst Rotation, dann Shutdown)
- `livenessProbe` NICHT auf DB-abhängigen Endpoint (DB weg → alle Pods neu gestartet)
- Build once, deploy many: dev und prod mit **demselben Digest**; Config von außen (values/ConfigMap/Secret)
- Kyverno (autogen) lehnt schon das **Deployment** ab → Cluster bleibt unverändert, alte Pods laufen weiter
- Rollback setzt **keine DB-Migrationen** zurück → Expand/Contract

```yaml
# Pipeline: Digest weiterreichen (Promotion) + Gate + Smoke-Test
build-image:
  outputs: { digest: "${{ steps.push.outputs.digest }}" }
  # im Step (id: push):  echo "digest=${DIGEST_REF#*@}" >> "$GITHUB_OUTPUT"
deploy-prod:
  needs: [build-image, deploy-dev]
  runs-on: [self-hosted, laptop]        # Runner auf dem Laptop erreicht den lokalen Cluster
  environment: production               # Settings → Environments → Required reviewers = Approval
  env: { DIGEST: "${{ needs.build-image.outputs.digest }}" }
  # helm upgrade ... --kube-context k3d-onlineshop-cd --set image.digest="$DIGEST" --rollback-on-failure
  # curl -sf --retry 10 --retry-delay 3 --retry-all-errors http://prod.onlineshop.test/products
  # if: failure() && steps.smoke.conclusion == 'failure'  →  helm rollback
```

```bash
# Self-hosted Runner (Settings → Actions → Runners → New self-hosted runner)
cd actions-runner && ./run.sh      # nur bei Bedarf im Vordergrund, Strg+C zum Stoppen (kein svc.sh)
```
- Runner holt Jobs **ausgehend** ab → Cluster bleibt unerreichbar von außen (wie Runner im Firmennetz)
- Public Repo: Settings → Actions → General → „Require approval for all external contributors“
- `actions-runner/` enthält `.credentials` → in `.gitignore`
- Runner offline → Job hängt auf „Waiting for a runner“
- `lookup ghcr.io: i/o timeout` (Kyverno/Pull) nach WLAN-/VPN-Wechsel → Docker hat alte DNS-Server gemerkt → `k3d cluster stop <name> && k3d cluster start <name>`

## 13. Release & Promotion

```bash
# Release: Git-Tag → release.yml hängt SemVer-Tags an das VORHANDENE Image (kein Rebuild)
git tag -a v1.2.1 -m "Release 1.2.1" && git push origin v1.2.1
crane tag "$IMAGE@$DIGEST" 1.2.1                  # Tag hinzufügen, Digest + Signatur bleiben gleich
gh release create v1.2.1 --generate-notes         # Release Notes aus PRs

# Welcher Digest läuft wo?
for e in dev staging prod; do echo -n "$e: "; kubectl --context k3d-onlineshop-release -n onlineshop-$e get deploy -o jsonpath='{.items[*].spec.template.spec.containers[0].image}' | tr ' ' '\n' | grep onlineshop | sed 's/.*@//'; done
```

```yaml
# ci.yml: Promotion-PRs bauen kein neues Image
on:
  push:
    branches: [main]
    paths-ignore: ['release/values-staging.yaml', 'release/values-prod.yaml']   # NUR unter push!
  pull_request:          # hier kein paths-ignore, sonst laufen die Pflicht-Checks nie

# promote-prod.yml: läuft nur, wenn sich die values-Datei auf main ändert
on:
  push:
    branches: [main]
    paths: ['release/values-prod.yaml']
# helm upgrade ... -f release/values-prod.yaml   (kein --set: Digest kommt aus Git)
```

- Release ≠ Deployment: Release = benannter Stand (Tag + Notes), Deployment = Stand in eine Umgebung bringen
- dev: Digest per `--set` aus der Pipeline (immer das Neueste) · staging/prod: Digest **in der values-Datei** (bewusste Entscheidung)
- Promotion = PR, der nur den Digest ändert → gleiches Image wandert dev → staging → prod
- Rollback = Revert-PR auf den alten Digest · `helm rollback` nur als Notlösung, danach Git nachziehen (sonst Drift)
- `paths-ignore` greift nur, wenn **alle** geänderten Dateien ignoriert sind
- Action-Tags exakt wie auf der Releases-Seite (`trivy-action@v0.36.0`, mit `v`)
- `429 Too Many Requests` von Maven Central = flaky → „Re-run failed jobs“

## 14. Secrets Management

```bash
# Base64 ≠ Verschlüsselung
kubectl -n <ns> get secret <name> -o jsonpath='{.data.DATABASE_PASSWORD}' | base64 -d

# Verschlüsselung at rest (k3s): Cluster mit Flag anlegen, Status prüfen
k3d cluster create <name> -p "80:80@loadbalancer" --k3s-arg "--secrets-encryption@server:0"
docker exec k3d-<name>-server-0 k3s secrets-encrypt status

# Sealed Secrets: Controller + kubeseal (v0.41.2)
kubectl apply -f https://github.com/bitnami-labs/sealed-secrets/releases/download/v0.41.2/controller.yaml
curl -sSL https://github.com/bitnami-labs/sealed-secrets/releases/download/v0.41.2/kubeseal-0.41.2-linux-amd64.tar.gz | tar -xz -C ~/.local/bin kubeseal

# Versiegeln: Klartext nur in der Pipe, nie als Datei, nie in der History
PW=$(openssl rand -hex 24)
kubectl create secret generic onlineshop-secret -n onlineshop-dev --from-literal=DATABASE_PASSWORD="$PW" \
  --dry-run=client -o yaml | kubeseal --format yaml > secrets/sealed/dev/onlineshop-secret.yaml
read -s -p "Token: " T; echo     # Werte verdeckt eingeben
kubectl create secret docker-registry ghcr-pull -n <ns> --docker-server=ghcr.io \
  --docker-username=<user> --docker-password="$T" --dry-run=client -o yaml | kubeseal --format yaml > …
unset PW T

# Master-Key sichern (NIE ins Repo)
umask 077; kubectl -n kube-system get secret -l sealedsecrets.bitnami.com/sealed-secrets-key -o yaml > ~/sealed-secrets-backup/master-key.yaml

# RBAC prüfen
kubectl auth can-i get secrets -n onlineshop-dev --as=anna
kubectl auth can-i --list -n onlineshop-dev --as=system:serviceaccount:onlineshop-dev:default

# DB-Passwort rotieren: erst in Postgres, dann Secret, dann App neu starten
kubectl -n onlineshop-dev exec deploy/postgres -- psql -U onlineshop -d onlineshop -c "ALTER USER onlineshop PASSWORD '$PW';"
kubectl -n onlineshop-dev rollout restart deploy/onlineshop
kubectl -n onlineshop-dev logs deploy/postgres | grep -i "authentication failed"

# Secret-Scanning der ganzen Git-Historie
gitleaks git --redact -v          # Ausnahmen in .gitleaks.toml ([[allowlists]] paths)
```

- K8s-Secret = Verteilungsmechanismus, kein Tresor · at rest schützt nur Platte/Backup, nicht vor `kubectl get secret`
- SealedSecret ist an **Namespace + Name** gebunden · nur `kind: SealedSecret` in `secrets/sealed/` (`.gitignore`-Ausnahme `!secrets/sealed/**`)
- `pod.spec.automountServiceAccountToken: false`, wenn der Pod die K8s-API nicht braucht
- Gefährliche Rechte: `get secrets`, `pods/exec` (env lesen), `create pods` (Secret mounten)
- Postgres liest `POSTGRES_PASSWORD` nur beim ersten Start (leeres Volume) → Rotation per `ALTER USER`
- Leak = Incident: **rotieren/widerrufen** → Zugriffe prüfen → dokumentieren · Löschen aus Git reicht nie (Historie, Forks, Kopien)
- Prävention: GitHub Push Protection + gitleaks in CI (`fetch-depth: 0`, `build-image needs: [test, secret-scan]`)

## 15. Git

Repo: `git@github.com:alpaygoekce-HC/phase2-vorbereitung.git` (Push per **SSH** – HTTPS hat keine gespeicherten Zugangsdaten)

```bash
git status
git add -A && git commit -m "..."
git push

# Vor dem Commit prüfen, dass keine Geheimnisse drin sind
git check-ignore -v app/.env                          # muss eine .gitignore-Regel zeigen
git grep --cached -n -i -E 'password|secret|token'

# Remote von HTTPS auf SSH umstellen
git remote set-url origin git@github.com:<user>/<repo>.git
ssh -T git@github.com                                 # SSH-Zugang testen
```

## 16. GitOps (ArgoCD)

Config-Repo: `~/Dokumente/onlineshop-gitops` (`charts/`, `envs/<env>/values.yaml` + `sealed/`, `apps/`) · Cluster `onlineshop-gitops`

```bash
# Neuer Cluster: ERST Master-Key einspielen, DANN Sealed-Secrets-Controller (sonst neuer Schlüssel)
kubectl apply -f ~/sealed-secrets-backup/master-key.yaml
kubectl apply -f https://github.com/bitnami-labs/sealed-secrets/releases/download/v0.41.2/controller.yaml

# ArgoCD installieren (server-side, weil die CRDs zu groß sind)
kubectl create namespace argocd
kubectl apply -n argocd --server-side --force-conflicts \
  -f https://raw.githubusercontent.com/argoproj/argo-cd/v3.6.6/manifests/install.yaml
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath='{.data.password}' | base64 -d; echo
kubectl -n argocd port-forward svc/argocd-server 8080:443     # → https://localhost:8080 (admin)

# Applications
kubectl apply -f apps/dev.yaml
kubectl -n argocd get applications                            # SYNC STATUS + HEALTH
```

- **Sync** = Cluster == Git? (Synced/OutOfSync) · **Health** = läuft es wirklich? (Healthy/Progressing/Degraded)
- ArgoCD rendert Helm nur (`helm template`) und wendet selbst an → `helm list` ist leer, kein `helm rollback`
- Änderungen nur per Git-Commit · Rollback = `git revert`
- `syncPolicy.automated` = neuer Commit wird automatisch deployt · `selfHeal: true` = manuelle Cluster-Änderungen zurückdrehen · `prune: true` = aus Git gelöscht → im Cluster gelöscht
- Notfall trotz selfHeal: Fix per Git (`git revert`) · nur im echten Notfall automated kurz abschalten
- Schutz vor versehentlichem Prune: Annotation `argocd.argoproj.io/sync-options: Prune=false` + PR-Review
- **App-of-Apps:** `bootstrap/root.yaml` einmalig `kubectl apply` → Root-App liest `apps/` → legt alle Applications an · neue Umgebung = Datei in `apps/` committen
- prod ohne `automated` → zeigt OutOfSync, Mensch klickt **Sync** (Freigabe)
- Nach Netzwerkwechsel (Büro ↔ Homeoffice): `k3d cluster stop/start <name>`, sonst DNS-Timeouts im Cluster (alte DNS-Server im Node)
- ApplicationSet = Vorlage + Liste → ArgoCD erzeugt die Applications (Alternative zu App-of-Apps bei vielen Umgebungen/Clustern)
- **CI → Config-Repo:** Job `update-config` (ubuntu-latest) checkt `onlineshop-gitops` mit `secrets.GITOPS_TOKEN` aus (fine-grained PAT: nur dieses Repo, Contents read/write), `sed` setzt Digest in `envs/dev/values.yaml`, commit + push → ArgoCD deployt dev · CI hat keinen Cluster-Zugang mehr
- YAML-Einrückung: Jobs stehen mit **2 Leerzeichen** unter `jobs:` (4 = Teil des vorherigen Jobs → „'name' is already defined“)

```bash
# Promotion im Config-Repo (Digest aus der vorherigen Umgebung übernehmen, nie abtippen)
git switch main && git pull && git switch -c promote-staging-<sha>
DIGEST=$(grep 'digest:' envs/dev/values.yaml | awk '{print $2}')
sed -i "s|digest: .*|digest: $DIGEST|" envs/staging/values.yaml
git commit -am "staging: onlineshop auf <sha>" && git push -u origin promote-staging-<sha>   # → PR → Merge

# Welcher Digest läuft wo?
for e in dev staging prod; do echo "$e: $(kubectl -n onlineshop-$e get deploy onlineshop -o jsonpath='{.spec.template.spec.containers[0].image}' | cut -d@ -f2 | cut -c1-15)"; done
```
- Rollback = auf GitHub beim gemergten PR **Revert** → Revert-PR mergen → (prod) Sync · NICHT „History and Rollback“ in ArgoCD (ändert Git nicht → Drift)

```bash
# Argo Rollouts (Canary) – große CRDs → IMMER --server-side
kubectl create namespace argo-rollouts
kubectl apply -n argo-rollouts --server-side --force-conflicts \
  -f https://github.com/argoproj/argo-rollouts/releases/download/v1.11.0/install.yaml
kubectl argo rollouts get rollout onlineshop -n onlineshop-staging -w   # stable/canary beobachten
kubectl argo rollouts promote onlineshop -n onlineshop-staging          # Canary freigeben
kubectl argo rollouts abort onlineshop -n onlineshop-staging            # Canary verwerfen (danach Git reverten!)
```
- Chart: `kind: Rollout` statt Deployment, `strategy.canary.steps` aus values (`canarySteps`: dev `[]`, staging/prod `setWeight: 50` + `pause: {}`)
- Replica-weighted: Service verteilt auf alle Pods → 1 von 2 Pods neu ≈ 50 % Traffic · ArgoCD-Health „Suspended“ = wartet auf Promote
- prod (ohne `prune`) löscht alte Ressourcen nicht → Sync mit Haken **PRUNE**
- Fehler „`<Kind>.argoproj.io "" not found`“ = CRD fehlt (meist: ohne `--server-side` installiert)
- **Security-Schichten:** Ruleset auf `main` (PR-Pflicht, kein Force-Push/Löschen; Bypass nur für CI-Identität) · `.github/CODEOWNERS` (`/envs/prod/ @team`) · **AppProject** (`sourceRepos`, `destinations: onlineshop-*`, `clusterResourceWhitelist` nur Namespace) · Audit: `git log --format='%h %ad %an: %s' --date=short -- envs/prod/`
- ArgoCD prüft Git ca. alle 3 min → nach Push **Refresh** klicken, sonst sieht man den alten Stand

## 17. Networking & Storage

- Pod-IPs `10.42.x` (wechseln) · Service-IPs `10.43.x` (stabil) · CNI bei k3s: Flannel (eingebaut)
- Service-Typen: **ClusterIP** (nur intern) · **NodePort** (Port 30000–32767 auf jedem Node) · **LoadBalancer** (externe IP, Cloud bzw. k3s-servicelb → Traefik)
- DNS: im eigenen Namespace `postgres`, anderer Namespace `postgres.<namespace>` (voll: `postgres.<ns>.svc.cluster.local`)
- Standard: **jeder Pod erreicht jeden Pod**, auch über Namespaces → NetworkPolicies nötig
- initContainer läuft VOR dem App-Container (z. B. `until pg_isready -h postgres; do sleep 2; done`) → keine Crash-Restarts beim Start

```bash
# Fehlersuche "erreicht X den Service Y?" – Wegwerf-Pod im Namespace
kubectl -n <ns> run test --rm -it --image=busybox:1.37 --restart=Never -- sh
#   nslookup <service>.<ns>      nc -z -w 2 <service>.<ns> <port>      wget -qO- http://<service>:<port>/
kubectl -n <ns> logs <pod> -c <initContainer>       # Log eines initContainers
```

**HTTPS mit cert-manager (Etappe 2)**
- Zertifikat = öffentlich (Hostname + Public Key + CA-Unterschrift) · privater Schlüssel = geheim, bleibt beim Server (Secret `tls.key`)
- Kette: `ClusterIssuer selfsigned` → `Certificate onlineshop-root-ca` (isCA) → `ClusterIssuer onlineshop-ca` → Ingress-Annotation → Secret `onlineshop-tls`
- Ingress: Annotation `cert-manager.io/cluster-issuer: onlineshop-ca` + `tls: [{hosts: [...], secretName: ...}]` → Certificate wird automatisch angelegt & erneuert
- Firma/Internet: nur ClusterIssuer tauschen (Let's Encrypt/ACME), Rest bleibt gleich
- HTTP→HTTPS in k3s: `HelmChartConfig traefik` (kube-system) mit `ports.web.http.redirections.entryPoint: {to: websecure, scheme: https, permanent: true}`
- Plattform-Tools per ArgoCD: `apps/<tool>.yaml` (Helm-Chart via `chart:`) + `apps/<tool>-config.yaml` → `platform/<tool>-config/`

```bash
kubectl get certificate -A                                   # READY True?
echo | openssl s_client -connect <host>:443 -servername <host> 2>/dev/null \
  | openssl x509 -noout -issuer -enddate -ext subjectAltName  # welches Zertifikat liefert Traefik?
# eigene CA dem Laptop beibringen (nur öffentliches ca.crt!)
sudo cp ca.crt /usr/local/share/ca-certificates/onlineshop-ca.crt && sudo update-ca-certificates
curl -I http://<host>/          # 301 + Location: https://...
```

**NetworkPolicies (Etappe 3)**
- Prinzip **Default Deny**: erst alles verbieten (`podSelector: {}` + `policyTypes: [Ingress]`), dann gezielt erlauben
- Auswahl über **Labels**, nicht IPs · ohne `namespaceSelector` = nur eigener Namespace
- `from:` – EIN Listenpunkt mit namespaceSelector + podSelector = **UND**; zwei Listenpunkte (`-`) = **ODER**
- Braucht einen Durchsetzer im CNI (k3s: kube-router eingebaut; reines Flannel ignoriert Policies still!)
- Unsere Kette: Traefik (kube-system) → Shop :8080 → Postgres :5432 (gleicher Namespace)
- ArgoCD: Refresh auf `root` aktualisiert NUR root, nicht die Kind-Apps → bei der betroffenen App selbst Refresh klicken

```bash
kubectl get networkpolicy -A
# Test: komme ich von Namespace A an Service B?
kubectl -n <ns> run nptest --rm -i --image=busybox:1.37 --restart=Never -- nc -z -w 2 <svc>.<ns> <port> && echo offen || echo blockiert
```

**Storage (Etappe 4)**
- **PVC** = Bestellung (im Chart) · **StorageClass** = Art/Anbieter (k3s: `local-path`, Ordner auf dem Node) · **PV** = tatsächlicher Speicher (automatisch erzeugt)
- Access Modes: **RWO** (ein Node schreibt, DB) · RWX (viele Nodes, z. B. NFS) · ROX (viele lesen)
- ReclaimPolicy **Delete**: PVC weg → PV + Daten weg · **Retain**: PV bleibt, Admin hängt es wieder an
- WaitForFirstConsumer: PV entsteht erst, wenn ein Pod es braucht (auf dessen Node)
- Pod löschen → Daten bleiben · PVC löschen → Daten weg (ArgoCD legt nur ein LEERES PVC neu an)
- **GitOps stellt Konfiguration wieder her, nicht Daten** → Backup nötig
- Schutz: Backup (Velero) · Retain · ArgoCD-Annotation `argocd.argoproj.io/sync-options: Delete=false` · RBAC · Managed DB
- StatefulSet statt Deployment: feste Pod-Namen (db-0, db-1), eigenes PVC pro Pod, geordneter Start

```bash
kubectl get storageclass
kubectl get pvc -A                 # Bound?
kubectl get pv                     # Reclaim Policy, zu welchem PVC
kubectl -n <ns> delete pod -l app=<name>   # Pod per Label löschen (Name egal)
```

**Backup & Restore mit Velero (Etappe 5)**
- Velero sichert Objekte (YAML, alles in den Namespaces) + Volume-Daten (File System Backup via node-agent/Kopia) in S3 **außerhalb** des Clusters
- Lokal: S3 = RustFS-Container auf dem Laptop (`host.k3d.internal:9000` aus dem Cluster, Konsole `localhost:9001/rustfs/console/`) – MinIO-Image gibt es nicht mehr frei
- Installation per ArgoCD: `apps/velero.yaml` (Helm-Chart + `platform/velero-config/` mit SealedSecret `velero-credentials`, Key `cloud`)
- `defaultVolumesToFsBackup: true` → alle eingehängten Pod-Volumes · `snapshotsEnabled: false` (local-path kann keine Snapshots)
- Schedule im Chart: täglich 03:00, ttl 168h · Status-Check: BackupStorageLocation **Available**
- Postgres-Ordner ist 700 → `restore-wait` braucht `fs-restore-action-config` mit `secCtxRunAsUser: "0"`
- **Restore-Reihenfolge mit GitOps:** ArgoCD-Controller anhalten → Velero Restore → Controller wieder an
- Erzeugte Secrets (SealedSecret-, cert-manager-Ergebnisse) nicht restoren: `--exclude-resources secrets`
- Grenzen: Dateikopie bei laufendem Postgres kann inkonsistent sein (Prod: `pg_dump` per Velero-Hook oder PITR) · Kubernetes-Objekte inkl. Secrets liegen unverschlüsselt im Bucket → Zugriff einschränken
- Erst ein **getesteter Restore** macht ein Backup wertvoll · RPO = max. Datenverlust, RTO = max. Ausfallzeit

```bash
velero backup create <name> --include-namespaces <ns> --wait
velero backup get                          # Status, Ablaufdatum
kubectl -n velero get bsl                  # Available?
kubectl -n argocd scale statefulset argocd-application-controller --replicas=0   # GitOps einfrieren
velero restore create --from-backup <name> --exclude-resources secrets --wait
kubectl -n argocd scale statefulset argocd-application-controller --replicas=1   # GitOps wieder an
```

## 18. Monitoring & Observability

**Prometheus + Grafana (Etappe 1)**
- **Metriken** = ist etwas kaputt? · **Logs** = was genau? · **Traces** = wo in der Kette?
- Prometheus **holt** die Werte alle 30 s selbst ab (Pull) → Ziel antwortet nicht = `up == 0`
- Installation: `apps/monitoring.yaml` (Chart kube-prometheus-stack) + `platform/monitoring-config/` (SealedSecret `grafana-admin`)
- node-exporter = Werte vom Node · kube-state-metrics = Zustand der K8s-Objekte · Alertmanager = verschickt Alarme
- k3s: kubeEtcd/ControllerManager/Scheduler/Proxy im Chart ausschalten, sonst Fehlalarme
- Alarm `Watchdog` feuert absichtlich immer (beweist, dass die Alarmkette lebt)

```bash
# Grafana: https://grafana.onlineshop.test
kubectl -n argocd port-forward svc/argocd-server 8080:443                              # ArgoCD: https://localhost:8080
kubectl -n monitoring port-forward svc/monitoring-kube-prometheus-prometheus 9090      # Prometheus: http://localhost:9090
```
```promql
up                                                                                      # welche Ziele antworten?
sum by (namespace) (container_memory_working_set_bytes{namespace=~"onlineshop-.*", container!=""})   # RAM je Umgebung
```

**Eigene App-Metriken (Etappe 2)**
- Spring Boot: `spring-boot-starter-actuator` + `micrometer-registry-prometheus` · Actuator auf **eigenem Port 8081** (`management.server.port`) → nicht über den Ingress erreichbar
- Chart: Service-Port `metrics` 8081 + **ServiceMonitor** (Label `app: onlineshop`, Pfad `/actuator/prometheus`) · per `metrics.enabled` je Umgebung schaltbar
- NetworkPolicy nötig: Default-Deny blockt sonst Prometheus (`monitoring` + `app.kubernetes.io/name: prometheus` → Port 8081)
- Canary: alter Pod ohne 8081 zeigt `up = 0` → kein Fehler der neuen Version · immer **pro Pod/Version** schauen
- Readiness-Probe (`/products`) zählt als Traffic → verwässert Fehlerquote/Latenz bei wenig echtem Verkehr

```promql
up{job="onlineshop"}                                                                              # Shop-Ziele je Pod
sum by (namespace, status) (rate(http_server_requests_seconds_count[5m]))                         # Rate + Fehler (RED)
histogram_quantile(0.95, sum by (le, namespace) (rate(http_server_requests_seconds_bucket[5m])))  # p95-Latenz
absent(up{job="onlineshop", namespace="onlineshop-prod"} == 1)                                    # Alarm "Shop weg" (statt up == 0)
```

**Theorie (Etappen 3–6)**
- **Golden Signals:** Latenz · Traffic · Fehler · Sättigung · **RED** für Services, **USE** für Ressourcen
- **Alerts:** auf Symptome · jeder Alarm braucht eine Handlung · `for:` gegen Ausreißer · Severity critical/warning · Runbook · Watchdog
- **Schwellwerte:** vom Normalverhalten bzw. SLO ableiten · Error Budget + Burn Rate · regelmäßig nachschärfen (Alert Fatigue vermeiden)
- **Dashboards:** eine Frage pro Dashboard · oben Signale, unten Details · Perzentile statt Mittelwert · Variablen · als Code in Git
- **Logs (Loki):** ergänzt Prometheus, ersetzt es nicht · Alloy/Fluent Bit als DaemonSet schickt Logs (Push) · Loki indiziert nur Labels → wenige Labels mit wenigen Werten · App loggt nach stdout, am besten JSON · Retention braucht `compactor.retention_enabled` · DSGVO beachten
- **Traces:** Trace = Weg einer Anfrage, Span = ein Schritt · Trace-ID per `traceparent`-Header · OpenTelemetry → Collector → Jaeger/Tempo · Head- vs. Tail-Sampling · Trace-ID in Logs + Exemplars verknüpfen die drei Säulen
- **DaemonSet** = genau ein Pod pro Node (node-exporter, Log-Agent, Velero node-agent, CNI)

```logql
{namespace="onlineshop-prod", app="onlineshop"} |= "ERROR"                # Shop-Logs mit ERROR
{app="onlineshop"} | json | level="ERROR"                                  # JSON-Logs nach Feld filtern
```
