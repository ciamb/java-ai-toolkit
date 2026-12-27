## Insert

The service validates the request fields, maps the request to a dog DTO, and checks the DTO's consistency using the qualified application clock. When a breed ID is present, it resolves the relation through the existing read repository. The persisted entity supplies the response DTO.

The service calls [`DogInsertRepository.insert(DogEntity)`](../../../create-new-repository/examples/write/interface.md#insert) inside its transaction.

```java
@ApplicationScoped
public class InsertNewDogServiceImpl implements InsertNewDogService {
    private static final Logger log = Logger.getLogger(InsertNewDogServiceImpl.class.getName());

    private final DogInsertRepository dogInsertRepository;
    private final ReadBreedByIdRepository readBreedByIdRepository;
    private final NewDogRequestValidator newDogRequestValidator;
    private final NewDogRequest2DtoMapper newDogRequest2DtoMapper;
    private final DogDto2EntityMapper dogDto2EntityMapper;
    private final DogEntity2DtoMapper dogEntity2DtoMapper;
    private final DogValidator dogValidator;
    private final Clock clock;
    private final AnagraficaPersistenceExceptionMapper anagraficaPersistenceExceptionMapper;

    @Inject
    public InsertNewDogServiceImpl(
            DogInsertRepository dogInsertRepository,
            ReadBreedByIdRepository readBreedByIdRepository,
            NewDogRequestValidator newDogRequestValidator,
            NewDogRequest2DtoMapper newDogRequest2DtoMapper,
            DogDto2EntityMapper dogDto2EntityMapper,
            DogEntity2DtoMapper dogEntity2DtoMapper,
            DogValidator dogValidator,
            @AnagraficaTime Clock clock,
            AnagraficaPersistenceExceptionMapper anagraficaPersistenceExceptionMapper
    ) {
        this.dogInsertRepository = dogInsertRepository;
        this.readBreedByIdRepository = readBreedByIdRepository;
        this.newDogRequestValidator = newDogRequestValidator;
        this.newDogRequest2DtoMapper = newDogRequest2DtoMapper;
        this.dogDto2EntityMapper = dogDto2EntityMapper;
        this.dogEntity2DtoMapper = dogEntity2DtoMapper;
        this.dogValidator = dogValidator;
        this.clock = clock;
        this.anagraficaPersistenceExceptionMapper = anagraficaPersistenceExceptionMapper;
    }

    @Transactional
    @Override
    public DogDto insertNewDog(NewDogRequest newDogRequest) {
        newDogRequestValidator.validate(newDogRequest);
        DogDto dogDto = newDogRequest2DtoMapper.apply(newDogRequest);

        LocalDate today = LocalDate.now(clock);
        dogValidator.validate(dogDto, today);

        Integer breedId = dogDto.breed() != null ? dogDto.breed().id() : null;
        Breed breed = null;
        if (breedId != null) {
            breed = readBreedByIdRepository.readById(breedId)
                    .orElseThrow(BreedNotFoundException::new);
        }

        DogEntity dog = dogDto2EntityMapper.apply(dogDto);
        dog.setBreed(breed);

        DogEntity insertedDog;
        try {
            insertedDog = dogInsertRepository.insert(dog);
        } catch (PersistenceException exception) {
            throw anagraficaPersistenceExceptionMapper.apply(exception);
        }

        DogDto insertedDogDto = dogEntity2DtoMapper.apply(insertedDog);
        log.info(() -> "Inserito nuovo cane in anagrafica con id %d".formatted(insertedDogDto.id()));
        return insertedDogDto;
    }
}
```

## Update

This synchronous Quarkus example implements the [service contract](interface.md#update). The request mapper keeps the current value for omitted fields. The service resolves a requested breed through an existing locked lookup and clears the exit date when a dog returns from foster care without a supplied exit date.

The service loads the managed entity with [`ReadDogByIdForUpdateRepository.findByIdForUpdate(Integer)`](../../../create-new-repository/examples/read/interface.md#read-for-update) and flushes pending changes through [`DogUpdateRepository.update()`](../../../create-new-repository/examples/write/interface.md#update) in the same transaction. An unchanged candidate returns the current DTO before any field mutation, timestamp change, or flush.

```java
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.logging.Logger;

@ApplicationScoped
public class UpdateDogServiceImpl implements UpdateDogService {
    private static final Logger log = Logger.getLogger(UpdateDogServiceImpl.class.getName());

    private final ReadDogByIdForUpdateRepository readDogByIdForUpdateRepository;
    private final ReadBreedByIdForUpdateRepository readBreedByIdForUpdateRepository;
    private final DogUpdateRepository dogUpdateRepository;
    private final DogEntity2DtoMapper dogEntity2DtoMapper;
    private final BreedEntity2DtoMapper breedEntity2DtoMapper;
    private final UpdateDogRequest2DogDtoMapper updateDogRequest2DogDtoMapper;
    private final DogValidator dogValidator;
    private final DogLifecycleValidator dogLifecycleValidator;
    private final DogShelterPresenceService shelterPresenceService;
    private final VerifyMicrochipAlreadyUsedService verifyMicrochipAlreadyUsedService;
    private final Clock clock;
    private final CatalogPersistenceExceptionMapper catalogPersistenceExceptionMapper;

    @Inject
    public UpdateDogServiceImpl(
            ReadDogByIdForUpdateRepository readDogByIdForUpdateRepository,
            ReadBreedByIdForUpdateRepository readBreedByIdForUpdateRepository,
            DogUpdateRepository dogUpdateRepository,
            DogEntity2DtoMapper dogEntity2DtoMapper,
            BreedEntity2DtoMapper breedEntity2DtoMapper,
            UpdateDogRequest2DogDtoMapper updateDogRequest2DogDtoMapper,
            DogValidator dogValidator,
            DogLifecycleValidator dogLifecycleValidator,
            DogShelterPresenceService shelterPresenceService,
            VerifyMicrochipAlreadyUsedService verifyMicrochipAlreadyUsedService,
            @CatalogTime Clock clock,
            CatalogPersistenceExceptionMapper catalogPersistenceExceptionMapper
    ) {
        this.readDogByIdForUpdateRepository = readDogByIdForUpdateRepository;
        this.readBreedByIdForUpdateRepository = readBreedByIdForUpdateRepository;
        this.dogUpdateRepository = dogUpdateRepository;
        this.dogEntity2DtoMapper = dogEntity2DtoMapper;
        this.breedEntity2DtoMapper = breedEntity2DtoMapper;
        this.updateDogRequest2DogDtoMapper = updateDogRequest2DogDtoMapper;
        this.dogValidator = dogValidator;
        this.dogLifecycleValidator = dogLifecycleValidator;
        this.shelterPresenceService = shelterPresenceService;
        this.verifyMicrochipAlreadyUsedService = verifyMicrochipAlreadyUsedService;
        this.clock = clock;
        this.catalogPersistenceExceptionMapper = catalogPersistenceExceptionMapper;
    }

    @Transactional
    @Override
    public DogDto updateDog(Integer dogId, UpdateDogRequest request) {
        if (dogId == null || dogId <= 0) {
            throw new DogOperationException(
                    400, "INVALID_REQUEST", "Invalid request",
                    List.of(new DogFieldError("id", "ID must be positive.")));
        }
        if (request == null) {
            throw new DogOperationException(400, "INVALID_REQUEST", "Invalid request", List.of());
        }
        Integer breedId = request.breedId();
        if (breedId != null && breedId <= 0) {
            throw new DogOperationException(
                    400, "INVALID_REQUEST", "Invalid request",
                    List.of(new DogFieldError("breedId", "Breed ID must be positive.")));
        }

        DogEntity dog = readDogByIdForUpdateRepository.findByIdForUpdate(dogId)
                .orElseThrow(() -> new DogNotFoundException("Dog with ID %d not found".formatted(dogId)));

        DogDto current = dogEntity2DtoMapper.apply(dog);
        DogDto candidate = updateDogRequest2DogDtoMapper.apply(request, current);
        if (current.status() == DogStatus.IN_FOSTER_CARE
                && shelterPresenceService.isInShelter(candidate.status())
                && request.exitDate() == null) {
            candidate = candidate.toBuilder().exitDate(null).build();
        }

        Breed breed = dog.getBreed();
        if (breedId != null) {
            breed = readBreedByIdForUpdateRepository
                    .readById(breedId)
                    .orElseThrow(() -> new DogOperationException(
                            400, "INVALID_REQUEST", "Invalid request",
                            List.of(new DogFieldError("breedId", "The selected breed does not exist."))));
            candidate = candidate.toBuilder().breed(breedEntity2DtoMapper.apply(breed)).build();
        }

        LocalDate today = LocalDate.now(clock);
        dogValidator.validate(candidate, today);
        if (request.status() != null || request.exitDate() != null || request.deathDate() != null) {
            dogLifecycleValidator.validate(current, candidate, today);
        }
        if (candidate.equals(current)) {
            return current;
        }

        verifyMicrochipAlreadyUsedService.verifyMicrochip(candidate.microchip(), dogId);

        dog.setName(candidate.name());
        dog.setBreed(breed);
        dog.setMicrochip(candidate.microchip());
        dog.setSex(candidate.sex());
        dog.setBirthDate(candidate.birthDate());
        dog.setBirthDateEstimated(candidate.birthDateEstimated());
        dog.setSize(candidate.size());
        dog.setWeightKg(candidate.weightKg());
        dog.setCoatColor(candidate.coatColor());
        dog.setNeutered(candidate.neutered());
        dog.setNeuteredDate(candidate.neuteredDate());
        dog.setTemperamentNotes(candidate.temperamentNotes());
        dog.setStatus(candidate.status());
        dog.setExitDate(candidate.exitDate());
        dog.setDeathDate(candidate.deathDate());
        dog.setUpdatedAt(OffsetDateTime.now(clock.withZone(ZoneOffset.UTC)));

        try {
            dogUpdateRepository.update();
        } catch (PersistenceException exception) {
            throw catalogPersistenceExceptionMapper.apply(exception);
        }

        log.info(() -> "Updated dog with ID %d".formatted(dogId));
        return dogEntity2DtoMapper.apply(dog);
    }
}
```
