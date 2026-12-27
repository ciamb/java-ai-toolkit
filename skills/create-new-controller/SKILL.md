---
name: create-new-controller
description: Create a new Java REST controller or resource when the request is scoped to the HTTP layer, such as exposing an existing service or delegate through a new controller. End-to-end requests spanning layers belong to create-new-api. Adding endpoints to, fixing, and refactoring existing controllers are out of scope.
---

# Java REST controller

Create a new REST controller for the requested HTTP operations.

## Scope and precedence

Follow the explicit request first, the target project's conventions second, and this skill third. Limit code changes to the new controller and its interface when the module uses one. Reuse existing delegates, services, and API types.

## Missing dependencies

Check the target module for a compatible service or delegate and the required request and response types. If a required dependency is missing, stop before editing. Report the missing dependency and its expected contract, and tell the requester to provide it before resuming. Recommend [create-new-service](../create-new-service/SKILL.md) if a new service is needed. Treat that link as guidance for the requester. Do not apply other skills or create dependencies or placeholders as part of this workflow.

## Workflow

1. Inspect the target module's build configuration and nearby controllers to identify the framework, package layout, route versioning, and controller structure. Locate the delegate or service and verify its method signature before using it. If the HTTP contract or dependency is still unclear after inspection, ask for the missing information before writing code.
2. Follow the module's routing conventions. For Quarkus, use the module's Jakarta REST annotations. Create a resource interface and implementation when the module uses that pattern. For Spring Boot, use `@RestController` and follow the module's mapping conventions. Apply the module's conventions for media types, request validation, access control and error responses where applicable.
3. In both Quarkus and Spring Boot, follow the conventions of nearby controllers in the target module when choosing between calling an existing delegate and calling the service directly. Inject the chosen dependency through the constructor and store it in a `private final` field. Forward the operation to that dependency and use a synchronous return type that matches the HTTP contract. Keep business rules and persistence in the existing application layers.
4. Verify the effective HTTP method and path, check for route conflicts, and verify dependency wiring and the declared success and error responses. Check that any access restrictions and OpenAPI declarations match the endpoint's behavior. > Run the affected module's build and relevant existing tests when available.

## Examples

- [Quarkus](examples/implementation.md#quarkus) shows a resource implementation that calls a delegate and documents a JSON response.
- [Spring Boot](examples/implementation.md#spring-boot) shows a controller that calls a service directly.
- [Read by path ID](examples/implementation.md#read-by-path-id) shows how a controller binds an ID and relies on an existing error handler.

## Delivery summary

- List every file added or changed.
- Give the controller's fully qualified class name and each endpoint's Java method signature, HTTP method, effective path, and response contract.
- Identify the delegate or service by its fully qualified type and exact method signature.
- Report build and test outcomes separately, with the reason for any check that did not run.
