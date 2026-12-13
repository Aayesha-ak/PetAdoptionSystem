package service;

import exceptions.AlreadyAdoptedException;
import exceptions.InvalidAdoptionException;
import java.util.ArrayList;
import model.Admin;
import model.Adopter;
import model.Adoption;
import model.Animal;
import model.User;
import model.UserAccount;
import util.FileStorageUtil;

/**
 * AdoptionService handles all business logic and validation for Module 3:
 * submitting adoption requests, preventing duplicate/conflicting requests,
 * and Admin approval/rejection processing.
 *
 * Concepts demonstrated:
 * - ArrayList<Adoption> for storing adoption requests
 * - Custom Exceptions (AlreadyAdoptedException, InvalidAdoptionException)
 * - Method Overloading (submitAdoptionRequest, getAdoptionRequests)
 */
public class AdoptionService {

    private final ArrayList<Adoption> adoptionList;
    private final PetService petService;

    public AdoptionService() {
        this(null);
    }

    public AdoptionService(PetService petService) {
        this.petService = petService;
        this.adoptionList = new ArrayList<>();
        loadAdoptionsFromFile();
    }

    /**
     * Loads saved adoption requests from adoptions.txt while avoiding duplicates.
     */
    private void loadAdoptionsFromFile() {
        if (petService == null) {
            return;
        }
        ArrayList<Adoption> loadedAdoptions = FileStorageUtil.loadAdoptions(petService);
        for (Adoption adoption : loadedAdoptions) {
            if (findAdoptionById(adoption.getAdoptionId()) == null) {
                adoptionList.add(adoption);
            }
        }
    }

    /**
     * Method Overloading (1): Submits an adoption request without remarks.
     */
    public Adoption submitAdoptionRequest(User loggedInUser, Animal pet, int adopterAge, String address)
            throws AlreadyAdoptedException, InvalidAdoptionException {
        return submitAdoptionRequest(loggedInUser, pet, adopterAge, address, "");
    }

    /**
     * Method Overloading (2): Submits an adoption request with optional remarks.
     */
    public Adoption submitAdoptionRequest(User loggedInUser, Animal pet, int adopterAge,
            String address, String remarks)
            throws AlreadyAdoptedException, InvalidAdoptionException {

        if (loggedInUser == null) {
            throw new InvalidAdoptionException("A logged-in User account is required to apply.");
        }
        if (pet == null) {
            throw new InvalidAdoptionException("Please select a valid pet.");
        }
        if (!pet.isAvailableForAdoption()) {
            throw new AlreadyAdoptedException(
                    "Pet " + pet.getPetId() + " (" + pet.getName() + ") is already adopted."
            );
        }
        if (hasPendingRequest(loggedInUser.getUserId(), pet.getPetId())) {
            throw new InvalidAdoptionException(
                    "You already have a pending adoption request for " + pet.getName()
                            + " (" + pet.getPetId() + ")."
            );
        }
        if (adopterAge < 18 || adopterAge > 120) {
            throw new InvalidAdoptionException("Adopter age must be between 18 and 120 years.");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new InvalidAdoptionException("Adopter address cannot be empty.");
        }

        Adopter adopter = new Adopter(loggedInUser, adopterAge, address.trim());
        Adoption adoption = new Adoption(pet, adopter, remarks);
        adoptionList.add(adoption);
        FileStorageUtil.saveAdoptions(adoptionList);
        return adoption;
    }

    /**
     * Approves a pending adoption request (Admin only) and marks the pet as Adopted.
     */
    public void approveRequest(String adoptionId, UserAccount performedBy)
            throws AlreadyAdoptedException, InvalidAdoptionException {

        requireAdmin(performedBy);
        Adoption adoption = requirePendingAdoption(adoptionId);

        Animal pet = adoption.getPet();
        if (!pet.isAvailableForAdoption()) {
            throw new AlreadyAdoptedException(
                    "Cannot approve: Pet " + pet.getPetId() + " (" + pet.getName()
                            + ") has already been adopted."
            );
        }

        adoption.setStatus(Adoption.STATUS_APPROVED);
        pet.setAdopted(true);
        FileStorageUtil.saveAdoptions(adoptionList);
        if (petService != null) {
            petService.savePets();
        }
        FileStorageUtil.generateAdoptionCertificate(adoption);
    }

    /**
     * Rejects a pending adoption request (Admin only). The pet remains Available.
     */
    public void rejectRequest(String adoptionId, UserAccount performedBy)
            throws InvalidAdoptionException {

        requireAdmin(performedBy);
        Adoption adoption = requirePendingAdoption(adoptionId);
        adoption.setStatus(Adoption.STATUS_REJECTED);
        FileStorageUtil.saveAdoptions(adoptionList);
    }

    /**
     * Checks if the specified user already has an active Pending request for the given pet.
     */
    public boolean hasPendingRequest(String userId, String petId) {
        for (Adoption adoption : adoptionList) {
            boolean sameUser = adoption.getAdopter().getAdopterId().equalsIgnoreCase(userId);
            boolean samePet = adoption.getPet().getPetId().equalsIgnoreCase(petId);
            boolean isPending = Adoption.STATUS_PENDING.equalsIgnoreCase(adoption.getStatus());
            if (sameUser && samePet && isPending) {
                return true;
            }
        }
        return false;
    }

    /**
     * Method Overloading (1): Returns all submitted adoption requests (Admin view).
     */
    public ArrayList<Adoption> getAdoptionRequests() {
        return adoptionList;
    }

    /**
     * Method Overloading (2): Returns only adoption requests submitted by a specific User.
     */
    public ArrayList<Adoption> getAdoptionRequests(String userId) {
        ArrayList<Adoption> userRequests = new ArrayList<>();
        if (userId == null) {
            return userRequests;
        }
        for (Adoption adoption : adoptionList) {
            if (adoption.getAdopter().getAdopterId().equalsIgnoreCase(userId.trim())) {
                userRequests.add(adoption);
            }
        }
        return userRequests;
    }

    /**
     * Returns adoption requests filtered by status ("All", "Pending", "Approved", or "Rejected").
     */
    public ArrayList<Adoption> getAdoptionRequestsByStatus(String status) {
        if (status == null || status.trim().isEmpty() || "All".equalsIgnoreCase(status.trim())) {
            return adoptionList;
        }
        ArrayList<Adoption> filtered = new ArrayList<>();
        for (Adoption adoption : adoptionList) {
            if (adoption.getStatus().equalsIgnoreCase(status.trim())) {
                filtered.add(adoption);
            }
        }
        return filtered;
    }

    public Adoption findAdoptionById(String adoptionId) {
        if (adoptionId == null || adoptionId.trim().isEmpty()) {
            return null;
        }
        String target = adoptionId.trim();
        for (Adoption adoption : adoptionList) {
            if (adoption.getAdoptionId().equalsIgnoreCase(target)) {
                return adoption;
            }
        }
        return null;
    }

    public int getPendingRequestsCount() {
        return getAdoptionRequestsByStatus(Adoption.STATUS_PENDING).size();
    }

    private void requireAdmin(UserAccount performedBy) throws InvalidAdoptionException {
        if (!(performedBy instanceof Admin)) {
            throw new InvalidAdoptionException("Access denied: Only an Admin can approve or reject requests.");
        }
    }

    private Adoption requirePendingAdoption(String adoptionId) throws InvalidAdoptionException {
        Adoption adoption = findAdoptionById(adoptionId);
        if (adoption == null) {
            throw new InvalidAdoptionException("Adoption request not found for ID: " + adoptionId);
        }
        if (!Adoption.STATUS_PENDING.equalsIgnoreCase(adoption.getStatus())) {
            throw new InvalidAdoptionException(
                    "Request " + adoption.getAdoptionId() + " has already been processed ("
                            + adoption.getStatus() + ")."
            );
        }
        return adoption;
    }
}
