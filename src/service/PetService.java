package service;

import java.util.ArrayList;
import model.Animal;
import util.FileStorageUtil;

/**
 * PetService manages all operations related to pets,
 * such as registering new pets and displaying registered pets.
 *
 * Concepts demonstrated:
 * - ArrayList (dynamic list storing Animal objects)
 * - Polymorphism (Animal list holds both Dog and Cat objects)
 */
public class PetService {

    // ArrayList storing Animal references (can hold Dog and Cat objects)
    private ArrayList<Animal> petList;

    public PetService() {
        this.petList = new ArrayList<>();
        loadPetsFromFile();
    }

    /**
     * Loads saved pets from pets.txt into memory while avoiding duplicates.
     */
    private void loadPetsFromFile() {
        ArrayList<Animal> loadedPets = FileStorageUtil.loadPets();
        for (Animal pet : loadedPets) {
            if (!isDuplicatePetId(pet.getPetId())) {
                petList.add(pet);
            }
        }
    }

    /**
     * Saves all current pet records and their statuses to pets.txt.
     */
    public void savePets() {
        FileStorageUtil.savePets(petList);
    }

    /**
     * Checks if a Pet ID already exists in the list to prevent duplicates.
     *
     * @param petId the ID to check
     * @return true if duplicate exists, false otherwise
     */
    public boolean isDuplicatePetId(String petId) {
        for (Animal pet : petList) {
            if (pet.getPetId().equalsIgnoreCase(petId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Registers a new pet into the ArrayList after checking for duplicate IDs.
     *
     * @param pet the Animal (Dog or Cat) object to register
     * @return true if registered successfully, false if null or duplicate ID
     */
    public boolean registerPet(Animal pet) {
        if (pet == null) {
            System.out.println("Error: Cannot register a null pet.");
            return false;
        }

        if (isDuplicatePetId(pet.getPetId())) {
            System.out.println("Error: Duplicate Pet ID (" + pet.getPetId() + "). Registration failed.");
            return false;
        }

        petList.add(pet);
        savePets();
        return true;
    }

    /**
     * Returns the list of all registered pets (used by the Swing GUI JTable).
     *
     * @return ArrayList of Animal objects
     */
    public ArrayList<Animal> getAllPets() {
        return petList;
    }

    /**
     * Returns the total number of registered pets.
     */
    public int getTotalPets() {
        return petList.size();
    }

    // --- Swing Search Methods (Method Overloading returning matching pets from ArrayList) ---

    /**
     * Method Overloading (1): Returns a list of pets matching the given species.
     * If species is "All" (or blank), returns all registered pets.
     *
     * @param species "Dog", "Cat", or "All"
     * @return ArrayList of matching Animal objects
     */
    public ArrayList<Animal> findPets(String species) {
        return findPets(null, species, "All");
    }

    /**
     * Method Overloading (2): Returns pets filtered by adoption availability.
     *
     * @param availableOnly true for available pets only, false for adopted pets only
     * @return ArrayList of matching Animal objects
     */
    public ArrayList<Animal> findPets(boolean availableOnly) {
        return findPets(null, "All", availableOnly ? "Available" : "Adopted");
    }

    /**
     * Method Overloading (3): Returns pets matching both species and availability filter.
     *
     * @param species "Dog", "Cat", or "All"
     * @param onlyAvailable if true, includes only pets available for adoption;
     *                      if false, includes all pets of that species
     * @return ArrayList of matching Animal objects
     */
    public ArrayList<Animal> findPets(String species, boolean onlyAvailable) {
        return findPets(null, species, onlyAvailable ? "Available" : "All");
    }

    /**
     * Method Overloading (4): Searches pets using Pet ID, species, and adoption status together.
     * All non-"All" / non-empty criteria must match (combined filtering).
     *
     * @param petId optional Pet ID (e.g., "PET-101"); blank matches any ID
     * @param species "All", "Dog", or "Cat"
     * @param adoptionStatus "All", "Available", or "Adopted"
     * @return ArrayList of matching Animal objects from petList
     */
    public ArrayList<Animal> findPets(String petId, String species, String adoptionStatus) {
        ArrayList<Animal> results = new ArrayList<>();

        String targetId = (petId == null) ? "" : petId.trim();
        boolean filterById = !targetId.isEmpty();
        boolean matchAllSpecies = (species == null || species.trim().isEmpty()
                || species.equalsIgnoreCase("All"));
        String statusFilter = (adoptionStatus == null) ? "All" : adoptionStatus.trim();

        for (Animal pet : petList) {
            boolean idMatches = !filterById || pet.getPetId().equalsIgnoreCase(targetId);
            boolean speciesMatches = matchAllSpecies || pet.getSpecies().equalsIgnoreCase(species.trim());

            boolean statusMatches;
            if ("Available".equalsIgnoreCase(statusFilter)) {
                statusMatches = pet.isAvailableForAdoption();
            } else if ("Adopted".equalsIgnoreCase(statusFilter)) {
                statusMatches = !pet.isAvailableForAdoption();
            } else {
                statusMatches = true; // "All"
            }

            if (idMatches && speciesMatches && statusMatches) {
                results.add(pet);
            }
        }
        return results;
    }

    /**
     * Searches for a single pet using its unique Pet ID (case-insensitive).
     *
     * @param petId the Pet ID to look up (e.g., "PET-101")
     * @return matching Animal object, or null if not found
     */
    public Animal findPetById(String petId) {
        if (petId == null || petId.trim().isEmpty()) {
            return null;
        }

        String targetId = petId.trim();
        for (Animal pet : petList) {
            if (pet.getPetId().equalsIgnoreCase(targetId)) {
                return pet;
            }
        }
        return null;
    }
}
