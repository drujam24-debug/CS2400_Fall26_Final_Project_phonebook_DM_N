# Phonebook Design

## Purpose and scope

The Phonebook stores synthetic contact records and supports adding, viewing, listing, editing, deleting, searching, sorting, saving, and loading contacts. It is a command-line application. The project does not connect to real address books, cloud services, or external databases.

## Data model

Each `Node` represents one contact:

- `contactID`: unique positive integer
- `name`: required display name
- `phoneNumbers`: one or more formatted phone numbers
- `email`: optional email address (empty string when omitted)
- `category`: optional category
- `notes`: optional notes

A contact can have multiple phone numbers. The display form is retained in `Node`; normalized phone strings are used only as lookup keys.

## Architecture

```text
PhonebookSet
  |
  +-- HashMap<Integer, Node> phonebook
  |      contact ID -> complete contact
  |
  +-- HashMap<String, Integer> phoneIndex
         normalized phone digits -> contact ID

Node
  +-- contact ID
  +-- name
  +-- list of phone numbers
  +-- optional email, category, notes
```

`PhonebookSet` currently owns the collection operations and the command-line menu/search/sort presentation methods. `Node` is the contact record. The methods that accept a `Scanner` can be tested with in-memory input, and printed output can be captured in tests. A future refactor could move all console presentation into a separate CLI class; that separation is a known maintainability limitation.

## Central data structures

1. **Primary `HashMap<Integer, Node>`**: stores contacts by unique ID. It supports average O(1) lookup by ID for view, edit, and delete.
2. **Phone `HashMap<String, Integer>`**: stores every phone number after removing non-digit formatting characters. It supports average O(1) exact phone lookup and duplicate detection.
3. **`ArrayList<String>` in `Node`**: stores one or more display-form phone numbers for each contact.
4. **Temporary `ArrayList<Node>`**: used to create a sortable view without changing the primary map.
5. **`HashSet<String>`**: used to normalize and detect repeated phone numbers within a single proposed contact.

## Invariants

- Every key in `phonebook` equals the `contactID` of its stored `Node`.
- Every phone number in every stored contact has exactly one corresponding normalized key in `phoneIndex`, and that key maps to the owning contact ID.
- No normalized phone number belongs to two different contacts.
- When a contact is edited, its old phone keys are removed before its new keys are inserted.
- When a contact is deleted, all of its phone keys are removed.
- Optional email, category, and notes are stored as empty strings when omitted.
- Display phone numbers preserve the user's formatting; normalization is applied only to lookup keys.

## Normalization and duplicate policy

Phone numbers are normalized by removing every non-digit character. Therefore `(909) 555-0100` and `9095550100` are the same lookup key. A phone number must contain 7 through 15 digits and may use common formatting characters: spaces, `+`, parentheses, periods, and hyphens. A leading `+` is allowed, parentheses must be paired and non-empty, and only ordinary spaces (not tabs or line breaks) are accepted.

A phone number already assigned to another contact is rejected. Repeating a normalized phone number within one contact is invalid. If a requested contact ID already exists with the same phone numbers, the incoming record is treated as a duplicate and skipped. If the ID exists with different phone numbers, the application assigns the first available positive ID. Names are compared case-insensitively for searching; original capitalization is preserved for display. Duplicate display names are allowed and results show contact IDs.

## Sorting

Merge sort is implemented in `PhonebookSet`. It sorts a copy of the contact values, not the underlying `HashMap`. Name sorting compares names without regard to case and uses contact ID as a tie-breaker. Phone sorting compares the normalized first phone number, then name without regard to case, then contact ID.

The primary HashMap does not keep contacts in any order, so "list all" shows them in HashMap iteration order, and ordered views (by name or phone) are built on demand by copying the values into a temporary ArrayList and merge-sorting that copy, which keeps add, edit, and delete at average O(1) instead of paying to maintain a sorted list.

## Persistence format

Each line uses this format:

```text
ID:Name|phone1,phone2|email|category|notes
```

Older three-field lines (`ID:Name|phone1,phone2|email`) are also accepted. The fixture in `data/contacts.txt` contains synthetic data only. The application saves user changes to the ignored local file `contacts.txt` in the project root.

Assumptions: contact names and optional text fields do not contain the reserved `|` or newline delimiters; commas separate phone numbers; the fixture is UTF-8 plain text; phone validation checks formatting and digit count, not whether a number is assigned or reachable.
