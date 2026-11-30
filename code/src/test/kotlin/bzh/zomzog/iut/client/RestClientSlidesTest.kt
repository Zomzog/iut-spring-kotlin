package bzh.zomzog.iut.client

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThan
import assertk.assertions.isNotSameInstanceAs
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.core.retry.RetryPolicy
import org.springframework.core.retry.RetryTemplate
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.client.requiredBody
import java.time.Duration

/** Ce que les slides RestClient affirment, contre un vrai serveur. */
class RestClientSlidesTest : PonyServerTest() {

    @Autowired
    lateinit var builders: ObjectProvider<RestClient.Builder>

    private fun client() = RestClient.create(baseUrl)

    private val rarity = PonyDto(3, "Rarity")
    private val updated = PonyDto(5, "Pinkie Pie")

    @Test
    fun `GET with a query param and PUT with a path param and a body, the api key in each call`() {
        assertThat(RawCalls.findByName(baseUrl, "rar")).isEqualTo(listOf(rarity))
        assertThat(RawCalls.update(baseUrl, 5, PonyDto(name = "Pinkie Pie"))).isEqualTo(updated)
        assertThat(server.apiKeys.toList()).isEqualTo(listOf("s3cr3t", "s3cr3t"))
    }

    @Test
    fun `bean step 1, the client as a bean`() {
        val api = ClientAsBean.PonyApi(ClientAsBean.ponyClient(), baseUrl)

        assertThat(api.findByName("rar")).isEqualTo(listOf(rarity))
        assertThat(api.update(5, PonyDto(name = "Pinkie Pie"))).isEqualTo(updated)
        assertThat(server.apiKeys.toList()).isEqualTo(listOf("s3cr3t", "s3cr3t"))
    }

    @Test
    fun `bean step 3, the base url in common, the query and path params still work`() {
        val api = BaseUrlInCommon.PonyApi(BaseUrlInCommon.ponyClient(baseUrl))

        assertThat(api.findByName("rar")).isEqualTo(listOf(rarity))
        assertThat(api.update(5, PonyDto(name = "Pinkie Pie"))).isEqualTo(updated)
        assertThat(server.apiKeys.toList()).isEqualTo(listOf("s3cr3t", "s3cr3t"))
    }

    @Test
    fun `bean step 5, the header in common`() {
        val api = HeaderInCommon.PonyApi(HeaderInCommon.ponyClient(baseUrl))

        assertThat(api.findByName("rar")).isEqualTo(listOf(rarity))
        assertThat(api.update(5, PonyDto(name = "Pinkie Pie"))).isEqualTo(updated)
        assertThat(server.apiKeys.toList()).isEqualTo(listOf("s3cr3t", "s3cr3t"))
    }

    @Test
    fun `bean step 6, the injected builder`() {
        val api = HeaderInCommon.PonyApi(HeaderInCommon.ponyClient(builders.getObject(), baseUrl))

        assertThat(api.findByName("rar")).isEqualTo(listOf(rarity))
        assertThat(api.update(5, PonyDto(name = "Pinkie Pie"))).isEqualTo(updated)
        assertThat(server.apiKeys.toList()).isEqualTo(listOf("s3cr3t", "s3cr3t"))
    }

    @Test
    fun `body is nullable, requiredBody throws when there is no body`() {
        val client = RestClient.create(baseUrl)
        val nullable: PonyDto? = client.get().uri("/api/v1/empty/ponies/{id}", 1).retrieve().body()

        assertThat(nullable).isNull()
        val failure = runCatching {
            val pony: PonyDto = client.get().uri("/api/v1/empty/ponies/{id}", 1).retrieve().requiredBody()
            pony
        }.exceptionOrNull()
        assertThat(failure).isNotNull().isInstanceOf(NoSuchElementException::class)
    }

    @Test
    fun `the preconfigured builder is a prototype bean`() {
        assertThat(builders.getObject()).isNotSameInstanceAs(builders.getObject())
    }

    @Test
    fun `the preconfigured builder gives a working client`() {
        val client = builders.getObject().baseUrl(baseUrl).build()
        assertThat(Calls(client).findById(1)).isEqualTo(PonyDto(1, "Rainbow Dash"))
    }

    @Test
    fun `retrieve throws on 4xx, 5xx and network errors`() {
        assertFailure { Calls(client()).findById(42) }.isInstanceOf(HttpClientErrorException.NotFound::class)
        assertFailure {
            client().get().uri("/api/v1/unavailable/ponies/{id}", 1).retrieve().body<PonyDto>()
        }.isInstanceOf(HttpServerErrorException.ServiceUnavailable::class)
        assertFailure { Calls(RestClient.create(closedPortUrl())).findById(1) }
            .isInstanceOf(ResourceAccessException::class)
    }

    @Test
    fun `try catch turns a 404 into null`() {
        assertThat(TryCatch(client()).findOrNull(42)).isNull()
        assertThat(TryCatch(client()).findOrNull(1)).isEqualTo(PonyDto(1, "Rainbow Dash"))
    }

    @Test
    fun `the ProblemDetail of the server can be read from the exception`() {
        assertFailure { ReadProblemDetail(client()).findById(42) }
            .isInstanceOf(PonyApiException::class)
            .hasMessage("Pony 42 not found")
    }

    @Test
    fun `the first matching onStatus wins`() {
        assertFailure { OnStatus.wrongOrder(client(), 42) }
            .isInstanceOf(PonyApiException::class)
            .hasMessage("404 NOT_FOUND")
        assertFailure { OnStatus.rightOrder(client(), 42) }
            .isInstanceOf(NotFoundException::class)
            .hasMessage("$baseUrl/api/v1/ponies/42 not found")
    }

    @Test
    fun `defaultStatusHandler applies to every call of the client`() {
        val client = DefaultStatusHandler.ponyClient(builders.getObject(), baseUrl)

        assertFailure { Calls(client).findById(42) }.isInstanceOf(NotFoundException::class)
    }

    @Test
    fun `the onStatus of a call comes before defaultStatusHandler`() {
        val client = DefaultStatusHandler.ponyClient(builders.getObject(), baseUrl)

        assertFailure { OnStatus.wrongOrder(client, 42) }.isInstanceOf(PonyApiException::class)
    }

    @Test
    fun `read timeout gives a ResourceAccessException`() {
        val client = Timeout.ponyClient(baseUrl)
        val slow = { c: RestClient ->
            c.get().uri("/api/v1/slow/ponies/{id}?delayMs=2500", 1).retrieve().body<PonyDto>()
        }

        assertFailure { slow(client) }.isInstanceOf(ResourceAccessException::class)
        assertThat(slow(Timeout.slowClient(client))).isEqualTo(PonyDto(1, "Applejack"))
    }

    @Test
    fun `spring http clients properties configure the preconfigured builder`() {
        ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(*CLIENT_AUTO_CONFIGURATIONS.map { it.java }.toTypedArray()))
            .withPropertyValues("spring.http.clients.read-timeout=200ms")
            .run { context ->
                val client = context.getBean(RestClient.Builder::class.java).baseUrl(baseUrl).build()

                assertFailure {
                    client.get().uri("/api/v1/slow/ponies/{id}?delayMs=1000", 1).retrieve().body<PonyDto>()
                }.isInstanceOf(ResourceAccessException::class)
            }
    }

    @Test
    fun `RetryTemplate retries the 5xx`() {
        server.flakyFailures = 2

        assertThat(WithRetryTemplate(client()).findById(1)).isEqualTo(PonyDto(1, "Fluttershy"))
        assertThat(server.flakyCalls.get()).isEqualTo(3)
    }

    @Test
    fun `RetryTemplate invoke rethrows the last error when retries are exhausted`() {
        server.flakyFailures = 10

        assertFailure { WithRetryTemplate(client()).findById(1) }
            .isInstanceOf(HttpServerErrorException.ServiceUnavailable::class)
        assertThat(server.flakyCalls.get()).isEqualTo(4)
    }

    @Test
    fun `RetryPolicy timeout stops retrying but does not interrupt a running attempt`() {
        val retryTemplate = RetryTemplate(
            RetryPolicy.builder()
                .maxRetries(10)
                .delay(Duration.ofMillis(10))
                .timeout(Duration.ofMillis(300))
                .build()
        )
        val start = System.nanoTime()

        assertFailure {
            retryTemplate.invoke<PonyDto?> {
                client().get().uri("/api/v1/slow/ponies/{id}?delayMs=1000", 1).retrieve().body<PonyDto>()
                throw IllegalStateException("fail after a slow call")
            }
        }
        val elapsedMs = Duration.ofNanos(System.nanoTime() - start).toMillis()

        println("RetryPolicy.timeout(300ms) with a 1s attempt: ${elapsedMs}ms")
        assertThat(elapsedMs).isLessThan(1900) // une seule tentative de 1 s, pas de retry
        assertThat(1000L).isLessThan(elapsedMs + 1) // mais la tentative en cours n'est pas coupée
    }

    @Test
    fun `an HTTP interface built by hand`() {
        val service = HttpInterfaceByHand.ponyService(client())

        assertThat(service.findById(1)).isEqualTo(PonyDto(1, "Rainbow Dash"))
        assertThat(service.create(PonyDto(name = "Rarity"))).isEqualTo(PonyDto(2, "Rarity"))
        assertFailure { service.findById(42) }.isInstanceOf(HttpClientErrorException.NotFound::class)
    }

    @Test
    fun `ImportHttpServices creates the bean from the properties of the group`() {
        ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(*CLIENT_AUTO_CONFIGURATIONS.map { it.java }.toTypedArray()))
            .withUserConfiguration(HttpServicesConfig::class.java)
            .withPropertyValues("spring.http.serviceclient.ponies.base-url=$baseUrl")
            .run { context ->
                val service = context.getBean(PonyService::class.java)

                assertThat(service.findById(1)).isEqualTo(PonyDto(1, "Rainbow Dash"))
            }
    }
}
