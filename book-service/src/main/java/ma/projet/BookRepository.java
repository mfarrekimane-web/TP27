package ma.projet;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface BookRepository extends JpaRepository<Book,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select b from Book b where b.id = :id")
 Optional<Book> findForUpdate(@Param("id") long id);
}