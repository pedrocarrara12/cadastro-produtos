# Cadastro Profissional de Produtos

Sistema Java com Spring Boot para cadastro, busca, edicao e exclusao de produtos.

## Recursos

- Interface web responsiva com Thymeleaf e Bootstrap
- API REST em `/api/products`
- Persistencia com Spring Data JPA
- Banco H2 em memoria para desenvolvimento
- Validacao de campos com Bean Validation
- Regra de SKU unico
- Busca por nome, SKU ou categoria
- Paginacao, metricas e status do produto
- Testes de regra de negocio

## Requisitos

- Java 21 ou superior
- Maven 3.9 ou superior

## Como rodar

```bash
mvn spring-boot:run
```

Abra:

- Aplicacao: http://localhost:8080/products
- Console H2: http://localhost:8080/h2-console

Credenciais do H2:

- JDBC URL: `jdbc:h2:mem:productsdb`
- User: `sa`
- Password: deixe em branco

## API REST

Listar produtos:

```http
GET /api/products
```

Criar produto:

```http
POST /api/products
Content-Type: application/json

{
  "name": "Cadeira Ergonomica",
  "sku": "CAD-ERG-01",
  "category": "Escritorio",
  "price": 899.90,
  "stockQuantity": 12,
  "status": "ACTIVE",
  "description": "Cadeira ajustavel para escritorio."
}
```

Atualizar:

```http
PUT /api/products/{id}
```

Excluir:

```http
DELETE /api/products/{id}
```

## Testes

```bash
mvn test
```
