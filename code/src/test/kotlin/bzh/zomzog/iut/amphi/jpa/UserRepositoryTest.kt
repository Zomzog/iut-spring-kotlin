package bzh.zomzog.iut.amphi.jpa

import assertk.assertThat
import assertk.assertions.containsExactly
import bzh.zomzog.iut.amphi.UserEntity
import bzh.zomzog.iut.amphi.UserRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest

/**
 * Le test de la slide « Test Jpa » de `c3/jpa3.md`, pas à pas en magic-move.
 */
@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Test
    fun `find all returns the saved user`() {
        // GIVEN
        val alice = UserEntity(1L, "Alice")
        userRepository.save(alice)
        // WHEN
        val result = userRepository.findAll()
        // THEN
        assertThat(result).containsExactly(alice)
    }
}
