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

## Check existence

The caller supplies the microchip and the ID of the dog to exclude.

```java
public interface ExistDogMicrochipForOtherDogsRepository {
    boolean existsForOtherDog(String microchip, Integer dogId);
}
```
