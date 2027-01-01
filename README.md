# TP27 — Concurrence, verrou DB et observabilité

Deux services Spring Boot : pricing (8082) et book (8081, 8083, 8084). Les instances partagent la même base MySQL. Le profil dev utilise H2, le profil docker utilise MySQL. Retry et CircuitBreaker protègent l'appel distant ; fallback de démonstration à 0.0. Le verrou pessimiste JPA et la transaction empêchent la décrémentation sous zéro.

## Lancement
En local : dans pricing-service puis book-service, lancer `mvn spring-boot:run` dans deux terminaux. En mode Docker :
```powershell
docker compose config
docker compose up -d --build
docker compose ps
```
Le healthcheck de MySQL et pricing permet d'attendre leur disponibilité. Les données sont persistées dans un volume.
- GET http://localhost:8081/actuator/health
- POST /api/books : {"title":"Microservices","author":"Demo","stock":10}
- POST /api/books/{id}/borrow (200 ou 409)
- POST /api/books/{id}/borrow?fail=true (prix fallback)
- GET /actuator/metrics

## Validation
Lancer `./test-api.ps1`. Le fallback est uniquement un exemple pédagogique ; ne pas traiter un prix indisponible comme un prix commercial nul en production.

## Test de charge
- Sous Windows, lancer `./loadtest.ps1` : le script crée un livre (stock 10) et effectue 50 POST concurrents distribués sur les 3 instances. Il compte les codes HTTP et affiche le stock final et les métriques.
- Sous Bash : `bash loadtest.sh BOOK_ID 50` après création du livre.
- Pour le fallback : créer un nouveau livre et lancer `./loadtest.ps1 -ForceFailure`. On peut aussi arrêter pricing-service avec `docker compose stop pricing-service`, puis relancer le test avec un nouveau livre ; redémarrer ensuite pricing-service.
- Consulter /actuator/metrics sur chaque instance et les métriques resilience4j.retry.calls et resilience4j.circuitbreaker.calls.

Attendu avec stock initial 10 : dix succès HTTP 200, quarante conflits HTTP 409, stock final 0. Le verrou DB est nécessaire car plusieurs JVM accèdent à la même ligne. Une simple synchronisation Java ne protège pas entre instances. Le circuit breaker évite les appels répétés vers un service défaillant ; retry traite les défaillances transitoires et le fallback permet la continuité de démonstration.

## Captures

Compilation réussie. Test SQL H2 isolé réel (50 opérations, connexions indépendantes). Test HTTP Docker à exécuter.

![Capture de vérification](screenshots/verification.png)

Journaux des vérifications dans le dossier screenshots.
