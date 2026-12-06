
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Scanner;

public class PhonebookTest {

    @Test
    void addsContactAndStoresDetails() {
        PhonebookSet phonebook = new PhonebookSet();

        assertTrue(phonebook.addContact(
            42, "Test Contact",
            Arrays.asList("555-0100", "555-0101"), null
        ));

        Node contact = phonebook.phonebook.get(42);

        assertNotNull(contact);
        assertEquals(
            Arrays.asList("555-0100", "555-0101"),
            contact.getPhoneNumbers()
        );
        assertEquals("", contact.getEmail());
    }

    @Test
    void assignsNewIDWhenIDAlreadyExists() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            42, "Test Contact",
            Arrays.asList("555-0100"), null
        );

        assertTrue(phonebook.addContact(
            42, "Different Contact",
            Arrays.asList("555-0102"), "other@example.com"
        ));

        assertTrue(phonebook.phonebook.containsKey(1));
        assertEquals(1, phonebook.phonebook.get(1).getContactID());
    }

    @Test
    void rejectsDuplicatePhoneNumbers() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            42, "Test Contact",
            Arrays.asList("555-0100", "555-0101"), null
        );

        assertFalse(phonebook.addContact(
            43, "Same Contact",
            Arrays.asList("5550100"), "same@example.com"
        ));

        assertEquals(42, phonebook.phoneIndex.get("5550100").intValue());
    }

    @Test
    void removesContactOnlyOnce() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            42, "Test Contact",
            Arrays.asList("555-0100"), null
        );

        assertTrue(phonebook.removeContact(42));
        assertFalse(phonebook.phonebook.containsKey(42));
        assertFalse(phonebook.phoneIndex.containsKey("5550100"));
        assertFalse(phonebook.removeContact(42));
    }

    @Test
    void skipsSameIDAndSamePhoneAsDuplicate() {
        PhonebookSet phonebook = new PhonebookSet();

        assertTrue(phonebook.addContact(
            42, "Original Contact", Arrays.asList("555-0100"), null
        ));

        assertFalse(phonebook.addContact(
            42, "Duplicate Contact", Arrays.asList("(555) 0100"), null
        ));

        assertEquals(1, phonebook.phonebook.size());
        assertEquals("Original Contact", phonebook.phonebook.get(42).getName());
    }

    @Test
    void rejectsContactWithNoPhoneNumbers() {
        PhonebookSet phonebook = new PhonebookSet();

        assertThrows(IllegalArgumentException.class, () ->
            phonebook.addContact(
                42, "Test Contact",
                Arrays.asList(), null
            )
        );
    }

    @Test
    void rejectsInvalidEmail() {
        PhonebookSet phonebook = new PhonebookSet();

        assertThrows(IllegalArgumentException.class, () ->
            phonebook.addContact(
                42, "Test Contact",
                Arrays.asList("555-0100"), "not-an-email"
            )
        );
    }

    @Test
    void acceptsFormattedPhoneAndRejectsMalformedFormatting() {
        PhonebookSet phonebook = new PhonebookSet();

        assertTrue(phonebook.addContact(
            42, "Test Contact", Arrays.asList("+1 (909) 555-0100"), null
        ));

        for (String invalidPhone : Arrays.asList(
                "555\t0100", "555(0100", "555)0100(", "55()50100", "555+0100")) {
            assertThrows(IllegalArgumentException.class, () ->
                phonebook.addContact(
                    43, "Invalid Contact", Arrays.asList(invalidPhone), null
                )
            );
        }
    }

    @Test
    void loadsSyntheticContactsFromFile() throws FileNotFoundException {
        PhonebookSet loaded = new PhonebookSet();

        assertEquals(11, loaded.loadContactsFromFile("data/contacts.txt"));

        assertEquals(
            Arrays.asList("(555) 010-1002", "(555) 010-2002"),
            loaded.phonebook.get(1002).getPhoneNumbers()
        );

        assertEquals("", loaded.phonebook.get(1003).getEmail());
        assertEquals("LLJ", loaded.phonebook.get(1).getName());
    }

    @Test
    void editsContactInformation() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            42, "Old Name",
            Arrays.asList("555-0100"), "old@example.com"
        );

        Scanner input = new Scanner(
            "New Name\n555-0200, 555-0201\nnew@example.com\nFamily\nUpdated notes\n"
        );

        assertTrue(phonebook.editContact(42, input));

        Node contact = phonebook.phonebook.get(42);

        assertEquals("New Name", contact.getName());
        assertEquals(
            Arrays.asList("555-0200", "555-0201"),
            contact.getPhoneNumbers()
        );
        assertEquals("new@example.com", contact.getEmail());
        assertEquals("Family", contact.getCategory());
        assertEquals("Updated notes", contact.getNotes());
        assertFalse(phonebook.phoneIndex.containsKey("5550100"));
        assertEquals(42, phonebook.phoneIndex.get("5550200").intValue());
        assertEquals(42, phonebook.phoneIndex.get("5550201").intValue());
    }

    @Test
    void rejectsEditThatWouldStealAnotherContactsPhone() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(42, "First", Arrays.asList("555-0100"), null);
        phonebook.addContact(43, "Second", Arrays.asList("555-0200"), null);

        Scanner input = new Scanner("\n555-0200\n\n\n\n");

        assertTrue(phonebook.editContact(42, input));

        assertEquals(42, phonebook.phoneIndex.get("5550100").intValue());
        assertEquals(43, phonebook.phoneIndex.get("5550200").intValue());
        assertEquals(
            Arrays.asList("555-0100"),
            phonebook.phonebook.get(42).getPhoneNumbers()
        );
    }

    @Test
    void searchesByExactPhoneAndName() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            42, "Jordan Lee",
            Arrays.asList("555-0100"), null
        );

        String phoneResults = captureOutput(() ->
    phonebook.searchContacts(new Scanner("1\n555-0100\n"))
);

        String prefixResults = captureOutput(() ->
            phonebook.searchContacts(new Scanner("2\njor\n"))
        );

        String keywordResults = captureOutput(() ->
            phonebook.searchContacts(new Scanner("3\nLEE\n"))
        );

        assertTrue(phoneResults.contains("Jordan Lee"));
        assertTrue(prefixResults.contains("Jordan Lee"));
        assertTrue(keywordResults.contains("Jordan Lee"));
    }

    @Test
    void sortsContactsAlphabetically() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(1, "Zara", Arrays.asList("555-0103"), null);
        phonebook.addContact(2, "Alice", Arrays.asList("555-0101"), null);
        phonebook.addContact(3, "Mike", Arrays.asList("555-0102"), null);

        String output = captureOutput(() ->
            phonebook.sortContacts(new Scanner("1\n"))
        );

        assertTrue(output.indexOf("Alice") < output.indexOf("Mike"));
        assertTrue(output.indexOf("Mike") < output.indexOf("Zara"));

        assertEquals(3, phonebook.phonebook.size());
    }

    @Test
    void sortsContactsByPhoneNumber() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(1, "Zara", Arrays.asList("555-0103"), null);
        phonebook.addContact(2, "Alice", Arrays.asList("555-0101"), null);
        phonebook.addContact(3, "Mike", Arrays.asList("555-0102"), null);

        String output = captureOutput(() ->
            phonebook.sortContacts(new Scanner("2\n"))
        );

        assertTrue(output.indexOf("Alice") < output.indexOf("Mike"));
        assertTrue(output.indexOf("Mike") < output.indexOf("Zara"));
    }

    @Test
    void viewsAndListsContactsWithTheirIDs() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            42, "Jordan Lee", Arrays.asList("555-0100"), null
        );

        String viewOutput = captureOutput(() -> phonebook.viewContact(42));
        String listOutput = captureOutput(phonebook::listContacts);

        assertTrue(viewOutput.contains("ID: 42"));
        assertTrue(viewOutput.contains("Jordan Lee"));
        assertTrue(listOutput.contains("ID: 42"));
        assertTrue(listOutput.contains("Total contacts: 1"));
    }

    @Test
    void savesAndReloadsMultiplePhoneNumbersWithoutEmail(@TempDir Path tempDir)
            throws Exception {

        PhonebookSet original = new PhonebookSet();

        original.addContact(
            55,
            "Morgan Smith",
            Arrays.asList("555-0300", "555-0301"),
            null,
            "Friend",
            "Test contact"
        );

        Path saveFile = tempDir.resolve("test-contacts.txt");

        assertEquals(1, original.saveContactsToFile(saveFile.toString()));

        PhonebookSet loaded = new PhonebookSet();

        assertEquals(1, loaded.loadContactsFromFile(saveFile.toString()));

        Node contact = loaded.phonebook.get(55);

        assertNotNull(contact);
        assertEquals("Morgan Smith", contact.getName());
        assertEquals(
            Arrays.asList("555-0300", "555-0301"),
            contact.getPhoneNumbers()
        );
        assertEquals("", contact.getEmail());
        assertEquals("Friend", contact.getCategory());
        assertEquals("Test contact", contact.getNotes());
    }

    @Test
    void searchesByNormalizedPhoneNumber() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            77, "Taylor Brooks",
            Arrays.asList("(909) 555-0100"), null
        );

        String output = captureOutput(() ->
            phonebook.searchContacts(new Scanner("1\n9095550100\n"))
        );

        assertTrue(output.contains("Taylor Brooks"));
        assertEquals(77, phonebook.phoneIndex.get("9095550100").intValue());
    }

    @Test
    void reportsNoSearchMatches() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(
            77, "Taylor Brooks",
            Arrays.asList("555-0100"), null
        );

        String output = captureOutput(() ->
            phonebook.searchContacts(new Scanner("2\nNobody\n"))
        );

        assertTrue(output.contains("No matching contacts were found."));
    }

    @Test
    void handlesEmptyPhonebookSearchAndSort() {
        PhonebookSet phonebook = new PhonebookSet();

        String searchOutput = captureOutput(() ->
            phonebook.searchContacts(new Scanner(""))
        );

        String sortOutput = captureOutput(() ->
            phonebook.sortContacts(new Scanner(""))
        );

        assertTrue(searchOutput.contains("There are no contacts to search."));
        assertTrue(sortOutput.contains("There are no contacts to sort."));
    }

    @Test
    void duplicateNamesAreDistinguishedByID() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(20, "Alex Kim", Arrays.asList("555-0120"), null);
        phonebook.addContact(10, "Alex Kim", Arrays.asList("555-0110"), null);

        String output = captureOutput(() ->
            phonebook.searchContacts(new Scanner("2\nAlex\n"))
        );

        assertTrue(output.contains("ID: 20"));
        assertTrue(output.contains("ID: 10"));
    }

    @Test
    void sortsIdenticalNamesByContactID() {
        PhonebookSet phonebook = new PhonebookSet();

        phonebook.addContact(20, "Alex Kim", Arrays.asList("555-0120"), null);
        phonebook.addContact(10, "Alex Kim", Arrays.asList("555-0110"), null);

        String output = captureOutput(() ->
            phonebook.sortContacts(new Scanner("1\n"))
        );

        assertTrue(output.indexOf("ID: 10") < output.indexOf("ID: 20"));
    }

    @Test
    void rejectsNonPositiveContactID() {
        PhonebookSet phonebook = new PhonebookSet();

        assertThrows(IllegalArgumentException.class, () ->
            phonebook.addContact(
                0, "Invalid ID", Arrays.asList("555-0100"), null
            )
        );
    }

    private String captureOutput(Runnable action) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output));
            action.run();
        } finally {
            System.setOut(originalOutput);
        }

        return output.toString();
    }
}
