package bzh.zomzog.iut.amphi.jpa

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import jakarta.persistence.Entity
import jakarta.persistence.Id
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.dao.InvalidDataAccessApiUsageException
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

@Entity
class Account(
    @Id val id: Long,
    var balance: Long,
)

interface AccountRepository : JpaRepository<Account, Long> {

    @Modifying
    @Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
    fun addBalance(@Param("id") id: Long, @Param("amount") amount: Long): Int

    @Modifying(clearAutomatically = true)
    @Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
    fun addBalanceAndClear(@Param("id") id: Long, @Param("amount") amount: Long): Int

    @Query("update Account a set a.balance = a.balance + :amount where a.id = :id")
    fun addBalanceWithoutModifying(@Param("id") id: Long, @Param("amount") amount: Long): Int
}

/**
 * @Modifying : une requête UPDATE/DELETE doit s'exécuter dans une transaction,
 * et le persistence context n'est pas mis à jour par la requête.
 */
@DataJpaTest
class ModifyingTest @Autowired constructor(
    private val accounts: AccountRepository,
) {

    @AfterEach
    fun clean() {
        accounts.deleteAll()
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun `update query without transaction fails`() {
        accounts.saveAndFlush(Account(1, 100))

        assertFailure { accounts.addBalance(1, 10) }
            .isInstanceOf(InvalidDataAccessApiUsageException::class)
    }

    @Test
    fun `query without modifying fails`() {
        accounts.saveAndFlush(Account(1, 100))

        assertFailure { accounts.addBalanceWithoutModifying(1, 10) }
            .isInstanceOf(InvalidDataAccessApiUsageException::class)
    }

    @Test
    fun `update query leaves the managed entity stale`() {
        accounts.saveAndFlush(Account(1, 100))

        accounts.addBalance(1, 10)

        assertThat(accounts.findById(1).get().balance).isEqualTo(100)
    }

    @Test
    fun `clearAutomatically reloads the entity`() {
        accounts.saveAndFlush(Account(1, 100))

        accounts.addBalanceAndClear(1, 10)

        assertThat(accounts.findById(1).get().balance).isEqualTo(110)
    }
}
