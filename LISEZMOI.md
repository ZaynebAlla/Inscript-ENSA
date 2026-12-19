# Inscript’ENSA — Zayneb Alla — N° 4, INFO 2

Version rendue : v2 (étiquette Git `tp2`)

## Lancer la version

1. JDK 21. Dans Eclipse : File > Import > Maven > Existing Maven Projects ; sélectionner ce dossier.

2. Construire : `mvn package`. Le WAR se trouve dans `target/inscript.war`.

3. MySQL : sur une base de test neuve, exécuter avec un compte administrateur MySQL le fichier `database/inscript_ensa_remplacement_tp2.sql`. Ce script est une reconstitution signalée, car le script officiel de la séance 3 est absent. Il crée la table module, les six modules et le compte JDBC inscript / inscript2026. Les paramètres de connexion sont dans WEB-INF/web.xml. Tomcat 11.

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
Vues JSP/JSTL, MVC, DAO JDBC et opérations sur modules.
## Validation restante
Compilation et packaging confirmés par le WAR du 19/12/2026, postérieur aux sources. Les vérifications JDBC, la persistance après redémarrage et les mesures de Rafale et d'injection ne sont pas attestées dans les fichiers disponibles. Les réponses distinguent le comportement attendu et les observations disponibles.
