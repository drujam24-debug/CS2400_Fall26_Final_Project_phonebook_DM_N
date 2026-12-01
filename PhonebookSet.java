
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class PhonebookSet {

    private ArrayList<Node> contacts;
    private HashMap<Integer, Node> contactsByID;
    private HashMap<String, Integer> contactsByPhone;

    public PhonebookSet() {
        contacts = new ArrayList<>();
        contactsByID = new HashMap<>();
        contactsByPhone = new HashMap<>();
    }

    // CLI MENU FOR GRADER
    public static void main(String[] args) {
        Scanner scnr = new Scanner(System.in);

        boolean running = true;

        while (running) {
            System.out.println("\n1. Add a contact");
            System.out.println("2. View one contact");
            System.out.println("3. List all contacts");
            System.out.println("4. Edit a contact");
            System.out.println("5. Delete a contact");
            System.out.println("6. Search contacts");
            System.out.println("7. Sort contacts");
            System.out.println("8. Save contacts");
            System.out.println("9. Load contacts");
            System.out.println("0. Exit");

            System.out.print("Choose an option: ");

            int choice = scnr.nextInt();

            switch (choice) {
                case 0:
                    running = false;
                    break;

                default:
                    System.out.println("This feature has not been implemented yet.");
                    break;
            }
        }

        scnr.close();
    }
}
