---
layout: cover
hideInToc: false
---

# Injection Reminder

<!--
On a un bean quand ? 

Comment Spring l'utilise ?
-->

---
layout: TwoColumnsTitle
class: text-left
---

::title::

## Bean et arbre de dépendances

::left::

```kotlin {all|1,4|5-6|7-8|11-12|14|18-19|24|all}
@ConfigurationProperties(prefix = "my")
data class MyProperties(val enabled: Boolean)

@EnableConfigurationProperties(MyProperties::class)
@Configuration
class MyConfig {
  @Bean
  fun something(prop: MyProperties) = Something(prop)
}

@Service
class ServiceA(
  val something: Something,
  @Value("\${app.name}") val appName: String,
  val db: MyJpa,
)

@Component
class ServiceB {
    @Autowired
    lateinit var something: Something
}

interface MyJpa : JpaRepository<MyEntity, Long>
```

::right::

**List of beans**

<ul>
  <li v-click.at="1">MyProperties</li>
  <li v-click.at="2">MyConfig</li>
  <li v-click.at="3">Something</li>
  <li v-click.at="4">ServiceA</li>
  <li v-click.at="5">appName</li>
  <li v-click.at="6">ServiceB</li>
  <li v-click.at="7">MyJpa</li>
</ul>

<div v-click.at="8" v-motion-slide-right class="text-sm">

```mermaid
graph TD
MyProperties --> Something
MyConfig --> Something
Something --> ServiceA
Something --> ServiceB
MyJpa --> ServiceA
appName --> ServiceA
```

</div>

---
layout: TwoColumnsTitle
class: text-left
---

::title::

## Scan des packages

::left::

<style>
.ide { background:#1e1e2e; color:#cdd6f4; font-family:'JetBrains Mono', monospace; font-size:0.85rem; border-radius:0.5rem; padding:0.75rem 1rem; line-height:1.9; width:100%; }
.ide-row { position:relative; white-space:nowrap; }
.ide-hl { position:absolute; left:-0.3em; right:-0.3em; top:0.1em; bottom:0.1em; border-radius:0.25rem; pointer-events:none; }
.ide-hl.yellow { background:rgba(250,204,21,0.35); }
.ide-hl.green { background:rgba(74,222,128,0.35); }
.ide-file { color:#a6adc8; }
.ic { display:inline-block; width:1em; height:1em; vertical-align:-0.15em; margin-right:0.35em; background-size:contain; background-repeat:no-repeat; }
.ic-pkg { background-image:url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Cpath d='M8 1.5 14 4.75v6.5L8 14.5 2 11.25v-6.5Z' fill='%234A90D9'/%3E%3Cpath d='M2 4.75 8 8l6-3.25M8 8v6.5' stroke='%23ffffff' stroke-width='1' fill='none'/%3E%3C/svg%3E"); }
.ic-kt { background-image:url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16'%3E%3Crect width='16' height='16' rx='3' fill='%237F52FF'/%3E%3Ctext x='8' y='12.5' font-size='12' font-family='sans-serif' font-weight='bold' fill='%23ffffff' text-anchor='middle'%3EK%3C/text%3E%3C/svg%3E"); }
</style>

<div class="ide">
<div class="ide-row" style="padding-left:0em">▾ <span class="ic ic-pkg"></span>bzh</div>
<div class="ide-row" style="padding-left:1.2em">▾ <span class="ic ic-pkg"></span>zomzog</div>
<div class="ide-row" style="padding-left:2.4em">▾ <span class="ic ic-pkg"></span>iut</div>
<div class="ide-row" style="padding-left:3.6em">▾ <span class="ic ic-pkg"></span>amphi<span v-click.at="1" class="ide-hl yellow"></span></div>
<div class="ide-row ide-file" style="padding-left:4.8em"><span class="ic ic-kt"></span>AmphiApplication.kt<span v-click.at="1" class="ide-hl yellow"></span></div>
<div class="ide-row ide-file" style="padding-left:4.8em"><span class="ic ic-kt"></span><span v-mark.circle.red="2">TdConfig.kt</span><span v-click.at="1" class="ide-hl yellow"></span></div>
<div class="ide-row" style="padding-left:4.8em">▸ <span class="ic ic-pkg"></span>controller<span v-click.at="1" class="ide-hl yellow"></span></div>
<div class="ide-row" style="padding-left:4.8em">▸ <span class="ic ic-pkg"></span>repository<span v-click.at="1" class="ide-hl yellow"></span></div>
<div class="ide-row" style="padding-left:4.8em">▸ <span class="ic ic-pkg"></span>service<span v-click.at="1" class="ide-hl yellow"></span></div>
<div class="ide-row" style="padding-left:3.6em">▾ <span class="ic ic-pkg"></span>td</div>
<div class="ide-row" style="padding-left:4.8em">▸ <span class="ic ic-pkg"></span>exo1<span v-click.at="3" class="ide-hl green"></span></div>
<div class="ide-row" style="padding-left:4.8em">▸ <span class="ic ic-pkg"></span>exo10<span v-click.at="3" class="ide-hl green"></span></div>
</div>

::right::

<div v-click.at="1">

```kotlin
package bzh.zomzog.iut.amphi

@SpringBootApplication
class AmphiApplication
```

</div>

<div v-click.at="2">

```kotlin
package bzh.zomzog.iut.amphi

@Configuration
@ComponentScan("bzh.zomzog.iut.td")
class TdConfig
```

</div>

<!--
Spring ne scanne que le package de la classe annotée et ses sous-packages. amphi est scanné grâce à @SpringBootApplication. td est un frère d'amphi : il n'est pas scanné. Pour le scanner, on met une classe @Configuration dans amphi (elle est scannée) avec un @ComponentScan vers td
-->

---
layout: full
class: text-left
---

# TL;DR

## Injection constructeur >  Autowired

- Plus simple à tester
- Moins d'introspection

## ConfigurationProperties > @Value

- Plus simple à valider
- Plus simple à documenter (automatique avec spring-configuration-processor)

## @SpringBootApplication = scan + auto-configuration

- Scanne le package de la classe et ses sous-packages
- `@ComponentScan(basePackages = [...])` pour sortir de ce package
