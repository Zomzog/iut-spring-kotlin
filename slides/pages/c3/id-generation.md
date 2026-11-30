---
layout: cover
hideInToc: false
---

# Identifiants JPA

---
layout: full
class: text-left
---

## Générer l'id

<div class="grid grid-cols-2 gap-4">
<div>

````md magic-move
```kotlin
class UserEntity(
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
class UserEntity(
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

userRepository.save(UserEntity(null, "Discord"))
```
````

</div>
<div v-click="7">

````md magic-move {at:7}
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

userRepository.save(UserEntity(null, "Discord"))
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    // pas de @GeneratedValue
    val id: UUID,
    val name: String,
)

userRepository.save(UserEntity(UUID.randomUUID(), "Discord"))
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    // pas de @GeneratedValue
    val id: UUID = UUID.randomUUID(),
    val name: String,
)

userRepository.save(UserEntity(name = "Discord"))
```
````

</div>
</div>

<style>
:not(pre) > code {
  background: rgba(255, 255, 255, 0.12);
  color: inherit;
  padding: 0 0.3em;
  border-radius: 0.25em;
  font-size: 0.85em;
}
</style>

<!--
Pas à pas : on part d'un simple objet, puis on ajoute @Entity (la classe est une entité), @Table (le nom de la table), @Id (la clé primaire)

Ensuite @GeneratedValue : c'est lui qui dit qui fabrique l'id

IDENTITY : la colonne est auto-incrémentée par la base, l'id est lu après l'INSERT

Sans strategy, Hibernate choisit lui-même, souvent une séquence

UUID à la main : pas de @GeneratedValue, c'est le code qui fixe l'id

Étape 1 : le constructeur demande l'id, l'appelant doit le fournir

Étape 2 : on met UUID.randomUUID() en valeur par défaut, l'appelant n'a plus rien à donner. Utile quand on doit connaître l'id avant l'enregistrement
-->

---
layout: full
class: text-left
---

## Générer l'id : pour / contre

<div class="grid grid-cols-2 gap-6 text-left">
<div class="rounded-lg border border-white/20 bg-white/5 p-4">

<div class="text-lg font-bold mb-3"><code>Long</code> + <code>@GeneratedValue</code></div>

<div class="text-green-400 font-semibold">✅ Pour</div>

- unicité garantie par la base
- rien à générer dans le code

<div class="text-red-400 font-semibold mt-3">❌ Contre</div>

- lié à LA base
- id prévisible (1, 2, 3…)
- `id` nullable dans l'entity

</div>
<div v-click="1" class="rounded-lg border border-white/20 bg-white/5 p-4">

<div class="text-lg font-bold mb-3"><code>UUID</code> à la main</div>

<div class="text-green-400 font-semibold">✅ Pour</div>

- indépendant de la base
- `id` non nullable
- stable en cas de retry

<div class="text-red-400 font-semibold mt-3">❌ Contre</div>

- unicité probabiliste, pas garantie
- plus lourd en index (16 octets contre 8)

</div>
</div>

<div class="text-sm opacity-70 mt-4">

Ce ne sont pas les seules façons de générer un id : une séquence de base de données (`GenerationType.SEQUENCE`) ou un UUID généré par la base (`DEFAULT gen_random_uuid()` sous PostgreSQL) existent aussi.

</div>

<style>
:not(pre) > code {
  background: rgba(255, 255, 255, 0.12);
  color: inherit;
  padding: 0 0.3em;
  border-radius: 0.25em;
  font-size: 0.85em;
}
</style>

<!--
Retry : avec IDENTITY, la base attribue un nouvel id à chaque INSERT. Avec un UUID, l'id reste le même tant qu'on réutilise le même objet ; un nouvel objet = un nouvel UUID

La suite du cours utilise Long + IDENTITY
-->
