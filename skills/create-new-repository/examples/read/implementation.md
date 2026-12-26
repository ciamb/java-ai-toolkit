## Read by ID

### Quarkus Implementation

```java
@ApplicationScoped
public class ReadDogByIdRepositoryJpa implements ReadDogByIdRepository {

    private final EntityManager em;

    @Inject
    public ReadDogByIdRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<DogEntity> findById(Integer id) {
        return em.createNamedQuery(DogEntity.READ_DOG_BY_ID, DogEntity.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }
}
```

### Spring Boot Implementation

```java
@Repository
public class ReadDogByIdRepositoryJpa implements ReadDogByIdRepository {

    private final EntityManager em;

    public ReadDogByIdRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<DogEntity> findById(Integer id) {
        return em.createNamedQuery(DogEntity.READ_DOG_BY_ID, DogEntity.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }
}
```

## Read all

The named query orders the results by name and ID. The method returns an empty list when there are no results.

```java
@ApplicationScoped
public class ReadAllDogsRepositoryJpa implements ReadAllDogsRepository {

    private final EntityManager em;

    @Inject
    public ReadAllDogsRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public List<DogEntity> readAllDogs() {
        return em.createNamedQuery(DogEntity.READ_ALL_DOGS_ORDERED_BY_NAME, DogEntity.class)
                .getResultList();
    }
}
```

## Read for update

The calling service opens the transaction before the lookup and keeps it active through the update. The pessimistic lock is released when that transaction ends.

```java
@ApplicationScoped
public class ReadDogByIdForUpdateRepositoryJpa implements ReadDogByIdForUpdateRepository {
    private final EntityManager em;

    @Inject
    public ReadDogByIdForUpdateRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<DogEntity> findByIdForUpdate(Integer dogId) {
        return Optional.ofNullable(
                em.find(DogEntity.class, dogId, LockModeType.PESSIMISTIC_WRITE));
    }
}
```


