---
layout: cover
hideInToc: false
---

# Transactions

---
layout: full
class: text-left
---

## Transaction SQL

```sql
BEGIN;
UPDATE accounts SET balance = balance - 100.00
    WHERE name = 'Alice';
UPDATE accounts SET balance = balance + 100.00
    WHERE name = 'Bob';
COMMIT;
```

<div v-click>

````md magic-move {at: 2}
```kotlin
fun update() {
  myDb.updateBalance("Alice", -100.00)
  myDb.updateBalance("Bob", 100.00)
}
```
```kotlin
fun update() {
  val tId = myDb.startDbTransaction()
  myDb.updateBalance(tId, "Alice", -100.00)
  myDb.updateBalance(tId, "Bob", 100.00)
}
```
```kotlin
fun update() {
  val tId = myDb.startDbTransaction()
  myDb.updateBalance(tId, "Alice", -100.00)
  myDb.updateBalance(tId, "Bob", 100.00)
  myDb.commitTransaction(tId)
}
```
```kotlin
fun update() {
  val tId = myDb.startDbTransaction()
  try {
    myDb.updateBalance(tId, "Alice", -100.00)
    myDb.updateBalance(tId, "Bob", 100.00)
    myDb.commitTransaction(tId)
  } catch (e: Exception) {
    myDb.rollbackTransaction(tId)
  }
}
```
```kotlin
fun update() {
  val tId = myDb.startDbTransaction()
  try {
    myDb.updateBalance(tId, "Alice", -100.00)
    myDb.updateBalance(tId, "Bob", 100.00)
    myDb.commitTransaction(tId)
  } catch (e: Exception) {
    myDb.rollbackTransaction(tId)
  }
}
```
```kotlin
@Transactional
fun update() {
  myDb.updateBalance("Alice", -100.00)
  myDb.updateBalance("Bob", 100.00)
}
```
````

</div>

<div v-click.at="5">

## @Transactional

L'annotation `@Transactional` de Spring Boot permet de gérer les transactions de manière déclarative.
Elle permet de garantir le rollback en cas d'erreur dans les opérations qui impliquent plusieurs étapes.

</div>

---
layout: TwoColumnsTitle
class: text-left
---

::title::

## DataSourceTransactionManager

::left::

````md magic-move
```kotlin
@Transactional
fun update() {
  myDb.updateBalance("Alice", -100.00)
  myDb.updateBalance("Bob", 100.00)
}
```
```kotlin
@Transactional(transactionManager = "transactionManager")
fun update() {
  myDb.updateBalance("Alice", -100.00)
  myDb.updateBalance("Bob", 100.00)
}
```
````

<div v-click.at="1">

Le transactionManager est un bean créé par la dépendance Spring Data JPA

</div>

<div v-click.at="4">

⚠️ **RuntimeException**

```kotlin
catch (e: RuntimeException)
```

Par défaut, Spring effectue un rollback sur les exceptions non vérifiées (unchecked exceptions) comme `RuntimeException` ou `Error`.

</div>

::right::

<div v-click.at="2">

pseudo code équivalent

```kotlin
fun transactionalUpdate() {
  val transaction = transactionManager.getTransaction()
  try {
      update()
      transactionManager.commit(transaction)
  } catch (e: RuntimeException) {
      transactionManager.rollback(transaction)
  }
}
```

</div>

---
layout: full
class: text-left
---

## @Modifying

**Sans** `@Modifying`

```kotlin
@Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
fun addBalance(id: Long, amount: Long): Int
```

<div v-click>

`InvalidDataAccessApiUsageException` : la requête est exécutée comme un `SELECT`

</div>

<div v-click>

**Avec** `@Modifying`

```kotlin
@Modifying
@Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
fun addBalance(id: Long, amount: Long): Int
```

La requête est exécutée comme un `UPDATE` et renvoie le nombre de lignes modifiées

</div>

---
layout: full
class: text-left
---

## Écrire en base

Toute modification de la base doit être dans une transaction.

**Sans** `@Transactional`

```kotlin
fun credit() = accountRepository.addBalance(1, 10)
```

`InvalidDataAccessApiUsageException` : pas de transaction active

<div v-click>

**Avec** `@Transactional`

```kotlin
@Transactional
fun credit() = accountRepository.addBalance(1, 10)
```

L'écriture est exécutée dans la transaction

</div>
<div v-click>

Exception : `save()` ouvre sa propre transaction, car `SimpleJpaRepository` est annoté `@Transactional`.

</div>

---
layout: full
class: text-left
---

## Hibernate - FetchType

Hibernate propose deux FetchType

<div v-click>

- **FetchType.EAGER** : Récupère les données directement

```kotlin
data class User (
  @OneToMany(mappedBy = "user",
      fetch = FetchType.EAGER,
      orphanRemoval = true)
  var wishes: MutableList<Product> = mutableListOf(),
)

jpaRepo.findOne().wishes // une seule requête, findOne a tout chargé directement
```

</div>

<div v-click>

- **FetchType.LAZY** : Récupère les données à l'accès

```kotlin
data class User (
  @OneToMany(mappedBy = "user",
      fetch = FetchType.LAZY,
      orphanRemoval = true)
  var wishes: MutableList<Product> = mutableListOf(),
)

jpaRepo.findOne().wishes // deux requêtes, findOne puis une seconde pour wishes
```

</div>

---
layout: full
class: text-left
---

## Hibernate & Transaction

```kotlin
data class User (
  @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
  var wishes: MutableList<Product> = mutableListOf(),
)
```

````md magic-move
```kotlin
class MyRepo(jpa: UserJpa) {
  @Transactional
  fun findUser() = jpa.findOne()
}

class MyService(myRepo: MyRepo) {
  fun do() {
    val u = myRepo.findUser()
    u.wishes()
  }
}
```
```kotlin
class MyRepo(jpa: UserJpa) {
  fun findUser() = jpa.findOne()
}

class MyService(myRepo: MyRepo) {
  @Transactional
  fun do() {
    val u = myRepo.findUser()
    u.wishes()
  }
}
```
````

<div v-click.hide="1">

  Failure: failed to lazily initialize a collection of role: Users.wishes: could not initialize proxy - no Session

Il y a une exception car la session Hibernate (EntityManager) est fermée,
donc hibernate ne peut plus relancer des requêtes pour récupérer les données.

(Uniquement si `open-in-view=false` ou hors requête HTTP : test, `@Scheduled`...)

</div>

---
layout: full
class: text-left
---

## TL;DR Transaction

### @Transactional

Permet de gérer les transactions de manière déclarative et de garantir le rollback en cas d'erreur.

Spring garantit le rollback par défaut pour les exceptions non vérifiées.
Utilisez `rollbackFor` pour les exceptions vérifiées.

### Spring JPA Open Session In View

Par défaut, Spring garde une session Hibernate (EntityManager) ouverte pendant toute la requête HTTP.
Ce n'est **pas** une transaction : le lazy loading hors `@Transactional` s'exécute en auto-commit.

Désactivable avec `spring.jpa.open-in-view=false` (recommandé : Spring affiche un warning au démarrage s'il n'est pas configuré explicitement).

---
layout: full
class: text-left
---

## TL;DR FetchType

### FetchType.EAGER

Utile quand on est sûr de toujours avoir besoin des données associées.

Peut entraîner des surcharges inutiles si les données associées sont volumineuses ou rarement utilisées.

La session peut être fermée après la récupération initiale.

### FetchType.LAZY

Utile pour optimiser les performances en ne chargeant les données associées que lorsque nécessaire.

Peut entraîner des exceptions si la session est fermée avant l'accès aux données associées.
