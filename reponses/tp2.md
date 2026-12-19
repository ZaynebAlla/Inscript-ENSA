# TP 2 — Réponses de Zayneb Alla, N° 4

## Étapes et observations

| Contrôle | Résultat attendu | Observation attestée |
|---|---|---|
| Initialisation | Six modules dans le catalogue | Non documentée |
| Création et redémarrage | M299 reste en base | Non documentée |
| Rafale à 200 ms, trois essais | 1 inscrit, 0 place à chaque essai | Non documentée |
| Injection avec PreparedStatement | Aucun module | Non documentée |
| Injection avec Statement concaténé | Tous les modules | Non documentée |

Le code utilise un DAO JDBC partagé, des requêtes préparées et try-with-resources. Le formulaire conserve les valeurs et affiche les erreurs par champ. Le WAR de cette version est disponible et plus récent que les sources.

## Questions du cahier

### Q1 — Quelles responsabilités restent dans la servlet et pourquoi WEB-INF ?
La servlet lit et valide les paramètres, appelle le modèle ou le DAO, prépare les attributs de requête et choisit la vue. La JSP produit le HTML avec EL et JSTL. WEB-INF empêche l'accès direct à la vue et oblige à passer par le contrôleur.

### Q2 — Pourquoi l'URI du pied est-elle celle de la JSP ?
Le forward change les chemins visibles dans la requête en ceux de sa cible. Pour retrouver l'URL initiale, on lit l'attribut jakarta.servlet.forward.request_uri.

### Q3 — Quelle différence entre EL seule et c:out pour <i>Test</i> ?
Le comportement attendu est un texte en italique avec EL seule et la chaîne littérale avec c:out, qui échappe les caractères XML. Une valeur injectée contenant un script pourrait s'exécuter si elle était rendue sans échappement (XSS). L'essai visuel n'est pas attesté.

### Q4 — Pourquoi une JSP peut-elle créer JSESSIONID ?
Par défaut, la directive page a session=true. Le conteneur crée ou récupère alors une session en générant la JSP. Avec session=false, elle ne crée pas implicitement de session. L'observation du cookie en fenêtre privée n'est pas attestée.

### Q5 — Quel est le résultat de l'expérience d'injection ?
Pour GI' OR '1'='1, PreparedStatement traite toute la chaîne comme une valeur, donc aucun module ne devrait correspondre. Une construction par concaténation peut transformer la chaîne en condition SQL toujours vraie et renvoyer tous les modules. EssaiDao contient l'expérience isolée ; les nombres effectivement obtenus ne sont pas documentés.

### Q6 — Pourquoi prendrePlace protège-t-il la dernière place ?
L'instruction UPDATE conditionnelle portant sur places > 0 teste et retire une place dans la même opération atomique MySQL. Le nombre de lignes modifiées indique le succès. La protection s'étend à deux Tomcat partageant la même base, puisqu'elle est appliquée dans MySQL.

### Q7 — Que devient une inscription après redémarrage ?
Les places restent enregistrées en MySQL alors que les inscriptions de cette version sont détenues en mémoire. La réservation peut disparaître du dossier tout en laissant une place retirée. Ce comportement est déduit de l'architecture ; l'essai de redémarrage n'est pas documenté.

### Q8 — Que se passe-t-il si l'inscription échoue après prendrePlace ?
La diminution de places est déjà effectuée, mais l'inscription manque. Une transaction commune doit rendre les deux opérations atomiques, ce qui est le sujet du TP3.
