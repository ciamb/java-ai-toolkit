---
name: create-new-api
description: Coordinate an end-to-end Java REST operation that requires a new controller and work or reuse decisions in the service or repository layers. Use for API requests that span layers, including when inspection shows an existing service can satisfy the operation. Requests scoped to one layer or operations that belong in an existing controller are out of scope.
---

# New Java REST API

## When to use

Choose by the requested deliverable. Use this skill if the requester asks for a working REST operation and includes lower-layer work or leaves the choice of lower-layer components to the implementation. A compatible existing service may make the controller the only new class in the final plan.

For a request explicitly scoped to a new controller, service, or repository, use the corresponding creation skill. A missing prerequisite in a single-layer request calls for reporting the blocker and waiting. It does not expand the request into an end-to-end API.

## Scope and precedence

Follow the explicit request first, the target project's conventions second, and this skill third. Apply the linked skills for implementation. Keep existing controller, service, and repository contracts intact. Related changes allowed by a linked skill, such as registering a named query, must stay within the request's scope.

An end-to-end request can cover a new controller and the new services or repositories needed for it. Include a missing supporting component, such as a DTO, mapper, or delegate, only when the request covers its creation and its contract is clear. If a necessary change belongs outside the linked skills, agree on how it will be handled as separate work.

## Workflow

1. Inspect the target module, its route and controller conventions, and the requested HTTP and business contracts. If an existing controller is the appropriate home for the operation, report its fully qualified name and stop before changing any files. If information needed to decide the controller or implement the API is still missing after inspection, ask a focused question before editing.
2. Inspect existing service and repository contracts, implementations, and callers. Reuse an existing service directly if it already fulfills the operation and fits the module's wiring. Otherwise, plan a new service interface and implementation that compose existing services or repositories as appropriate. Reuse a broader read for filtering or sorting when it supplies the required data with suitable cost and preserves the API contract. Prefer a targeted data access operation when a broad read would transfer unnecessary data for an existence check or would produce incorrect paging. Reuse an existing targeted operation when available.
3. Keep the project read-only until you have shared a concise implementation plan with the requester. Include the target module, HTTP method, effective path, and request and response contracts. For each layer, identify the types to reuse or create, the method signatures that connect the layers, and the reason for each choice. List the files to add or change, including any related changes, and the checks you will run. For each unresolved dependency, identify the affected layer, the expected contract, and what decision or authorization is missing. If unresolved dependencies, ambiguities, or required approvals remain, ask a focused question and wait for an answer before editing. Otherwise, proceed directly after sharing the plan.
4. Coordinate the linked skills in dependency order, skipping layers that can be reused. Before applying each skill, verify that its required dependencies are already available from the project or a completed step in the plan. If a skill reports a missing dependency, handle it here before resuming that skill. If implementation reveals a change to the planned files, contracts, or scope, share the revised plan before making the affected edits and resolve any new blockers or required approvals.
   - Apply [create-new-repository](../create-new-repository/SKILL.md) when a new persistence operation is needed. Give it the entity, query criteria, and expected result.
   - Apply [create-new-service](../create-new-service/SKILL.md) when the operation needs a new service. Give it the business contract and verified dependency types, method signatures, and applicable qualifiers.
   - Apply [create-new-controller](../create-new-controller/SKILL.md) with the HTTP contract and the verified service or delegate type and method signature.
5. Verify the complete path from the effective route through the service to persistence. Check for route conflicts, verify dependency wiring and contract compatibility, and check the operation's expected results and relevant edge cases. Run the affected module's build and relevant existing tests when available.

See the [examples](examples/implementation.md) for planning an endpoint that reuses a service, reuses a broad read, or requires a targeted repository.

## Delivery summary

- List files added or changed and explain each reuse or creation decision.
- Give the controller's fully qualified name, Java method signature, HTTP method, effective path, and response contract. Give the fully qualified types and exact method signatures of the service or delegate and any repository used by the operation.
- Report build and test outcomes separately and explain any checks that could not run.
