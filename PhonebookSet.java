import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class PhonebookSet {
    HashMap<Integer, Node> phonebook = new HashMap<>();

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

        if (phonebook.containsKey(id)) {
            Node existing = phonebook.get(id);
            if (samePhoneNumbers(existing.getPhoneNumbers(), phoneNumbers)) {
                return false; // Same ID and same numbers: already in the phonebook.
            }

            // Same ID but different numbers: assign a new, unused ID.
            int newId = 1;
            while (phonebook.containsKey(newId)) {
                newId++;
            }
            id = newId;
        }


        Node contact = new Node(id, name, new ArrayList<>(phoneNumbers),
                                email == null ? "" : email, "", "");
        phonebook.put(id, contact);
        return true;
    }

    private boolean samePhoneNumbers(List<String> first, List<String> second) {
        return normalizedPhones(first).equals(normalizedPhones(second));
    }

    private Set<String> normalizedPhones(List<String> phoneNumbers) {
        Set<String> normalized = new HashSet<>();
        for (String phone : phoneNumbers) {
            normalized.add(phone.replaceAll("\\D", ""));
        }
        return normalized;
    }

    public int loadContactsFromFile(String fileName) throws FileNotFoundException {
        int lineNumber = 0;
        int added = 0;

        try (Scanner input = new Scanner(new File(fileName))) {
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                lineNumber++;
                if (line.isEmpty()) {
                    continue;
                }

                String[] idAndContact = line.split(":", 2);
                if (idAndContact.length != 2) {
                    throw new IllegalArgumentException("Invalid contact format on line " + lineNumber);
                }
                String[] fields = idAndContact[1].split("\\|", -1);
                if (fields.length != 3) {
                    throw new IllegalArgumentException("Invalid contact format on line " + lineNumber);
                }

                int id;
                try {
                    id = Integer.parseInt(idAndContact[0].trim());
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Invalid contact ID on line " + lineNumber, exception);
                }

                List<String> phoneNumbers = new ArrayList<>();
                if (!fields[1].isBlank()) {
                    for (String phone : fields[1].split(",")) {
                        phoneNumbers.add(phone.trim());
                    }
                }

                if (addContact(id, fields[0].trim(), phoneNumbers, fields[2].trim())) {
                    added++;
                    break; //so only add one successful contact
                } else {
                    System.err.println("Skipping duplicate contact ID " + id + " on line " + lineNumber);
                }
            }
        }

        return added;
    }

    public boolean removeContact(int IDTarget){
        if (phonebook.isEmpty()){
            System.out.println("No contacts are present in the phonebook to remove.");
            return false;
        }

        if (!phonebook.containsKey(IDTarget)){
            System.out.println("This contact ID isn't present in the phonebook, please type in a valid contact ID.");
            return false;
        }

        phonebook.remove(IDTarget);
        return true;
    }

    // CLI MENU FOR GRADER
    public static void main(String[] args) throws FileNotFoundException {
        PhonebookSet phonebook = new PhonebookSet();
        Scanner scnr = new Scanner(System.in);
        boolean running = true;
        int inputUser;
        int numberOfAddedContact;
        int numberOfAvaiableContactsToAdd = 13;

        //the some of the min requirements that are to be tested
        //MIGHT BE ALL NOT SURE
        while (running) {
            System.out.println("\n1. Adds a synthetic contact with a unique ID, name, at least one phone number, and optional email.\n There are " + numberOfAvaiableContactsToAdd + " possible contacts that can be added.");
            System.out.println("2. View one contact.");
            System.out.println("3. List all contacts.");
            System.out.println("4. Edit a contact by ID.");
            System.out.println("5. Delete a contact by ID.");
            System.out.println("6. Edit a contact by ID.");
            System.out.println("7. End the program.");
            System.out.println();

            inputUser = scnr.nextInt();

            //need if statements that scan input then call the needed methods to answer their request
            if (inputUser == 1 && numberOfAvaiableContactsToAdd != 0){
                numberOfAddedContact = phonebook.loadContactsFromFile("input.txt");

                if (numberOfAddedContact == 1){
                    numberOfAvaiableContactsToAdd--;
                    System.out.println(numberOfAddedContact + " contact has been added.");
                }
    
            }
            else if (inputUser == 1 && numberOfAvaiableContactsToAdd == 0){
                System.out.println("There are no longer any other avaiable contacts to add from the possible samples.");
            }

            if (inputUser == 7){
                running = false;
            }
        }

        scnr.close();
    }
}