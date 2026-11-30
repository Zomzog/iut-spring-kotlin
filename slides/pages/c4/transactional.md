---
layout: full
class: text-left
---

## personnalisation de @Transactional

<div v-click>

**transactionManager**: Le nom du bean de transactionManager

Requis quand il y en a au moins deux (ex: Kafka + Datasource)

</div>

<div v-click>

**rollbackFor** et **noRollbackFor**:
Spécifie les exceptions qui ne doivent ou non entraîner de rollback.

</div>

<div v-click>

**timeout** : Définit un délai d'attente pour la transaction.
Le rollback est effectué si la transaction a dépassé ce délai,
mais ne stoppe pas l'exécution en cours.

</div>

<div v-click>

**propagation** : Définit le comportement de la transaction vis à vis d'un appel à une autre méthode annotée

- REQUIRED (par défaut) : Utilise la transaction existante ou en crée une nouvelle si aucune n'existe
- NESTED : Crée une sous-transaction (savepoint)

</div>

<div v-click>

**isolation** : Isolation de la transaction des autres transactions (pas des sous transactions)

- DEFAULT: Utilise le niveau d'isolation par défaut de la base de données
- READ_UNCOMMITTED: Permet de lire les données non validées (dirty read)
- READ_COMMITTED: Permet de lire uniquement les données validées

</div>

---
layout: full
class: text-left
---

Exemple de personnalisation :

```java
@Transactional(transactionManager = "transactionManager",
               timeout = 30,
               propagation = Propagation.REQUIRED,
               isolation = Isolation.DEFAULT)
fun updateData() {
    // Logic to update data
}
```

---
layout: full
class: text-left
---

## Transaction chain

````md magic-move
```kotlin
class KafkaService {
  @Transactional("kafkaTransaction")
  fun publish() = {
    TODO()
  }
}
```
```kotlin
class KafkaService {
  @Transactional("kafkaTransaction")
  fun publish() = {
    TODO()
  }
}

class AnotherService(val db: DBService, val kafka: KafkaService) {
}
```
```kotlin
class KafkaService {
  @Transactional("kafkaTransaction")
  fun publish() = {
    TODO()
  }
}

class AnotherService(val db: DBService, val kafka: KafkaService) {
  @Transactional("dbTransaction")
  fun saveAndPublish() {
  }
}
```
```kotlin
class KafkaService {
  @Transactional("kafkaTransaction")
  fun publish() = {
    TODO()
  }
}

class AnotherService(val db: DBService, val kafka: KafkaService) {
  @Transactional("dbTransaction")
  fun saveAndPublish() {
    db.save()
    kafka.publish()
    doSomething()
  }
}
```
```kotlin
class KafkaService {
  @Transactional("kafkaTransaction")
  fun publish() = {
    TODO() // <-- kafkaTransaction dans une dbTransaction
  }
}

class AnotherService(val db: DBService, val kafka: KafkaService) {
  @Transactional("dbTransaction")
  fun saveAndPublish() {
    db.save()
    kafka.publish()
    doSomething()
  }
}
```
```kotlin
class KafkaService {
  @Transactional("kafkaTransaction")
  fun publish() = {
    TODO() // <-- kafkaTransaction dans une dbTransaction
  }
}

class AnotherService(val db: DBService, val kafka: KafkaService) {
  @Transactional("dbTransaction")
  fun saveAndPublish() {
    db.save()
    kafka.publish()
    doSomething() // <-- une erreur ici ne rollback pas kafka, c'est trop tard
  }
}
```
````

<div v-click.at="5">

On peut encapsuler les transactions

Une erreur dans une sous-transaction rollback la parent.

Une erreur dans la parent ne rollback pas une sous transaction

</div>
