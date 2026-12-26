---
name: create-new-api
description: Coordinate a new Java REST API that requires a new controller, reusing existing services and repositories where they fit and creating only missing layers. Use for API requests spanning implementation decisions across layers. Requests that belong in an existing controller or target a single layer are out of scope.
---

# New Java REST API

## Scope and precedence

Follow the explicit request first, the target project's conventions second, and this skill third. Apply the linked skills for implementation. Keep existing controller, service, and repository contracts intact. Related changes allowed by a linked skill, such as registering a named query, must stay within the request's scope.

## Workflow

1. Inspect the target module, its route and controller conventions, and the requested HTTP and business contracts. If an existing controller is the appropriate home for the operation, report its fully qualified name and stop before changing any files. If information needed to decide the controller or implement the API is still missing after inspection, ask a focused question before editing.
2. Inspect existing service and repository contracts, implementations, and callers. Reuse an existing service directly if it already fulfills the operation and fits the module's wiring. Otherwise, plan a new service interface and implementation that compose existing services or repositories as appropriate. Reuse a broader read for filtering or sorting when it supplies the required data with suitable cost and preserves the API contract. Prefer a targeted data access operation when a broad read would transfer unnecessary data for an existence check or would produce incorrect paging. Reuse an existing targeted operation when available.
3. Apply the relevant skills in dependency order, skipping layers that can be reused.
   - Apply [create-new-repository](../create-new-repository/SKILL.md) when a new persistence operation is needed. Give it the entity, query criteria, and expected result.
   - Apply [create-new-service](../create-new-service/SKILL.md) when the operation needs a new service. Give it the business contract and verified dependency types, method signatures, and applicable qualifiers.
   - Apply [create-new-controller](../create-new-controller/SKILL.md) with the HTTP contract and the verified service or delegate type and method signature. If the project requires another component and its implementation is outside the linked skills' scope, identify the gap and clarify how to proceed before editing.
4. Verify the complete path from the effective route through the service to persistence. Check for route conflicts, verify dependency wiring and contract compatibility, and check the operation's expected results and relevant edge cases. Run the affected module's build and relevant existing tests when available.

See the [examples](examples/implementation.md) for when to reuse a broad read and when to create a targeted repository.

## Delivery summary

- List files added or changed and explain each reuse or creation decision.
- Give the controller's fully qualified name, Java method signature, HTTP method, effective path, and response contract. Give the fully qualified types and exact method signatures of the service or delegate and any repository used by the operation.
- Report build and test outcomes separately and explain any checks that could not run.
