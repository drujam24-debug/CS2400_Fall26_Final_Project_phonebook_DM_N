
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class PhonebookSet {

    // KEPT: Original contact storage.
    HashMap<Integer, Node> phonebook = new HashMap<>();

    // ADDED: Tracks the next contact to load.
    private int nextContactLine = 0;

    // ADDED: Tracks remaining synthetic contacts.
    private int numberOfAvailableContacts = 12;

    // KEPT: Original addContact method.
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

        // KEPT: Checks for duplicate IDs and phone numbers.
        if (phonebook.containsKey(id)) {

            Node existing = phonebook.get(id);

            if (samePhoneNumbers(existing.getPhoneNumbers(), phoneNumbers)) {
                return false;
            }

            // KEPT: Assigns a new ID when the requested ID already exists.
            int newId = 1;

            while (phonebook.containsKey(newId)) {
                newId++;
            }

            id = newId;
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

    // KEPT: Compares normalized phone numbers.
    private boolean samePhoneNumbers(List<String> first, List<String> second) {
        return normalizedPhones(first).equals(normalizedPhones(second));
    }

    // KEPT: Removes formatting from phone numbers.
    private Set<String> normalizedPhones(List<String> phoneNumbers) {

        Set<String> normalized = new HashSet<>();

        for (String phone : phoneNumbers) {
            normalized.add(phone.replaceAll("\\D", ""));
        }

        return normalized;
    }

    // CHANGED: Loads one valid contact per call.
    public int loadContactsFromFile(String fileName) throws FileNotFoundException {

        int lineNumber = 0;

        try (Scanner input = new Scanner(new File(fileName))) {

            while (input.hasNextLine()) {

                String line = input.nextLine().trim();
                lineNumber++;

                // ADDED: Skips previously processed lines.
                if (lineNumber <= nextContactLine) {
                    continue;
                }

                // ADDED: Remembers the current file position.
                nextContactLine = lineNumber;

                if (line.isEmpty()) {
                    continue;
                }

                // KEPT: Separates the contact ID from its information.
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

                // KEPT: Supports multiple phone numbers.
                List<String> phoneNumbers = new ArrayList<>();

                if (!fields[1].isBlank()) {
                    for (String phone : fields[1].split(",")) {
                        phoneNumbers.add(phone.trim());
                    }
                }

                // CHANGED: Stops after successfully adding one contact.
                if (addContact(
                    id,
                    fields[0].trim(),
                    phoneNumbers,
                    fields[2].trim()
                )) {

                    return 1;

                } else {

                    System.out.println(
                        "Skipping duplicate contact on line " + lineNumber
                    );
                }
            }
        }

        return 0;
    }

    // KEPT: Original contact deletion method.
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

    // View contact
    public void viewContact(int IDTarget){
        Node contact = phonebook.get(IDTarget); // gets the contact in phonebook based on the ID provided  

        if (phonebook.isEmpty()) {
            System.out.println("No contacts are present in the phonebook to view.");
            return;
        }

        if (!phonebook.containsKey(IDTarget)) {
            System.out.println("This contact ID isn't present in the phonebook.");
            return;
        }

        String name = contact.getName();
        ArrayList<String> phoneNumbers = new ArrayList<>(contact.getPhoneNumbers());
        String email = contact.getEmail();

        printContact(IDTarget, name, phoneNumbers, email);
        
    }

    //if not used by more than 1 method, move back into viewContact ***********************************************************************************************************
    public void printContact(int IDTarget, String name, ArrayList<String> phoneNumbers, String email){

        System.out.println("Contact " + IDTarget + " :\n  " + name + "\n  " + phoneNumbers + "\n  " + email);
        return;
    }
    
    // List all contacts using viewContact() per contact
    public void listAllContacts(){
        
        if (phonebook.isEmpty()) {
            System.out.println("No contacts are present in the phonebook to view.");
            return;
        }

        for(Integer id : phonebook.keySet()){ //phonebook.keySet() provides all the keys or IDs of every contact added in the hashMap
            viewContact(id);
            System.out.println();
        }
    }
    // CHANGED: Updated menu and input validation.
    public static void main(String[] args) throws FileNotFoundException {

        PhonebookSet phonebook = new PhonebookSet();

        Scanner scnr = new Scanner(System.in);

        boolean running = true;

        int inputUser;
        int numberOfAddedContact;

        while (running) {

            System.out.println("\n===== PHONEBOOK MENU =====");

            System.out.println(
                "1. Add a synthetic contact (" +
                phonebook.numberOfAvailableContacts +
                " remaining)"
            );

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

            // ADDED: Validates menu input.
            if (!scnr.hasNextInt()) {
                System.out.println("Please enter a valid menu number.");
                scnr.nextLine();
                continue;
            }

            inputUser = scnr.nextInt();

            switch (inputUser) {

                case 0:
                    running = false;
                    System.out.println("Exiting phonebook.");
                    break;

                case 1:

                    // CHANGED: Adds one synthetic contact per selection.
                    if (phonebook.numberOfAvailableContacts > 0) {

                        numberOfAddedContact =
                            phonebook.loadContactsFromFile("input.txt");

                        if (numberOfAddedContact == 1) {

                            phonebook.numberOfAvailableContacts--;

                            System.out.println("1 contact has been added.");

                        } else {

                            phonebook.numberOfAvailableContacts = 0;

                            System.out.println("There are no more contacts to load.");
                        }

                    } else {

                        System.out.println("There are no more synthetic contacts available.");
                    }

                    break;

                case 2:
                    System.out.println("Input a contact ID to view a specific contact.");

                    int inputID = scnr.nextInt();
                    phonebook.viewContact(inputID);

                    break;

                case 3:
                    phonebook.listAllContacts();
                    break;

                case 4:
                    System.out.println("Edit contact has not been implemented yet.");
                    break;

                case 5:
                    System.out.print("Enter the contact ID to delete: ");

                    if (scnr.hasNextInt()) {
                        int id = scnr.nextInt();

                        if (phonebook.removeContact(id)) {
                            System.out.println("Contact deleted successfully.");
                        }
                    } else {
                        System.out.println("Invalid ID.");
                        scnr.nextLine();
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

                case 9:
                    System.out.println("Use option 1 to load synthetic contacts one at a time.");
                    break;

                default:
                    System.out.println("Invalid menu option.");
                    break;
            }
        }

        scnr.close();
    }
}
