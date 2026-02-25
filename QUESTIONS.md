# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Yes. The codebase currently uses three different data access patterns:
- Product uses PanacheRepository (repository pattern with injected repository bean)
- Store extends PanacheEntity (active record pattern with static methods like Store.findById())
- Warehouse uses a custom WarehouseRepository that implements a domain port (WarehouseStore) and PanacheRepository

I would refactor towards the Warehouse approach (repository implementing a domain port) for all entities. Reasons:

1. Consistency: Having one pattern across the codebase reduces cognitive load for developers.
2. Testability: The port/adapter approach makes it easy to swap implementations for testing (e.g., in-memory stores for unit tests) without needing a running database.
3. Separation of concerns: The active record pattern (Store) couples the entity to persistence logic, mixing domain and infrastructure concerns. The repository pattern keeps these separate.
4. Hexagonal architecture alignment: The port interface (WarehouseStore) allows the domain layer to remain independent of persistence technology, which is the goal of the hexagonal architecture already partially applied here.

The PanacheEntity approach (Store) is the one I'd refactor first, since static method calls like Store.findById() cannot be mocked and make unit testing the StoreResource difficult.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
OpenAPI spec-first (Warehouse approach):
Pros:
- Contract-driven: the API spec serves as a single source of truth shared between frontend/backend teams
- Auto-generated code ensures the implementation matches the spec exactly
- Better documentation: the spec doubles as API documentation
- Enables parallel development: frontend teams can start coding against the spec before the backend is ready
Cons:
- Added complexity: requires build plugin configuration and understanding of code generation
- Less flexibility: changes require updating the YAML spec first, then regenerating
- Generated code can feel rigid and may not follow project conventions
- Debugging can be harder when tracing through generated interfaces

Code-first (Product/Store approach):
Pros:
- Simpler to get started: just write the JAX-RS annotated class directly
- Full control over the code structure and conventions
- Easier to iterate quickly during early development
- No build-time code generation step
Cons:
- No formal API contract: the spec is implicit in the code
- Harder to keep documentation in sync with implementation
- Risk of accidental breaking changes to the API

My choice: I would use the spec-first approach for stable, externally consumed APIs and code-first for internal or rapidly evolving endpoints. For this project, I'd standardize on spec-first since it enforces discipline and ensures a clear contract. However, I'd complement it with integration tests to validate the actual behavior.
```
----
3. Given that you have limited time and resources for implementing tests for this project, what would be your approach/plan implementing those? Why?

**Answer:**
```txt
I would prioritize tests in this order:

1. Unit tests for domain use cases (highest priority): These test the core business logic (CreateWarehouseUseCase, ReplaceWarehouseUseCase, ArchiveWarehouseUseCase) with in-memory test doubles. They are fast, isolated, and cover the most critical validation rules. A bug here has the highest business impact.

2. Integration tests for REST endpoints: A few key happy-path integration tests (like WarehouseEndpointIT) that verify the full stack works together — HTTP request through REST layer, domain logic, database, and back. These catch wiring issues and configuration problems.

3. Unit tests for adapters (lower priority): Tests for the repository mappings and REST resource mappings. These are mostly mechanical and less likely to contain subtle bugs.

Reasoning: The domain use cases contain the business rules (uniqueness checks, capacity validation, location constraints) that are most prone to bugs and most impactful when they fail. Testing them in isolation with fast-running unit tests gives the best return on investment. Integration tests are slower but necessary to verify everything wires together correctly. I would skip testing trivial code (getters/setters, simple CRUD without logic) and focus test effort on code with conditional logic and validation.
```