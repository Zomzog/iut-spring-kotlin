---
layout: cover
hideInToc: false
---

# Rest Client

---
layout: full
class: text-left
---

## Les clients HTTP de Spring

<div v-click>

### RestClient (2023, Spring 6.1)

Client **synchrone**, API fluide

C'est le client recommandé pour du code bloquant

</div>

<div v-click>

### WebClient (2017, Spring 5.0)

Client **réactif**, pour du code non bloquant

De 2017 à 2023, Spring le recommandait aussi pour le synchrone, avec `.block()`

</div>

<!--
Ce sont des abstractions qui simplifient l'utilisation,
un peu comme JPA simplifie l'utilisation de JDBC.

Sous le capot, ils s'appuient sur un vrai client HTTP :
celui du JDK (HttpClient, Java 11), Reactor Netty, Apache HttpClient...

RestTemplate (2009) n'est pas au programme :
déprécié dans la doc de Spring 7.0, @Deprecated en 7.1, supprimé en 8.0.
Vous le croiserez en legacy, il a la même logique que RestClient.

De Spring 5.0 à 6.1, la doc de RestTemplate disait
"en mode maintenance, utilisez WebClient" : d'où les .block() partout
dans le code existant.
-->

---
layout: full
class: text-left
---

## RestClient

```kotlin
implementation("org.springframework.boot:spring-boot-starter-restclient")
```

<!--
Depuis Spring Boot 4, chaque client a son starter :
spring-boot-starter-restclient et spring-boot-starter-webclient.
-->

---
layout: full
class: text-left
routeAlias: rest-client-calls
---

## RestClient : création et appels

<div :class="{ duplicated: [20, 23, 26].includes($clicks) }">

````md magic-move
```kotlin
RestClient.create()
```
```kotlin {2}
RestClient.create()
  .get()
```
```kotlin {3}
RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies")
```
```kotlin {4}
RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies")
  .retrieve()
```
```kotlin {5}
RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies")
  .retrieve()
  .requiredBody()
```
```kotlin {1}
val ponies = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies")
  .retrieve()
  .requiredBody()
```
```kotlin {1}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies")
  .retrieve()
  .requiredBody()
```
```kotlin {3}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .retrieve()
  .requiredBody()
```
```kotlin {4}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()
```
```kotlin {all}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()
```
```kotlin {8}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

RestClient.create()
```
```kotlin {9}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

RestClient.create()
  .put()
```
```kotlin {10}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
```
```kotlin {11}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .body(pony)
```
```kotlin {12}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .body(pony)
  .retrieve()
```
```kotlin {13}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .body(pony)
  .retrieve()
  .requiredBody()
```
```kotlin {8,11}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

val updated = RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .body(pony)
  .retrieve()
  .requiredBody()
```
```kotlin {8,11}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

val updated: PonyDto = RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .body(pony)
  .retrieve()
  .requiredBody()
```
```kotlin {11}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

val updated: PonyDto = RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .header("X-API-KEY", "s3cr3t")
  .body(pony)
  .retrieve()
  .requiredBody()
```
```kotlin {all}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

val updated: PonyDto = RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .header("X-API-KEY", "s3cr3t")
  .body(pony)
  .retrieve()
  .requiredBody()
```
```kotlin {1,8}
val ponies: List<PonyDto> = RestClient.create()
  .get()
  .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
  .header("X-API-KEY", "s3cr3t")
  .retrieve()
  .requiredBody()

val updated: PonyDto = RestClient.create()
  .put()
  .uri("http://localhost:8080/api/v1/ponies/{id}", id)
  .header("X-API-KEY", "s3cr3t")
  .body(pony)
  .retrieve()
  .requiredBody()
```
```kotlin {1-2,5}
@Bean
fun ponyClient(): RestClient = RestClient.create()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
    .header("X-API-KEY", "s3cr3t")
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("http://localhost:8080/api/v1/ponies/{id}", id)
    .header("X-API-KEY", "s3cr3t")
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {all}
@Bean
fun ponyClient(): RestClient = RestClient.create()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
    .header("X-API-KEY", "s3cr3t")
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("http://localhost:8080/api/v1/ponies/{id}", id)
    .header("X-API-KEY", "s3cr3t")
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {7,13}
@Bean
fun ponyClient(): RestClient = RestClient.create()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("http://localhost:8080/api/v1/ponies") { it.queryParam("name", name).build() }
    .header("X-API-KEY", "s3cr3t")
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("http://localhost:8080/api/v1/ponies/{id}", id)
    .header("X-API-KEY", "s3cr3t")
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {2-4,9,15}
@Bean
fun ponyClient(): RestClient = RestClient.builder()
  .baseUrl("http://localhost:8080")
  .build()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("/api/v1/ponies") { it.queryParam("name", name).build() }
    .header("X-API-KEY", "s3cr3t")
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("/api/v1/ponies/{id}", id)
    .header("X-API-KEY", "s3cr3t")
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {all}
@Bean
fun ponyClient(): RestClient = RestClient.builder()
  .baseUrl("http://localhost:8080")
  .build()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("/api/v1/ponies") { it.queryParam("name", name).build() }
    .header("X-API-KEY", "s3cr3t")
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("/api/v1/ponies/{id}", id)
    .header("X-API-KEY", "s3cr3t")
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {10,16}
@Bean
fun ponyClient(): RestClient = RestClient.builder()
  .baseUrl("http://localhost:8080")
  .build()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("/api/v1/ponies") { it.queryParam("name", name).build() }
    .header("X-API-KEY", "s3cr3t")
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("/api/v1/ponies/{id}", id)
    .header("X-API-KEY", "s3cr3t")
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {4}
@Bean
fun ponyClient(): RestClient = RestClient.builder()
  .baseUrl("http://localhost:8080")
  .defaultHeader("X-API-KEY", "s3cr3t")
  .build()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("/api/v1/ponies") { it.queryParam("name", name).build() }
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("/api/v1/ponies/{id}", id)
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
```kotlin {2|all}
@Bean
fun ponyClient(builder: RestClient.Builder): RestClient = builder
  .baseUrl("http://localhost:8080")
  .defaultHeader("X-API-KEY", "s3cr3t")
  .build()

@Service
class PonyApi(private val client: RestClient) {
  fun findByName(name: String): List<PonyDto> = client.get()
    .uri("/api/v1/ponies") { it.queryParam("name", name).build() }
    .retrieve()
    .requiredBody()

  fun update(id: Long, pony: PonyDto): PonyDto = client.put()
    .uri("/api/v1/ponies/{id}", id)
    .body(pony)
    .retrieve()
    .requiredBody()
}
```
````

</div>

<style>
.duplicated :deep(.slidev-code-highlighted) {
  color: #dc2626 !important;
  font-weight: 700;
}
</style>

<!--
GET :
create() : un client sans configuration. get() puis uri() : la méthode HTTP et l'URL.
retrieve() : on veut le corps de la réponse ; rien ne part tant qu'on n'appelle pas body().
requiredBody() sans type ne compile pas : Kotlin ne sait pas quoi désérialiser.
On prend le retour dans une val (ne compile toujours pas), puis on type la val :
requiredBody() est une extension réifiée, le type est déduit de la val. (Équivalent : requiredBody<List<PonyDto>>().)
requiredBody() renvoie un type non nullable et lève une NoSuchElementException si la réponse n'a pas de corps.
body() renvoie un type nullable (null si pas de corps).
Ensuite le query param, via l'UriBuilder : ?name=..., encodé pour nous. Puis la clé d'API en header.

PUT :
Même squelette, avec le path param dès l'URI : {id} dans le template, la valeur en paramètre, encodée pour nous.
body(pony) avant retrieve() = le corps de la requête (reste en surbrillance quand on type la val), requiredBody() après = celui de la réponse.
toEntity<T>() à la place de requiredBody() donne aussi le statut et les headers.

Bean :
RestClient.create() est répété (en rouge) : on en fait un seul client.
RestClient est immuable et thread-safe : on le crée une fois, c'est un bon candidat pour un bean
(le @Bean est dans une classe @Configuration). requiredBody() prend le type de retour de la fonction.
L'URL de base est répétée (en rouge), puis mise en commun avec baseUrl.
Le header est répété (en rouge), puis mis en commun avec defaultHeader. En vrai, la clé vient d'une propriété.
Enfin on injecte le builder de Spring Boot au lieu de RestClient.builder().
-->

---
layout: full
class: text-left
routeAlias: rest-client-builder
---

## RestClient : le builder préconfiguré

```kotlin
fun ponyClient(builder: RestClient.Builder): RestClient = builder
```

<v-clicks>

Spring Boot fournit un `RestClient.Builder` **préconfiguré** :

- les convertisseurs JSON de l'application (même Jackson que les contrôleurs)
- l'observabilité : métriques et traces de chaque appel
- les timeouts des propriétés `spring.http.clients.*`

C'est un bean `prototype` : chaque injection reçoit un nouveau builder

</v-clicks>

<!--
Avec RestClient.builder() ou RestClient.create(), on perd tout ce que Spring Boot a configuré.

Prototype : si deux beans modifient le builder injecté,
ils ne se marchent pas dessus.
-->

---
layout: cover
---

# Gestion d'erreur

---
layout: TwoColumnsTitle
class: text-left
routeAlias: rest-client-errors
---

::title::

## Par défaut, `retrieve()` lève une exception

::left::

```mermaid {scale: 0.7}
classDiagram
  direction TB
  RestClientException <|-- RestClientResponseException
  RestClientException <|-- ResourceAccessException
  RestClientResponseException <|-- HttpClientErrorException
  RestClientResponseException <|-- HttpServerErrorException
  HttpClientErrorException <|-- NotFound
  HttpServerErrorException <|-- ServiceUnavailable
```

::right::

<v-clicks>

**4xx** : `HttpClientErrorException`

Une sous-classe par statut : `NotFound`, `BadRequest`...

**5xx** : `HttpServerErrorException`

**Réseau** (connexion refusée, timeout) : `ResourceAccessException`

Toutes sont des `RuntimeException`

</v-clicks>

<!--
Le diagramme est simplifié : HttpStatusCodeException est entre
RestClientResponseException et HttpClientErrorException / HttpServerErrorException.

ResourceAccessException : pas de réponse HTTP du tout.
On ne sait pas si le serveur a traité la requête.
-->

---
layout: full
class: text-left
---

## Gestion d'erreur : try / catch

```kotlin {all|6-7}
fun findOrNull(id: Long): PonyDto? = try {
  client.get()
    .uri("/api/v1/ponies/{id}", id)
    .retrieve()
    .body<PonyDto>()
} catch (e: HttpClientErrorException.NotFound) {
  null
}
```

<v-click>

Un 404 n'est pas forcément une erreur : ici, c'est "pas de poney"

</v-click>

---
layout: full
class: text-left
---

## Gestion d'erreur : ProblemDetail

Le serveur du cours 2 renvoie un `ProblemDetail` (RFC 9457)

```json
{ "status": 404, "title": "Not Found", "detail": "Pony 42 not found" }
```

<v-click>

```kotlin {7-8}
fun findById(id: Long): PonyDto? = try {
  client.get()
    .uri("/api/v1/ponies/{id}", id)
    .retrieve()
    .body<PonyDto>()
} catch (e: HttpClientErrorException) {
  val problem = e.getResponseBodyAs(ProblemDetail::class.java)
  throw PonyApiException(problem?.detail)
}
```

</v-click>

<!--
getResponseBodyAs utilise les convertisseurs du client :
le corps de l'erreur est désérialisé comme un corps normal.
-->

---
layout: full
class: text-left
routeAlias: rest-client-on-status
---

## Gestion d'erreur : onStatus

````md magic-move
```kotlin
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .body<PonyDto>()
```
```kotlin {4}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .onStatus({ it.isError }) { _, res -> throw PonyApiException("${res.statusCode}") }
  .body<PonyDto>()
```
```kotlin {5|4-5}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .onStatus({ it.isError }) { _, res -> throw PonyApiException("${res.statusCode}") }
  .onStatus({ it.value() == 404 }) { req, _ -> throw NotFoundException(req.uri) }
  .body<PonyDto>()
```
```kotlin {4-5}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .onStatus({ it.value() == 404 }) { req, _ -> throw NotFoundException(req.uri) }
  .onStatus({ it.isError }) { _, res -> throw PonyApiException("${res.statusCode}") }
  .body<PonyDto>()
```
````

<div v-click="[3, 4]">

Le premier `onStatus` qui correspond gagne : ici, un 404 donne une `PonyApiException`

</div>

<div v-click="4">

Du plus précis au plus général, comme les `catch`

</div>

<!--
onStatus transforme une réponse HTTP en exception métier :
le reste de l'application ne voit plus d'exception HTTP.
-->

---
layout: full
class: text-left
---

## Gestion d'erreur : pour tout le client

```kotlin {all|4-6}
@Bean
fun ponyClient(builder: RestClient.Builder): RestClient = builder
  .baseUrl("http://localhost:8080")
  .defaultStatusHandler({ it.value() == 404 }) { req, _ ->
    throw NotFoundException(req.uri)
  }
  .build()
```

<v-click>

S'applique à tous les appels du client

Les `onStatus` d'un appel passent avant

</v-click>

---
layout: cover
---

# Timeout et retry

---
layout: full
class: text-left
routeAlias: rest-client-timeout
---

## RestClient : timeout

````md magic-move
```kotlin
val factory = JdkClientHttpRequestFactory().apply {
  setReadTimeout(Duration.ofSeconds(2))
}
val client = RestClient.builder()
  .baseUrl("http://localhost:8080")
  .requestFactory(factory)
  .build()
```
```kotlin
val httpClient = HttpClient.newBuilder()
  .connectTimeout(Duration.ofSeconds(1))
  .build()
val factory = JdkClientHttpRequestFactory(httpClient).apply {
  setReadTimeout(Duration.ofSeconds(2))
}
val client = RestClient.builder()
  .baseUrl("http://localhost:8080")
  .requestFactory(factory)
  .build()
```
```yaml
# Pour le builder préconfiguré par Spring Boot
spring:
  http:
    clients:
      connect-timeout: 1s
      read-timeout: 2s
```
````

<v-click at="1">

Le timeout se règle sur le client HTTP sous-jacent (la *request factory*)

Dépassé : `ResourceAccessException`

</v-click>

<!--
Connect timeout : temps pour ouvrir la connexion.
Read timeout : temps d'attente de la réponse.

Sans timeout, un serveur qui ne répond pas bloque le thread indéfiniment.
-->

---
layout: full
class: text-left
---

## RestClient : timeout par client

Pas de timeout par requête : un autre timeout = un autre client

```kotlin
val slowClient = client.mutate()
  .requestFactory(JdkClientHttpRequestFactory().apply {
    setReadTimeout(Duration.ofSeconds(10))
  })
  .build()
```

<!--
mutate() repart de la configuration du client : URL, headers, gestion d'erreur.
-->

---
layout: full
class: text-left
routeAlias: rest-client-retry
---

## RestClient : retry

```kotlin {all|2-8|3|4-5|6|10}
val retryTemplate = RetryTemplate(
  RetryPolicy.builder()
    .maxRetries(3)
    .delay(Duration.ofMillis(100))
    .multiplier(2.0)
    .includes(HttpServerErrorException::class.java, ResourceAccessException::class.java)
    .build()
)

val pony = retryTemplate.invoke<PonyDto?> {
  client.get().uri("/api/v1/ponies/{id}", id).retrieve().body<PonyDto>()
}
```

<v-click>

Dans Spring Framework 7 (`spring-core`), le retry est **autour** du client, pas dedans

</v-click>

<!--
Delay : 100 ms, puis 200, puis 400 (multiplier).

includes : on ne rejoue que les 5xx et les erreurs réseau.
Rejouer un 400 ne sert à rien : la requête est fausse.

invoke rend la dernière exception quand les essais sont épuisés.

Version déclarative : @Retryable sur une méthode, avec @EnableResilientMethods.

RetryPolicy a aussi un timeout() global, mais il est vérifié entre deux tentatives :
il ne coupe pas un appel en cours.
-->

---
layout: full
class: text-left
---

## TL;DR RestClient

### Appels

`get()` / `put()`... puis `retrieve()`, puis `requiredBody<T>()` (non nullable), `body<T>()` (nullable) ou `toEntity<T>()`

Injecter le `RestClient.Builder` de Spring Boot : JSON, observabilité, timeouts

### Erreurs

4xx / 5xx / réseau : `HttpClientErrorException` / `HttpServerErrorException` / `ResourceAccessException`

`onStatus` : le premier qui correspond gagne

`defaultStatusHandler` : pour tout le client

### Timeout et retry

Timeout sur la request factory, par client

Retry autour du client avec `RetryTemplate`

---
layout: full
class: text-left
routeAlias: http-interface
routeAlias: http-interface-bean
---

## Http Interface

```kotlin
interface PonyService {
  @GetExchange("/api/v1/ponies/{id}")
  fun findById(@PathVariable id: Long): PonyDto?
}
```

<v-click>

## Interface -> Bean

```kotlin
@Bean
fun ponyService(client: RestClient): PonyService {
  val adapter = RestClientAdapter.create(client)
  val factory = HttpServiceProxyFactory.builderFor(adapter).build()
  return factory.createClient<PonyService>()
}
```

</v-click>

<!--
Spring génère l'implémentation, comme pour les repositories Spring Data.

Les erreurs sont celles du RestClient en dessous :
HttpClientErrorException.NotFound, onStatus, defaultStatusHandler...
-->

---
layout: full
class: text-left
---

## Http Interface

````md magic-move
```kotlin
interface MyService {
  @GetExchange("/hello")
  fun queryParam(@RequestParam name: String): Something
}
```
```kotlin
interface MyService {
  @GetExchange("/hello")
  fun queryParam(@RequestParam name: String): Something

  @GetExchange("/hello/{name}")
  fun path(@PathVariable name: String): Something
}
```
```kotlin
interface MyService {
  @GetExchange("/hello")
  fun queryParam(@RequestParam name: String): Something

  @GetExchange("/hello/{name}")
  fun path(@PathVariable name: String): Something

  @PostExchange("/hello")
  fun body(@RequestBody name: String): Something
}
```
```kotlin
interface MyService {
  @GetExchange("/hello")
  fun queryParam(@RequestParam name: String): Something

  @GetExchange("/hello/{name}")
  fun path(@PathVariable name: String): Something

  @PostExchange("/hello")
  fun body(@RequestBody name: String): Something

  @GetExchange("/hello")
  fun header(@RequestHeader name: String): Something
}
```
````

---
layout: full
class: text-left
routeAlias: import-http-services
---

## Http Interface : @ImportHttpServices

```kotlin
@Configuration
@ImportHttpServices(group = "ponies", types = [PonyService::class])
class HttpServicesConfig
```

<v-click>

```yaml
spring:
  http:
    serviceclient:
      ponies:
        base-url: http://localhost:8080
```

</v-click>

<v-click>

Plus de code : Spring crée le client et le bean à partir des propriétés du groupe

</v-click>

<!--
Spring Framework 7 / Spring Boot 4.

Un groupe = un client partagé par plusieurs interfaces (même URL, mêmes timeouts).
-->

---
layout: cover
---

# WebClient

---
layout: full
class: text-left
---

## WebClient

```kotlin
implementation("org.springframework.boot:spring-boot-starter-webclient")
```

<!--
spring-boot-starter-webflux, c'est le serveur réactif.
Pour le client seul : spring-boot-starter-webclient (Spring Boot 4).
-->

---
layout: full
class: text-left
---

## WebFlux ?

**non-reactive:**

<img src="/sync.png" alt="reactive" class="full-w"/>

<br/>

<div v-click>

**reactive:**

<img src="/async.png" alt="reactive" class="full-w"/>

</div>

<div v-click>

reactive != parallèle

</div>

<!--
Dessin Req -> BDD -> ApiExterne -> Response
1 thread vs reactive

RestTemplate ne répondait pas aux besoins de la stack réactive.

Spring a donc dû refaire un client,
et au passage en a profité pour moderniser l'API.
-->

---
layout: full
class: text-left
routeAlias: web-client-create
---

## WebClient : création

```kotlin
@Configuration
class WebClientConfig {
  @Bean
  fun ponyWebClient(builder: WebClient.Builder): WebClient = builder
    .baseUrl("http://localhost:8080")
    .build()
}
```

Même principe que RestClient : un `WebClient.Builder` préconfiguré par Spring Boot

---
layout: full
class: text-left
routeAlias: web-client-call
---

## WebClient : appel

````md magic-move
```kotlin
val pony: Mono<PonyDto> = client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
```
```kotlin
val pony: PonyDto? = client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .block() // on sort du réactif : le thread attend
```
```kotlin
val created: PonyDto? = client.post()
  .uri("/api/v1/ponies")
  .bodyValue(pony) // l'objet à envoyer, converti en JSON
  .retrieve()
  .bodyToMono<PonyDto>()
  .block()
```
````

<v-click at="1">

Dans une application Spring MVC, `.block()` est l'usage classique

</v-click>

<v-click at="2">

Pour envoyer un objet déjà construit : `bodyValue(...)`

</v-click>

<!--
Un Mono ne fait rien tant que personne ne s'abonne.
block() s'abonne et attend le résultat.

C'est ce que vous verrez dans la plupart des projets écrits entre 2017 et 2023.
-->

---
layout: full
class: text-left
routeAlias: web-client-errors
---

## WebClient : erreurs

```kotlin {all|4-5}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .onStatus({ it.value() == 404 }) { Mono.error(NotFoundException(it.request().uri)) }
  .onStatus({ it.isError }) { res -> Mono.error(PonyApiException("${res.statusCode()}")) }
  .bodyToMono<PonyDto>()
  .block()
```

<v-click>

Même règle que RestClient : le premier `onStatus` qui correspond gagne

Par défaut : `WebClientResponseException` (`NotFound`, `ServiceUnavailable`...)

</v-click>

<!--
Différence avec RestClient : on ne lève pas l'exception, on renvoie un Mono.error.
-->

---
layout: full
class: text-left
routeAlias: web-client-resilience
---

## WebClient : timeout et retry

````md magic-move
```kotlin
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .block()
```
```kotlin {5}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .timeout(Duration.ofMillis(500))
  .block()
```
```kotlin {6-9}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .timeout(Duration.ofMillis(500))
  .retryWhen(
    Retry.backoff(3, Duration.ofMillis(100))
      .filter { it is WebClientResponseException && it.statusCode.is5xxServerError }
  )
  .block()
```
```kotlin {8}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .timeout(Duration.ofMillis(500))
  .retryWhen(
    Retry.backoff(3, Duration.ofMillis(100))
      .filter { it is TimeoutException || (it is WebClientResponseException && it.statusCode.is5xxServerError) }
  )
  .block()
```
```kotlin {9}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .timeout(Duration.ofMillis(500))
  .retryWhen(
    Retry.backoff(3, Duration.ofMillis(100))
      .filter { it is TimeoutException || (it is WebClientResponseException && it.statusCode.is5xxServerError) }
      .onRetryExhaustedThrow { _, signal -> signal.failure() }
  )
  .block()
```
```kotlin {5,11}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .retrieve()
  .bodyToMono<PonyDto>()
  .timeout(Duration.ofMillis(500)) // par tentative
  .retryWhen(
    Retry.backoff(3, Duration.ofMillis(100))
      .filter { it is TimeoutException || (it is WebClientResponseException && it.statusCode.is5xxServerError) }
      .onRetryExhaustedThrow { _, signal -> signal.failure() }
  )
  .timeout(Duration.ofSeconds(2)) // budget total, retries compris
  .block()
```
````

<!--
Étape 1 : timeout. Dépassé : TimeoutException.

Étape 2 : retry avec backoff exponentiel (100 ms, 200, 400 + jitter),
uniquement sur les 5xx. Un 404 n'est pas rejoué.

Étape 3 : on rejoue aussi les timeouts.

Étape 4 : sans onRetryExhaustedThrow, on reçoit une RetryExhaustedException
("Retries exhausted: 3/3") à la place de l'erreur d'origine.

Étape 5 : le même opérateur change de sens selon sa place.

timeout et retryWhen sont des opérateurs de Reactor, pas de WebClient :
ils marchent sur n'importe quel Mono.
-->

---
layout: full
class: text-left
---

## La place du timeout

| | Avant `retryWhen` | Après `retryWhen` |
|---|---|---|
| S'applique à | chaque tentative | tout l'appel, retries compris |

Dans les deux cas, l'appel en cours est coupé

<v-click>

Avec RestClient, `RetryPolicy.timeout()` est vérifié **entre** deux tentatives

Budget de 300 ms, tentative de 1 s : l'appel dure plus d'1 s

Avec WebClient, un budget de 600 ms coupe l'appel en cours à 600 ms

</v-click>

<!--
Mesuré dans les tests du dossier code (RestClientSlidesTest, WebClientSlidesTest).
-->

---
layout: full
class: text-left
---

## WebClient : timeout par requête

```kotlin {3}
client.get()
  .uri("/api/v1/ponies/{id}", id)
  .httpRequest { it.getNativeRequest<HttpClientRequest>().responseTimeout(Duration.ofSeconds(2)) }
  .retrieve()
  .bodyToMono<PonyDto>()
  .block()
```

<v-click>

Le timeout réseau de Reactor Netty, pour cette requête seulement

Dépassé : `WebClientRequestException`

</v-click>

<!--
Avec RestClient, il faudrait un autre client.
-->

---
layout: full
class: text-left
---

## `.block()` : attention

<v-clicks>

Sur un thread de Reactor, `.block()` lève une `IllegalStateException`

`block()/blockFirst()/blockLast() are blocking, which is not supported in thread parallel-1`

Utilisable dans une application Spring MVC, pas dans une application WebFlux

`.block()` enveloppe les exceptions vérifiées : une `TimeoutException` arrive en `cause`

</v-clicks>

<!--
Au cours 4 (réactif), on enlève le block() : coroutines et awaitBody().
-->

---
layout: full
class: text-left
---

## TL;DR WebClient

### Appels

Client réactif : `bodyToMono<T>()` renvoie un `Mono`

`.block()` pour l'utiliser dans une application synchrone

### Erreurs

Comme RestClient : `onStatus`, le premier qui correspond gagne

### Timeout et retry

`.timeout()` et `.retryWhen()` se composent dans la chaîne

Avant `retryWhen` : par tentative. Après : budget total

Timeout par requête avec `httpRequest`
