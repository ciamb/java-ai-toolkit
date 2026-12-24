## Read by ID

```java
public interface ReadDogByIdRepository {
    Optional<Dog> findById(Integer id);
}
```

## Read all

```java
public interface ReadAllDogsRepository {
    List<DogDto> readAllDogs();
}
```

## Read for update

```java
public interface ReadDogByIdForUpdateRepository {
    Optional<Dog> findByIdForUpdate(Integer dogId);
}
```
