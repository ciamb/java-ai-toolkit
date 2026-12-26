## Insert

The calling service opens the transaction. This example explicitly flushes the insert and returns an entity reference using the project's JPA API.

```java
@ApplicationScoped
public class DogInsertRepositoryJpa implements DogInsertRepository {
    
    private final EntityManager em;

    @Inject
    public DogInsertRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public DogEntity insert(DogEntity dogEntity) {
        em.persist(dogEntity);
        em.flush();
        return em.getReference(dogEntity);
    }
}
```

## Update

The service loads and modifies the managed entity in a single transaction. Calling `flush()` synchronizes pending changes in the persistence context with the database. The transaction commits at the service boundary.

```java
@ApplicationScoped
public class DogUpdateRepositoryJpa implements DogUpdateRepository {
    
    private final EntityManager em;

    @Inject
    public DogUpdateRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public void update() {
        em.flush();
    }
}
```
