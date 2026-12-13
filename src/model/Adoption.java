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

    /**
     * Updates the static adoption ID counter when loading requests from file
     * so newly created adoption requests never duplicate loaded IDs.
     */
    public static void syncCounterFromId(String existingAdoptionId) {
        if (existingAdoptionId != null && existingAdoptionId.toUpperCase().startsWith(ID_PREFIX)) {
            try {
                int numericId = Integer.parseInt(
                        existingAdoptionId.substring(ID_PREFIX.length()).trim()
                );
                if (numericId > adoptionCounter) {
                    adoptionCounter = numericId;
                }
            } catch (NumberFormatException ignored) {
                // Ignore custom/non-numeric IDs
            }
        }
    }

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

    /**
     * Constructor 3: Restores an Adoption request loaded from persistent file storage.
     */
    public Adoption(String adoptionId, Animal pet, Adopter adopter,
            String requestDate, String status, String remarks) {
        this.adoptionId = adoptionId;
        this.pet = pet;
        this.adopter = adopter;
        this.requestDate = (requestDate == null || requestDate.trim().isEmpty())
                ? LocalDate.now().toString()
                : requestDate.trim();
        this.status = (status == null || status.trim().isEmpty())
                ? STATUS_PENDING
                : status.trim();
        this.remarks = (remarks == null) ? "" : remarks.trim();
        syncCounterFromId(adoptionId);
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
