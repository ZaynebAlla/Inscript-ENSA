# TP 4 — Réponses de Zayneb Alla, N° 4
## Étapes 1 et 2
Les DTO constituent le contrat JSON. Les ressources REST appellent le DAO ou le service transactionnel.
## Étape 3
Le bean Catalogue est ViewScoped. Le filtre AJAX ne redessine que le tableau.
## Étape 4
Basic authentifie les comptes ; les rôles et le contrôle R6 limitent l'accès.
## Étape 5 — Vérification
Base : http://localhost:8080/inscript/api. Les commandes de vérification figurent ci-dessous. Les codes obtenus sont relevés dans le journal GlassFish du 19/12/2026, lors de la séquence des essais REST. Le journal du filtre ne contient pas les deux premiers refus POST /modules ; leurs codes restent non attestés. Les corps JSON et l’en-tête Location ne sont pas conservés.
| Appel | Attendu | Obtenu |
|---|---|---|
| GET /modules?filiere=GI | 200 | 200 |
| GET /modules/Z999 | 404 | 404 |
| POST /modules anonyme | 401 | Non attesté |
| POST /modules Salma | 403 | Non attesté |
| POST /modules admin M299, répétition, m9 | 201,409,400 | 201, 409, 400 |
| DELETE /modules/M299 admin (deux fois) | 204,404 | 204, 404 |
| GET /etudiants/D130000103/inscriptions Youssef | 200 | 200 |
| GET /etudiants/D130000103/inscriptions Salma | 403 | 403 |
| GET /etudiants/XXX/inscriptions admin | 404 | 404 |
| POST /inscriptions Salma pour elle-même | 201 ou 409 | 201 |
| POST /inscriptions Salma pour Youssef | 403 | 403 |
| DELETE /inscriptions/D130000101/M231 anonyme | 403 | 403 |
| DELETE /inscriptions/D130000101/M231 admin deux fois | 204,404 | 204, 404 |
### Q1
Une entité expose ses relations et peut causer un cycle de sérialisation ou charger des données inattendues. Le DTO limite les champs. Le résultat de la variante expérimentale n’est pas conservé.
### Q2
401 : authentification absente. 403 : rôle ou identité insuffisants (Salma ne peut créer un module ou lire/écrire pour Youssef).
### Q3
Le service EJB refuse la désinscription par @RolesAllowed ; le contrôle côté service s'applique à tous les clients.
### Q4
Fermer la session du navigateur ou utiliser une fenêtre privée. Form permet une déconnexion de session ; curl doit gérer cookies et formulaire.
### Q5
RequestScoped recrée le bean à chaque requête ; le semestre peut être perdu au postback. ViewScoped conserve l'état de la vue. Le résultat de la variante expérimentale n’est pas conservé.
### Q6
Faces génère le HTML, décode le formulaire, convertit et valide les données, puis invoque le bean. La servlet effectue ces tâches explicitement avant de transmettre les données à la JSP.

Le journal enregistre également des GET du catalogue Faces et du script faces.js.xhtml avec 200, ainsi que plusieurs POST du catalogue avec 200. L’observation visuelle du message et du semestre ne figure pas dans le journal.

## Commandes Windows (Invite de commandes, cmd.exe)

```bat
set "B=http://localhost:8080/inscript/api"
curl.exe -i "%B%/modules?filiere=GI"
curl.exe -i "%B%/modules/Z999"
curl.exe -i -H "Content-Type: application/json" -X POST --data "{\"code\":\"M299\",\"intitule\":\"Test\",\"filiere\":\"GI\",\"semestre\":3,\"places\":1}" "%B%/modules"
curl.exe -i -u D130000101:salma2026 -H "Content-Type: application/json" -X POST --data "{\"code\":\"M299\",\"intitule\":\"Test\",\"filiere\":\"GI\",\"semestre\":3,\"places\":1}" "%B%/modules"
curl.exe -i -u admin:admin2026 -H "Content-Type: application/json" -X POST --data "{\"code\":\"M299\",\"intitule\":\"Test\",\"filiere\":\"GI\",\"semestre\":3,\"places\":1}" "%B%/modules"
curl.exe -i -u admin:admin2026 -H "Content-Type: application/json" -X POST --data "{\"code\":\"M299\",\"intitule\":\"Test\",\"filiere\":\"GI\",\"semestre\":3,\"places\":1}" "%B%/modules"
curl.exe -i -u admin:admin2026 -H "Content-Type: application/json" -X POST --data "{\"code\":\"m9\",\"intitule\":\"Test\",\"filiere\":\"GI\",\"semestre\":3,\"places\":1}" "%B%/modules"
curl.exe -i -u admin:admin2026 -X DELETE "%B%/modules/M299"
curl.exe -i -u admin:admin2026 -X DELETE "%B%/modules/M299"
curl.exe -i -u D130000103:youssef2026 "%B%/etudiants/D130000103/inscriptions"
curl.exe -i -u D130000101:salma2026 "%B%/etudiants/D130000103/inscriptions"
curl.exe -i -u admin:admin2026 "%B%/etudiants/XXX/inscriptions"
curl.exe -i -u D130000101:salma2026 -H "Content-Type: application/json" -X POST --data "{\"cne\":\"D130000101\",\"code\":\"M231\"}" "%B%/inscriptions"
curl.exe -i -u D130000101:salma2026 -H "Content-Type: application/json" -X POST --data "{\"cne\":\"D130000103\",\"code\":\"M231\"}" "%B%/inscriptions"
curl.exe -i -X DELETE "%B%/inscriptions/D130000101/M231"
curl.exe -i -u admin:admin2026 -X DELETE "%B%/inscriptions/D130000101/M231"
curl.exe -i -u admin:admin2026 -X DELETE "%B%/inscriptions/D130000101/M231"
```
