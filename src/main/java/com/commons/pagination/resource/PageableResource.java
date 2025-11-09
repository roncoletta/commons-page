package com.commons.pagination.resource;

import org.eclipse.microprofile.openapi.annotations.enums.ParameterIn;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marker interface for JAX-RS resources that support pagination.
 *
 * <p>This interface provides constants and annotations for documenting
 * paginated endpoints in OpenAPI/Swagger documentation. Resources that
 * implement this interface signal that they support standard pagination
 * parameters.</p>
 *
 * <p><b>Standard Pagination Parameters:</b></p>
 * <ul>
 *   <li>page: Page number (zero-based, default: 0)</li>
 *   <li>size: Page size (default: 20, max: 100)</li>
 *   <li>sort: Sort criteria (format: "field,direction" or "-field")</li>
 * </ul>
 *
 * <p><b>Usage Example:</b></p>
 * <pre>{@code
 * @Path("/api/v1/products")
 * @Produces(MediaType.APPLICATION_JSON)
 * public class ProductResource implements PageableResource {
 *
 *     @GET
 *     @PageableResource.PageableEndpoint
 *     public Uni<PageResponse<ProductDTO>> list(
 *         @QueryParam("page") @DefaultValue("0") int page,
 *         @QueryParam("size") @DefaultValue("20") int size,
 *         @QueryParam("sort") String sort
 *     ) {
 *         // Implementation...
 *     }
 * }
 * }</pre>
 *
 * @author Commons Pagination Library
 * @version 1.0.0
 */
public interface PageableResource {

    /**
     * Description for the 'page' query parameter.
     */
    String PAGE_DESCRIPTION =
        "Page number (zero-based). The first page is 0.";

    /**
     * Description for the 'size' query parameter.
     */
    String SIZE_DESCRIPTION =
        "Number of items per page. Maximum allowed: 100.";

    /**
     * Description for the 'sort' query parameter.
     */
    String SORT_DESCRIPTION =
        "Sort criteria in the format: field,direction or -field. " +
        "Examples: 'name,asc', '-price' (descending), 'name,asc;price,desc' (multiple fields). " +
        "Supported directions: asc, desc.";

    /**
     * Default page number.
     */
    int DEFAULT_PAGE = 0;

    /**
     * Default page size.
     */
    int DEFAULT_SIZE = 20;

    /**
     * Maximum page size.
     */
    int MAX_SIZE = 100;

    /**
     * Annotation to mark a JAX-RS method as a pageable endpoint.
     *
     * <p>This annotation automatically adds OpenAPI documentation for
     * standard pagination parameters (page, size, sort).</p>
     *
     * <p><b>Usage Example:</b></p>
     * <pre>{@code
     * @GET
     * @PageableEndpoint
     * public Uni<PageResponse<ProductDTO>> list(
     *     @QueryParam("page") int page,
     *     @QueryParam("size") int size,
     *     @QueryParam("sort") String sort
     * ) {
     *     // Implementation...
     * }
     * }</pre>
     */
    @Target({ElementType.METHOD})
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "page",
        in = ParameterIn.QUERY,
        description = PAGE_DESCRIPTION,
        required = false,
        schema = @Schema(
            type = SchemaType.INTEGER,
            minimum = "0",
            defaultValue = "0",
            example = "0"
        )
    )
    @Parameter(
        name = "size",
        in = ParameterIn.QUERY,
        description = SIZE_DESCRIPTION,
        required = false,
        schema = @Schema(
            type = SchemaType.INTEGER,
            minimum = "1",
            maximum = "100",
            defaultValue = "20",
            example = "20"
        )
    )
    @Parameter(
        name = "sort",
        in = ParameterIn.QUERY,
        description = SORT_DESCRIPTION,
        required = false,
        schema = @Schema(
            type = SchemaType.STRING,
            example = "name,asc"
        )
    )
    @interface PageableEndpoint {
    }

    /**
     * Annotation for documenting the page parameter specifically.
     *
     * <p>Use this when you need finer control over parameter documentation.</p>
     */
    @Target({ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "page",
        in = ParameterIn.QUERY,
        description = PAGE_DESCRIPTION,
        required = false,
        schema = @Schema(
            type = SchemaType.INTEGER,
            minimum = "0",
            defaultValue = "0"
        )
    )
    @interface PageParam {
    }

    /**
     * Annotation for documenting the size parameter specifically.
     *
     * <p>Use this when you need finer control over parameter documentation.</p>
     */
    @Target({ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "size",
        in = ParameterIn.QUERY,
        description = SIZE_DESCRIPTION,
        required = false,
        schema = @Schema(
            type = SchemaType.INTEGER,
            minimum = "1",
            maximum = "100",
            defaultValue = "20"
        )
    )
    @interface SizeParam {
    }

    /**
     * Annotation for documenting the sort parameter specifically.
     *
     * <p>Use this when you need finer control over parameter documentation.</p>
     */
    @Target({ElementType.PARAMETER})
    @Retention(RetentionPolicy.RUNTIME)
    @Parameter(
        name = "sort",
        in = ParameterIn.QUERY,
        description = SORT_DESCRIPTION,
        required = false,
        schema = @Schema(type = SchemaType.STRING)
    )
    @interface SortParam {
    }
}
