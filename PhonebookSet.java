
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class PhonebookSet {

    // Stores contacts using their unique IDs.
    HashMap<Integer, Node> phonebook = new HashMap<>();

    // Tracks the last line read from the contact file.
    private int nextContactLine = 0;

    // Adds a new contact to the phonebook.
    public boolean addContact(int id, String name, List<String> phoneNumbers, String email) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Contact name must not be blank.");
        }

        if (phoneNumbers == null || phoneNumbers.isEmpty()) {
            throw new IllegalArgumentException("At least one phone number is required.");
        }

        if (phoneNumbers.stream().anyMatch(phone -> phone == null || phone.isBlank())) {
            throw new IllegalArgumentException("Phone numbers must not be blank.");
        }

        Set<String> newPhones = normalizedPhones(phoneNumbers);

        if (newPhones.contains("") || newPhones.size() != phoneNumbers.size()) {
            throw new IllegalArgumentException("Invalid or repeated phone number.");
        }

        // Checks whether the contact ID already exists.
        if (phonebook.containsKey(id)) {

            Node existing = phonebook.get(id);

            if (samePhoneNumbers(existing.getPhoneNumbers(), phoneNumbers)) {
                return false;
            }

            // Assigns a new ID when the requested ID is already taken.
            int newId = 1;

            while (phonebook.containsKey(newId)) {
                newId++;
            }

            id = newId;
        }

        // Prevents phone numbers from belonging to multiple contacts.
        for (Node existing : phonebook.values()) {

            for (String phone : existing.getPhoneNumbers()) {

                if (newPhones.contains(phone.replaceAll("\\D", ""))) {
                    return false;
                }
            }
        }

        Node contact = new Node(
            id,
            name,
            new ArrayList<>(phoneNumbers),
            email == null ? "" : email,
            "",
            ""
        );

        phonebook.put(id, contact);

        return true;
    }

    // Compares normalized phone numbers.
    private boolean samePhoneNumbers(List<String> first, List<String> second) {
        return normalizedPhones(first).equals(normalizedPhones(second));
    }

    // Removes formatting from phone numbers.
    private Set<String> normalizedPhones(List<String> phoneNumbers) {

        Set<String> normalized = new HashSet<>();

        for (String phone : phoneNumbers) {
            normalized.add(phone.replaceAll("\\D", ""));
        }

        return normalized;
    }

    // Loads all remaining contacts from the file.
    public int loadContactsFromFile(String fileName) throws FileNotFoundException {

        int lineNumber = 0;
        int contactsAdded = 0;

        try (Scanner input = new Scanner(new File(fileName))) {

            while (input.hasNextLine()) {

                String line = input.nextLine().trim();
                lineNumber++;

                // Skips lines that have already been processed.
                if (lineNumber <= nextContactLine) {
                    continue;
                }

                nextContactLine = lineNumber;

                if (line.isEmpty()) {
                    continue;
                }

                String[] idAndContact = line.split(":", 2);

                if (idAndContact.length != 2) {
                    throw new IllegalArgumentException(
                        "Invalid contact format on line " + lineNumber
                    );
                }

                String[] fields = idAndContact[1].split("\\|", -1);

                if (fields.length != 3) {
                    throw new IllegalArgumentException(
                        "Invalid contact format on line " + lineNumber
                    );
                }

                int id;

                try {
                    id = Integer.parseInt(idAndContact[0].trim());
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException(
                        "Invalid contact ID on line " + lineNumber,
                        exception
                    );
                }

                List<String> phoneNumbers = new ArrayList<>();

                if (!fields[1].isBlank()) {

                    for (String phone : fields[1].split(",")) {
                        phoneNumbers.add(phone.trim());
                    }
                }

                try {

                    if (addContact(
                        id,
                        fields[0].trim(),
                        phoneNumbers,
                        fields[2].trim()
                    )) {

                        contactsAdded++;

                    } else {

                        System.out.println(
                            "Skipping duplicate contact on line " + lineNumber
                        );
                    }

                } catch (IllegalArgumentException exception) {

                    System.out.println(
                        "Skipping invalid contact on line " + lineNumber
                        + ": " + exception.getMessage()
                    );
                }
            }
        }

        return contactsAdded;
    }

    // Displays one contact using its ID.
    public void viewContact(int IDTarget) {

        Node contact = phonebook.get(IDTarget);

        if (contact == null) {
            System.out.println("Contact ID not found.");
            return;
        }

        System.out.println("\n===== CONTACT INFORMATION =====");
        System.out.println("ID: " + contact.getContactID());
        System.out.println("Name: " + contact.getName());
        System.out.println("Phone Numbers: "
                + String.join(", ", contact.getPhoneNumbers()));
        System.out.println("Email: " + contact.getEmail());
        System.out.println("Category: " + contact.getCategory());
        System.out.println("Notes: " + contact.getNotes());
    }

    // Displays every contact in the phonebook.
    public void listContacts() {

        if (phonebook.isEmpty()) {
            System.out.println("There are no contacts in the phonebook.");
            return;
        }

        System.out.println("\n===== ALL CONTACTS =====");

        for (Node contact : phonebook.values()) {

            System.out.println(
                "ID: " + contact.getContactID()
                + " | Name: " + contact.getName()
                + " | Phone Numbers: "
                + String.join(", ", contact.getPhoneNumbers())
            );
        }

        System.out.println("\nTotal contacts: " + phonebook.size());
    }

    // Deletes a contact using its ID.
    public boolean removeContact(int IDTarget) {

        if (phonebook.isEmpty()) {
            System.out.println("No contacts are present in the phonebook to remove.");
            return false;
        }

        if (!phonebook.containsKey(IDTarget)) {
            System.out.println("This contact ID isn't present in the phonebook.");
            return false;
        }

        phonebook.remove(IDTarget);

        return true;
    }

    // Reads a contact ID from the user.
    private static Integer readContactID(Scanner scnr) {

        System.out.print("Enter contact ID: ");

        String input = scnr.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            System.out.println("Invalid ID.");
            return null;
        }
    }

    // Pauses before returning to the menu.
    private static void pauseForMenu(Scanner scnr) {

        System.out.println("\nPress ENTER to return to the menu...");
        scnr.nextLine();
    }

    // Runs the phonebook menu.
    public static void main(String[] args) throws FileNotFoundException {

        PhonebookSet phonebook = new PhonebookSet();

        Scanner scnr = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.println("\n===== PHONEBOOK MENU =====");
            System.out.println("1. Load all synthetic contacts.");
            System.out.println("2. View one contact.");
            System.out.println("3. List all contacts.");
            System.out.println("4. Edit a contact by ID.");
            System.out.println("5. Delete a contact by ID.");
            System.out.println("6. Search contacts.");
            System.out.println("7. Sort contacts.");
            System.out.println("8. Save contacts.");
            System.out.println("9. Load contacts.");
            System.out.println("0. Exit");

            System.out.print("Choose an option: ");

            String menuInput = scnr.nextLine().trim();

            int inputUser;

            try {
                inputUser = Integer.parseInt(menuInput);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid menu number.");
                pauseForMenu(scnr);
                continue;
            }

            switch (inputUser) {

                case 0:
                    running = false;
                    System.out.println("Exiting phonebook.");
                    break;

                case 1:
                case 9:

                    int numberOfAddedContacts =
                        phonebook.loadContactsFromFile("input.txt");

                    if (numberOfAddedContacts > 0) {

                        System.out.println(
                            "\nSuccessfully loaded "
                            + numberOfAddedContacts
                            + " contacts."
                        );

                    } else {

                        System.out.println(
                            "No new contacts were loaded. "
                            + "The file may already have been processed."
                        );
                    }

                    break;

                case 2:

                    Integer viewID = readContactID(scnr);

                    if (viewID != null) {
                        phonebook.viewContact(viewID);
                    }

                    break;

                case 3:

                    phonebook.listContacts();

                    break;

                case 4:

                    System.out.println("Edit contact has not been implemented yet.");

                    break;

                case 5:

                    Integer deleteID = readContactID(scnr);

                    if (deleteID != null) {

                        if (phonebook.removeContact(deleteID)) {
                            System.out.println("Contact deleted successfully.");
                        }
                    }

                    break;

                case 6:

                    System.out.println("Search has not been implemented yet.");

                    break;

                case 7:

                    System.out.println("Sorting has not been implemented yet.");

                    break;

                case 8:

                    System.out.println("Saving has not been implemented yet.");

                    break;

                default:

                    System.out.println("Invalid menu option.");

                    break;
            }

            if (running) {
                pauseForMenu(scnr);
            }
        }

        scnr.close();
    }
}
