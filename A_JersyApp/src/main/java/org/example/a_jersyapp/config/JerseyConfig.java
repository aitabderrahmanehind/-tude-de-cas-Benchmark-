package org.example.a_jersyapp.config;

import org.example.a_jersyapp.ressources.DepartmentResource;
import org.example.a_jersyapp.ressources.ProductResource;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Jersey pour l'enregistrement des ressources REST.
 */
@Configuration
public class JerseyConfig extends ResourceConfig {

    public JerseyConfig() {
        register(DepartmentResource.class);
        register(ProductResource.class);
    }
}
