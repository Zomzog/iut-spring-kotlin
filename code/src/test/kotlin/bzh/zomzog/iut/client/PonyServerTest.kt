package bzh.zomzog.iut.client

import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.ImportAutoConfiguration
import org.springframework.boot.http.client.autoconfigure.HttpClientAutoConfiguration
import org.springframework.boot.http.client.autoconfigure.imperative.ImperativeHttpClientAutoConfiguration
import org.springframework.boot.http.client.autoconfigure.reactive.ReactiveHttpClientAutoConfiguration
import org.springframework.boot.http.client.autoconfigure.service.HttpServiceClientPropertiesAutoConfiguration
import org.springframework.boot.http.codec.autoconfigure.CodecsAutoConfiguration
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConvertersAutoConfiguration
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.boot.restclient.autoconfigure.RestClientAutoConfiguration
import org.springframework.boot.restclient.autoconfigure.service.HttpServiceClientAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT
import org.springframework.boot.tomcat.autoconfigure.servlet.TomcatServletWebServerAutoConfiguration
import org.springframework.boot.webclient.autoconfigure.WebClientAutoConfiguration
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletAutoConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureWebMvc
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import java.net.ServerSocket

/** Toutes les auto-configurations des clients HTTP, sans le reste de l'application. */
val CLIENT_AUTO_CONFIGURATIONS = arrayOf(
    JacksonAutoConfiguration::class,
    HttpMessageConvertersAutoConfiguration::class,
    CodecsAutoConfiguration::class,
    HttpClientAutoConfiguration::class,
    ImperativeHttpClientAutoConfiguration::class,
    ReactiveHttpClientAutoConfiguration::class,
    RestClientAutoConfiguration::class,
    WebClientAutoConfiguration::class,
    HttpServiceClientPropertiesAutoConfiguration::class,
    HttpServiceClientAutoConfiguration::class,
)

/** Le serveur des slides et les auto-configurations des clients HTTP. */
@Configuration(proxyBeanMethods = false)
@AutoConfigureWebMvc
@ImportAutoConfiguration(
    TomcatServletWebServerAutoConfiguration::class,
    DispatcherServletAutoConfiguration::class,
    JacksonAutoConfiguration::class,
    HttpMessageConvertersAutoConfiguration::class,
    CodecsAutoConfiguration::class,
    HttpClientAutoConfiguration::class,
    ImperativeHttpClientAutoConfiguration::class,
    ReactiveHttpClientAutoConfiguration::class,
    RestClientAutoConfiguration::class,
    WebClientAutoConfiguration::class,
)
@Import(PonyServer::class)
class PonyServerConfig

/**
 * Démarre [PonyServer] sur un vrai Tomcat, port aléatoire, avec les auto-configurations
 * des clients HTTP pour injecter les builders préconfigurés.
 */
@SpringBootTest(classes = [PonyServerConfig::class], webEnvironment = RANDOM_PORT)
abstract class PonyServerTest {

    @Value("\${local.server.port}")
    var port: Int = 0

    @Autowired
    lateinit var server: PonyServer

    val baseUrl get() = "http://localhost:$port"

    @BeforeEach
    fun resetServer() {
        server.flakyCalls.set(0)
        server.flakyFailures = 2
        server.apiKeys.clear()
    }

    /** Un port où personne n'écoute. */
    fun closedPortUrl(): String = "http://localhost:${ServerSocket(0).use { it.localPort }}"
}
