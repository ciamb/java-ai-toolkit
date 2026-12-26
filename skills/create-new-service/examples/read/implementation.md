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
