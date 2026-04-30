package br.com.produtos.service;

import br.com.produtos.domain.Product;
import br.com.produtos.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Page<Product> search(String term, Pageable pageable) {
        if (!StringUtils.hasText(term)) {
            return productRepository.findAll(pageable);
        }
        String cleanTerm = term.trim();
        return productRepository.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                cleanTerm,
                cleanTerm,
                cleanTerm,
                pageable
        );
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Transactional
    public Product create(Product product) {
        product.setSku(normalizeSku(product.getSku()));
        if (productRepository.existsBySkuIgnoreCase(product.getSku())) {
            throw new DuplicateSkuException(product.getSku());
        }
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product product) {
        Product current = findById(id);
        String normalizedSku = normalizeSku(product.getSku());
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(normalizedSku, id)) {
            throw new DuplicateSkuException(normalizedSku);
        }

        current.setName(product.getName());
        current.setSku(normalizedSku);
        current.setCategory(product.getCategory());
        current.setPrice(product.getPrice());
        current.setStockQuantity(product.getStockQuantity());
        current.setStatus(product.getStatus());
        current.setDescription(product.getDescription());

        return productRepository.save(current);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        productRepository.delete(product);
    }

    private String normalizeSku(String sku) {
        return sku == null ? null : sku.trim().toUpperCase();
    }
}
