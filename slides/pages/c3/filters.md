---
layout: cover
hideInToc: false
---

# Filters

---
layout: full
class: text-left
transition: fade
---

## Filter HTTP

```mermaid
flowchart TD
    Client --> DispatcherServlet
    DispatcherServlet --> MyController
```

<!--
Si on se place dans le cas d'une requête HTTP.

Si on reprend une version simplifiée du traitement d'une requête.

Le client passe par le DispatcherServlet pour aller sur mon contrôleur
-->

---
layout: full
class: text-left
transition: fade
---

## Filter HTTP

```mermaid
flowchart TD
    Client --> FilterA
    FilterA --> FilterB
    FilterB --> DispatcherServlet
    DispatcherServlet --> MyController
```

<!--
On va pouvoir injecter les filtres avant d'arriver au DispatcherServlet.

On peut enchainer des filtres.
-->

---
layout: full
class: text-left
routeAlias: filter
---

## Filter

````md magic-move
```kotlin
class FilterA : jakarta.servlet.Filter {

}
```
```kotlin
class FilterA : Filter {

  override fun doFilter(request: ServletRequest,
                        response: ServletResponse,
                        chain: FilterChain) {

  }
}
```
```kotlin
class FilterA : Filter {

  override fun doFilter(request: ServletRequest,
                        response: ServletResponse,
                        chain: FilterChain) {

      chain.doFilter(request, response)

  }
}
```
```kotlin
class FilterA : Filter {

   override fun doFilter(request: ServletRequest,
                        response: ServletResponse,
                        chain: FilterChain) {
      // do before on request
      chain.doFilter(request, response)
      // do after on response
  }
}
```
````

<!--
Cette interface va imposer d'implémenter cette méthode

Il y a la requête originale

Un wrapper qui contient la réponse

FilterChain qui contient la liste des filtres et permet d'appeler le suivant.

On appelle le suivant en appelant le doFilter où on donne la requête et la réponse
-->

<!--
Donc il est possible de modifier la requête avant
et modifier la réponse après.

Si on modifie la réponse avant,
les modifications peuvent être écrasées par les filtres suivants.
-->

---
layout: full
class: text-left
routeAlias: http-filter
---

## HttpFilter

```kotlin
class LoggerHttpFilter : HttpFilter() {
  private val logger = KotlinLogging.logger {}
  override fun doFilter(request: HttpServletRequest,
                        response: HttpServletResponse,
                        chain: FilterChain) {
    logger.debug { "Request: ${request.method} ${request.requestURI}" }
    chain.doFilter(request, response)
    logger.debug { "Response: ${response.status}" }
  }
}
```

<!--
Il existe des filtres plus spécialisés,
par exemple le HttpFilter,
derrière c'est un filtre classique,
mais il fait pour vous la validation et le cast en HttpServlet*
-->

---
layout: full
class: text-left
routeAlias: filter-registration
---

## Ajouter le filtre

```kotlin
@Bean
fun filterA(filter: FilterA): FilterRegistrationBean<FilterA> {
  val registrationBean = FilterRegistrationBean(filter)
  registrationBean.addUrlPatterns("/api/*")
  registrationBean.order = 1
  return registrationBean
}
```

<!--
Il faut créer un bean FilterRegistrationBean pour l'ajouter

On peut ajouter des conditions au filtre,
ici je le limite aux URL /api et je lui mets un ordre.

L'ordre n'est pas strict, il sera après les 0, avant les 2.
Mais sans priorité particulière sur les autres 1.
-->
