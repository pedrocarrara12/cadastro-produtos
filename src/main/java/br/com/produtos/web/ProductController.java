package br.com.produtos.web;

import br.com.produtos.domain.Product;
import br.com.produtos.domain.ProductStatus;
import br.com.produtos.service.DuplicateSkuException;
import br.com.produtos.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String index(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            Model model
    ) {
        Page<Product> products = productService.search(
                q,
                PageRequest.of(Math.max(page, 0), 8, Sort.by("name").ascending())
        );
        model.addAttribute("products", products);
        model.addAttribute("q", q);
        model.addAttribute("totalStock", products.getContent().stream()
                .mapToInt(Product::getStockQuantity)
                .sum());
        model.addAttribute("activeCount", products.getContent().stream()
                .filter(product -> product.getStatus() == ProductStatus.ACTIVE)
                .count());
        return "products/index";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("statuses", ProductStatus.values());
        model.addAttribute("pageTitle", "Novo produto");
        model.addAttribute("formAction", "/products");
        return "products/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute Product product,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, product, "Novo produto", "/products");
            return "products/form";
        }

        try {
            productService.create(product);
        } catch (DuplicateSkuException exception) {
            bindingResult.rejectValue("sku", "sku.duplicate", exception.getMessage());
            prepareForm(model, product, "Novo produto", "/products");
            return "products/form";
        }

        redirectAttributes.addFlashAttribute("success", "Produto cadastrado com sucesso.");
        return "redirect:/products";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        prepareForm(model, product, "Editar produto", "/products/" + id);
        return "products/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute Product product,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, product, "Editar produto", "/products/" + id);
            return "products/form";
        }

        try {
            productService.update(id, product);
        } catch (DuplicateSkuException exception) {
            bindingResult.rejectValue("sku", "sku.duplicate", exception.getMessage());
            prepareForm(model, product, "Editar produto", "/products/" + id);
            return "products/form";
        }

        redirectAttributes.addFlashAttribute("success", "Produto atualizado com sucesso.");
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Produto removido com sucesso.");
        return "redirect:/products";
    }

    private void prepareForm(Model model, Product product, String title, String action) {
        model.addAttribute("product", product);
        model.addAttribute("statuses", ProductStatus.values());
        model.addAttribute("pageTitle", title);
        model.addAttribute("formAction", action);
    }
}
