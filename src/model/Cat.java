package model;

/**
 * Cat class inherits common pet features from the abstract Animal class.
 *
 * Concepts demonstrated:
 * - Inheritance (extends Animal)
 * - Constructor Overloading (two constructors calling super)
 * - Method Overriding (getSpecies and displayDetails)
 */
public class Cat extends Animal {

    /**
     * Constructor 1: Creates a Cat with name, age, and vaccination status.
     */
    public Cat(String name, int age, boolean vaccinated) {
        super(name, age, vaccinated); // Calls Animal constructor
    }

    /**
     * Constructor 2 (Constructor Overloading):
     * Creates a Cat with name and age; vaccination status defaults to false.
     */
    public Cat(String name, int age) {
        super(name, age);
    }

    @Override
    public String getSpecies() {
        return "Cat";
    }

    /**
     * Method Overriding: Displays Cat details in a cat-specific format.
     */
    @Override
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Pet Type           : Cat");
        System.out.println("Pet ID             : " + getPetId());
        System.out.println("Name               : " + getName());
        System.out.println("Age                : " + getAge() + " year(s)");
        System.out.println("Vaccination Status : " + getVaccinationStatusText());
        System.out.println("Adoption Status    : " + getAdoptionStatus());
        System.out.println("Adoption Fee       : Rs. " + DEFAULT_ADOPTION_FEE);
        System.out.println("Care Note          : Comfortable indoors with a litter box and scratching post.");
        System.out.println("----------------------------------------");
    }
}
