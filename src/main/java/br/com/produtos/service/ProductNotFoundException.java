package br.com.produtos.service;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Produto nao encontrado: " + id);
    }
}
