---
name: create-new-service
description: Create a new Java service in Quarkus or Spring Boot when the request is scoped to the service layer, with one interface and one concrete implementation per operation. End-to-end REST requests spanning layers belong to create-new-api. Adding methods to, fixing, and refactoring existing services are out of scope.
---

# Java service

Write a new service interface and its concrete implementation for each requested operation in the target Quarkus or Spring Boot module.

## Scope and precedence

Limit code changes to the new service interface and implementation. Reuse existing repositories, DTOs, mappers, validators, and domain exceptions where they fit the operation.

Within this scope, follow explicit requirements in the request first, the target project's conventions second, and this skill's conventions and examples third.

## Missing dependencies

If a required dependency is missing after inspection, stop before editing. Report the missing dependency and its expected contract, and tell the requester to provide it before resuming. Recommend [create-new-repository](../create-new-repository/SKILL.md) if a new repository is needed. Treat that link as guidance for the requester. Do not apply other skills or create dependencies or placeholders as part of this workflow.

## Workflow

1. Identify the framework from the target module's build configuration and nearby services. Inspect those services, their callers, and the dependencies needed by the requested operation. If the repository skill supplied a fully qualified interface name and method signatures, locate that interface and verify the contract before using it. Clarify any remaining ambiguity about the target framework, inputs, expected results, or business rules before writing code.
2. Select the relevant example by operation from the table below. If the request specifies an example name or path, use it to identify the sections to read. Apply the target framework's annotations when the example uses the other framework. If no example applies, follow the nearest service conventions in the target project and mention that fallback in the delivery summary.
3. Declare the operation in the interface and implement it by coordinating the existing dependencies. Follow the caller's contract for DTOs, return types, missing records, validation failures, and exception handling. Keep validation and business decisions ahead of entity mutation where the operation permits.
4. Verify that the implementation satisfies the interface, that the framework discovers the service and resolves its dependencies and qualifiers, and that transaction boundaries cover the required repository calls. Check the applicable success and failure paths, including missing records and unchanged updates when the contract defines them. > Run the affected module's build and relevant existing tests when available.

## Examples by operation

| Operation | Interface | Implementation |
| --- | --- | --- |
| Read by ID | [Contract](examples/read/interface.md#read-by-id) | [Quarkus and Spring Boot](examples/read/implementation.md#read-by-id) |
| Read all | [Contract](examples/read/interface.md#read-all) | [Map the list returned by the repository](examples/read/implementation.md#read-all) |
| Validate microchip availability | [Contract](examples/read/interface.md#validate-microchip-availability) | [Check for a conflicting assignment](examples/read/implementation.md#validate-microchip-availability) |
| Insert | [Contract](examples/write/interface.md#insert) | [Validate, resolve a relation, and persist](examples/write/implementation.md#insert) |
| Update | [Contract](examples/write/interface.md#update) | [Lock, validate, and flush a managed update](examples/write/implementation.md#update) |

## Service conventions

- Name the interface after the operation, such as `InsertNewDogService`. Use the `Impl` suffix for the implementation where the module follows that convention. Follow the module's package layout.
- Use constructor injection and store dependencies in `private final` fields. Preserve the qualifiers used by the target module and annotate the implementing method with `@Override`.
- Use the project's transaction boundary for writes. When the service owns the transaction, annotate the public operation with `@Transactional` and keep pessimistic reads, changes to managed entities, and the write or flush in that same transaction.
- Use the project's exception types and persistence exception mapper when applicable. Put the repository call that can raise the persistence error inside the corresponding catch boundary. An explicit flush can surface pending write errors inside that boundary when the contract requires it.
- Return the result directly for synchronous operations. Inject the module's qualified `Clock` when time-dependent rules or timestamps use it.
- Use request validators for rules scoped to the incoming request. When the operation requires validating the complete domain data, map the request to its DTO and pass that DTO to the domain validator.

### Framework annotations

- **Quarkus:** Use CDI's `@ApplicationScoped` on the implementation and `@Inject` on its constructor. Use `jakarta.transaction.Transactional` when the service owns the transaction.
- **Spring Boot:** Use `org.springframework.stereotype.Service` on the implementation and place it in a package covered by the application's component scan. A single constructor can be left unannotated. Use `@Autowired` when Spring needs an explicit choice among multiple constructors. When the service owns the transaction, follow the module's transaction annotation convention, using `org.springframework.transaction.annotation.Transactional` by default.

## Delivery summary

- List every file added or changed.
- Identify each new service interface by its fully qualified name and list its exact method signature for callers.
- Report the build and test status separately. Include the outcome of each check that ran and the reason for any check that did not run.
- Mention when no applicable example was available and the target project's service conventions were used.
