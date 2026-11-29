---
layout: cover
hideInToc: false
---

# Jointures JPA

---
layout: full
class: text-left
---

## Direction

<div class="grid grid-cols-2 gap-6">
<div>

Unidirectionnelle : on ne peut aller que de A vers B

```mermaid
flowchart LR
    User --> Contact
```

```kotlin
class User(
    val contact: Contact,
)
class Contact(
    val phoneNumber: String,
)

user.contact // ok
contact.user // n'existe pas
```

</div>
<div v-click>

Bidirectionnelle : on peut aller de A vers B et de B vers A

```mermaid
flowchart LR
    User <--> Contact
```

```kotlin {6,10}
class User(
    val contact: Contact,
)
class Contact(
    val phoneNumber: String,
    var user: User?,
)

user.contact // ok
contact.user // ok
```

</div>
</div>

---
layout: full
class: text-left
---

## Jointures

```json
{
  "id": 1,
  "name": "Discord",
  "contact": {
    "phone_number": "0601020304",
    "email": "discord@example.com"
  }
}
```

<div class="grid">

<div v-click.hide="2" class="col-start-1 row-start-1">
<div v-click="1">

Une jointure donne une seule table à plat :

| user_id | user_name | contact_phone_number | contact_email |
| --- | --- | --- | --- |
| 1 | Discord | 0601020304 | <discord@example.com> |

</div>
</div>

<div v-click="2" class="col-start-1 row-start-1">

On sépare en deux tables, reliées par `user_id` :

<div class="grid grid-cols-2 gap-6">
<div>

users

| user_id | user_name |
| --- | --- |
| <span v-mark.circle.red="3">1</span> | Discord |

</div>
<div>

contact

| user_id | phone_number | email |
| --- | --- | --- |
| <span v-mark.circle.red="3">1</span> | 0601020304 | <discord@example.com> |

</div>
</div>

</div>

</div>

<!--
Le JSON est hiérarchique : un user contient son contact

La base, elle, ne connaît que des tables plates. La jointure relie deux tables par une clé

Une table users, une table contact : user_id dans contact est la clé étrangère vers users
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
---

::title::

## Jointures - @OneToOne

::left::

users

| id  | name         | <span v-click="4"><b>contact_id</b></span> |
| -- | -- | -- |
| 1 | Discord      | <span v-click="4"><span v-mark.circle.red="5">101</span></span> |
| 2 | Rainbow Dash | <span v-click="4"><span v-mark.box.green="6">102</span></span> |
| 3 | Pinkie Pie   | <span v-click="4"><span v-mark.circle.blue="7">103</span></span> |

<div v-click="2">

contact

| id | phone_number | <span class="invisible"><b>user_id</b> 🤢</span> |
| -- | -- | -- |
| <span v-mark.circle.red="5">101</span> | 0601020304 | <span class="invisible">1</span> |
| <span v-mark.box.green="6">102</span> | 0602030405 | <span class="invisible">2</span> |
| <span v-mark.circle.blue="7">103</span> | 0603040506 | <span class="invisible">3</span> |

</div>

::right::

<div v-click="1">

````md magic-move {at:3}
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToOne
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToOne
    @JoinColumn(name = "contact_id")
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
````

</div>

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
Étapes 1 et 2 : deux entités, deux tables, chacune avec son id

Étape 3 : on modélise l'objet naturellement, un user contient son ContactEntity. Ça ne suffit pas en base : il faut dire comment relier les deux

Étape 4 : la colonne contact_id dans users porte la relation en base

Étapes 5 à 7 : chaque contact_id pointe vers l'id de la ligne contact correspondante

@OneToOne : la relation est de 1 vers 1, un user a un seul contact et un contact appartient à un seul user. Sans lui, Hibernate ne reconnaît pas contact comme une relation vers une autre entité

@JoinColumn : donne le nom de la colonne de clé étrangère (contact_id) et dit qu'elle est dans la table users. C'est lui qui fait le lien en base
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
transition: fade
routeAlias: one-to-one-bi
---

::title::

## Jointures - @OneToOne bi-directionnel

::left::

users

| id  | name         | <b>contact_id</b> |
| -- | -- | -- |
| 1 | Discord      | <span v-mark.circle.red="false">101</span> |
| 2 | Rainbow Dash | <span v-mark.box.green="false">102</span> |
| 3 | Pinkie Pie   | <span v-mark.circle.blue="false">103</span> |

contact

| id | phone_number | <span v-click="[2, 3]"><b>user_id</b> 🤢</span> |
| -- | -- | -- |
| <span v-mark.circle.red="false">101</span> | 0601020304 | <span v-click="[2, 3]">1</span> |
| <span v-mark.box.green="false">102</span> | 0602030405 | <span v-click="[2, 3]">2</span> |
| <span v-mark.circle.blue="false">103</span> | 0603040506 | <span v-click="[2, 3]">3</span> |

::right::

````md magic-move
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToOne
    @JoinColumn(name = "contact_id")
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToOne
    @JoinColumn(name = "contact_id")
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
    @OneToOne
    @JoinColumn(name = "user_id")
    var user: UserEntity? = null,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToOne
    @JoinColumn(name = "contact_id")
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
    @OneToOne
    @JoinColumn(name = "user_id")
    var user: UserEntity? = null,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToOne
    @JoinColumn(name = "contact_id")
    val contact: ContactEntity,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
    @OneToOne(mappedBy = "contact")
    var user: UserEntity? = null,
)
```
````

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
On repart de la fin du slide précédent : mêmes tables, même code

Réflexe naïf : un @JoinColumn de l'autre côté aussi. Ce sont deux relations unidirectionnelles : deux clés étrangères, users.contact_id et contact.user_id. La même info est stockée deux fois, et rien n'empêche qu'elles se contredisent

mappedBy : ContactEntity relit la clé de UserEntity (le champ contact) au lieu d'avoir la sienne. La colonne user_id disparaît, il ne reste qu'une clé

Le côté propriétaire est users : c'est le seul qu'Hibernate enregistre. Affecter seulement contact.user ne change rien en base, il faut renseigner user.contact

Le var et le nullable permettent de créer le contact avant de lui rattacher son user

Alternative : rester en unidirectionnel et retrouver le user avec userRepository.findByContact(contact)
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
---

::title::

## Jointures - @OneToMany

::left::

users

| id  | name         |
| --- | ------------ |
| <span v-mark.circle.red="6">1</span> | Discord      |
| 2   | Rainbow Dash |
| <span v-mark.circle.blue="7">3</span> | Pinkie Pie   |

<div v-click="2">

contact

| id | phone_number | <span v-click="5"><b>user_id</b></span> |
| -- | -- | -- |
| 101 | 0601020304 | <span v-click="5"><span v-mark.circle.red="6">1</span></span> |
| 102 | 0602030405 | <span v-click="5"><span v-mark.circle.red="6">1</span></span> |
| 103 | 0603040506 | <span v-click="5"><span v-mark.circle.blue="7">3</span></span> |

</div>

::right::

<div v-click="1">

````md magic-move {at:3}
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToMany
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToMany
    @JoinColumn(name = "user_id") // la FK est sur contact
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
````

</div>

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
Étapes 1 et 2 : deux entités, deux tables, chacune avec son id

Étape 3 : on modélise l'objet naturellement, un user contient la liste de ses contacts. MutableList : on doit pouvoir ajouter ou retirer un contact

Étape 4 : la clé ne peut pas être dans users, une case ne contient qu'un id. Elle va côté many : user_id dans contact, et elle se répète

Étapes 5 et 6 : le user 1 a deux contacts, le user 3 un seul, le user 2 aucun

@OneToMany : la relation est de 1 vers plusieurs, un user a plusieurs contacts et un contact appartient à un seul user. Sans lui, Hibernate ne reconnaît pas la liste comme une relation vers une autre entité

@JoinColumn : nomme la colonne de clé étrangère. Piège : posé sur UserEntity, il désigne une colonne de la table contact. Sans lui, Hibernate passe par une table de jointure
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
transition: fade
routeAlias: one-to-many-bi
---

::title::

## Jointures - @OneToMany bi-directionnel

::left::

users

| id  | name         |
| --- | ------------ |
| <span v-mark.circle.red="false">1</span> | Discord      |
| 2   | Rainbow Dash |
| <span v-mark.circle.blue="false">3</span> | Pinkie Pie   |

contact

| id | phone_number | <b>user_id</b> |
| -- | -- | -- |
| 101 | 0601020304 | <span v-mark.circle.red="false">1</span> |
| 102 | 0602030405 | <span v-mark.circle.red="false">1</span> |
| 103 | 0603040506 | <span v-mark.circle.blue="false">3</span> |

::right::

````md magic-move
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToMany
    @JoinColumn(name = "user_id") // la FK est sur contact
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToMany(mappedBy = "user")
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
    @ManyToOne
    @JoinColumn(name = "user_id")
    val user: UserEntity,
)
```
````

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
On repart de la fin du slide précédent : mêmes tables, même code

Le @JoinColumn passe de l'autre côté : le côté many porte la clé, c'est lui le propriétaire, avec @ManyToOne

Le côté OneToMany passe en mappedBy : il relit la clé portée par le champ user de ContactEntity

Les tables ne bougent pas : c'est la même colonne user_id

Comme pour le OneToOne, seul le propriétaire est enregistré : ajouter un contact à user.contacts sans renseigner contact.user n'écrit pas la relation en base
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
transition: fade
routeAlias: many-to-one
---

::title::

## Jointures - @ManyToOne

::left::

users

| id  | name         |
| --- | ------------ |
| <span v-mark.circle.red="false">1</span> | Discord      |
| 2   | Rainbow Dash |
| <span v-mark.circle.blue="false">3</span> | Pinkie Pie   |

contact

| id | phone_number | <b>user_id</b> |
| -- | -- | -- |
| 101 | 0601020304 | <span v-mark.circle.red="false">1</span> |
| 102 | 0602030405 | <span v-mark.circle.red="false">1</span> |
| 103 | 0603040506 | <span v-mark.circle.blue="false">3</span> |

::right::

````md magic-move
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @OneToMany(mappedBy = "user")
    val contacts: MutableList<ContactEntity> = mutableListOf(),
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
    @ManyToOne
    @JoinColumn(name = "user_id")
    val user: UserEntity,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

@Entity
@Table(name = "contact")
class ContactEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val phoneNumber: String,
    @ManyToOne
    @JoinColumn(name = "user_id")
    val user: UserEntity,
)
```
````

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
On repart du bi-directionnel, et on enlève la liste côté user

Il reste un ManyToOne unidirectionnel : le contact connaît son user, le user ne connaît plus ses contacts

Les tables ne bougent pas : la clé user_id était déjà portée par contact

C'est le mapping le plus simple : un seul côté, celui qui porte la clé. Pour retrouver les contacts d'un user, une requête suffit : contactRepository.findByUser(user)
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
---

::title::

## Jointures - @ManyToMany

::left::

users

| id  | name         |
| --- | ------------ |
| <span v-mark.circle.red="6">1</span> | Discord      |
| <span v-mark.box.green="7">2</span> | Rainbow Dash |
| <span v-mark.circle.blue="8">3</span> | Pinkie Pie   |

<div v-click="2">

groups

| id | name |
| -- | -- |
| <span v-mark.circle.red="6"><span v-mark.box.green="{ at: 7, padding: 8 }">101</span></span> | Admin |
| <span v-mark.circle.red="6">102</span> | Dev |
| <span v-mark.circle.blue="8">103</span> | Support |

</div>

::right::

<div v-click="1">

````md magic-move {at:3}
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @ManyToMany
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @ManyToMany
    @JoinTable(
        name = "user_group",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "group_id")],
    )
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
````

</div>

<div v-click="5">

user_group

| user_id | group_id |
| -- | -- |
| <span v-mark.circle.red="6">1</span> | <span v-mark.circle.red="6">101</span> |
| <span v-mark.circle.red="6">1</span> | <span v-mark.circle.red="6">102</span> |
| <span v-mark.box.green="7">2</span> | <span v-mark.box.green="7">101</span> |
| <span v-mark.circle.blue="8">3</span> | <span v-mark.circle.blue="8">103</span> |

</div>

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
Étapes 1 et 2 : deux entités, deux tables, chacune avec son id

Étape 3 : on modélise l'objet naturellement, un user contient la liste de ses groupes. MutableList : on doit pouvoir ajouter ou retirer un groupe

Étape 4 : ni users ni groups ne peut porter la clé, il y a « plusieurs » des deux côtés. Il faut une troisième table, la table de jointure user_group, avec une ligne par couple user / groupe

Étapes 5 à 7 : le user 1 est dans Admin et Dev, le user 2 dans Admin, le user 3 dans Support

@ManyToMany : la relation est de plusieurs vers plusieurs, un user est dans plusieurs groupes et un groupe contient plusieurs users. Sans lui, Hibernate ne reconnaît pas la liste comme une relation vers une autre entité

@JoinTable : décrit la table de jointure. joinColumns est la colonne vers l'entité qui porte l'annotation (user_id), inverseJoinColumns celle vers l'autre entité (group_id). Sans lui, Hibernate crée quand même une table de jointure, avec un nom par défaut
-->

---
layout: TwoColumnsTitle
class: text-left
glowSeed: 1144
transition: fade
routeAlias: many-to-many-bi
---

::title::

## Jointures - @ManyToMany bi-directionnel

::left::

users

| id  | name         |
| --- | ------------ |
| <span v-mark.circle.red="false">1</span> | Discord      |
| <span v-mark.box.green="false">2</span> | Rainbow Dash |
| <span v-mark.circle.blue="false">3</span> | Pinkie Pie   |

groups

| id | name |
| -- | -- |
| <span v-mark.circle.red="false"><span v-mark.box.green="{ at: false, padding: 8 }">101</span></span> | Admin |
| <span v-mark.circle.red="false">102</span> | Dev |
| <span v-mark.circle.blue="false">103</span> | Support |

::right::

````md magic-move
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @ManyToMany
    @JoinTable(
        name = "user_group",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "group_id")],
    )
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
)
```
```kotlin
@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @ManyToMany
    @JoinTable(
        name = "user_group",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "group_id")],
    )
    val groups: MutableList<GroupEntity> = mutableListOf(),
)

@Entity
@Table(name = "groups")
class GroupEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,
    val name: String,
    @ManyToMany(mappedBy = "groups")
    val users: MutableList<UserEntity> = mutableListOf(),
)
```
````

user_group

| user_id | group_id |
| -- | -- |
| <span v-mark.circle.red="false">1</span> | <span v-mark.circle.red="false">101</span> |
| <span v-mark.circle.red="false">1</span> | <span v-mark.circle.red="false">102</span> |
| <span v-mark.box.green="false">2</span> | <span v-mark.box.green="false">101</span> |
| <span v-mark.circle.blue="false">3</span> | <span v-mark.circle.blue="false">103</span> |

<style>
td, th { padding-top: 0.25rem; padding-bottom: 0.25rem; }
</style>

<!--
On repart de la fin du slide précédent : mêmes tables, même code

Le côté qui porte le @JoinTable, UserEntity, est le propriétaire. GroupEntity passe en mappedBy : il relit la table de jointure décrite par le champ groups de UserEntity

Les tables ne bougent pas : c'est la même table user_group

Comme pour les autres, seul le propriétaire est enregistré : ajouter un user à group.users sans l'ajouter à user.groups n'écrit pas la relation en base
-->

---
layout: full
class: text-left
---

## TL;DR : les annotations de relation

- `@JoinColumn` : nomme la colonne de clé étrangère, dans la table de cette entité (côté propriétaire), sauf sur un `@OneToMany` où elle est dans la table du côté many
- `@JoinTable` : une table intermédiaire porte les clés étrangères (ex. `@ManyToMany`)
- `mappedBy` : côté inverse, désigne le champ propriétaire ; aucune colonne n'est ajoutée ici

<br/>

```kotlin
@JoinColumn(name = "user_id", referencedColumnName = "id")
```

name : nom de la colonne de clé étrangère

referencedColumnName : la colonne de l'autre entité utilisée pour la jointure, son id par défaut

<!--
Résumé de ce qu'on vient de voir avec le OneToOne, le OneToMany, le ManyToOne et le ManyToMany
-->

---
layout: full
class: text-left
---

## Cascades

La cascade propage une opération sur une entité à ses enfants : enregistrer ou supprimer A peut enregistrer ou supprimer le B qu'il contient.

<br/>

| `CascadeType` | Se propage sur |
| --- | --- |
| `PERSIST` | `save()` d'une nouvelle entité (id null) |
| `MERGE` | `save()` d'une entité existante (id renseigné) |
| `REMOVE` | `delete()` |
| `ALL` | tous les types |

<br/>

`REFRESH` et `DETACH` existent, inclus dans `ALL`.

<br/>

<div v-click>

`ALL` inclut `REMOVE` : à garder pour les enfants qui appartiennent au parent.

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
Un contact appartient à son user : ALL convient

Un groupe est partagé : avec ALL, supprimer un user tente de supprimer ses groupes, et la base refuse dès qu'un autre user y est lié. D'où PERSIST sur le Many-To-Many

Avec PERSIST seul sur contacts, save() d'un user existant n'enregistre pas ses nouveaux contacts : il insère une ligne vide, sans numéro ni user, et sans erreur
-->

---
layout: TwoColumnsTitle
class: text-left
routeAlias: orphan-removal
---

::title::

## orphanRemoval

::left::

```kotlin
@OneToMany(mappedBy = "user", orphanRemoval = true)
val contacts: MutableList<ContactEntity> = mutableListOf(),
```

```kotlin
user.contacts.removeIf { it.id == contactId }
```

Retirer un contact de la liste le supprime de la base.

::right::

<div v-click class="db-tables">

| Sur `contacts` | retirer de la liste | supprimer le user |
| --- | --- | --- |
| rien | rien | erreur FK |
| `cascade = [REMOVE]` | rien | supprimés |
| `orphanRemoval = true` | supprimé | supprimés |

</div>

<!--
orphanRemoval : un contact retiré de la liste est supprimé de la base

REMOVE ne réagit qu'à la suppression du user : un contact retiré de la liste reste en base

Sans rien, on ne peut pas supprimer un user qui a des contacts : la clé étrangère l'en empêche
-->

---
layout: full
class: text-left
---

## Test Jpa

Spring propose des tests de "Layer".

Ces tests ne lancent qu'une partie de l'application.

Pour JPA, il faut remplacer @SpringBootTest par @DataJpaTest.

---
layout: full
class: text-left
---

## Test Jpa

```kotlin{1|3-4|all}
@DataJpaTest
class DemoRepositoryTest {
    @Autowired
    private lateinit var jpaRepository: DemoRepository

    @Test
    fun `find one existing`() {
       // GIVEN
        jpaRepository.save(DemoEntity(randomUUID(), "name"))
        // WHEN
        val result = jpaRepository.findAllByName("name")
        // THEN
        assertThat(result).hasSize(1)
    }
}
```
