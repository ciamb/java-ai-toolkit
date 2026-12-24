## Read by ID

```java
public interface ReadDogByIdRepository {
    Optional<DogEntity> findById(Integer id);
}
```

## Read all

```java
public interface ReadAllDogsRepository {
    List<DogEntity> readAllDogs();
}
```

## Read for update

```java
public interface ReadDogByIdForUpdateRepository {
    Optional<DogEntity> findByIdForUpdate(Integer dogId);
}
```
