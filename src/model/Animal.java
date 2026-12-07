package model;

import interfaces.Adoptable;

/**
 * Abstract Animal class represents common properties and behaviors
 * shared by all pets (Dogs and Cats).
 *
 * Concepts demonstrated:
 * - Abstraction (abstract class with abstract methods)
 * - Encapsulation (private fields with getters and setters)
 * - Static (automatic counter for unique Pet IDs)
 * - Final (constant ID prefix)
 * - Interface implementation (implements Adoptable)
 * - Constructor Overloading
 */
public abstract class Animal implements Adoptable {

    // Static variable shared by all Animal objects to generate unique IDs
    private static int petCounter = 100;

    // Final constant for the Pet ID prefix
    public static final String ID_PREFIX = "PET-";

    // Private data members (Encapsulation)
    private String petId;
    private String name;
    private int age;
    private boolean vaccinated;
    private boolean adopted;

    /**
     * Generates a unique Pet ID automatically using the static counter.
     * Example: PET-101, PET-102, ...
     */
    private static String generatePetId() {
        petCounter++;
        return ID_PREFIX + petCounter;
    }

    /**
     * Constructor 1: Registers a pet with name, age, and vaccination status.
     * Adoption status is automatically set to false (Available).
     */
    public Animal(String name, int age, boolean vaccinated) {
        this.petId = generatePetId();
        this.name = name;
        setAge(age);
        this.vaccinated = vaccinated;
        this.adopted = false; // Newly registered pets are always available
    }

    /**
     * Constructor 2 (Constructor Overloading):
     * Registers a pet when vaccination status is not yet known (defaults to false).
     */
    public Animal(String name, int age) {
        this(name, age, false); // Calls Constructor 1
    }

    // --- Getters and Setters (Encapsulation) ---

    public String getPetId() {
        return petId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 0) {
            this.age = 0;
        } else {
            this.age = age;
        }
    }

    public boolean isVaccinated() {
        return vaccinated;
    }

    public void setVaccinated(boolean vaccinated) {
        this.vaccinated = vaccinated;
    }

    public boolean isAdopted() {
        return adopted;
    }

    public void setAdopted(boolean adopted) {
        this.adopted = adopted;
    }

    /**
     * Returns vaccination status as readable text.
     */
    public String getVaccinationStatusText() {
        return vaccinated ? "Vaccinated" : "Not Vaccinated";
    }

    // --- Methods implemented from the Adoptable interface ---

    @Override
    public boolean isAvailableForAdoption() {
        return !adopted;
    }

    @Override
    public String getAdoptionStatus() {
        return adopted ? "Adopted" : "Available for Adoption";
    }

    // --- Abstract methods (must be implemented by Dog and Cat subclasses) ---

    /**
     * Returns the species name (e.g., "Dog" or "Cat").
     */
    public abstract String getSpecies();

    /**
     * Displays full details of the pet.
     * Subclasses override this to format details specific to their species.
     */
    public abstract void displayDetails();
}
