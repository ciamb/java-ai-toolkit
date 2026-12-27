## Read by ID

```java
public interface DogDetailsService {
    DogDto readDogDetails(Integer id);
}
```

## Read all

```java
public interface ReadAllDogsService {
    List<DogDto> readAllDogs();
}
```

## Validate microchip availability

The caller supplies the ID of the dog being updated. An omitted microchip passes the check. A microchip assigned to a different dog raises a domain error.

```java
public interface VerifyMicrochipAlreadyUsedService {
    void verifyMicrochip(String microchip, Integer dogId);
}
```
