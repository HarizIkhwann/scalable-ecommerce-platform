package shop.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

@Entity
class Product {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;
  private String description;
  private long priceSen;
  private int stock;

  @ManyToOne(optional = false)
  private Category category;

  private String imagePath;

  @SuppressWarnings("UnusedVariable") // Read by the queries in ProductRepository.
  private boolean hidden;

  @Version private long version;

  protected Product() {}

  Long getId() {
    return id;
  }

  String getName() {
    return name;
  }

  String getDescription() {
    return description;
  }

  long getPriceSen() {
    return priceSen;
  }

  int getStock() {
    return stock;
  }

  Category getCategory() {
    return category;
  }

  String getImagePath() {
    return imagePath;
  }
}
