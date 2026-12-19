# TP 1 — Réponses de Zayneb Alla, N° 4

Les tableaux et explications suivants sont issus du corrigé enseignant fourni ; ils constituent les observations de référence. Les observations personnelles attestées figurent dans la dernière section.

Ce dossier contient la version 1 complète d'Inscript'ENSA (les cinq situations, extension CSV comprise) et, ci-dessous, les valeurs que les étudiants doivent observer et les réponses attendues. Les valeurs observées ont été relevées en exécutant ce corrigé sur Tomcat 11 avec JDK 21 ; les 44 vérifications automatiques passent.

Le `web.xml` du corrigé est dans l'état **final** : `AdminFilter` a déjà ses deux lignes `<dispatcher>` (situation 4) et `Donnees.inscrire` contient déjà le bloc `synchronized` (situation 5). Pour rejouer une expérience « avant correction », retirez-les.

Installation : comme pour les étudiants (projet `inscript`, Dynamic Web Project, Tomcat 11, module 6.1), en copiant `src/main/java` et `src/main/webapp` de ce dossier.

---

## Situation 1 — Une servlet, plusieurs URL

| URL tapée | `getServletPath()` | `getPathInfo()` | `getQueryString()` | Page obtenue |
|---|---|---|---|---|
| `/inscript/modules` | `/modules` | `null` | `null` | la liste (dernière filière choisie si le cookie existe) |
| `/inscript/modules/` | `/modules` | `/` | `null` | la liste |
| `/inscript/modules/M231` | `/modules` | `/M231` | `null` | le détail de M231 |
| `/inscript/modules/M231/inscrits` | `/modules` | `/M231/inscrits` | `null` | 404 « Module inconnu : M231/inscrits » |
| `/inscript/modules?filiere=GM&x=1` | `/modules` | `null` | `filiere=GM&x=1` | la liste GM ; `x` est ignoré |
| `/inscript/modules?filiere=XX` | `/modules` | `null` | `filiere=XX` | 404 « Filière inconnue : XX » (page d'erreur de Tomcat, sans ligne de contrôle) |

`POST /inscript/modules` : **405**, message `HTTP method POST is not supported by this URL`.

**Extension CSV.** `/inscript/catalogue.csv` : 200, `Content-Type: text/csv`, `Content-Disposition: attachment; filename="catalogue.csv"`. `/inscript/modules/M231.csv` arrive chez **`ModulesServlet`** : 404 « Module inconnu : M231.csv ». Ordre de recherche du conteneur : correspondance exacte, puis le plus long préfixe de chemin (`/modules/*`), puis l'extension (`*.csv`), puis `/`. Le préfixe gagne.

**Questions.**

1. Les deux formes d'URL désignent la même ressource (le catalogue) : même accès aux données, même mise en page, même filtre. Deux servlets dupliqueraient ce code ; une seule les distingue par `getPathInfo()`.
2. Le chemin désigne **une ressource** (`/modules/M231` : un module, une URL stable, que l'on peut mettre en favori). Le paramètre **filtre ou trie une liste** (`?filiere=GM`) : il est facultatif et se combine avec d'autres. C'est la convention que l'API REST reprendra au TP 4.
3. La page reçue ne change pas : `sendError` a déjà validé (envoyé) la réponse, et ce qui est écrit ensuite est ignoré sans erreur. Mais le code qui suit **s'exécute quand même** : la liste est calculée pour rien, et si ce code modifie des données, appelle `forward` ou `sendRedirect`, on obtient des effets de bord ou une `IllegalStateException`. Le `return` dit au lecteur, et à Java, que la requête est terminée.
4. `HttpServlet.service()` aiguille un `POST` vers `doPost()`, et l'implémentation par défaut de `doPost()` répond 405. On n'hérite que des méthodes qu'on redéfinit.

---

## Situation 2 — Une servlet dans une servlet

**Expériences.**

1. `/inscript/recherche?q=jakarta` : la barre d'adresse reste **`/inscript/recherche?q=jakarta`**. Ligne de contrôle : `getRequestURI()` = `/inscript/modules/M231`, `getServletPath()` = `/modules`, `getPathInfo()` = `/M231`, `getQueryString()` = `q=jakarta`. Après un `forward`, les chemins sont ceux de la cible ; la chaîne de requête reste celle d'origine, car la cible n'en a pas reçu de nouvelle. `jakarta.servlet.forward.request_uri` = **`/inscript/recherche`** : l'URL d'origine, conservée par le conteneur.
2. `/inscript/recherche?q=` : **deux** requêtes dans l'onglet Réseau, **302** puis **200** ; `Location: /inscript/modules`.
3. Avec `sendRedirect` au lieu du `forward`, le message disparaît : le navigateur envoie une **nouvelle** requête, et les attributs de la première sont perdus.
4. `getRequestURI()` désigne **la page** (`/inscript/modules`…) ; `jakarta.servlet.include.request_uri` désigne **le fragment** (`/inscript/fragments/pied`).
5. Le texte « avant le forward » **n'apparaît pas** : `forward` vide le tampon de la réponse avant d'appeler la cible. Avec `flushBuffer()` : le navigateur reçoit **seulement** « avant le forward », avec le statut 200 ; la console affiche `java.lang.IllegalStateException: Cannot forward after response has been committed`. (`sendRedirect` dans la même situation : `Cannot call sendRedirect() after the response has been committed`.)
6. Le navigateur reçoit **200, sans `X-Test`** : le statut et les en-têtes fixés par une servlet incluse sont ignorés.
7. Avant le contrôle : 200, un début de page incomplet (titre vide, pas de pied, pas de `</html>`). Après : **404**.

**Tableau comparatif.**

| | `include` | `forward` | `sendRedirect` |
|---|---|---|---|
| Qui envoie la requête suivante ? | la servlet A, dans le serveur | la servlet A, dans le serveur | le navigateur |
| Combien d'allers-retours HTTP ? | 1 | 1 | 2 |
| L'URL du navigateur change-t-elle ? | non | non | oui |
| Les attributs de requête sont-ils conservés ? | oui | oui | non (nouvelle requête) |
| Qui fixe le statut et les en-têtes ? | A ; ceux de B sont ignorés | B (ce que A a fixé reste, sauf si B le change) | A envoie 302 + `Location` ; B, dans la 2e requête, fixe les siens |
| Que devient ce qui était déjà écrit ? | conservé ; le texte de B s'insère à la suite | effacé ; si la réponse est déjà validée : `IllegalStateException` | perdu ; si la réponse est déjà validée : `IllegalStateException` |

**Questions.**

1. Parce qu'une servlet incluse **ne peut pas** modifier les en-têtes : un `setContentType` dans `EnteteServlet` serait ignoré, la réponse partirait sans `charset=UTF-8` et les accents seraient abîmés. Il doit aussi être appelé **avant** le premier `getWriter()`, ce que garantit `Page.debut`.
2. Le chemin **de la page** (de la servlet appelante), pas celui du fragment. Une servlet incluse qui veut savoir « qui elle est » doit lire les attributs `jakarta.servlet.include.servlet_path` / `request_uri`. Piège réel : une servlet qui s'inclut « elle-même » en se fiant à `getServletPath()` inclut en fait la page qui l'appelle, et part en boucle.
3. Récursion sans fin : chaque `forward` rappelle la même servlet, jusqu'à `java.lang.StackOverflowError` ; le navigateur reçoit **500**.

---

## Situation 3 — Se souvenir d'un étudiant

**Expériences.**

1. Sur `/connexion` : **aucun** `JSESSIONID` (l'en-tête appelle `getSession(false)`). Après la connexion : un `JSESSIONID`, `HttpOnly`.
2. Salma puis Hajar sans déconnexion : le `JSESSIONID` **change** (`changeSessionId()`). Le panier : **sans nettoyage, Hajar hérite du panier de Salma** (vérifié : M232 apparaît dans le panier de Hajar), car `changeSessionId()` change l'identifiant mais **garde les attributs**. Le corrigé (`ConnexionServlet.sessionPropre`) retire tous les attributs de la session avant d'y ranger le nouvel utilisateur. Autre correction acceptable : `invalidate()` puis `getSession()`. Le compteur de connectés reste à 1 : l'attribut `cne` est **remplacé** (`attributeReplaced`), ni retiré ni ajouté.
3. Deux navigateurs, deux étudiants : compteur **2**, deux paniers indépendants.
4. `JSESSIONID` supprimé, puis panier rechargé : le serveur ne reconnaît plus le navigateur. Avec `AuthFilter` (situation 4) : redirection vers `/connexion`. Avant la situation 4 : une session neuve, sans `cne` (panier vide, ou `NullPointerException` si le code ne teste pas `cne`). L'ancienne session reste en mémoire jusqu'à son expiration ; le compteur ne baisse qu'à ce moment-là.
5. Message : **« 1 inscription(s) validée(s). Refusées : M233 est complet ; M311 n'est pas un module de la filière GI »**. F5 recharge `GET /etudiant/dossier` : le message a disparu (flash) et rien n'est revalidé (Post/Redirect/Get).
6. Connexion ratée : **l'en-tête et le pied disparaissent**, sans aucun message d'erreur. La page est produite pendant un `POST`, et l'`include` garde la méthode de la requête : Tomcat appelle `doPost()` du fragment, dont l'implémentation par défaut répond 405, réponse ignorée puisqu'on est dans un `include`. Correction : `doPost` qui appelle `doGet` dans `EnteteServlet` et `PiedServlet`.
7. Avec `session-timeout` à 1 : la session de Salma expire **entre 1 et 2 minutes** après sa dernière requête (observé : environ 2 minutes). Tomcat ne cherche les sessions expirées qu'une fois par minute environ, en tâche de fond. Le compteur de Youssef passe de 2 à 1 : l'invalidation retire les attributs, donc `attributeRemoved` est appelé.

**Questions.**

1. À empêcher la **fixation de session** : un attaquant fait utiliser à la victime un identifiant de session qu'il connaît (lien, sous-domaine, poste partagé). Si l'identifiant ne change pas à la connexion, l'attaquant se retrouve connecté sous le nom de la victime.
2. Au choix : un cookie est **modifiable par le client** (il pourrait y glisser un module complet ou un code inventé) ; il est **limité en taille** (environ 4 Ko) et **renvoyé à chaque requête** ; il est lisible sur le poste ; le serveur a de toute façon besoin du panier pour valider.
3. Un `GET` doit être sans effet : un lien préchargé par le navigateur, un robot, ou une simple `<img src=".../deconnexion">` sur un autre site déconnecteraient l'étudiant à son insu. Tomcat répond **405** à `GET /inscript/deconnexion`.
4. `getSession()` crée une session pour chaque visiteur, même anonyme et même pour un robot qui ne fait que lire le catalogue : 1 500 sessions (et plus) gardées 15 minutes en mémoire, un `Set-Cookie` sur chaque première page, et des sessions anonymes comptées pour rien.
5. **Oui** : les onglets d'un même navigateur envoient le même cookie `JSESSIONID`, donc la même session. Une fenêtre privée ou un autre navigateur ont leur propre cookie.

---

## Situation 4 — Les filtres

**Expériences.**

1. `/admin/inscrits` : anonyme **403**, Salma **403**, admin **200**. `/etudiant/panier` anonyme : **302** vers `/inscript/connexion`.
2. Maintenance active : `/modules` → **503** ; `/connexion` → **200** ; `/admin/inscrits` (admin) → **200**. Console pour `/modules` : `--> GET /inscript/modules` puis `<-- 503 /inscript/modules en 0 ms`.
3. Maintenance déclarée avant Journal : **plus rien** dans la console pour `/modules`. Le 503 est envoyé avant que la requête n'atteigne `JournalFilter`. L'ordre des `filter-mapping` est l'ordre de la chaîne.
4. Sans `chain.doFilter` dans `AuthFilter` : **200, page vide**. La chaîne s'arrête sans que personne n'écrive ; Journal affiche quand même `<-- 200`.
5. `/inscript/rapport` déconnecté : la liste des inscrits à M231 s'affiche (**200**, données d'administration visibles). `AdminFilter` est mappé sur `/admin/*` avec le dispatcher par défaut, `REQUEST` : il ne s'applique pas aux `forward`. Correction : `<dispatcher>REQUEST</dispatcher>` et `<dispatcher>FORWARD</dispatcher>` dans son `filter-mapping`. Ensuite : anonyme **403**, admin **200**.
6. Les cinq messages : « Une lettre majuscule et trois chiffres (ex. M231) », « L'intitulé est obligatoire », « Filière inconnue », « Un nombre de 1 à 10 », « Un nombre positif ou nul » (en tête : « Le formulaire contient 5 erreur(s) »). M299 créé : 302 vers `/inscript/modules/M299`.

**Questions.**

1. L'ordre de plusieurs `@WebFilter` **n'est pas défini** par la spécification ; `web.xml` le fixe (ordre des `filter-mapping`) et permet de choisir les dispatchers sans toucher au Java.
2. Redirection vers `/connexion` : un **humain** non connecté, sur un site à formulaire de connexion. **401** : non authentifié auprès d'un client qui sait s'authentifier par HTTP (Basic, API REST), avec l'en-tête `WWW-Authenticate`. **403** : authentifié mais **pas autorisé** (Salma sur `/admin`).
3. Avec un `include` : **oui**, même défaut (dispatcher `INCLUDE` non couvert par défaut) ; une servlet publique qui inclurait `/admin/inscrits` en publierait le contenu. Avec un `sendRedirect` : **non**, le navigateur envoie une nouvelle requête (`REQUEST`), qui passe par les filtres.
4. Non : un filtre protège des **URL**, pas des méthodes Java. Il faut vérifier le rôle aussi dans la couche métier, au plus près de l'action (`@RolesAllowed` sur l'Enterprise Bean, séance 5 / TP 4).

---

## Situation 5 — Cycle de vie, configuration et concurrence

**Rafale (M299, 1 place, trois validations simultanées).**

| Délai | Correction | Essais 1, 2, 3 : places restantes | Inscrits |
|---|---|---|---|
| 0 ms | non | 0 (presque toujours) | 1 |
| 200 ms | non | **−2** | **3** |
| 200 ms | oui | 0 | 1 (les deux autres : « M299 est complet ») |

Au démarrage : `>>> DemarrageListener.contextInitialized : 6 modules, delai de verification 0 ms`, **puis** `>>> PanierServlet.init()`. À l'arrêt : `>>> PanierServlet.destroy()`, **puis** `>>> DemarrageListener.contextDestroyed : N inscription(s)`.

**Questions.**

1. À 0 ms, « vérifier » et « retirer » ne sont séparés que de quelques nanosecondes, et les trois requêtes n'arrivent jamais exactement au même instant (réseau, analyse HTTP) : la fenêtre est minuscule. Le défaut **existe quand même** : le jour des inscriptions, avec des centaines de requêtes et une vraie base (des millisecondes entre lecture et écriture), il se produira.
2. Le bloc `synchronized (module)`. Sur toute la méthode, une seule inscription à la fois sur tout le site : avec 200 ms de vérification, 5 inscriptions par seconde, soit environ 25 minutes pour 1 500 étudiants × 5 modules. Par module, les inscriptions à des modules différents avancent en parallèle : jusqu'à 6 × 5 = 30 par seconde. On ne verrouille que ce qui est partagé : la place de **ce** module.
3. Une seule instance de servlet sert **tous** les threads : `cneCourant` est partagé. Pendant la rafale, la validation de Salma peut lire le CNE écrit par la requête de Youssef : elle part au nom de Youssef (inscription qu'il n'a pas demandée, ou refus « Déjà inscrit(e) »), et Salma n'est jamais inscrite. Règle : aucun état de requête dans un attribut de servlet ; des variables locales.
4. Non : `synchronized` verrouille **dans une JVM**. Deux Tomcat ont chacun leur verrou et peuvent vendre la même place. C'est la **base de données** qui devra garantir la règle, dans une transaction. Au TP 3 (séance 4), c'est le champ `@Version` de l'entité `Module` (verrouillage optimiste) : de deux transactions qui modifient la même ligne, la seconde échoue (`OptimisticLockException`) et est annulée. Autres solutions acceptées : verrou sur la ligne, ou `UPDATE ... SET places = places - 1 WHERE places > 0` dont on teste le nombre de lignes modifiées.
5. Démarrage : le conteneur prévient les `ServletContextListener` **avant** d'initialiser filtres et servlets (les données doivent exister avant qu'une servlet ne s'en serve). Arrêt : servlets et filtres sont détruits **avant** `contextDestroyed`, dans l'ordre inverse. Sans `loadOnStartup`, `init()` serait appelée à la **première requête** vers `/etudiant/panier`, et cette première requête serait plus lente.

---

## Questions de synthèse (éléments attendus)

1. **Requête** (le temps d'une réponse, `forward` et `include` compris) : `titre` (pour l'en-tête), `message` (de `RechercheServlet` vers `ModulesServlet`). **Session** (un utilisateur, plusieurs requêtes) : `cne`, `role`, `panier`, `flash`. **Contexte** (toute l'application, tous les utilisateurs) : `donnees`, `maintenance`, le compteur de connectés ; `anneeUniversitaire` et `delaiVerificationMs` sont des paramètres de contexte (`web.xml`), pas des attributs. **Cookie** (sur le poste, 30 jours) : `derniereFiliere`. Le critère : qui doit voir la donnée, et combien de temps.
2. Dans ce corrigé, 53 appels `out.println("<…` dans les servlets. On veut sortir des servlets tout le HTML (mise en page, tableaux, formulaires) vers des pages JSP, et ne garder dans la servlet que la lecture des paramètres, l'appel au métier et le choix de la vue (`forward`) : c'est le MVC de la séance 3.
3. **Change** : l'implémentation de `Donnees` (des DAO JDBC et du SQL), la façon d'obtenir les données, et la protection de la dernière place (dans la base, plus dans `synchronized`). **Ne change pas** : les URL, les servlets (si elles appellent les mêmes méthodes), les filtres, la session, le panier, le cookie, les règles R1 à R3 vues de l'extérieur. C'est l'intérêt d'avoir isolé les données derrière une classe.

---


## Vérification locale supplémentaire
Test concurrent direct de Donnees, JDK 21, trois étudiants sur M299 (une place) : deux refus « M299 est complet », 1 inscrit, 0 place. Deux demandes simultanées du même étudiant sur M231 : un refus R2, 1 inscrit et 39 places. Le contrôle R2 est désormais situé dans le verrou du module. Le test HTTP Rafale reste à reproduire.
