---
name: create-new-repository
description: Create a new Java persistence repository with its own interface and concrete implementation when the request is scoped to the persistence layer. End-to-end REST requests spanning layers belong to create-new-api. Adding methods to, fixing, and refactoring existing repositories are out of scope.
---

# Java repository

Write a new repository interface and its concrete implementation in the Java project identified by the request.

## Scope and precedence

Limit code changes to the new repository interface and implementation, plus entity changes required to register a named query. Use existing repositories as read-only references. Requests to add or change methods in an existing interface or implementation belong to the separate repository modification workflow. Do not create or change services or REST resources.

Within this scope, follow explicit requirements in the request first, the target project's conventions second, and this skill's conventions and examples third. Apply this order to package layout and other implementation choices.

## Missing dependencies

Verify that the target module has the required entity mapping and persistence API. If the entity, required mapping, or persistence dependency is missing, stop before editing. Report the missing prerequisite and its expected contract, and tell the requester to provide it before resuming. Do not apply other skills or create dependencies or placeholders as part of this workflow. Register a new named query as part of the repository implementation when its contract is clear and the entity change is in scope.

## Workflow

1. Inspect the target module to identify the domain types, requested operations, package layout, and persistence dependencies. Find the closest existing repository in the module to understand how implementations are wired and used. If the entity, search criteria, or expected result is still ambiguous after inspection, ask for clarification before writing code.
2. Select the relevant example by operation from the table below. If the request specifies an example name or path, use it to identify the sections to read. If there is no applicable example, follow the nearest repository conventions in the target project and mention that fallback in the delivery summary.
3. Declare the operations needed by the callers in the interface. Implement each operation with the project's persistence APIs and preserve the applicable conventions for return values, missing records, and exceptions. Use the existing registration mechanism when the implementation needs to be discoverable by the application.
4. Verify that the implementation satisfies the interface and that any required wiring is in place. For each named query, check that the constant matches a registered `@NamedQuery` or the project's equivalent declaration and that the selected result matches the Java result type. Verify that every parameter declared by the query is bound on every execution path before the query runs. Check that each binding matches a declared parameter by name or position and uses a value of the expected type. If the operation requires a new query, register it using the target project's conventions. Run the affected module's build or relevant existing tests when available.

## Examples by operation

| Operation | Interface | Implementation |
| --- | --- | --- |
| Read by ID | [Contract](examples/read/interface.md#read-by-id) | [Quarkus and Spring Boot](examples/read/implementation.md#read-by-id) |
| Read all | [Contract](examples/read/interface.md#read-all) | [Ordered query](examples/read/implementation.md#read-all) |
| Read for update | [Contract](examples/read/interface.md#read-for-update) | [Pessimistic lock](examples/read/implementation.md#read-for-update) |
| Check existence | [Contract](examples/read/interface.md#check-existence) | [Typed count query](examples/read/implementation.md#check-existence) |
| Check existence | [Contract](examples/read/interface.md#check-existence) | [Typed count query](examples/read/implementation.md#check-existence) |
| Insert | [Contract](examples/write/interface.md#insert) | [Insert and flush](examples/write/implementation.md#insert) |
| Update | [Contract](examples/write/interface.md#update) | [Flush a managed update](examples/write/implementation.md#update) |

## Conventions for JPA repositories

- Give each interface a name that describes its operation, such as `ReadDogByIdRepository`. In the example layout, read interfaces live under `repository.<entity>.read`, write interfaces under `repository.<entity>.write`, and implementations in their respective `jpa` subpackages with the `Jpa` suffix.
- Inject `EntityManager` through the constructor, store it in a `private final` field, and annotate the implementing method with `@Override`.
- Match the persistence API version and import namespace used by the target module. For a lookup by ID, use the entity's ID type and return `Optional<Entity>`. The named-query example binds the ID by name, limits the query to one result, and converts the list to an `Optional`. For a multi-result query, return an empty list when there are no matches.
- Use typed named queries and keep query names in entity constants when the project follows that convention. Keep one chained call per line when the query expression wraps.
- Follow the target project's transaction boundaries for writes and locking. A pessimistic lookup used for an update must run in the same transaction as the update. Apply an explicit `flush()` when the operation needs pending changes synchronized before commit.

### Framework annotations

- **Quarkus:** Use CDI's `@ApplicationScoped` on the implementation and `@Inject` on the constructor, as shown in the Quarkus examples.
- **Spring Boot:** Use Spring's `@Repository` on the implementation. A single constructor can be left unannotated. Use `@Autowired` to identify the injection constructor when Spring needs an explicit choice among multiple constructors.

## Delivery summary

- List every file added or changed, including any entity changed to register a named query.
- Identify the repository interface by its fully qualified name and list its exact method signatures so the `service` skill can use the contract.
- Report the build and test status separately. Include the outcome of each check that ran and the reason for any check that did not run.
- Mention when no applicable example was available and the target project's repository conventions were used.
