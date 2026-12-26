# Reuse and persistence examples

## List vaccinated dogs ordered by name

An existing repository exposes `List<Dog> readAll()`. The endpoint requires the complete list of vaccinated dogs ordered by name. When the data volume and repository contract support that read, create a new service such as `ReadAllVaccinatedDogsOrderedByNameService`. Have it call `readAll()`, filter according to the project's vaccination rules, and sort by name. Create the new controller using that service.

## Check whether a microchip exists

The endpoint takes a microchip and reports whether a dog with that microchip is present in the database. If the available repository operation only reads all dogs, create a focused repository such as `ExistMicrochipRepository` with a query that checks existence for the supplied microchip. Create a service that uses that repository, then create the controller using the service. Verify the results for both present and absent microchips.
