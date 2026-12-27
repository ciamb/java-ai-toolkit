## Read by ID

Both examples limit the typed named query to one result and convert the result list to an `Optional`. This also works with JPA versions before 2.2, which introduced `getResultStream()`.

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
                .setMaxResults(1)
                .getResultList()
                .stream()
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
                .setMaxResults(1)
                .getResultList()
                .stream()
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

## Check existence

Register the named query on the existing `DogEntity` using its mapped entity name. In this example, the entity name is `DogEntity` and the constant `EXIST_MICROCHIP_FOR_OTHER_DOG` has the value `DogEntity.existsMicrochipForOtherDog`.

```java
@NamedQuery(
        name = DogEntity.EXIST_MICROCHIP_FOR_OTHER_DOG,
        query = "select count(d) from DogEntity d where d.microchip = :microchip and d.id <> :dogId"
)
```

The count returns a `Long`, including zero when only the excluded dog matches or the microchip is unused.

```java
@ApplicationScoped
public class ExistDogMicrochipForOtherDogsRepositoryJpa implements ExistDogMicrochipForOtherDogsRepository {
    private final EntityManager em;

    @Inject
    public ExistDogMicrochipForOtherDogsRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public boolean existsForOtherDog(String microchip, Integer dogId) {
        return em.createNamedQuery(DogEntity.EXIST_MICROCHIP_FOR_OTHER_DOG, Long.class)
                .setParameter("microchip", microchip)
                .setParameter("dogId", dogId)
                .getSingleResult() > 0;
    }
}
```
