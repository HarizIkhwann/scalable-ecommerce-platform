package shop.catalog;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class ProductController {

  private static final int PAGE_SIZE = 20;

  private final ProductRepository products;
  private final CategoryRepository categories;

  ProductController(ProductRepository products, CategoryRepository categories) {
    this.products = products;
    this.categories = categories;
  }

  record CategoryView(String slug, String name) {}

  record ProductView(
      long id,
      String name,
      String description,
      long priceSen,
      boolean inStock,
      String category,
      String imagePath) {
    static ProductView of(Product p) {
      return new ProductView(
          p.getId(),
          p.getName(),
          p.getDescription(),
          p.getPriceSen(),
          p.getStock() > 0,
          p.getCategory().getSlug(),
          p.getImagePath());
    }
  }

  record ProductPage(List<ProductView> items, long total, int pageSize) {}

  @GetMapping("/products")
  ProductPage list(
      @RequestParam(defaultValue = "") String category,
      @RequestParam(defaultValue = "") @Size(max = 100) String q,
      @RequestParam(defaultValue = "0") @Min(0) int page) {
    var escaped =
        q.toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
    var found =
        products.search(
            category, "%" + escaped + "%", PageRequest.of(page, PAGE_SIZE, Sort.by("name", "id")));
    return new ProductPage(
        found.map(ProductView::of).getContent(), found.getTotalElements(), PAGE_SIZE);
  }

  @GetMapping("/products/{id}")
  ProductView one(@PathVariable long id) {
    return products
        .findByIdAndHiddenFalse(id)
        .map(ProductView::of)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @GetMapping("/categories")
  List<CategoryView> categories() {
    return categories.findAllByOrderByName().stream()
        .map(c -> new CategoryView(c.getSlug(), c.getName()))
        .toList();
  }
}
