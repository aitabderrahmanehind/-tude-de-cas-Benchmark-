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
 * Ressource REST pour la gestion des départements.
 */
@Component
@Path("/departments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DepartmentResource {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentResource.class);

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ProductRepository productRepository;

    @GET
    public Response getDepartments(
            @DefaultValue("0") @QueryParam("page") int page,
            @DefaultValue("20") @QueryParam("size") int size) {

        logger.info("⚡ [Jersey] Listing departments - Page: {}", page);
        Page<Department> departmentPage = departmentRepository.findAll(PageRequest.of(page, size));
        return Response.ok(departmentPage.getContent()).build();
    }

    @GET
    @Path("/{id}")
    public Response getDepartmentById(@PathParam("id") Long id) {
        return departmentRepository.findById(id)
                .map(department -> Response.ok(department).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    public Response createDepartment(@Valid Department department) {
        if (department.getId() != null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("ID must be null for a new department.")
                    .build();
        }
        Department savedDepartment = departmentRepository.save(department);
        return Response.status(Response.Status.CREATED).entity(savedDepartment).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateDepartment(@PathParam("id") Long id, @Valid Department departmentData) {
        return departmentRepository.findById(id)
                .map(existingDepartment -> {
                    departmentData.setId(id);
                    Department updatedDepartment = departmentRepository.save(departmentData);
                    return Response.ok(updatedDepartment).build();
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @DELETE
    @Path("/{id}")
    public Response deleteDepartment(@PathParam("id") Long id) {
        if (!departmentRepository.existsById(id)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        departmentRepository.deleteById(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/products")
    public Response getProductsByDepartment(
            @PathParam("id") Long departmentId,
            @DefaultValue("0") @QueryParam("page") int page,
            @DefaultValue("20") @QueryParam("size") int size) {

        if (!departmentRepository.existsById(departmentId)) {
            return Response.status(Response.Status.NOT_FOUND).entity("Department not found").build();
        }

        logger.debug("🔍 [Jersey] Filtering products by department ID: {}", departmentId);
        Page<Product> productPage = productRepository.findByDepartment_Id(departmentId, PageRequest.of(page, size));
        return Response.ok(productPage.getContent()).build();
    }
}