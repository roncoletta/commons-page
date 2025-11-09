# Commons Pagination Library

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://openjdk.java.net/)
[![Quarkus](https://img.shields.io/badge/Quarkus-3.x-blue.svg)](https://quarkus.io/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

Biblioteca reutilizável de paginação para microservices Quarkus com suporte reativo completo.

## 📋 Visão Geral

A **Commons Pagination Library** fornece uma solução completa e padronizada para implementar paginação em APIs RESTful construídas com Quarkus. Ela segue as melhores práticas da indústria e oferece:

- ✅ **Offset-based pagination** (page + size + sort)
- ✅ **Zero-based indexing** (primeira página = 0)
- ✅ **Ordenação por múltiplos campos**
- ✅ **Response envelope com metadata completo**
- ✅ **Links HATEOAS** para navegação
- ✅ **RFC 7807 Problem Details** para erros
- ✅ **Programação reativa** com SmallRye Mutiny
- ✅ **Integração nativa** com Hibernate Reactive Panache
- ✅ **Validação** com Bean Validation
- ✅ **Thread-safe e imutável**

## 🚀 Tecnologias

- **Java 17+**
- **Quarkus 3.x**
- **Hibernate Reactive Panache**
- **RESTEasy Reactive**
- **SmallRye Mutiny** (Uni/Multi)
- **Jackson** para serialização JSON
- **Bean Validation** (Hibernate Validator)

## 📦 Instalação

Adicione a dependência no seu `pom.xml`:

```xml
<dependency>
    <groupId>com.commons</groupId>
    <artifactId>commons-pagination</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

## 🎯 Uso Básico

### Exemplo Completo em um Resource

```java
@Path("/api/v1/products")
@Produces(MediaType.APPLICATION_JSON)
public class ProductResource implements PageableResource {

    @Inject
    UriInfo uriInfo;

    @GET
    @PageableResource.PageableEndpoint
    public Uni<PageResponse<ProductDTO>> list(
        @QueryParam("page") Integer page,
        @QueryParam("size") Integer size,
        @QueryParam("sort") String sort
    ) {
        // 1. Parse e valida parâmetros de paginação
        PageRequest pageRequest = PageRequestParser.from(
            page,
            size,
            sort,
            new WhitelistSortValidator(Set.of("name", "price", "category", "createdAt"))
        );

        // 2. Busca dados com Panache Reactive
        PanacheQuery<Product> query = Product.findAll(pageRequest.toPanacheSort());

        // 3. Retorna resposta paginada com conversão automática
        return ReactivePaginationHelper.paginate(
            query,
            pageRequest,
            this::toDTO,
            uriInfo.getRequestUri().toString()
        );
    }

    private ProductDTO toDTO(Product entity) {
        return new ProductDTO(
            entity.id,
            entity.name,
            entity.price,
            entity.category
        );
    }
}
```

### Formato de Resposta JSON

```json
{
  "content": [
    {
      "id": 1,
      "name": "Product A",
      "price": 99.90,
      "category": "Electronics"
    },
    {
      "id": 2,
      "name": "Product B",
      "price": 149.90,
      "category": "Books"
    }
  ],
  "page": {
    "number": 0,
    "size": 10,
    "totalElements": 156,
    "totalPages": 16,
    "first": true,
    "last": false,
    "empty": false,
    "numberOfElements": 2
  },
  "links": {
    "self": "/api/v1/products?page=0&size=10&sort=name,asc",
    "first": "/api/v1/products?page=0&size=10&sort=name,asc",
    "next": "/api/v1/products?page=1&size=10&sort=name,asc",
    "last": "/api/v1/products?page=15&size=10&sort=name,asc"
  }
}
```

## 📖 Componentes Principais

### 1. Model (Modelos de Dados)

#### PageResponse<T>
Wrapper genérico para respostas paginadas.

```java
PageResponse<ProductDTO> response = PageResponse.of(
    products,        // List<ProductDTO>
    0,              // page number
    10,             // page size
    156,            // total elements
    "/api/products", // base URL
    pageRequest     // PageRequest
);
```

#### PageRequest
Encapsula parâmetros de paginação.

```java
PageRequest request = PageRequest.builder()
    .page(0)
    .size(20)
    .sort(List.of(
        SortField.of("name", SortDirection.ASC),
        SortField.of("price", SortDirection.DESC)
    ))
    .build();

// Conversão para Panache
Page panachePage = request.toPanachePage();
Sort panacheSort = request.toPanacheSort();
```

#### PageMetadata
Metadados de paginação (número da página, total de elementos, etc.).

#### PageLinks
Links HATEOAS para navegação (self, first, prev, next, last).

### 2. Sort (Ordenação)

#### SortField
Representa um campo de ordenação.

```java
SortField nameSort = SortField.of("name", SortDirection.ASC);
SortField priceSort = SortField.parse("price,desc");
SortField categorySort = SortField.parse("-category"); // minus = DESC
```

#### SortParser
Utilitário para parsing de parâmetros de sort.

```java
// Formatos suportados:
// "name,asc" → campo "name" ascendente
// "price,desc" → campo "price" descendente
// "-price" → campo "price" descendente (prefixo -)
// "name,asc;price,desc" → múltiplos campos (separador ;)

List<SortField> sorts = SortParser.parse("name,asc;price,desc");
```

#### SortValidator
Interface para validar campos sortáveis.

```java
SortValidator validator = new WhitelistSortValidator(
    Set.of("name", "price", "category", "createdAt")
);

boolean isValid = validator.isValidField("name"); // true
validator.validateOrThrow("invalidField"); // lança InvalidSortException
```

### 3. Exception (Tratamento de Erros)

#### Hierarquia de Exceções

- `PaginationException` (base abstrata)
  - `InvalidPageException` (página inválida)
  - `InvalidSizeException` (tamanho inválido)
  - `InvalidSortException` (campo de sort inválido)
  - `PageNotFoundException` (página não encontrada)

#### ProblemDetail (RFC 7807)

```java
// Resposta automática de erro em JSON:
{
  "type": "https://commons.pagination/problems/invalid-sort",
  "title": "Invalid Sort",
  "status": 400,
  "detail": "Field 'invalidField' is not a valid sortable field",
  "instance": "/api/v1/products?sort=invalidField,asc",
  "validFields": ["name", "price", "category"]
}
```

#### GlobalPaginationExceptionHandler
ExceptionMapper que converte automaticamente exceções em Problem Details.

### 4. Util (Utilitários)

#### PageRequestParser
Constrói PageRequest a partir de query parameters.

```java
PageRequest pageRequest = PageRequestParser.from(
    page,      // Integer (nullable)
    size,      // Integer (nullable)
    sort,      // String (nullable)
    validator  // SortValidator
);

// Aplica defaults automaticamente:
// - page: 0 se null ou negativo
// - size: 20 se null ou inválido
// - size: limitado a MAX_SIZE (100)
```

#### PageResponseBuilder
Builder fluente para construir PageResponse.

```java
PageResponse<ProductDTO> response = PageResponseBuilder
    .<Product, ProductDTO>create()
    .entities(productEntities)
    .mapper(this::toDTO)
    .pageRequest(pageRequest)
    .totalElements(totalCount)
    .baseUrl(uriInfo.getRequestUri().toString())
    .build();
```

#### ReactivePaginationHelper
Utilitários para paginação reativa com Mutiny.

```java
// Paginação reativa completa
Uni<PageResponse<ProductDTO>> response = ReactivePaginationHelper.paginate(
    query,           // PanacheQuery<Product>
    pageRequest,     // PageRequest
    this::toDTO,     // Function<Product, ProductDTO>
    baseUrl          // String
);

// Apenas entidades (sem mapeamento)
Uni<PageResponse<Product>> response = ReactivePaginationHelper.paginateEntities(
    query,
    pageRequest,
    baseUrl
);

// Página vazia
Uni<PageResponse<ProductDTO>> empty = ReactivePaginationHelper.emptyPage(
    pageRequest,
    baseUrl
);
```

### 5. Resource (Recursos JAX-RS)

#### PageableResource
Interface marker com anotações OpenAPI.

```java
@Path("/api/v1/products")
public class ProductResource implements PageableResource {

    @GET
    @PageableResource.PageableEndpoint  // Documenta automaticamente no Swagger
    public Uni<PageResponse<ProductDTO>> list(
        @QueryParam("page") int page,
        @QueryParam("size") int size,
        @QueryParam("sort") String sort
    ) {
        // Implementation...
    }
}
```

## 🔧 Exemplos Avançados

### Paginação com Filtros

```java
@GET
public Uni<PageResponse<ProductDTO>> search(
    @QueryParam("category") String category,
    @QueryParam("minPrice") Double minPrice,
    @QueryParam("page") Integer page,
    @QueryParam("size") Integer size,
    @QueryParam("sort") String sort
) {
    PageRequest pageRequest = PageRequestParser.from(
        page, size, sort,
        new WhitelistSortValidator(Set.of("name", "price"))
    );

    // Construir query dinâmica
    PanacheQuery<Product> query = Product.find(
        "category = ?1 and price >= ?2",
        pageRequest.toPanacheSort(),
        category,
        minPrice
    );

    return ReactivePaginationHelper.paginate(
        query,
        pageRequest,
        this::toDTO,
        uriInfo.getRequestUri().toString()
    );
}
```

### Paginação Customizada

```java
@GET
public Uni<PageResponse<ProductDTO>> customPagination(
    @QueryParam("page") Integer page,
    @QueryParam("size") Integer size
) {
    PageRequest pageRequest = PageRequestParser.from(page, size);

    // Buscar dados customizados
    Uni<List<Product>> contentUni = myCustomQuery(pageRequest);
    Uni<Long> countUni = myCustomCount();

    return ReactivePaginationHelper.paginateCustom(
        contentUni,
        countUni,
        pageRequest,
        this::toDTO,
        uriInfo.getRequestUri().toString()
    );
}
```

### Tratamento de Erros Customizado

```java
@Provider
public class CustomPaginationExceptionHandler extends GlobalPaginationExceptionHandler {

    @Override
    public Response toResponse(PaginationException exception) {
        // Lógica customizada antes
        logCustomMetrics(exception);

        // Chama implementação padrão
        return super.toResponse(exception);
    }
}
```

## 📝 Convenções

### Parâmetros de Query

- `page`: Número da página (zero-based, padrão: 0)
- `size`: Tamanho da página (padrão: 20, máximo: 100)
- `sort`: Critérios de ordenação (formato: "field,direction")

### Formatos de Sort

- `name,asc` - campo "name" ascendente
- `price,desc` - campo "price" descendente
- `-price` - campo "price" descendente (atalho)
- `name,asc;price,desc` - múltiplos campos

### HTTP Status Codes

- `200 OK` - Página retornada com sucesso
- `400 Bad Request` - Parâmetros inválidos
- `404 Not Found` - Página não encontrada

## ⚙️ Configuração

### Valores Padrão

Você pode customizar os valores padrão criando constantes em sua aplicação:

```java
public class PaginationConfig {
    public static final int DEFAULT_PAGE_SIZE = 50;
    public static final int MAX_PAGE_SIZE = 200;
}
```

### Validação Customizada

```java
public class CustomSortValidator implements SortValidator {

    @Override
    public boolean isValidField(String field) {
        // Sua lógica de validação
        return myAllowedFields.contains(field);
    }
}
```

## 🧪 Testes

```java
@QuarkusTest
class ProductResourceTest {

    @Test
    void shouldReturnPaginatedProducts() {
        given()
            .queryParam("page", 0)
            .queryParam("size", 10)
            .queryParam("sort", "name,asc")
        .when()
            .get("/api/v1/products")
        .then()
            .statusCode(200)
            .body("page.number", is(0))
            .body("page.size", is(10))
            .body("content.size()", lessThanOrEqualTo(10))
            .body("links.self", notNullValue());
    }

    @Test
    void shouldReturnBadRequestForInvalidSort() {
        given()
            .queryParam("sort", "invalidField,asc")
        .when()
            .get("/api/v1/products")
        .then()
            .statusCode(400)
            .body("type", containsString("invalid-sort"))
            .body("validFields", notNullValue());
    }
}
```

## 📚 Referências

- [RFC 7807 - Problem Details for HTTP APIs](https://tools.ietf.org/html/rfc7807)
- [HATEOAS](https://en.wikipedia.org/wiki/HATEOAS)
- [Quarkus Documentation](https://quarkus.io/guides/)
- [SmallRye Mutiny](https://smallrye.io/smallrye-mutiny/)
- [Hibernate Reactive Panache](https://quarkus.io/guides/hibernate-reactive-panache)

## 🤝 Contribuindo

Contribuições são bem-vindas! Por favor:

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## 📄 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

## ✨ Autores

**Commons Pagination Library Team**

---

**Desenvolvido com ❤️ usando Quarkus**
