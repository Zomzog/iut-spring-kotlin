package bzh.zomzog.iut.client

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.cause
import assertk.assertions.contains
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThan
import assertk.assertions.isNotNull
import assertk.assertions.messageContains
import io.netty.handler.timeout.ReadTimeoutException
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientRequestException
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.core.publisher.Mono
import reactor.core.scheduler.Schedulers
import java.time.Duration
import java.util.concurrent.TimeoutException

/** Ce que les slides WebClient affirment, contre un vrai serveur. */
class WebClientSlidesTest : PonyServerTest() {

    @Autowired
    lateinit var builder: WebClient.Builder

    private fun client() = builder.clone().baseUrl(baseUrl).build()

    private fun elapsedMs(block: () -> Unit): Long {
        val start = System.nanoTime()
        block()
        return Duration.ofNanos(System.nanoTime() - start).toMillis()
    }

    @Test
    fun `a Mono does nothing until someone subscribes, block gives the value`() {
        val mono = WebCalls(client()).findByIdMono(1)

        assertThat(mono.block()).isEqualTo(PonyDto(1, "Rainbow Dash"))
        assertThat(WebCalls(client()).findById(1)).isEqualTo(PonyDto(1, "Rainbow Dash"))
    }

    @Test
    fun `bodyValue sends the object as the body of a POST`() {
        assertThat(WebCalls(client()).create(PonyDto(name = "Rarity"))).isEqualTo(PonyDto(2, "Rarity"))
    }

    @Test
    fun `retrieve throws a WebClientResponseException`() {
        assertFailure { WebCalls(client()).findById(42) }
            .isInstanceOf(WebClientResponseException.NotFound::class)
    }

    @Test
    fun `onStatus maps the errors`() {
        assertFailure { WebErrors(client()).findById(42) }.isInstanceOf(NotFoundException::class)
    }

    @Test
    fun `block cannot be called on a reactor thread`() {
        assertFailure {
            Mono.fromCallable { WebCalls(client()).findById(1) }
                .subscribeOn(Schedulers.parallel())
                .block()
        }.isInstanceOf(IllegalStateException::class)
            .messageContains("block()/blockFirst()/blockLast() are blocking, which is not supported in thread parallel-")
    }

    @Test
    fun `timeout gives a TimeoutException wrapped by block`() {
        assertFailure { Resilience(client()).withTimeout("/api/v1/slow/ponies/{id}?delayMs=1000", 1) }
            .cause().isNotNull().isInstanceOf(TimeoutException::class)
    }

    @Test
    fun `retry on 5xx`() {
        server.flakyFailures = 2

        assertThat(Resilience(client()).withRetry("/api/v1/flaky/ponies/{id}", 1)).isEqualTo(PonyDto(1, "Fluttershy"))
        assertThat(server.flakyCalls.get()).isEqualTo(3)
    }

    @Test
    fun `no retry on 4xx`() {
        assertFailure { Resilience(client()).withRetry("/api/v1/ponies/{id}", 42) }
            .isInstanceOf(WebClientResponseException.NotFound::class)
    }

    @Test
    fun `exhausted retries throw a RetryExhaustedException by default`() {
        server.flakyFailures = 10

        assertFailure { Resilience(client()).withRetry("/api/v1/flaky/ponies/{id}", 1) }
            .isInstanceOf(IllegalStateException::class)
            .messageContains("Retries exhausted: 3/3")
        assertThat(server.flakyCalls.get()).isEqualTo(4)
    }

    @Test
    fun `onRetryExhaustedThrow gives back the original error`() {
        server.flakyFailures = 10

        assertFailure { Resilience(client()).withRetryOriginalError("/api/v1/flaky/ponies/{id}", 1) }
            .isInstanceOf(WebClientResponseException.ServiceUnavailable::class)
    }

    @Test
    fun `timeout before retryWhen applies to each attempt`() {
        val elapsed = elapsedMs {
            assertFailure {
                Resilience(client()).full(
                    "/api/v1/slow/ponies/{id}?delayMs=1000", 1,
                    perAttempt = Duration.ofMillis(200), total = Duration.ofSeconds(10),
                )
            }.cause().isNotNull().isInstanceOf(TimeoutException::class).messageContains("200ms")
        }
        println("4 attempts of 200ms + backoff: ${elapsed}ms")
        assertThat(elapsed).isLessThan(5000)
    }

    @Test
    fun `timeout after retryWhen is the total budget and cuts the running attempt`() {
        val elapsed = elapsedMs {
            assertFailure {
                Resilience(client()).full(
                    "/api/v1/slow/ponies/{id}?delayMs=2000", 1,
                    perAttempt = Duration.ofSeconds(5), total = Duration.ofMillis(600),
                )
            }.cause().isNotNull().isInstanceOf(TimeoutException::class).messageContains("600ms")
        }
        println("total budget of 600ms with a 2s attempt: ${elapsed}ms")
        assertThat(elapsed).isLessThan(1500)
    }

    @Test
    fun `the full pipeline survives a flaky server`() {
        server.flakyFailures = 2

        assertThat(
            Resilience(client()).full(
                "/api/v1/flaky/ponies/{id}", 1,
                perAttempt = Duration.ofMillis(500), total = Duration.ofSeconds(5),
            )
        ).isEqualTo(PonyDto(1, "Fluttershy"))
    }

    @Test
    fun `responseTimeout applies to one request`() {
        assertFailure { PerRequestTimeout(client()).findById("/api/v1/slow/ponies/{id}?delayMs=1000", 1) }
            .isInstanceOf(WebClientRequestException::class)
            .cause().isNotNull().isInstanceOf(ReadTimeoutException::class)
        assertThat(PerRequestTimeout(client()).findById("/api/v1/slow/ponies/{id}?delayMs=10", 1).toString())
            .contains("Applejack")
    }
}
