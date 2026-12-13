package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import model.Adopter;
import model.Adoption;
import model.Animal;
import model.Cat;
import model.Dog;
import model.User;
import model.UserAccount;
import service.PetService;

/**
 * FileStorageUtil handles reading and writing project data using Java File I/O:
 * - pets.txt
 * - users.txt
 * - adoptions.txt
 * - certificates/certificate_<AdoptionID>.txt
 */
public final class FileStorageUtil {

    private static final String PETS_FILE = "pets.txt";
    private static final String USERS_FILE = "users.txt";
    private static final String ADOPTIONS_FILE = "adoptions.txt";
    private static final String CERTIFICATES_DIR = "certificates";

    private FileStorageUtil() {
    }

    /**
     * Returns a File path in the project folder (steps up one folder if run from bin).
     */
    private static File getDataFile(String name) {
        if (!new File("src").isDirectory() && new File("../src").isDirectory()) {
            return new File("..", name);
        }
        return new File(name);
    }

    public static File getPetsFile() {
        return getDataFile(PETS_FILE);
    }

    public static File getUsersFile() {
        return getDataFile(USERS_FILE);
    }

    public static File getAdoptionsFile() {
        return getDataFile(ADOPTIONS_FILE);
    }

    public static File getCertificatesDirectory() {
        return getDataFile(CERTIFICATES_DIR);
    }

    // --- Pet Records (pets.txt) ---

    /**
     * Loads registered pets from pets.txt.
     * Format: petId|name|species|age|vaccinated|adopted|gender
     */
    public static ArrayList<Animal> loadPets() {
        ArrayList<Animal> pets = new ArrayList<>();
        File file = getPetsFile();
        if (!file.exists() || file.length() == 0) {
            return pets;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = parseFields(line);
                if (fields.length < 6) {
                    continue;
                }

                String petId = fields[0].trim();
                String name = fields[1];
                String species = fields[2].trim();
                int age;
                try {
                    age = Integer.parseInt(fields[3].trim());
                } catch (NumberFormatException ex) {
                    continue;
                }
                boolean vaccinated = parseStatus(fields[4], "Vaccinated");
                boolean adopted = parseStatus(fields[5], "Adopted");
                String gender = (fields.length >= 7) ? fields[6].trim() : "Not Specified";

                if (petId.isEmpty() || containsPetId(pets, petId)) {
                    continue;
                }

                Animal pet = "Cat".equalsIgnoreCase(species)
                        ? new Cat(petId, name, age, vaccinated, adopted)
                        : new Dog(petId, name, age, vaccinated, adopted);
                pet.setGender(gender);
                pets.add(pet);
            }
        } catch (IOException ex) {
            System.err.println("Error loading pets from " + file.getPath() + ": " + ex.getMessage());
        }

        return pets;
    }

    /**
     * Saves all registered pets to pets.txt.
     */
    public static void savePets(ArrayList<Animal> petList) {
        File file = getPetsFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (Animal pet : petList) {
                String line = String.join("|",
                        clean(pet.getPetId()),
                        clean(pet.getName()),
                        clean(pet.getSpecies()),
                        String.valueOf(pet.getAge()),
                        clean(pet.getVaccinationStatusText()),
                        clean(pet.getAdoptionStatus()),
                        clean(pet.getGender())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException ex) {
            System.err.println("Error saving pets to " + file.getPath() + ": " + ex.getMessage());
        }
    }

    // --- User Records (users.txt) ---

    /**
     * Loads registered User accounts from users.txt.
     * Format: userId|name|username|passwordHash|contactNumber
     */
    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = getUsersFile();
        if (!file.exists() || file.length() == 0) {
            return users;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = parseFields(line);
                if (fields.length < 5) {
                    continue;
                }

                String userId = fields[0].trim();
                String name = fields[1];
                String username = fields[2].trim();
                String storedPassword = fields[3].trim();
                String contactNumber = fields[4].trim();

                if (userId.isEmpty() || username.isEmpty() || storedPassword.isEmpty()) {
                    continue;
                }
                if (containsUser(users, userId, username)) {
                    continue;
                }

                String safeHash = PasswordUtil.isHashed(storedPassword)
                        ? storedPassword
                        : PasswordUtil.hashPassword(storedPassword);

                User user = new User(userId, name, username, safeHash, contactNumber);
                User.syncCounterFromId(userId);
                users.add(user);
            }
        } catch (IOException ex) {
            System.err.println("Error loading users from " + file.getPath() + ": " + ex.getMessage());
        }

        return users;
    }

    /**
     * Saves all registered User accounts to users.txt (passwords are stored hashed).
     */
    public static void saveUsers(ArrayList<UserAccount> accountList) {
        File file = getUsersFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (UserAccount account : accountList) {
                if (account instanceof User) {
                    User user = (User) account;
                    String hashedPassword = PasswordUtil.isHashed(user.getPassword())
                            ? user.getPassword()
                            : PasswordUtil.hashPassword(user.getPassword());

                    String line = String.join("|",
                            clean(user.getUserId()),
                            clean(user.getName()),
                            clean(user.getUsername()),
                            clean(hashedPassword),
                            clean(user.getContactNumber())
                    );
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException ex) {
            System.err.println("Error saving users to " + file.getPath() + ": " + ex.getMessage());
        }
    }

    // --- Adoption Requests (adoptions.txt) ---

    /**
     * Loads adoption requests from adoptions.txt.
     * Format: adoptionId|petId|userId|requestDate|status|adopterName|contactNumber|adopterAge|address|remarks
     */
    public static ArrayList<Adoption> loadAdoptions(PetService petService) {
        ArrayList<Adoption> adoptions = new ArrayList<>();
        File file = getAdoptionsFile();
        if (!file.exists() || file.length() == 0 || petService == null) {
            return adoptions;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = parseFields(line);
                if (fields.length < 5) {
                    continue;
                }

                String adoptionId = fields[0].trim();
                String petId = fields[1].trim();
                String userId = fields[2].trim();
                String requestDate = fields[3].trim();
                String status = fields[4].trim();

                if (adoptionId.isEmpty() || petId.isEmpty() || userId.isEmpty()
                        || containsAdoptionId(adoptions, adoptionId)) {
                    continue;
                }

                Animal pet = petService.findPetById(petId);
                if (pet == null) {
                    continue;
                }

                String adopterName = fields.length > 5 ? fields[5] : userId;
                String contactNumber = fields.length > 6 ? fields[6] : "";
                int adopterAge = 18;
                if (fields.length > 7) {
                    try {
                        adopterAge = Integer.parseInt(fields[7].trim());
                    } catch (NumberFormatException ignored) {
                        adopterAge = 18;
                    }
                }
                String address = fields.length > 8 ? fields[8] : "";
                String remarks = fields.length > 9 ? fields[9] : "";

                if (Adoption.STATUS_APPROVED.equalsIgnoreCase(status) && !pet.isAdopted()) {
                    pet.setAdopted(true);
                }

                Adopter adopter = new Adopter(userId, adopterName, contactNumber, adopterAge, address);
                Adoption adoption = new Adoption(adoptionId, pet, adopter, requestDate, status, remarks);
                adoptions.add(adoption);
            }
        } catch (IOException ex) {
            System.err.println("Error loading adoptions from " + file.getPath() + ": " + ex.getMessage());
        }

        return adoptions;
    }

    /**
     * Saves all adoption requests to adoptions.txt.
     */
    public static void saveAdoptions(ArrayList<Adoption> adoptionList) {
        File file = getAdoptionsFile();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (Adoption adoption : adoptionList) {
                Animal pet = adoption.getPet();
                Adopter adopter = adoption.getAdopter();
                String line = String.join("|",
                        clean(adoption.getAdoptionId()),
                        clean(pet.getPetId()),
                        clean(adopter.getAdopterId()),
                        clean(adoption.getRequestDate()),
                        clean(adoption.getStatus()),
                        clean(adopter.getName()),
                        clean(adopter.getContactNumber()),
                        String.valueOf(adopter.getAge()),
                        clean(adopter.getAddress()),
                        clean(adoption.getRemarks())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException ex) {
            System.err.println("Error saving adoptions to " + file.getPath() + ": " + ex.getMessage());
        }
    }

    // --- Adoption Certificate Generation ---

    /**
     * Generates a text adoption certificate inside the certificates folder when approved.
     */
    public static File generateAdoptionCertificate(Adoption adoption) {
        if (adoption == null || adoption.getPet() == null || adoption.getAdopter() == null) {
            return null;
        }

        File certificatesDir = getCertificatesDirectory();
        if (!certificatesDir.exists() && !certificatesDir.mkdirs()) {
            System.err.println("Could not create certificates directory: " + certificatesDir.getPath());
            return null;
        }

        File certificateFile = new File(certificatesDir, "certificate_" + adoption.getAdoptionId() + ".txt");
        Animal pet = adoption.getPet();
        Adopter adopter = adoption.getAdopter();
        String adoptionDate = LocalDate.now().toString();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(certificateFile, false))) {
            writer.write("============================================================");
            writer.newLine();
            writer.write("                 PET ADOPTION CERTIFICATE                   ");
            writer.newLine();
            writer.write("============================================================");
            writer.newLine();
            writer.write("Adoption ID        : " + adoption.getAdoptionId());
            writer.newLine();
            writer.write("Request Date       : " + adoption.getRequestDate());
            writer.newLine();
            writer.write("Adoption Date      : " + adoptionDate);
            writer.newLine();
            writer.write("Status             : " + adoption.getStatus());
            writer.newLine();
            writer.newLine();
            writer.write("--- Pet Details ---");
            writer.newLine();
            writer.write("Pet ID             : " + pet.getPetId());
            writer.newLine();
            writer.write("Pet Name           : " + pet.getName());
            writer.newLine();
            writer.write("Species            : " + pet.getSpecies());
            writer.newLine();
            writer.write("Age                : " + pet.getAge() + " year(s)");
            writer.newLine();
            writer.write("Vaccination Status : " + pet.getVaccinationStatusText());
            writer.newLine();
            writer.write("Adoption Status    : " + pet.getAdoptionStatus());
            writer.newLine();
            writer.newLine();
            writer.write("--- Adopter Details ---");
            writer.newLine();
            writer.write("Adopter / User ID  : " + adopter.getAdopterId());
            writer.newLine();
            writer.write("Adopter Name       : " + adopter.getName());
            writer.newLine();
            writer.write("Contact Number     : " + adopter.getContactNumber());
            writer.newLine();
            writer.write("Age                : " + adopter.getAge());
            writer.newLine();
            writer.write("Address            : " + adopter.getAddress());
            writer.newLine();
            if (adoption.getRemarks() != null && !adoption.getRemarks().isEmpty()) {
                writer.write("Remarks            : " + adoption.getRemarks());
                writer.newLine();
            }
            writer.newLine();
            writer.write("------------------------------------------------------------");
            writer.newLine();
            writer.write("This certificate confirms the official adoption approval.");
            writer.newLine();
            writer.write("============================================================");
            writer.newLine();
            return certificateFile;
        } catch (IOException ex) {
            System.err.println("Error writing certificate to " + certificateFile.getPath() + ": " + ex.getMessage());
            return null;
        }
    }

    // --- Simple Helper Methods ---

    private static boolean parseStatus(String rawValue, String trueKeyword) {
        String trimmed = rawValue == null ? "" : rawValue.trim();
        return "true".equalsIgnoreCase(trimmed) || trueKeyword.equalsIgnoreCase(trimmed);
    }

    private static boolean containsPetId(ArrayList<Animal> pets, String petId) {
        for (Animal pet : pets) {
            if (pet.getPetId().equalsIgnoreCase(petId)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsUser(ArrayList<User> users, String userId, String username) {
        for (User user : users) {
            if (user.getUserId().equalsIgnoreCase(userId)
                    || user.getUsername().equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsAdoptionId(ArrayList<Adoption> adoptions, String adoptionId) {
        for (Adoption adoption : adoptions) {
            if (adoption.getAdoptionId().equalsIgnoreCase(adoptionId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Removes pipe symbols and line breaks before writing so each record stays on one clean line.
     */
    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("|", " ").replace("\r", " ").replace("\n", " ");
    }

    /**
     * Splits a '|' delimited line into fields (also reads legacy backslash-escaped lines safely).
     */
    private static String[] parseFields(String line) {
        if (!line.contains("\\")) {
            return line.split("\\|", -1);
        }
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '\\' && i + 1 < line.length()) {
                char next = line.charAt(++i);
                current.append(next == 'n' ? '\n' : (next == 'r' ? '\r' : next));
            } else if (ch == '|') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
