package shop.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class Category {
  @Id private Long id;
  private String slug;
  private String name;

  protected Category() {}

  public String getSlug() {
    return slug;
  }

  public String getName() {
    return name;
  }
}
