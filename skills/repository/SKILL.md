---
name: repository
description: Create a Java persistence repository by writing its interface and implementation in the user's coding style. Use when asked to add a repository or DAO to a Java application.
---

# Java repository

Write the repository interface and its concrete implementation in the Java project identified by the request.

1. Inspect the target module to identify the domain types, requested operations, package layout, and persistence dependencies. Find the closest existing repository in the module to understand how implementations are wired and used.
2. Read the most relevant interface and implementation pair under [`examples/`](examples/), relative to this skill. Prefer a pair that uses the target project's persistence technology and covers similar operations. Use it to match the user's conventions for names, signatures, class structure, formatting, and error handling. Use the target project to resolve integration details and any conventions the examples leave open. If the directory has no applicable example, follow the nearest repository conventions in the target project and mention that fallback in the delivery summary.
3. Declare the operations needed by the callers in the interface. Implement each operation with the project's persistence APIs and preserve the applicable conventions for return values, missing records, and exceptions. Use the existing registration mechanism when the implementation needs to be discoverable by the application.
4. Verify that the implementation satisfies the interface and that any required wiring is in place. Run the affected module's build or relevant existing tests when available.

## Conventions for a JPA lookup by ID

Read [interface.md](examples/interface.md) and [implementation.md](examples/implementation.md) when adding a similar JPA lookup. The implementation example uses Quarkus CDI annotations. Adapt component registration and injection to the target framework.

- Give the interface a name that describes its operation, such as `ReadDogByIdRepository`. Put it under `repository.<entity>.read` and place its implementation in the `jpa` subpackage with the `Jpa` suffix.
- Keep the interface focused on the lookup and declare `findById` with the entity's ID type. Return `Optional<Entity>` directly, with an empty `Optional` representing a missing record.
- Inject `EntityManager` through the constructor, store it in a `private final` field, and annotate the implementing method with `@Override`.
- Use a typed named query with the query name constant on the entity. Bind the ID as a named parameter and use `getResultStream().findFirst()` for the optional result. Keep the query chain readable with one chained call per line when it wraps.

### Framework annotations

- **Quarkus:** Use CDI's `@ApplicationScoped` on the implementation and `@Inject` on the constructor, as shown in the example.
- **Spring Boot:** Use Spring's `@Repository` on the implementation. A single constructor can be left unannotated. Use `@Autowired` to identify the injection constructor when Spring needs an explicit choice among multiple constructors.
