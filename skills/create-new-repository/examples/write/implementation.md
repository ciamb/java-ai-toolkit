## Insert

The calling service opens the transaction. Pass a new entity to `persist()`, flush the insert, and return the same managed instance. This works with Jakarta Persistence versions before 3.2, which introduced the single-argument `getReference(entity)` overload.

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
        return dogEntity;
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
