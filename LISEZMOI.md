# Inscript’ENSA — Zayneb Alla — N° 4, INFO 2

Version rendue : v1 (étiquette Git `tp1`)

## Lancer la version

1. JDK 21. Dans Eclipse : File > Import > Maven > Existing Maven Projects ; sélectionner ce dossier.

2. Construire : `mvn package`. Le WAR se trouve dans `target/inscript.war`.

3. Aucune base de données. Tomcat 11.

4. Déployer inscript.war et ouvrir http://localhost:8080/inscript/.
## Comptes de test
| Identifiant | Mot de passe | Rôle |
|---|---|---|
| D130000101 | salma2026 | étudiant GI |
| D130000102 | ahmed2026 | étudiant GM |
| D130000103 | youssef2026 | étudiant GI |
| D130000104 | hajar2026 | étudiant GI |
| admin | admin2026 | administrateur |
## Ce qui est implémenté
Servlets, sessions, cookies, filtres, listeners, concurrence en mémoire.
## Validation restante
Compilation et packaging confirmés par le WAR du 19/12/2026, postérieur aux sources. Le test direct du modèle a donné une inscription et zéro place pour M299, ainsi qu'une seule inscription lors de deux demandes du même étudiant. Le déploiement Tomcat avait été enregistré. Les observations HTTP personnelles de la rafale et des cinq situations ne sont pas toutes attestées ; les valeurs du corrigé sont identifiées dans les réponses.
