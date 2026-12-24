```java
@ApplicationScoped
public class ReadDogByIdRepositoryJpa implements ReadDogByIdRepository {

    private final EntityManager em;

    @Inject
    public ReadDogByIdRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<Dog> findById(Integer id) {
        return em.createNamedQuery(Dog.READ_DOG_BY_ID, Dog.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }
}
```
