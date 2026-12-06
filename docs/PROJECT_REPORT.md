# Project Report: Phonebook

## 1. Project identity

- Project title: Phonebook
- Team members: Denia Maldonado-Dominguez and Nehemiah Ector
- Repository URL: https://github.com/drujam24-debug/CS2400_Fall26_Final_Project_phonebook_DM_N
- Selected difficulty: Easy
- Date: December 5, 2026

## 2. Problem and users

The application stores and retrieves contact records for a user who needs a small local phonebook. Users can add, view, list, edit, delete, search, sort, save, and load contacts. The project is limited to a local command-line program and synthetic records. Cloud synchronization, real address-book integration, and authentication are out of scope.

## 3. Requirements

Functional requirements include contact creation with a unique ID, name, and at least one phone number; optional email; view/list/edit/delete by ID; exact normalized phone search; name prefix and keyword search; sorting by name and phone; duplicate handling; validation; and local persistence.

Input assumptions:
1. Contact IDs are positive integers.
2. Phone numbers contain 7 through 15 digits and may include spaces, `+`, parentheses, periods, and hyphens.
3. Phone numbers are unique after non-digit characters are removed.
4. Email is optional; a non-empty email must match the application's documented basic format.
5. The text-file format reserves `|` and newline as delimiters and uses commas between phone numbers.

## 4. Design

`Node` stores one contact and its list of phone numbers. `PhonebookSet` maintains a primary `HashMap<Integer, Node>` by contact ID and a secondary `HashMap<String, Integer>` from normalized phone number to contact ID. The invariant is that every phone number stored in a contact has exactly one normalized phone-index entry pointing back to that contact, and no normalized number is assigned to two contacts.

See `docs/DESIGN.md` for the architecture diagram and further details.

## 5. Core algorithm

Exact phone search:
1. Remove all non-digit characters from the user's search input.
2. Use the resulting string as a key in `phoneIndex`.
3. If an ID is found, retrieve the contact from `phonebook` and display its ID, name, and phone numbers.

Merge sort:
1. Copy the contact values into a temporary list.
2. Recursively divide the list into halves until each sublist has at most one item.
3. Merge the halves in sorted order using the selected comparator.
4. For name sorting, compare names case-insensitively and break ties by ID.
5. For phone sorting, compare normalized first phone numbers, then names, then IDs.

A linear phone scan was considered as a simpler alternative. The secondary hash index uses additional memory but supports average constant-time exact lookup and duplicate checking.

## 6. Complexity

The project defines `n` as the number of contacts, `p` as the total number of phone-number entries, `k` as the maximum key length examined, and `L` as the total serialized file length. See `docs/COMPLEXITY.md` for operation-by-operation time and auxiliary-space analysis.

No benchmark results are claimed; the analysis is based on the implemented algorithms and expected HashMap behavior.

## 7. Testing

JUnit 5 tests cover contact creation, ID conflicts, duplicate phone numbers, validation, deletion, editing, exact phone and name search, normalization, no-result and empty-phonebook cases, sorting, and a save/load round trip with multiple phone numbers and no email.

Run tests with:

```bash
mvn clean test
```

Final Maven run: 2026-12-06
- Java: 25.0.5.0.2
- Maven: 3.10.0
- Tests run: 22
- Failures: 0
- Errors: 0
- Skipped: 0
- Result: BUILD SUCCESS

## 8. Demonstration

Demo video/screenshots: [Add a link to the team's demo video or screenshots in the `demo/` folder.]

The demonstration should show startup, loading synthetic contacts, listing and viewing, exact phone and name search, merge sort, an invalid-input or duplicate case, editing and deleting with phone-index consistency, saving/loading, and passing JUnit tests.

## 9. Limitations and future work

The phonebook is a local CLI application. Phone validation checks syntax and digit count but does not verify that a number is assigned or reachable. The simple delimited file format assumes reserved delimiters do not appear inside fields. Console interaction and data operations currently share `PhonebookSet`, so a future refactor could move presentation into a separate CLI class. Other realistic extensions include escaped persistence fields and a benchmark comparing indexed exact lookup with a linear scan.

## 10. Contributions and tool disclosure

Complete `docs/CONTRIBUTIONS.md` with verified commit hashes and each member's work.

OpenAI ChatGPT assisted with debugging, requirement review, test-case design, and documentation drafting. The team must review the generated suggestions, run the tests, and independently verify the final implementation. List any additional external code, tutorials, libraries, or datasets here before submission.
