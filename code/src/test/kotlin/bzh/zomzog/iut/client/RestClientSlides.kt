package bzh.zomzog.iut.client

import org.springframework.context.annotation.Configuration
import org.springframework.core.retry.RetryPolicy
import org.springframework.core.retry.RetryTemplate
import org.springframework.http.ProblemDetail
import org.springframework.http.client.JdkClientHttpRequestFactory
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.client.requiredBody
import org.springframework.web.client.support.RestClientAdapter
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.PostExchange
import org.springframework.web.service.invoker.HttpServiceProxyFactory
import org.springframework.web.service.invoker.createClient
import org.springframework.web.service.registry.ImportHttpServices
import java.net.URI
import java.net.http.HttpClient
import java.time.Duration

/*
 * Le code des slides de c3/rest-client.md (partie RestClient), presque mot pour mot :
 * un object par slide. Les tests sont dans RestClientSlidesTest.
 *
 * Hors de bzh.zomzog.iut.amphi : ce package n'est pas scanné par l'application.
 */

data class PonyDto(val id: Long? = null, val name: String)

class NotFoundException(uri: URI) : RuntimeException("$uri not found")

class PonyApiException(message: String?) : RuntimeException(message)

/** Slide "RestClient : création et appels", étapes 1 et 2 : sans rien. */
object RawCalls {
    fun findByName(baseUrl: String, name: String): List<PonyDto> = RestClient.create()
        .get()
        .uri("$baseUrl/api/v1/ponies") { it.queryParam("name", name).build() }
        .header("X-API-KEY", "s3cr3t")
        .retrieve()
        .requiredBody()

    fun update(baseUrl: String, id: Long, pony: PonyDto): PonyDto = RestClient.create()
        .put()
        .uri("$baseUrl/api/v1/ponies/{id}", id)
        .header("X-API-KEY", "s3cr3t")
        .body(pony)
        .retrieve()
        .requiredBody()
}

/** Slide "bean", étape 1 : le client devient un bean, URL et header sont encore dans chaque appel. */
object ClientAsBean {
    fun ponyClient(): RestClient = RestClient.create()

    class PonyApi(private val client: RestClient, private val baseUrl: String) {
        fun findByName(name: String): List<PonyDto> = client.get()
            .uri("$baseUrl/api/v1/ponies") { it.queryParam("name", name).build() }
            .header("X-API-KEY", "s3cr3t")
            .retrieve()
            .requiredBody()

        fun update(id: Long, pony: PonyDto): PonyDto = client.put()
            .uri("$baseUrl/api/v1/ponies/{id}", id)
            .header("X-API-KEY", "s3cr3t")
            .body(pony)
            .retrieve()
            .requiredBody()
    }
}

/** Étape 4 : l'URL de base en commun. */
object BaseUrlInCommon {
    fun ponyClient(baseUrl: String): RestClient = RestClient.builder()
        .baseUrl(baseUrl)
        .build()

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
}

/** Étapes 5 et 6 : le header en commun, puis le builder injecté. */
object HeaderInCommon {
    fun ponyClient(baseUrl: String): RestClient = RestClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader("X-API-KEY", "s3cr3t")
        .build()

    fun ponyClient(builder: RestClient.Builder, baseUrl: String): RestClient = builder
        .baseUrl(baseUrl)
        .defaultHeader("X-API-KEY", "s3cr3t")
        .build()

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
}

/** Appel par id, utilisé par les slides de gestion d'erreur. */
class Calls(private val client: RestClient) {
    fun findById(id: Long): PonyDto? = client.get()
        .uri("/api/v1/ponies/{id}", id)
        .retrieve()
        .body<PonyDto>()
}

/** Slide "Gestion d'erreur : try / catch". */
class TryCatch(private val client: RestClient) {
    fun findOrNull(id: Long): PonyDto? = try {
        client.get()
            .uri("/api/v1/ponies/{id}", id)
            .retrieve()
            .body<PonyDto>()
    } catch (e: HttpClientErrorException.NotFound) {
        null
    }
}

/** Slide "Gestion d'erreur : ProblemDetail". */
class ReadProblemDetail(private val client: RestClient) {
    fun findById(id: Long): PonyDto? = try {
        client.get()
            .uri("/api/v1/ponies/{id}", id)
            .retrieve()
            .body<PonyDto>()
    } catch (e: HttpClientErrorException) {
        val problem = e.getResponseBodyAs(ProblemDetail::class.java)
        throw PonyApiException(problem?.detail)
    }
}

/** Slide "Gestion d'erreur : onStatus", magic-move : le piège de l'ordre, puis la correction. */
object OnStatus {
    fun wrongOrder(client: RestClient, id: Long): PonyDto? = client.get()
        .uri("/api/v1/ponies/{id}", id)
        .retrieve()
        .onStatus({ it.isError }) { _, res -> throw PonyApiException("${res.statusCode}") }
        .onStatus({ it.value() == 404 }) { req, _ -> throw NotFoundException(req.uri) }
        .body<PonyDto>()

    fun rightOrder(client: RestClient, id: Long): PonyDto? = client.get()
        .uri("/api/v1/ponies/{id}", id)
        .retrieve()
        .onStatus({ it.value() == 404 }) { req, _ -> throw NotFoundException(req.uri) }
        .onStatus({ it.isError }) { _, res -> throw PonyApiException("${res.statusCode}") }
        .body<PonyDto>()
}

/** Slide "Gestion d'erreur : defaultStatusHandler". */
object DefaultStatusHandler {
    fun ponyClient(builder: RestClient.Builder, baseUrl: String): RestClient = builder
        .baseUrl(baseUrl)
        .defaultStatusHandler({ it.value() == 404 }) { req, _ -> throw NotFoundException(req.uri) }
        .build()
}

/** Slide "Timeout". */
object Timeout {
    fun ponyClient(baseUrl: String): RestClient {
        val httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(1))
            .build()
        val factory = JdkClientHttpRequestFactory(httpClient).apply {
            setReadTimeout(Duration.ofSeconds(2))
        }
        return RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(factory)
            .build()
    }

    /** Un timeout différent = un autre client. */
    fun slowClient(client: RestClient): RestClient = client.mutate()
        .requestFactory(JdkClientHttpRequestFactory().apply { setReadTimeout(Duration.ofSeconds(10)) })
        .build()
}

/** Slide "Retry : RetryTemplate". */
class WithRetryTemplate(private val client: RestClient) {
    private val retryTemplate = RetryTemplate(
        RetryPolicy.builder()
            .maxRetries(3)
            .delay(Duration.ofMillis(100))
            .multiplier(2.0)
            .includes(HttpServerErrorException::class.java, ResourceAccessException::class.java)
            .build()
    )

    fun findById(id: Long): PonyDto? = retryTemplate.invoke<PonyDto?> {
        client.get()
            .uri("/api/v1/flaky/ponies/{id}", id)
            .retrieve()
            .body<PonyDto>()
    }
}

/** Slides "HTTP Interface". */
interface PonyService {
    @GetExchange("/api/v1/ponies/{id}")
    fun findById(@PathVariable id: Long): PonyDto?

    @PostExchange("/api/v1/ponies")
    fun create(@RequestBody pony: PonyDto): PonyDto
}

/** Slide "HTTP Interface : interface -> bean", à la main. */
object HttpInterfaceByHand {
    fun ponyService(client: RestClient): PonyService {
        val adapter = RestClientAdapter.create(client)
        val factory = HttpServiceProxyFactory.builderFor(adapter).build()
        return factory.createClient<PonyService>()
    }
}

/** Slide "HTTP Interface : @ImportHttpServices" (l'URL vient de spring.http.serviceclient.ponies.base-url). */
@Configuration
@ImportHttpServices(group = "ponies", types = [PonyService::class])
class HttpServicesConfig
