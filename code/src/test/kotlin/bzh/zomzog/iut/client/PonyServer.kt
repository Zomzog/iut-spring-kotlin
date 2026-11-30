package bzh.zomzog.iut.client

import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.net.URI
import java.util.concurrent.atomic.AtomicInteger

/**
 * Le serveur appelé par les clients des slides : un vrai Tomcat, pour avoir de vrais timeouts
 * et de vraies erreurs réseau.
 */
@RestController
class PonyServer {

    /** Nombre d'appels reçus par /flaky, remis à zéro par chaque test. */
    val flakyCalls = AtomicInteger()

    /** Nombre d'échecs (503) de /flaky avant de répondre 200. */
    @Volatile
    var flakyFailures = 2

    /** Les clés d'API reçues, remises à zéro par chaque test. */
    val apiKeys = java.util.concurrent.CopyOnWriteArrayList<String?>()

    @GetMapping("/api/v1/ponies")
    fun findByName(@RequestParam name: String, @RequestHeader("X-API-KEY", required = false) apiKey: String?): List<PonyDto> {
        apiKeys += apiKey
        return listOf(PonyDto(1, "Rainbow Dash"), PonyDto(3, "Rarity")).filter { it.name.contains(name, ignoreCase = true) }
    }

    @GetMapping("/api/v1/ponies/{id}")
    fun findById(@PathVariable id: Long): ResponseEntity<Any> =
        if (id == 1L) ResponseEntity.ok(PonyDto(1, "Rainbow Dash"))
        else ResponseEntity.of(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Pony $id not found")).build()

    @PostMapping("/api/v1/ponies")
    fun create(@RequestBody pony: PonyDto, @RequestHeader("X-API-KEY", required = false) apiKey: String?): ResponseEntity<PonyDto> {
        apiKeys += apiKey
        return ResponseEntity.created(URI("/api/v1/ponies/2")).body(pony.copy(id = 2))
    }

    @PutMapping("/api/v1/ponies/{id}")
    fun update(
        @PathVariable id: Long,
        @RequestBody pony: PonyDto,
        @RequestHeader("X-API-KEY", required = false) apiKey: String?,
    ): PonyDto {
        apiKeys += apiKey
        return pony.copy(id = id)
    }

    /** 200 sans corps. */
    @GetMapping("/api/v1/empty/ponies/{id}")
    fun empty(@PathVariable id: Long): ResponseEntity<Void> = ResponseEntity.ok().build()

    @GetMapping("/api/v1/unavailable/ponies/{id}")
    fun unavailable(@PathVariable id: Long): ResponseEntity<Any> =
        ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build()

    /** Répond 503 [flakyFailures] fois, puis 200. */
    @GetMapping("/api/v1/flaky/ponies/{id}")
    fun flaky(@PathVariable id: Long): ResponseEntity<Any> =
        if (flakyCalls.incrementAndGet() <= flakyFailures) ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build()
        else ResponseEntity.ok(PonyDto(id, "Fluttershy"))

    /** Répond après [delayMs] millisecondes. */
    @GetMapping("/api/v1/slow/ponies/{id}")
    fun slow(@PathVariable id: Long, @RequestParam delayMs: Long): PonyDto {
        Thread.sleep(delayMs)
        return PonyDto(id, "Applejack")
    }
}
