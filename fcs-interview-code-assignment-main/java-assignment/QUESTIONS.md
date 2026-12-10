# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Right now there are three different styles in the same code base:

- Store uses the Panache Active Record pattern (Store extends PanacheEntity and the
  resource calls Store.findById(), store.persist() directly).
- Product uses the Panache Repository pattern (ProductRepository).
- Warehouse uses a ports-and-adapters setup: a domain model, a WarehouseStore port,
  a separate DbWarehouse entity and a repository that maps between them.

Each of these works, but having all three makes the code harder to follow for someone
new to the project, because the "right way" depends on which package you are in.

If I maintained this code base, I would pick one approach and move towards it step by
step, not in one big rewrite. My choice would be the repository pattern, because:

- It keeps database access out of the entities and REST resources.
- It is easy to replace with a mock or in-memory version in unit tests.
- It still uses Panache, so it is not much more code than Active Record.

For Store, I would move the database calls out of StoreResource into a
StoreRepository. For Warehouse, I would keep the current structure, since it has real
business rules and the separation between domain and database pays off there. For a
simple CRUD entity like Product, the full ports-and-adapters setup would be too much,
so a plain repository is enough.

I would also keep using one consistent way of handling errors. Today the Warehouse
use cases throw WebApplicationException, which ties the domain logic to JAX-RS.
Given more time, I would replace that with small domain exceptions and map them to
HTTP status codes in one ExceptionMapper.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Generating code from an OpenAPI file (API-first):

Pros:
- The contract is written down before the code, so other teams or a frontend can
  start working from it early.
- The spec and the code can't drift apart, because the interface is generated from it.
- Documentation and client generation come almost for free.

Cons:
- The generated interface limits what you can do. For example, the create warehouse
  endpoint returns a Warehouse object, so it can't return 201 Created, even though
  the spec says 201. Fixing that means changing the spec or the generator settings.
- Extra build step and tooling to understand, and generated code is less pleasant to
  debug.
- Small changes need an update to the YAML file first.

Writing the endpoints directly (code-first):

Pros:
- Faster to start with and very flexible.
- Everything is in plain Java, easy to read and change.
- The spec can still be generated from the code (e.g. with smallrye-openapi).

Cons:
- Easy for the actual behaviour and the documentation to get out of sync.
- The API design is often decided while coding, not discussed upfront.

My choice: for APIs that other teams or systems depend on, I would go API-first,
like Warehouse, because a stable and agreed contract matters more than speed there.
For small internal endpoints, code-first is fine. Most importantly, I would choose one
approach for the project and use it consistently, instead of mixing both without a
clear reason.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would focus on where the business rules and risks are, not on reaching a coverage
number.

1. Unit tests for the Warehouse use cases (highest priority).
   This is where the real logic is: business unit code checks, location validation,
   maximum number of warehouses, capacity and stock rules, and the replace flow.
   These tests are fast, don't need a database, and can use simple in-memory fakes
   for WarehouseStore and LocationResolver. Each validation rule should have at least
   one passing and one failing case.

2. Integration tests for the REST endpoints.
   A smaller number of @QuarkusTest / integration tests that call the real endpoints
   with a real database (Dev Services). They check that everything works together:
   HTTP status codes, JSON mapping, transactions, and that archived warehouses are no
   longer listed. I would cover the main happy paths and a few important error cases,
   not every combination, since those are already covered by the unit tests.

3. Specific tests for risky behaviour.
   For example, for Store: a test that checks the legacy system is only called after a
   successful commit, and not called when the transaction fails.

Simple CRUD code like Product gets basic endpoint tests only.

To keep the tests useful over time:
- Run all tests in the CI pipeline on every pull request, so a failing test blocks
  the merge.
- Add a test for every bug that is fixed, so it doesn't come back.
- Use a coverage tool like JaCoCo to spot untested areas, but treat the number as a
  hint, not a target.
- Keep tests fast and independent of each other, otherwise people stop running them.
```
