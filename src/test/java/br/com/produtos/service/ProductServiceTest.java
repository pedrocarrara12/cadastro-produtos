package br.com.produtos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.produtos.domain.Product;
import br.com.produtos.domain.ProductStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(ProductService.class)
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Test
    void shouldCreateProductWithNormalizedSku() {
        Product product = product("Mouse Vertical", " mov-001 ");

        Product created = productService.create(product);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getSku()).isEqualTo("MOV-001");
    }

    @Test
    void shouldRejectDuplicateSku() {
        productService.create(product("Produto A", "sku-001"));

        assertThatThrownBy(() -> productService.create(product("Produto B", "SKU-001")))
                .isInstanceOf(DuplicateSkuException.class)
                .hasMessageContaining("SKU-001");
    }

    @Test
    void shouldUpdateProduct() {
        Product created = productService.create(product("Monitor", "mon-001"));
        Product update = product("Monitor 4K", "mon-4k");
        update.setPrice(new BigDecimal("2499.90"));

        Product updated = productService.update(created.getId(), update);

        assertThat(updated.getName()).isEqualTo("Monitor 4K");
        assertThat(updated.getSku()).isEqualTo("MON-4K");
        assertThat(updated.getPrice()).isEqualByComparingTo("2499.90");
    }

    private Product product(String name, String sku) {
        Product product = new Product();
        product.setName(name);
        product.setSku(sku);
        product.setCategory("Tecnologia");
        product.setPrice(new BigDecimal("199.90"));
        product.setStockQuantity(10);
        product.setStatus(ProductStatus.ACTIVE);
        product.setDescription("Produto para teste.");
        return product;
    }
}
