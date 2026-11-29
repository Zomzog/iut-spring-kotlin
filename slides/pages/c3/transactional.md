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
layout: TwoColumnsTitle
class: text-left
---

::title::

## @Modifying

::left::

Sans `@Modifying`

```kotlin
interface AccountRepository : JpaRepository<Account, Long> {
  @Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
  fun addBalance(@Param("id") id: Long, @Param("amount") amount: Long): Int
}
```

<div v-click>

Spring exécute la requête comme un `SELECT` : `InvalidDataAccessApiUsageException`

</div>

::right::

Avec `@Modifying`

```kotlin
interface AccountRepository : JpaRepository<Account, Long> {
  @Modifying
  @Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
  fun addBalance(@Param("id") id: Long, @Param("amount") amount: Long): Int
}
```

<div v-click>

La requête est exécutée comme un `UPDATE` et renvoie le nombre de lignes modifiées

</div>

---
layout: TwoColumnsTitle
class: text-left
---

::title::

## @Modifying : transaction

::left::

Sans `@Transactional`

```kotlin
fun credit() {
  accounts.addBalance(1, 10)
}
```

<div v-click>

`InvalidDataAccessApiUsageException` : pas de transaction active

</div>

::right::

Avec `@Transactional`

```kotlin
@Transactional
fun credit() {
  accounts.addBalance(1, 10)
}
```

<div v-click>

La requête est exécutée dans la transaction

</div>

---
layout: TwoColumnsTitle
class: text-left
---

::title::

## @Modifying : persistence context

::left::

Sans `clearAutomatically`

```kotlin
val account = accounts.findById(1).get() // balance = 100
accounts.addBalance(1, 10)               // UPDATE en base : 110
account.balance                          // 100 : entité périmée
```

::right::

Avec `clearAutomatically = true`

```kotlin
val account = accounts.findById(1).get() // balance = 100
accounts.addBalanceAndClear(1, 10)       // UPDATE en base : 110, contexte vidé
accounts.findById(1).get().balance       // 110 : rechargé depuis la base
```

<div v-click>

Le persistence context est vidé après la requête : les entités sont relues depuis la base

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

  Failure: failed to lazily initialize a collection of role: Users.wishes: could not initialize proxy - no Session

Il y a une exception car la transaction est finie,
donc hibernate ne peut plus relancer des requêtes pour récupérer les données.

---
layout: full
class: text-left
---

## Hibernate & Transaction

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

---
layout: full
class: text-left
---

## TL;DR Transaction

### @Transactional

Permet de gérer les transactions de manière déclarative et de garantir le rollback en cas d'erreur.

Spring garantit le rollback par défaut pour les exceptions non vérifiées.
Utilisez `rollbackFor` pour les exceptions vérifiées.

### Spring jpa transaction

Par défaut,
Spring ouvre une transaction à chaque requête HTTP s'il y a la dépendance JPA

Ça peut-être désactivé avec la propriété `spring.jpa.open-in-view=false`

---
layout: full
class: text-left
---

## TL;DR FetchType

### FetchType.EAGER

Utile quand on est sûr de toujours avoir besoin des données associées.

Peut entraîner des surcharges inutiles si les données associées sont volumineuses ou rarement utilisées.

La transaction peut être coupée après la récupération initiale.

### FetchType.LAZY

Utile pour optimiser les performances en ne chargeant les données associées que lorsque nécessaire.

Peut entraîner des exceptions si la transaction est fermée avant l'accès aux données associées.
