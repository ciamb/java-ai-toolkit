# Controller implementation examples

## Quarkus

The resource implementation and the delegate implement the same interface.
The resource declares the HTTP endpoint and forwards the call to the delegate.
The delegate calls the service and wraps its result in a JAX-RS response.

### Resource interface

```java
package com.example.catalog.resources.v1.breed;

import jakarta.ws.rs.core.Response;

public interface RetrieveRegisteredBreedResource {
    Response retrieveRegisteredBreeds();
}
```

### Delegate

The synchronous example assumes that the existing service returns the response
body directly.

```java
package com.example.catalog.resources.v1.breed.delegate;

import com.example.catalog.resources.v1.breed.RetrieveRegisteredBreedResource;
import com.example.catalog.service.breed.ReadRegisteredBreedService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class RetrieveRegisteredBreedDelegate implements RetrieveRegisteredBreedResource {
    private final ReadRegisteredBreedService readRegisteredBreedService;

    @Inject
    public RetrieveRegisteredBreedDelegate(ReadRegisteredBreedService readRegisteredBreedService) {
        this.readRegisteredBreedService = readRegisteredBreedService;
    }

    @Override
    public Response retrieveRegisteredBreeds() {
        var breeds = readRegisteredBreedService.readRegisteredBreeds();
        return Response.ok(breeds).build();
    }
}
```

### Resource implementation

The role names, documentation constants, and error schema belong to the example
module's HTTP contract.

```java
package com.example.catalog.resources.v1.breed.impl;

import com.example.catalog.api.error.ApiError;
import com.example.catalog.resources.openapi.CatalogOpenApiDoc;
import com.example.catalog.resources.v1.breed.RetrieveRegisteredBreedResource;
import com.example.catalog.resources.v1.breed.delegate.RetrieveRegisteredBreedDelegate;
import com.example.catalog.resources.v1.breed.response.BreedListResponse;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.headers.Header;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.ExampleObject;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path(CatalogOpenApiDoc.Breed.PATH)
@Produces(MediaType.APPLICATION_JSON)
@Tag(
        name = CatalogOpenApiDoc.Breed.TAG_NAME,
        description = CatalogOpenApiDoc.Breed.TAG_DESCRIPTION
)
public class RetrieveRegisteredBreedResourceImpl implements RetrieveRegisteredBreedResource {

    private final RetrieveRegisteredBreedDelegate retrieveRegisteredBreedDelegate ;

    @Inject
    public RetrieveRegisteredBreedResourceImpl(RetrieveRegisteredBreedDelegate retrieveRegisteredBreedDelegate) {
        this.retrieveRegisteredBreedDelegate = retrieveRegisteredBreedDelegate;
    }

    @Override
    @GET
    @RolesAllowed({"USER", "ADMIN"})
    @Operation(
            operationId = "retrieveRegisteredBreeds",
            summary = "List registered breeds",
            description = "Requires the USER or ADMIN role."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Breeds sorted by name. An empty catalog returns an empty breeds array.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = BreedListResponse.class),
                            examples = {
                                    @ExampleObject(
                                            name = "catalogWithBreeds",
                                            value = """
                                                    {
                                                      "breeds": [
                                                        {"breedId": 3, "name": "Labrador Retriever"},
                                                        {"breedId": 7, "name": "Poodle"}
                                                      ]
                                                    }
                                                    """),
                                    @ExampleObject(
                                            name = "emptyCatalog",
                                            value = """
                                                    {"breeds":[]}
                                                    """)
                            })),
            @APIResponse(
                    responseCode = "401",
                    description = "The token is missing, invalid, or expired.",
                    headers = @Header(
                            name = "WWW-Authenticate",
                            schema = @Schema(type = SchemaType.STRING, examples = {"Bearer"})),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = ApiError.class))),
            @APIResponse(
                    responseCode = "403",
                    description = "The authenticated caller lacks a required role.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = ApiError.class))),
            @APIResponse(
                    responseCode = "500",
                    description = "An unexpected error occurred.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = ApiError.class)))
    })
    public Response retrieveRegisteredBreeds() {
        return retrieveRegisteredBreedDelegate.retrieveRegisteredBreeds();
    }
}
```

## Spring Boot

This module's controller calls an existing service directly and returns the
list for Spring to serialize.

```java
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
class BookController {
    private final ReadAllBooksService readAllBooksService;

    BookController(ReadAllBooksService readAllBooksService) {
        this.readAllBooksService = readAllBooksService;
    }

    @GetMapping
    List<Book> findAll() {
        return readAllBooksService.findAll();
    }
}
```

## Read by path ID

This Spring Boot module already maps `DogNotFoundException` to HTTP 404. The controller passes the numeric path parameter to the [existing service contract](../../create-new-service/examples/read/interface.md#read-by-id). Spring handles conversion failures according to the module's error configuration.

```java
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dogs")
class DogDetailsController {
    private final DogDetailsService dogDetailsService;

    DogDetailsController(DogDetailsService dogDetailsService) {
        this.dogDetailsService = dogDetailsService;
    }

    @GetMapping("/{id}")
    DogDto readDogDetails(@PathVariable("id") Integer id) {
        return dogDetailsService.readDogDetails(id);
    }
}
```
