package interfaces;

/**
 * Adoptable interface defines the common contract for any pet
 * that can be put up for adoption in the system.
 */
public interface Adoptable {

    // Constant value (implicitly public, static, and final in an interface)
    double DEFAULT_ADOPTION_FEE = 500.0;

    /**
     * Checks whether the pet is currently available for adoption.
     *
     * @return true if available, false if already adopted
     */
    boolean isAvailableForAdoption();

    /**
     * Returns a human-readable adoption status (e.g., "Available" or "Adopted").
     *
     * @return adoption status text
     */
    String getAdoptionStatus();
}
