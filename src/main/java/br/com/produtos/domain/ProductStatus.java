package br.com.produtos.domain;

public enum ProductStatus {
    ACTIVE("Ativo"),
    INACTIVE("Inativo"),
    DISCONTINUED("Descontinuado");

    private final String label;

    ProductStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
