import java.io.FileNotFoundException;
import java.util.Arrays;

public class PhonebookTest {
    public static void main(String[] args) throws FileNotFoundException {
        PhonebookSet phonebook = new PhonebookSet();
        if (!phonebook.addContact(42, "Test Contact",
                                  Arrays.asList("555-0100", "555-0101"), null)) {
            throw new AssertionError("A new contact should be added.");
        }

        Node contact = phonebook.phonebook.get(42);
        if (contact == null
                || !contact.getPhoneNumbers().equals(Arrays.asList("555-0100", "555-0101"))
                || !contact.getEmail().isEmpty()) {
            throw new AssertionError("The contact details were not stored correctly.");
        }
        if (!phonebook.addContact(42, "Different Contact",
                                  Arrays.asList("555-0102"), "other@example.com")
                || !phonebook.phonebook.containsKey(1)
                || phonebook.phonebook.get(1).getContactID() != 1) {
            throw new AssertionError("A different contact with the same ID should get a new ID.");
        }
        if (phonebook.addContact(42, "Same Contact",
                                 Arrays.asList("5550100", "5550101"), "same@example.com")) {
            throw new AssertionError("Matching phone numbers should identify an existing contact.");
        }
        if (!phonebook.removeContract(42) || phonebook.phonebook.containsKey(42)
                || phonebook.removeContract(42)) {
            throw new AssertionError("A contact should be removed once, and a missing ID should fail.");
        }

        PhonebookSet loaded = new PhonebookSet();
        if (loaded.loadContactsFromFile("input.txt") != 12
                || !loaded.phonebook.get(1002).getPhoneNumbers()
                        .equals(Arrays.asList("(555) 010-1002", "(555) 010-2002"))
                || !loaded.phonebook.get(1003).getEmail().isEmpty()
                || !"LLJ".equals(loaded.phonebook.get(1).getName())) {
            throw new AssertionError("Contacts were not loaded one record at a time from input.txt.");
        }
    }
}