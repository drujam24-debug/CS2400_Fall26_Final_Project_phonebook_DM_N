import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public class PhonebookSet {

    // Primary storage by contact ID and exact lookup by normalized phone number.
    HashMap<Integer, Node> phonebook = new HashMap<>();
    HashMap<String, Integer> phoneIndex = new HashMap<>();

    // Adds a contact using the original method signature.
    public boolean addContact(int id, String name, List<String> phoneNumbers, String email) {
        return addContact(id, name, phoneNumbers, email, "", "");
    }

    // Adds a contact with all available information.
    public boolean addContact(int id, String name, List<String> phoneNumbers,
                              String email, String category, String notes) {

        if (id <= 0) {
            throw new IllegalArgumentException("Contact ID must be positive.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Contact name must not be blank.");
        }

        if (phoneNumbers == null || phoneNumbers.isEmpty()) {
            throw new IllegalArgumentException("At least one phone number is required.");
        }

        if (phoneNumbers.stream().anyMatch(phone -> phone == null || phone.isBlank())) {
            throw new IllegalArgumentException("Phone numbers must not be blank.");
        }

        for (String phone : phoneNumbers) {
            if (!isValidPhoneNumber(phone)) {
                throw new IllegalArgumentException(
                    "Each phone number must contain 7-15 digits and use only digits, spaces, +, parentheses, periods, or hyphens."
                );
            }
        }

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException(
                "Email must have a valid format, such as name@example.com."
            );
        }

        Set<String> newPhones = normalizedPhones(phoneNumbers);

        if (newPhones.contains("") || newPhones.size() != phoneNumbers.size()) {
            throw new IllegalArgumentException("Invalid or repeated phone number.");
        }

        if (phonebook.containsKey(id)) {
            Node existing = phonebook.get(id);

            if (samePhoneNumbers(existing.getPhoneNumbers(), phoneNumbers)) {
                return false;
            }

            int newId = 1;

            while (phonebook.containsKey(newId)) {
                newId++;
            }

            id = newId;
        }

        // The phone index prevents duplicate normalized numbers in average O(1) time.
        for (String phone : newPhones) {
            if (phoneIndex.containsKey(phone)) {
                return false;
            }
        }

        Node contact = new Node(
            id,
            name,
            new ArrayList<>(phoneNumbers),
            email == null ? "" : email,
            category == null ? "" : category,
            notes == null ? "" : notes
        );

        phonebook.put(id, contact);

        for (String phone : newPhones) {
            phoneIndex.put(phone, id);
        }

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

    // Accepts 7-15 digits with common phone formatting.
    private boolean isValidPhoneNumber(String phone) {
        if (phone == null || !phone.matches("\\+?[0-9 ().-]+")) {
            return false;
        }

        boolean inParentheses = false;
        boolean hasDigitInParentheses = false;

        for (char character : phone.toCharArray()) {
            if (character == '(') {
                if (inParentheses) {
                    return false;
                }
                inParentheses = true;
                hasDigitInParentheses = false;
            } else if (character == ')') {
                if (!inParentheses || !hasDigitInParentheses) {
                    return false;
                }
                inParentheses = false;
            } else if (inParentheses && Character.isDigit(character)) {
                hasDigitInParentheses = true;
            }
        }

        if (inParentheses) {
            return false;
        }

        int digitCount = phone.replaceAll("\\D", "").length();
        return digitCount >= 7 && digitCount <= 15;
    }

    // Allows an empty email because email is optional.
    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return true;
        }

        return email.matches(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
        );
    }

    // Loads contacts from a file.
    public int loadContactsFromFile(String fileName) throws FileNotFoundException {

        int lineNumber = 0;
        int contactsAdded = 0;

        try (Scanner input = new Scanner(new File(fileName))) {

            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                lineNumber++;

                if (line.isEmpty()) {
                    continue;
                }

                String[] idAndContact = line.split(":", 2);

                if (idAndContact.length != 2) {
                    System.out.println("Skipping invalid line " + lineNumber + ".");
                    continue;
                }

                String[] fields = idAndContact[1].split("\\|", -1);

                if (fields.length != 3 && fields.length != 5) {
                    System.out.println("Skipping invalid line " + lineNumber + ".");
                    continue;
                }

                int id;

                try {
                    id = Integer.parseInt(idAndContact[0].trim());
                } catch (NumberFormatException exception) {
                    System.out.println("Skipping invalid ID on line " + lineNumber + ".");
                    continue;
                }

                List<String> phoneNumbers = new ArrayList<>();

                if (!fields[1].isBlank()) {
                    for (String phone : fields[1].split(",")) {
                        phoneNumbers.add(phone.trim());
                    }
                }

                String email = fields[2].trim();
                String category = fields.length == 5 ? fields[3].trim() : "";
                String notes = fields.length == 5 ? fields[4].trim() : "";

                try {
                    if (addContact(
                        id, fields[0].trim(), phoneNumbers,
                        email, category, notes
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

    // Saves all contacts to a file.
    public int saveContactsToFile(String fileName) throws IOException {

        try (PrintWriter output = new PrintWriter(new FileWriter(fileName))) {

            for (Node contact : phonebook.values()) {

                String phones = String.join(",", contact.getPhoneNumbers());

                output.println(
                    contact.getContactID() + ":"
                    + contact.getName() + "|"
                    + phones + "|"
                    + contact.getEmail() + "|"
                    + contact.getCategory() + "|"
                    + contact.getNotes()
                );
            }
        }

        return phonebook.size();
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

    // Edits an existing contact using its ID.
    public boolean editContact(int IDTarget, Scanner scnr) {

        Node contact = phonebook.get(IDTarget);

        if (contact == null) {
            System.out.println("Contact ID not found.");
            return false;
        }

        System.out.println("\n===== EDIT CONTACT =====");
        System.out.println("Press ENTER to keep an existing value.");
        System.out.println("Current name: " + contact.getName());
        System.out.print("New name: ");

        String newName = scnr.nextLine().trim();

        if (!newName.isEmpty()) {
            contact.setName(newName);
        }

        System.out.println("\nCurrent phone numbers: "
                + String.join(", ", contact.getPhoneNumbers()));
        System.out.println("Enter multiple phone numbers separated by commas.");
        System.out.print("New phone numbers: ");

        String phoneInput = scnr.nextLine().trim();

        if (!phoneInput.isEmpty()) {

            ArrayList<String> newPhoneNumbers = new ArrayList<>();

            for (String phone : phoneInput.split(",")) {
                newPhoneNumbers.add(phone.trim());
            }

            Set<String> newPhones = normalizedPhones(newPhoneNumbers);

            boolean invalidPhone = newPhoneNumbers.stream()
                    .anyMatch(phone -> !isValidPhoneNumber(phone));

            if (invalidPhone || newPhones.contains("")
                    || newPhones.size() != newPhoneNumbers.size()) {
                System.out.println(
                    "Invalid or repeated phone numbers. The original numbers were kept."
                );
            } else {

                boolean duplicatePhone = false;

                for (String phone : newPhones) {
                    Integer ownerID = phoneIndex.get(phone);

                    if (ownerID != null && ownerID != IDTarget) {
                        duplicatePhone = true;
                        break;
                    }
                }

                if (duplicatePhone) {
                    System.out.println(
                        "One or more phone numbers belong to another contact. "
                        + "The original numbers were kept."
                    );
                } else {
                    // Remove the old keys before adding the edited phone numbers.
                    for (String oldPhone : normalizedPhones(contact.getPhoneNumbers())) {
                        phoneIndex.remove(oldPhone);
                    }

                    contact.setPhoneNumbers(newPhoneNumbers);

                    for (String newPhone : newPhones) {
                        phoneIndex.put(newPhone, IDTarget);
                    }
                }
            }
        }

        System.out.println("\nCurrent email: " + contact.getEmail());
        System.out.print("New email: ");
        String newEmail = scnr.nextLine().trim();

        if (!newEmail.isEmpty()) {
            if (isValidEmail(newEmail)) {
                contact.setEmail(newEmail);
            } else {
                System.out.println(
                    "Invalid email format. The original email was kept."
                );
            }
        }

        System.out.println("\nCurrent category: " + contact.getCategory());
        System.out.print("New category: ");
        String newCategory = scnr.nextLine().trim();

        if (!newCategory.isEmpty()) {
            contact.setCategory(newCategory);
        }

        System.out.println("\nCurrent notes: " + contact.getNotes());
        System.out.print("New notes: ");
        String newNotes = scnr.nextLine().trim();

        if (!newNotes.isEmpty()) {
            contact.setNotes(newNotes);
        }

        System.out.println("\nContact updated successfully.");
        return true;
    }

    // Searches contacts by phone number or name.
    public void searchContacts(Scanner scnr) {

        if (phonebook.isEmpty()) {
            System.out.println("There are no contacts to search.");
            return;
        }

        System.out.println("\n===== SEARCH CONTACTS =====");
        System.out.println("1. Search by exact phone number.");
        System.out.println("2. Search by name prefix.");
        System.out.println("3. Search by name keyword.");
        System.out.print("Choose a search type: ");

        String choice = scnr.nextLine().trim();

        System.out.print("Enter your search: ");
        String searchText = scnr.nextLine().trim();

        if (searchText.isEmpty()) {
            System.out.println("Search text cannot be empty.");
            return;
        }

        List<Node> results = new ArrayList<>();

        switch (choice) {

            case "1":
                String normalizedSearch = searchText.replaceAll("\\D", "");

                if (!isValidPhoneNumber(searchText)) {
                    System.out.println("Please enter a valid phone number.");
                    return;
                }

                Integer matchingID = phoneIndex.get(normalizedSearch);

                if (matchingID != null) {
                    Node matchingContact = phonebook.get(matchingID);

                    if (matchingContact != null) {
                        results.add(matchingContact);
                    }
                }
                break;

            case "2":
                String prefix = searchText.toLowerCase(Locale.ROOT);

                for (Node contact : phonebook.values()) {
                    if (contact.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                        results.add(contact);
                    }
                }
                break;

            case "3":
                String keyword = searchText.toLowerCase(Locale.ROOT);

                for (Node contact : phonebook.values()) {
                    if (contact.getName().toLowerCase(Locale.ROOT).contains(keyword)) {
                        results.add(contact);
                    }
                }
                break;

            default:
                System.out.println("Invalid search option.");
                return;
        }

        if (results.isEmpty()) {
            System.out.println("No matching contacts were found.");
            return;
        }

        System.out.println("\n===== SEARCH RESULTS =====");

        for (Node contact : results) {
            System.out.println(
                "ID: " + contact.getContactID()
                + " | Name: " + contact.getName()
                + " | Phone Numbers: "
                + String.join(", ", contact.getPhoneNumbers())
            );
        }

        System.out.println("\nMatching contacts: " + results.size());
    }

    // Sorts contacts using Merge Sort.
    public void sortContacts(Scanner scnr) {

        if (phonebook.isEmpty()) {
            System.out.println("There are no contacts to sort.");
            return;
        }

        System.out.println("\n===== SORT CONTACTS =====");
        System.out.println("1. Sort alphabetically by name.");
        System.out.println("2. Sort by phone number.");
        System.out.print("Choose a sorting method: ");

        String choice = scnr.nextLine().trim();

        int sortType;

        if (choice.equals("1")) {
            sortType = 1;
        } else if (choice.equals("2")) {
            sortType = 2;
        } else {
            System.out.println("Invalid sorting option.");
            return;
        }

        List<Node> contacts = new ArrayList<>(phonebook.values());
        List<Node> sortedContacts = mergeSort(contacts, sortType);

        if (sortType == 1) {
            System.out.println("\n===== CONTACTS SORTED BY NAME =====");
        } else {
            System.out.println("\n===== CONTACTS SORTED BY PHONE NUMBER =====");
        }

        displayContacts(sortedContacts);
    }

    // Recursively divides the list and sorts each half.
    private List<Node> mergeSort(List<Node> contacts, int sortType) {

        if (contacts.size() <= 1) {
            return contacts;
        }

        int middle = contacts.size() / 2;

        List<Node> left = new ArrayList<>(contacts.subList(0, middle));
        List<Node> right = new ArrayList<>(contacts.subList(middle, contacts.size()));

        left = mergeSort(left, sortType);
        right = mergeSort(right, sortType);

        return merge(left, right, sortType);
    }

    // Combines two sorted lists.
    private List<Node> merge(List<Node> left, List<Node> right, int sortType) {

        List<Node> merged = new ArrayList<>();

        int leftIndex = 0;
        int rightIndex = 0;

        while (leftIndex < left.size() && rightIndex < right.size()) {

            if (compareContacts(
                    left.get(leftIndex),
                    right.get(rightIndex),
                    sortType) <= 0) {

                merged.add(left.get(leftIndex));
                leftIndex++;
            } else {
                merged.add(right.get(rightIndex));
                rightIndex++;
            }
        }

        while (leftIndex < left.size()) {
            merged.add(left.get(leftIndex));
            leftIndex++;
        }

        while (rightIndex < right.size()) {
            merged.add(right.get(rightIndex));
            rightIndex++;
        }

        return merged;
    }

    // Compares contacts using the selected sorting method.
    private int compareContacts(Node first, Node second, int sortType) {

        if (sortType == 1) {
            int nameComparison =
                    first.getName().compareToIgnoreCase(second.getName());

            if (nameComparison != 0) {
                return nameComparison;
            }

            return Integer.compare(first.getContactID(), second.getContactID());
        }

        String firstPhone = first.getPhoneNumbers().get(0)
                .replaceAll("\\D", "");

        String secondPhone = second.getPhoneNumbers().get(0)
                .replaceAll("\\D", "");

        int phoneComparison = firstPhone.compareTo(secondPhone);

        if (phoneComparison != 0) {
            return phoneComparison;
        }

        int nameComparison =
                first.getName().compareToIgnoreCase(second.getName());

        if (nameComparison != 0) {
            return nameComparison;
        }

        return Integer.compare(first.getContactID(), second.getContactID());
    }

    // Displays a list of contacts.
    private void displayContacts(List<Node> contacts) {

        for (Node contact : contacts) {
            System.out.println(
                "ID: " + contact.getContactID()
                + " | Name: " + contact.getName()
                + " | Phone Numbers: "
                + String.join(", ", contact.getPhoneNumbers())
            );
        }

        System.out.println("\nTotal contacts: " + contacts.size());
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

        Node removed = phonebook.remove(IDTarget);

        for (String phone : removed.getPhoneNumbers()) {
            phoneIndex.remove(phone.replaceAll("\\D", ""));
        }

        return true;
    }

    // Prompts the user to enter a new contact.
    public void addManualContact(Scanner scnr) {

        System.out.println("\n===== ADD CONTACT =====");
        System.out.print("Enter contact ID: ");
        String idInput = scnr.nextLine().trim();

        int id;
        try {
            id = Integer.parseInt(idInput);
        } catch (NumberFormatException exception) {
            System.out.println("Invalid ID. Contact was not added.");
            return;
        }

        if (id <= 0 || phonebook.containsKey(id)) {
            System.out.println("ID must be positive and not already in use. Contact was not added.");
            return;
        }

        System.out.print("Enter name: ");
        String name = scnr.nextLine().trim();

        List<String> phoneNumbers = new ArrayList<>();

        while (true) {
            System.out.println("Enter phone numbers separated by commas.");
            System.out.print("Phone number(s): ");
            String phoneInput = scnr.nextLine().trim();

            List<String> enteredPhones = new ArrayList<>();
            if (!phoneInput.isEmpty()) {
                for (String phone : phoneInput.split(",", -1)) {
                    enteredPhones.add(phone.trim());
                }
            }

            String phoneProblem = null;

            if (enteredPhones.isEmpty()) {
                phoneProblem = "At least one phone number is required.";
            } else {
                Set<String> enteredNormalized = new HashSet<>();

                for (String phone : enteredPhones) {
                    if (!isValidPhoneNumber(phone)) {
                        phoneProblem = "Invalid phone number: " + phone
                                + ". Use 7-15 digits and only common phone formatting.";
                        break;
                    }

                    String normalized = phone.replaceAll("\\D", "");

                    if (!enteredNormalized.add(normalized)) {
                        phoneProblem = "The same phone number was entered more than once.";
                        break;
                    }

                    boolean alreadyUsed = phoneIndex.containsKey(normalized);

                    if (alreadyUsed) {
                        phoneProblem = "That phone number already belongs to another contact: "
                                + phone;
                        break;
                    }
                }
            }

            if (phoneProblem == null) {
                phoneNumbers = enteredPhones;
                break;
            }

            System.out.println("\n" + phoneProblem);
            if (!askToRetry(scnr, "Would you like to enter the phone number(s) again? (Y/N): ")) {
                System.out.println("Contact creation canceled. No contact was added.");
                return;
            }
        }

        String email;
        while (true) {
            System.out.print("Enter email (or press ENTER to skip): ");
            email = scnr.nextLine().trim();

            if (isValidEmail(email)) {
                break;
            }

            System.out.println("Invalid email. Enter an address such as name@example.com.");
            if (!askToRetry(scnr, "Would you like to enter the email again? (Y/N): ")) {
                System.out.println("Contact creation canceled. No contact was added.");
                return;
            }
        }

        System.out.print("Enter category (or press ENTER to skip): ");
        String category = scnr.nextLine().trim();

        System.out.print("Enter notes (or press ENTER to skip): ");
        String notes = scnr.nextLine().trim();

        try {
            if (addContact(id, name, phoneNumbers, email, category, notes)) {
                System.out.println("Contact added successfully with ID " + id + ".");
            } else {
                System.out.println("A contact already uses one or more of those phone numbers. Contact was not added.");
            }
        } catch (IllegalArgumentException exception) {
            System.out.println("Contact was not added: " + exception.getMessage());
        }
    }

    // Asks whether the user wants to retry an invalid entry.
    private boolean askToRetry(Scanner scnr, String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = scnr.nextLine().trim();

            if (answer.equalsIgnoreCase("Y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("N")) {
                return false;
            }

            System.out.println("Please enter Y or N.");
        }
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
    public static void main(String[] args) throws FileNotFoundException, IOException {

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
            System.out.println("9. Load saved contacts.");
            System.out.println("10. Add a contact manually.");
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
                    int numberOfAddedContacts =
                        phonebook.loadContactsFromFile("data/contacts.txt");

                    System.out.println(
                        numberOfAddedContacts > 0
                        ? "Successfully loaded " + numberOfAddedContacts + " synthetic contacts."
                        : "No new synthetic contacts were loaded."
                    );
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
                    Integer editID = readContactID(scnr);

                    if (editID != null) {
                        phonebook.editContact(editID, scnr);
                    }
                    break;

                case 5:
                    Integer deleteID = readContactID(scnr);

                    if (deleteID != null && phonebook.removeContact(deleteID)) {
                        System.out.println("Contact deleted successfully.");
                    }
                    break;

                case 6:
                    phonebook.searchContacts(scnr);
                    break;

                case 7:
                    phonebook.sortContacts(scnr);
                    break;

                case 8:
                    int savedCount = phonebook.saveContactsToFile("contacts.txt");

                    System.out.println(
                        "Successfully saved " + savedCount
                        + " contacts to contacts.txt."
                    );
                    break;

                case 9:
                    int loadedCount =
                        phonebook.loadContactsFromFile("contacts.txt");

                    System.out.println(
                        loadedCount > 0
                        ? "Successfully loaded " + loadedCount + " saved contacts."
                        : "No new saved contacts were loaded."
                    );
                    break;

                case 10:
                    phonebook.addManualContact(scnr);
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