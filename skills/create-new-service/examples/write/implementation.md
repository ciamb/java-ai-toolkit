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

`UpdateDogServiceImpl` uses the same CDI structure as the insert service. Its public `DogDto updateDog(Integer dogId, UpdateDogRequest updateDogRequest)` method is annotated with `@Override` and `@Transactional`. These excerpts show the stages of the same method in execution order.

The service loads the managed entity with [`ReadDogByIdForUpdateRepository.findByIdForUpdate(Integer)`](../../../create-new-repository/examples/read/interface.md#read-for-update) and flushes pending changes through [`DogUpdateRepository.update()`](../../../create-new-repository/examples/write/interface.md#update) in the same transaction.

1. Validate the ID, request, and optional breed ID before calling a repository. Load the managed entity with its pessimistic lock, then build the candidate DTO from the current state and the request.

   ```java
   DogEntity dog = readDogByIdForUpdateRepository
           .findByIdForUpdate(dogId)
           .orElseThrow(() -> new DogNotFoundException("Cane con id %d non trovato".formatted(dogId)));

   DogDto current = dogEntity2DtoMapper.apply(dog);
   DogDto candidate = updateDogRequest2DogDtoMapper.apply(updateDogRequest, current);
   ```

2. Apply the operation's domain rules to the candidate. In this example, a return from foster care can clear the exit date, and a requested breed change uses the locked breed read. The candidate must include the resolved breed before validation. Validate the lifecycle when the request includes one of its fields.

   ```java
   LocalDate today = LocalDate.now(clock);
   dogValidator.validate(candidate, today);

   if (updateDogRequest.status() != null
           || updateDogRequest.exitDate() != null
           || updateDogRequest.deathDate() != null) {
       dogLifecycleValidator.validate(current, candidate, today);
   }

   if (candidate.equals(current)) {
       return current;
   }

   verifyMicrochipAlreadyUsedService.verifyMicrochip(candidate.microchip(), dogId);
   ```

3. Apply the validated fields and resolved relation to the original managed entity. Set its update timestamp using the clock in UTC. Flush through the update repository inside the same transaction and map the managed entity to the response.

   ```java
   dog.setUpdatedAt(OffsetDateTime.now(clock.withZone(ZoneOffset.UTC)));

   try {
       dogUpdateRepository.update();
   } catch (PersistenceException exception) {
       throw anagraficaPersistenceExceptionMapper.apply(exception);
   }

   log.info(() -> "Aggiornata anagrafica del cane con id %d".formatted(dogId));
   return dogEntity2DtoMapper.apply(dog);
   ```
