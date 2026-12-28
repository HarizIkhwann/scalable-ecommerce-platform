package shop.user;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface AccountRepository extends JpaRepository<Account, Long> {

  /** Locks the row, so parallel guesses at one account are counted one by one. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select a from Account a where a.email = :email")
  Optional<Account> findForSignIn(String email);

  boolean existsByEmail(String email);

  boolean existsByRole(Role role);
}
