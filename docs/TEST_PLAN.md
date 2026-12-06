# Test Plan

## Run command

From the repository root:

```powershell
mvn clean test
```

## Automated test coverage

`src/test/java/PhonebookTest.java` contains tests for:

| Category | Test cases | Expected behavior |
|---|---|---|
| Add and model | Add contact with multiple phones and optional email | Contact fields and phone list are stored correctly. |
| IDs | Duplicate ID with different phones; non-positive ID | Duplicate ID is reassigned to an available positive ID; non-positive IDs are rejected. |
| Duplicate phones | Same formatted number entered with different punctuation | Duplicate normalized phone is rejected. |
| Delete | Delete existing contact and attempt a second deletion | First deletion succeeds; second returns false; phone index entry is removed. |
| Validation | No phone numbers; invalid email or phone formatting | Invalid contact data is rejected. |
| Synthetic data | Load fixture | Valid synthetic records load; duplicate records are skipped. |
| Edit | Change name, phones, email, category, and notes | Updated fields are stored and phone-index keys are replaced. |
| Search | Exact phone, name prefix, and name keyword | Matching contact is returned; name matching ignores case. |
| Normalization | Search formatted number using digits only | Both forms resolve to the same contact. |
| No matches | Search for absent name | A no-results message is displayed. |
| Empty input | Search and sort an empty phonebook | Clear empty-phonebook messages are displayed. |
| Duplicate names | Search contacts sharing a display name | Both results display their distinct IDs. |
| Sorting | Sort by name and phone; identical names | Merge sort orders the displayed copy and uses contact ID as a deterministic tie-breaker. |
| Persistence | Save then load two phone numbers with no email | All phone numbers and optional fields survive the round trip. |

## Manual demonstration cases

1. Start the application using the README command.
2. Load synthetic contacts from `data/contacts.txt`.
3. List contacts and view one contact by ID.
4. Search for a phone number with and without punctuation.
5. Search by a mixed-case name prefix.
6. Sort by name and by phone number.
7. Edit a contact's phone number, then search for the old and new number.
8. Delete a contact, then search for its former phone number.
9. Enter an invalid phone number or email during manual contact creation.
10. Save contacts, exit, restart, and load the saved file.

## Execution record

Final execution record must be completed after running `mvn clean test` on the team's development machine:

- Date:
- Java version:
- Maven version:
- Tests run:
- Failures:
- Errors:
- Result:
