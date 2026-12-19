# Inscript’ENSA — Zayneb Alla — N° 4, INFO 2

Version rendue : v3 (étiquette Git `tp3`)

## Lancer la version

1. JDK 21. Dans Eclipse : File > Import > Maven > Existing Maven Projects ; sélectionner ce dossier.

2. Construire : `mvn package`. Le WAR se trouve dans `target/inscript.war`.

3. MySQL : sur une instance de test exclusivement, importer `database/inscript_ensa_s4_REMPLACEMENT.sql` avec un compte administrateur. Ce script pédagogique reconstitué est destructif et doit être réservé à une base neuve ; le script officiel de la séance 4 est absent. GlassFish 8, ressource jdbc/inscript.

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
Entités JPA, CDI, service EJB transactionnel, inscription atomique au semestre.
## Validation restante
Compilation et packaging confirmés par le WAR du 19/12/2026, postérieur aux sources. Le journal GlassFish du 19/12/2026 confirme les déploiements, les appels au semestre et les essais de concurrence avec et sans @Version. Les résultats SQL émis sont consignés dans les réponses. Les états finaux SQL et les variantes de rollback ne sont pas tous attestés.

## Configuration GlassFish 8

- Placer le pilote MySQL Connector/J 8.4.0 dans le dossier lib du domaine GlassFish et redémarrer le domaine.
- Dans la console d'administration (port 4848), créer le pool InscriptPool, type javax.sql.DataSource, classe com.mysql.cj.jdbc.MysqlDataSource. Propriétés : serverName=localhost, portNumber=3306, databaseName=inscript_ensa, user=inscript, password=inscript2026.
- Créer la ressource JDBC jdbc/inscript liée à ce pool, puis vérifier le pool avec `asadmin ping-connection-pool InscriptPool`.
- Depuis le dossier du projet, lancer `mvn package`. Depuis le dossier bin de GlassFish, exécuter `asadmin.bat deploy --name inscript --contextroot inscript "CHEMIN_DU_PROJET\target\inscript.war"` en remplaçant CHEMIN_DU_PROJET par le chemin réel. Pour une application déjà déployée, utiliser `asadmin.bat redeploy --name inscript "CHEMIN_DU_PROJET\target\inscript.war"`.
- Le profil Maven facultatif glassfish utilise le chemin du cahier ; pour une autre installation, passer `mvn package -Pglassfish "-Dglassfish.autodeploy=CHEMIN_DU_DOMAINE/autodeploy"`.
