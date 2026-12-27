## Read by ID

The repository returns an `Optional` containing the entity when it exists. The service maps it to the response DTO or raises the domain exception for a missing dog.

### Quarkus implementation

```java
@ApplicationScoped
public class DogDetailsServiceImpl implements DogDetailsService {
    private final ReadDogByIdRepository readDogByIdRepository;
    private final DogEntity2DtoMapper dogEntity2DtoMapper;

    @Inject
    public DogDetailsServiceImpl(
            ReadDogByIdRepository readDogByIdRepository,
            DogEntity2DtoMapper dogEntity2DtoMapper
    ) {
        this.readDogByIdRepository = readDogByIdRepository;
        this.dogEntity2DtoMapper = dogEntity2DtoMapper;
    }

    @Override
    public DogDto readDogDetails(Integer id) {
        return readDogByIdRepository.findById(id)
                .map(dogEntity2DtoMapper)
                .orElseThrow(() -> new DogNotFoundException("Dog with ID %d not found".formatted(id)));
    }
}
```

### Spring Boot implementation

The same contract uses Spring's service stereotype and single-constructor injection.

```java
import org.springframework.stereotype.Service;

@Service
public class DogDetailsServiceImpl implements DogDetailsService {
    private final ReadDogByIdRepository readDogByIdRepository;
    private final DogEntity2DtoMapper dogEntity2DtoMapper;

    public DogDetailsServiceImpl(
            ReadDogByIdRepository readDogByIdRepository,
            DogEntity2DtoMapper dogEntity2DtoMapper
    ) {
        this.readDogByIdRepository = readDogByIdRepository;
        this.dogEntity2DtoMapper = dogEntity2DtoMapper;
    }

    @Override
    public DogDto readDogDetails(Integer id) {
        return readDogByIdRepository.findById(id)
                .map(dogEntity2DtoMapper)
                .orElseThrow(() -> new DogNotFoundException("Dog with ID %d not found".formatted(id)));
    }
}
```

## Read all

This example uses a repository that returns entities. Mapping preserves their order and an empty result stays an empty list. If the repository already returns the DTOs required by the service contract, return its list directly.

```java
@ApplicationScoped
public class ReadAllDogsServiceImpl implements ReadAllDogsService {
    private final ReadAllDogsRepository readAllDogsRepository;
    private final DogEntity2DtoMapper dogEntity2DtoMapper;

    @Inject
    public ReadAllDogsServiceImpl(
            ReadAllDogsRepository readAllDogsRepository,
            DogEntity2DtoMapper dogEntity2DtoMapper
    ) {
        this.readAllDogsRepository = readAllDogsRepository;
        this.dogEntity2DtoMapper = dogEntity2DtoMapper;
    }

    @Override
    public List<DogDto> readAllDogs() {
        return readAllDogsRepository.readAllDogs()
                .stream()
                .map(dogEntity2DtoMapper)
                .toList();
    }
}
```

## Validate microchip availability

This service uses the existing [existence repository contract](../../../create-new-repository/examples/read/interface.md#check-existence). The calling update owns the transaction and ensures the dog ID is valid. The check provides a domain error for a known conflict. When the application requires uniqueness, a database constraint must still enforce it for concurrent writes.

```java
@ApplicationScoped
public class VerifyMicrochipAlreadyUsedServiceImpl implements VerifyMicrochipAlreadyUsedService {
    private final ExistDogMicrochipForOtherDogsRepository repository;

    @Inject
    public VerifyMicrochipAlreadyUsedServiceImpl(ExistDogMicrochipForOtherDogsRepository repository) {
        this.repository = repository;
    }

    @Override
    public void verifyMicrochip(String microchip, Integer dogId) {
        if (microchip == null) {
            return;
        }
        
        var existsForOtherDog = repository.existsForOtherDog(microchip, dogId);
        if (existsForOtherDog) {
            throw new DogOperationException(
                    409, "MICROCHIP_ALREADY_EXISTS", "Microchip already assigned",
                    List.of(new DogFieldError("microchip", "The microchip is assigned to another dog.")));
        }
    }
}
```
