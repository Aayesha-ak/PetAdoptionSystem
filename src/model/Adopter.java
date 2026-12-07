package model;

/**
 * Adopter represents the person applying to adopt a pet.
 * Reuses the logged-in User's ID, name, and contact number, along with
 * adopter-specific details (age and address).
 */
public class Adopter {

    private String adopterId;
    private String name;
    private String contactNumber;
    private int age;
    private String address;

    /**
     * Constructor 1: Builds an Adopter directly from a logged-in User account.
     */
    public Adopter(User user, int age, String address) {
        this(
            user.getUserId(),
            user.getName(),
            user.getContactNumber(),
            age,
            address
        );
    }

    /**
     * Constructor 2 (Constructor Overloading): Explicit adopter details.
     */
    public Adopter(String adopterId, String name, String contactNumber, int age, String address) {
        this.adopterId = adopterId;
        this.name = name;
        this.contactNumber = contactNumber;
        this.age = age;
        this.address = address;
    }

    public String getAdopterId() {
        return adopterId;
    }

    public void setAdopterId(String adopterId) {
        this.adopterId = adopterId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
