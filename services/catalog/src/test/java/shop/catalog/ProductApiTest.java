package shop.catalog;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "spring.cloud.consul.enabled=false")
@AutoConfigureMockMvc
@Import(ProductApiTest.Database.class)
class ProductApiTest {

  @TestConfiguration(proxyBeanMethods = false)
  static class Database {
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
      return new PostgreSQLContainer("postgres:18-alpine");
    }
  }

  @Autowired MockMvc mvc;
  @Autowired JdbcTemplate jdbc;

  @BeforeEach
  void products() {
    jdbc.update("delete from product");
    jdbc.update("delete from category");
    jdbc.update("insert into category (id, slug, name) values (1, 'kitchen', 'Kitchen')");
    jdbc.update("insert into category (id, slug, name) values (2, 'desk', 'Desk')");
    product("Ceramic Mug", 1, 3500, 10, false);
    product("Bamboo Tray", 1, 4200, 0, false);
    product("Desk Lamp", 2, 8900, 4, false);
    product("Old Mug", 1, 1000, 5, true);
  }

  private void product(String name, int category, long priceSen, int stock, boolean hidden) {
    jdbc.update(
        "insert into product (name, description, price_sen, stock, category_id, image_path, hidden)"
            + " values (?, 'A thing', ?, ?, ?, '/images/placeholder.svg', ?)",
        name,
        priceSen,
        stock,
        category,
        hidden);
  }

  @Test
  void listsVisibleProductsByName() throws Exception {
    mvc.perform(get("/api/products"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items[*].name", contains("Bamboo Tray", "Ceramic Mug", "Desk Lamp")))
        .andExpect(jsonPath("$.items[1].priceSen").value(3500))
        .andExpect(jsonPath("$.items[0].inStock").value(false))
        .andExpect(jsonPath("$.total").value(3));
  }

  @Test
  void filtersByCategoryAndSearchesIgnoringCase() throws Exception {
    mvc.perform(get("/api/products").param("category", "kitchen").param("q", "MUG"))
        .andExpect(jsonPath("$.items[*].name", contains("Ceramic Mug")));
  }

  @Test
  void treatsSearchWildcardsAsText() throws Exception {
    mvc.perform(get("/api/products").param("q", "%")).andExpect(jsonPath("$.items", hasSize(0)));
  }

  @Test
  void showsTwentyPerPage() throws Exception {
    for (int i = 0; i < 20; i++) {
      product("Zed %02d".formatted(i), 2, 100, 1, false);
    }
    mvc.perform(get("/api/products")).andExpect(jsonPath("$.items", hasSize(20)));
    mvc.perform(get("/api/products").param("page", "1"))
        .andExpect(jsonPath("$.items", hasSize(3)))
        .andExpect(jsonPath("$.total").value(23));
  }

  @Test
  void refusesAnOverlongSearchOrNegativePage() throws Exception {
    mvc.perform(get("/api/products").param("q", "a".repeat(101)))
        .andExpect(status().isBadRequest());
    mvc.perform(get("/api/products").param("page", "-1")).andExpect(status().isBadRequest());
  }

  @Test
  void listsCategories() throws Exception {
    mvc.perform(get("/api/categories"))
        .andExpect(jsonPath("$[*].slug", contains("desk", "kitchen")));
  }

  @Test
  void showsOneProductButNotAHiddenOne() throws Exception {
    Long mug = jdbc.queryForObject("select id from product where name = 'Ceramic Mug'", Long.class);
    Long old = jdbc.queryForObject("select id from product where name = 'Old Mug'", Long.class);
    mvc.perform(get("/api/products/" + mug)).andExpect(jsonPath("$.name").value("Ceramic Mug"));
    mvc.perform(get("/api/products/" + old)).andExpect(status().isNotFound());
  }
}
