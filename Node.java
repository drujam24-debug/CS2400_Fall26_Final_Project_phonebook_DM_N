
import java.util.ArrayList;

public class Node {

    private int contactID;
    private String name;
    private ArrayList<String> phoneNumbers;
    private String email;
    private String category;
    private String notes;

    public Node(int inputID, String inputName, ArrayList<String> inputPhoneNumbers,
                String inputEmail, String inputCategory, String inputNotes) {

        this.contactID = inputID;
        this.name = inputName;
        this.phoneNumbers = new ArrayList<>(inputPhoneNumbers);
        this.email = inputEmail;
        this.category = inputCategory;
        this.notes = inputNotes;
    }


    public int getContactID() {
        return contactID;
    }

    public String getName() {
        return name;
    }

    public ArrayList<String> getPhoneNumbers() {
        return new ArrayList<>(phoneNumbers);
    }

    public String getEmail() {
        return email;
    }

    public String getCategory() {
        return category;
    }

    public String getNotes() {
        return notes;
    }


    public void setContactID(int contactID) {
        this.contactID = contactID;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhoneNumbers(ArrayList<String> phoneNumbers) {
        this.phoneNumbers = new ArrayList<>(phoneNumbers);
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }


    public void addPhoneNumber(String phoneNumber) {
        phoneNumbers.add(phoneNumber);
    }

    public boolean removePhoneNumber(String phoneNumber) {
        return phoneNumbers.remove(phoneNumber);
    }
}
