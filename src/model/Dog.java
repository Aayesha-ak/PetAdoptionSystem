package model;

/**
 * Dog class inherits common pet features from the abstract Animal class.
 *
 * Concepts demonstrated:
 * - Inheritance (extends Animal)
 * - Constructor Overloading (two constructors calling super)
 * - Method Overriding (getSpecies and displayDetails)
 */
public class Dog extends Animal {

    /**
     * Constructor 1: Creates a Dog with name, age, and vaccination status.
     */
    public Dog(String name, int age, boolean vaccinated) {
        super(name, age, vaccinated); // Calls Animal constructor
    }

    /**
     * Constructor 2 (Constructor Overloading):
     * Creates a Dog with name and age; vaccination status defaults to false.
     */
    public Dog(String name, int age) {
        super(name, age);
    }

    /**
     * Constructor 3: Restores a Dog record loaded from persistent file storage.
     */
    public Dog(String petId, String name, int age, boolean vaccinated, boolean adopted) {
        super(petId, name, age, vaccinated, adopted);
    }

    @Override
    public String getSpecies() {
        return "Dog";
    }

    @Override
    public String getCareNote() {
        return "Needs daily walks and outdoor exercise.";
    }

    /**
     * Method Overriding: Displays Dog details in a dog-specific format.
     */
    @Override
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Pet Type           : Dog");
        System.out.println("Pet ID             : " + getPetId());
        System.out.println("Name               : " + getName());
        System.out.println("Age                : " + getAge() + " year(s)");
        System.out.println("Vaccination Status : " + getVaccinationStatusText());
        System.out.println("Adoption Status    : " + getAdoptionStatus());
        System.out.println("Adoption Fee       : Rs. " + DEFAULT_ADOPTION_FEE);
        System.out.println("Care Note          : " + getCareNote());
        System.out.println("----------------------------------------");
    }
}
