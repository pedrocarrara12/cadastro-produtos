package br.com.produtos.service;

public class DuplicateSkuException extends RuntimeException {

    public DuplicateSkuException(String sku) {
        super("Ja existe um produto com o SKU " + sku);
    }
}
