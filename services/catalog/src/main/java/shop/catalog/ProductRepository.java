package shop.catalog;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ProductRepository extends JpaRepository<Product, Long> {

  /** {@code pattern} is a lower-case LIKE pattern with {@code !} as its escape character. */
  @EntityGraph(attributePaths = "category")
  @Query(
      """
      select p from Product p
      where p.hidden = false
        and (:category = '' or p.category.slug = :category)
        and lower(p.name) like :pattern escape '!'
      """)
  Page<Product> search(String category, String pattern, Pageable pageable);

  @EntityGraph(attributePaths = "category")
  Optional<Product> findByIdAndHiddenFalse(Long id);
}
