## Insert

```java
public interface InsertNewDogService {
    DogDto insertNewDog(NewDogRequest newDogRequest);
}
```

## Update

```java
public interface UpdateDogService {
    DogDto updateDog(Integer dogId, UpdateDogRequest updateDogRequest);
}
```
