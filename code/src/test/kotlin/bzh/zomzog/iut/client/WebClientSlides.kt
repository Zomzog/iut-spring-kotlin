package bzh.zomzog.iut.client

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono
import reactor.netty.http.client.HttpClientRequest
import reactor.util.retry.Retry
import java.time.Duration
import java.util.concurrent.TimeoutException

/*
 * Le code des slides de c3/rest-client.md (partie WebClient), presque mot pour mot :
 * un object par slide. Les tests sont dans WebClientSlidesTest.
 */

/** Slide "WebClient : création". */
@Configuration
class WebClientConfig {
    @Bean
    fun ponyWebClient(builder: WebClient.Builder): WebClient = builder
        .baseUrl("http://localhost:8080")
        .build()
}

/** Slide "WebClient : appel", magic-move : Mono, puis block(). */
class WebCalls(private val client: WebClient) {
    fun findByIdMono(id: Long): Mono<PonyDto> = client.get()
        .uri("/api/v1/ponies/{id}", id)
        .retrieve()
        .bodyToMono<PonyDto>()

    fun findById(id: Long): PonyDto? = client.get()
        .uri("/api/v1/ponies/{id}", id)
        .retrieve()
        .bodyToMono<PonyDto>()
        .block() // on sort du réactif : le thread attend

    /** Même slide, dernière étape : un POST avec un objet déjà construit. */
    fun create(pony: PonyDto): PonyDto? = client.post()
        .uri("/api/v1/ponies")
        .bodyValue(pony) // l'objet à envoyer, converti en JSON
        .retrieve()
        .bodyToMono<PonyDto>()
        .block()
}

/** Slide "WebClient : erreurs" (même règle que RestClient : le premier onStatus qui correspond gagne). */
class WebErrors(private val client: WebClient) {
    fun findById(id: Long): PonyDto? = client.get()
        .uri("/api/v1/ponies/{id}", id)
        .retrieve()
        .onStatus({ it.value() == 404 }) { Mono.error(NotFoundException(it.request().uri)) }
        .onStatus({ it.isError }) { res -> Mono.error(PonyApiException("${res.statusCode()}")) }
        .bodyToMono<PonyDto>()
        .block()
}

/** Slide "WebClient : timeout et retry", magic-move. Chaque fonction est une étape. */
class Resilience(private val client: WebClient) {

    private fun call(path: String, id: Long): Mono<PonyDto> = client.get()
        .uri(path, id)
        .retrieve()
        .bodyToMono<PonyDto>()

    /** Étape 1 : timeout. */
    fun withTimeout(path: String, id: Long): PonyDto? = call(path, id)
        .timeout(Duration.ofMillis(500))
        .block()

    /** Étape 2 : retry, uniquement sur les 5xx. */
    fun withRetry(path: String, id: Long): PonyDto? = call(path, id)
        .retryWhen(
            Retry.backoff(3, Duration.ofMillis(100))
                .filter { it is WebClientResponseException && it.statusCode.is5xxServerError }
        )
        .block()

    /** Étape 3 : on rend l'erreur d'origine quand les retries sont épuisés. */
    fun withRetryOriginalError(path: String, id: Long): PonyDto? = call(path, id)
        .retryWhen(
            Retry.backoff(3, Duration.ofMillis(100))
                .filter { it is WebClientResponseException && it.statusCode.is5xxServerError }
                .onRetryExhaustedThrow { _, signal -> signal.failure() }
        )
        .block()

    /** Étape 4 : timeout avant retryWhen = par tentative ; après = budget total. */
    fun full(path: String, id: Long, perAttempt: Duration, total: Duration): PonyDto? = call(path, id)
        .timeout(perAttempt) // par tentative
        .retryWhen(
            Retry.backoff(3, Duration.ofMillis(100))
                .filter { it is TimeoutException || (it is WebClientResponseException && it.statusCode.is5xxServerError) }
                .onRetryExhaustedThrow { _, signal -> signal.failure() }
        )
        .timeout(total) // budget total, retries compris
        .block()
}

/** Slide "WebClient : timeout par requête". */
class PerRequestTimeout(private val client: WebClient) {
    fun findById(path: String, id: Long): PonyDto? = client.get()
        .uri(path, id)
        .httpRequest { it.getNativeRequest<HttpClientRequest>().responseTimeout(Duration.ofMillis(300)) }
        .retrieve()
        .bodyToMono<PonyDto>()
        .block()
}
