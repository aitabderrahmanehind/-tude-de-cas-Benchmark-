package org.example.a_jersyapp.ressources;

import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.a_jersyapp.entities.Department;
import org.example.a_jersyapp.entities.Product;
import org.example.a_jersyapp.repositories.DepartmentRepository;
import org.example.a_jersyapp.repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

/**
 * Ressource REST pour la gestion des produits.
 * Optimisée pour les benchmarks de performance.
 */
@Component
@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private static final Logger logger = LoggerFactory.getLogger(ProductResource.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @GET
    public Response getProducts(
            @QueryParam("departmentId") Long departmentId,
            @DefaultValue("0") @QueryParam("page") int page,
            @DefaultValue("20") @QueryParam("size") int size,
            @DefaultValue("baseline") @QueryParam("mode") String mode) {

        logger.debug("⏱️ [Jersey] Fetching products - Mode: {}, Dept: {}", mode, departmentId);
        PageRequest pageable = PageRequest.of(page, size);
        Page<Product> productPage;

        boolean useJoin = "join-fetch".equalsIgnoreCase(mode) || "join-filter".equalsIgnoreCase(mode);

        if (departmentId != null) {
            if (useJoin) {
                productPage = productRepository.findByDepartmentIdWithDepartmentJoinFetch(departmentId, pageable);
            } else {
                productPage = productRepository.findByDepartment_Id(departmentId, pageable);
            }
        } else {
            if (useJoin) {
                productPage = productRepository.findAllWithDepartmentJoinFetch(pageable);
            } else {
                productPage = productRepository.findAll(pageable);
            }
        }
        return Response.ok(productPage.getContent()).build();
    }

    @GET
    @Path("/{id}")
    public Response getProductById(@PathParam("id") Long id) {
        return productRepository.findById(id)
                .map(product -> Response.ok(product).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createProduct(@Valid Product product) {
        if (product.getId() != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("ID must be null for a new product.")
                    .build();
        }

        if (product.getDepartment() != null && product.getDepartment().getId() != null) {
            Department department = departmentRepository.findById(product.getDepartment().getId())
                    .orElseThrow(() -> new WebApplicationException(
                            "Department with ID " + product.getDepartment().getId() + " not found",
                            Response.Status.NOT_FOUND));
            product.setDepartment(department);
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Department is required")
                    .build();
        }

        Product savedProduct = productRepository.save(product);
        return Response.status(Response.Status.CREATED).entity(savedProduct).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateProduct(@PathParam("id") Long id, @Valid Product productData) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    productData.setId(id);
                    if (productData.getDepartment() != null && productData.getDepartment().getId() != null) {
                        departmentRepository.findById(productData.getDepartment().getId())
                                .ifPresent(productData::setDepartment);
                    } else {
                        productData.setDepartment(existingProduct.getDepartment());
                    }

                    Product updatedProduct = productRepository.save(productData);
                    return Response.ok(updatedProduct).build();
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") Long id) {
        if (!productRepository.existsById(id)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        productRepository.deleteById(id);
        return Response.noContent().build();
    }
}