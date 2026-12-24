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
    public Optional<Dog> findById(Integer id) {
        return em.createNamedQuery(Dog.READ_DOG_BY_ID, Dog.class)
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
    public Optional<Dog> findById(Integer id) {
        return em.createNamedQuery(Dog.READ_DOG_BY_ID, Dog.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }
}
```

## Read all

The named query orders the results by name and ID and fetches the breed used by the mapper. The method returns an empty list when there are no results.

```java
@ApplicationScoped
public class ReadAllDogsRepositoryJpa implements ReadAllDogsRepository {

    private final EntityManager em;
    private final DogEntity2DtoMapper mapper;

    @Inject
    public ReadAllDogsRepositoryJpa(EntityManager em, DogEntity2DtoMapper mapper) {
        this.em = em;
        this.mapper = mapper;
    }

    @Override
    public List<DogDto> readAllDogs() {
        return em.createNamedQuery(Dog.READ_ALL_DOGS_ORDERED_BY_NAME, Dog.class)
                .getResultList()
                .stream()
                .map(mapper)
                .toList();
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
    public Optional<Dog> findByIdForUpdate(Integer dogId) {
        return Optional.ofNullable(
                em.find(Dog.class, dogId, LockModeType.PESSIMISTIC_WRITE));
    }
}
```


