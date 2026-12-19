# TP 3 — Réponses de Zayneb Alla, N° 4

### Q1 — Que fait la portée provided ?
L'API Jakarta EE 11 sert à compiler et les implémentations sont fournies par GlassFish. Sans provided, le WAR contiendrait les API redondantes, avec des risques de conflits de chargement de classes.

### Q2 — Qui crée ModuleDaoJpa ?
CDI gère une instance contextuelle @ApplicationScoped pour l'application et fournit une référence proxy. Elle est généralement initialisée lors de sa première utilisation. Au TP2, DemarrageListener créait et rangeait le DAO dans ServletContext au démarrage.

### Q3 — Journal SQL de l'inscription de Salma au semestre 3
Extrait du journal GlassFish du 19/12/2026, 21:04:24 (préfixes de journal abrégés) :

```sql
UPDATE module SET PLACES = ?, VERSION = ? WHERE ((CODE = ?) AND (VERSION = ?))
bind => [38, 2, M231, 1]
INSERT INTO inscription (date_inscription, etudiant_id, module_code) VALUES (?, ?, ?)
bind => [2026-12-19, 1, M231]
UPDATE module SET PLACES = ?, VERSION = ? WHERE ((CODE = ?) AND (VERSION = ?))
bind => [33, 2, M232, 1]
```

L'identité D130000101 et les paramètres GI,3 précèdent ces lignes. Les INSERT et UPDATE peuvent être transmis avant commit. Avec rollback=true, le refus sur M233 doit annuler l'ensemble de la transaction, même après des flush intermédiaires du fournisseur JPA. La comparaison finale des lignes dans phpMyAdmin n'est pas conservée.

### Q4 — Que se passe-t-il avec rollback=false, puis sans ApplicationException ?
Avec rollback=false, un refus métier ne force pas l'annulation et les écritures antérieures peuvent être validées si la transaction n'a pas déjà été marquée rollback-only. Sans l'annotation, l'exception non contrôlée devient une exception système EJB ; le conteneur annule et le client reçoit une EJBException. Le résultat final en base pour chacune de ces expériences n'est pas attesté. L'annotation rollback=true est restaurée dans le code livré.

### Q5 — Résultat de la rafale avec et sans @Version
Journal GlassFish, 19/12/2026 :

| Expérience | Requêtes SQL et refus enregistrés | État final SQL directement attesté |
|---|---|---|
| Avec @Version, 21:40:43 | 3 UPDATE conditionnés sur VERSION, trois demandes pour M299, un INSERT, deux OptimisticLockException ; trois réponses HTTP 302 de validation | Nombre de lignes après commit non conservé ; résultat attendu 1 inscrit et 0 place |
| Sans @Version, 21:48:48 | 3 UPDATE fixant places à 0 sans condition de version ; 3 INSERT pour les étudiants 1, 3 et 4 ; trois réponses HTTP 302 | Nombre de lignes après commit non conservé ; écritures indiquant le risque de 3 inscrits pour une seule place |

```sql
-- Avec @Version
UPDATE module SET PLACES = ?, VERSION = ? WHERE ((CODE = ?) AND (VERSION = ?))
bind => [0, 2, M299, 1]
-- Sans @Version
UPDATE module SET PLACES = ? WHERE (CODE = ?)
bind => [0, M299]
```

La version rend l'UPDATE dépendant de la valeur lue initialement. Une transaction concurrente qui a modifié cette valeur oblige les perdantes à annuler leur travail. Sans version, les trois transactions peuvent écraser la même valeur. Le champ @Version est restauré et les délais artificiels ont été retirés.

### Q6 — Quelles protections tiennent avec deux serveurs ?
synchronized est limité à une JVM. UPDATE conditionnel et @Version s'appuient sur les lignes de la base partagée et protègent aussi lorsque plusieurs serveurs y accèdent.

### Q7 — Comment la transaction garantit-elle l'inscription et la place ?
L'INSERT de l'inscription et l'UPDATE des places font partie de la même transaction. Le commit valide l'ensemble ; un rollback annule les deux écritures.
