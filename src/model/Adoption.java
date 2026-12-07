package model;

import java.time.LocalDate;

/**
 * Adoption represents an adoption request linking a registered Animal
 * and an Adopter, along with an auto-generated Adoption ID, request date,
 * and workflow status (Pending, Approved, Rejected).
 */
public class Adoption {

    private static int adoptionCounter = 1000;
    public static final String ID_PREFIX = "ADP-";

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_APPROVED = "Approved";
    public static final String STATUS_REJECTED = "Rejected";

    private String adoptionId;
    private Animal pet;
    private Adopter adopter;
    private String requestDate;
    private String status;
    private String remarks;

    private static String generateAdoptionId() {
        adoptionCounter++;
        return ID_PREFIX + adoptionCounter;
    }

    /**
     * Constructor 1: Creates an Adoption request without remarks.
     */
    public Adoption(Animal pet, Adopter adopter) {
        this(pet, adopter, "");
    }

    /**
     * Constructor 2 (Constructor Overloading): Creates an Adoption request with remarks.
     */
    public Adoption(Animal pet, Adopter adopter, String remarks) {
        this.adoptionId = generateAdoptionId();
        this.pet = pet;
        this.adopter = adopter;
        this.requestDate = LocalDate.now().toString();
        this.status = STATUS_PENDING;
        this.remarks = (remarks == null) ? "" : remarks.trim();
    }

    public String getAdoptionId() {
        return adoptionId;
    }

    public Animal getPet() {
        return pet;
    }

    public void setPet(Animal pet) {
        this.pet = pet;
    }

    public Adopter getAdopter() {
        return adopter;
    }

    public void setAdopter(Adopter adopter) {
        this.adopter = adopter;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = (remarks == null) ? "" : remarks.trim();
    }
}
