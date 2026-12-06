# CS2400 Phonebook

## Problem

A small command-line phonebook for storing synthetic contact records and finding contacts by ID, phone number, or name. Each contact has a unique ID, a name, one or more phone numbers, and optional email, category, and notes.

## Features

- Add contacts manually or load the synthetic fixture.
- View one contact, list all contacts, edit by ID, and delete by ID.
- Search exact phone numbers using normalized digits.
- Search names by prefix or keyword without case sensitivity.
- Sort a displayed copy by name or phone number using the team's merge-sort implementation.
- Reject duplicate normalized phone numbers.
- Save and load contacts using a local text file.
- Validate phone numbers and optional email addresses.

## Technology requirements

- Java 17
- Maven
- JUnit 5

## Build and run

Run all commands from the repository root.

```bash
mvn clean test
mvn package
java -cp target/classes PhonebookSet
```

The first Maven run may need an internet connection to download Maven and JUnit dependencies. The program reads the synthetic fixture from `data/contacts.txt`. Option 8 saves the current phonebook to `contacts.txt` in the repository root; option 9 loads that saved file. The local `contacts.txt` file is ignored by Git.

## Sample workflow

1. Start the application with `java -cp target/classes PhonebookSet`.
2. Choose `1` to load synthetic contacts.
3. Choose `3` to list contacts.
4. Choose `6` to search by exact phone number, name prefix, or name keyword.
5. Choose `7` to sort by name or phone number.
6. Choose `8` to save the phonebook.

## Sample data

`data/contacts.txt` contains synthetic names, phone numbers, and email addresses only. It includes multiple phone numbers, optional email values, and duplicate records used to demonstrate duplicate handling.

## Design and analysis

- `docs/DESIGN.md`: data model, architecture, invariants, normalization, and design choices.
- `docs/COMPLEXITY.md`: time and space complexity for the required operations.
- `docs/TEST_PLAN.md`: automated and manual test plan.
- `docs/PROJECT_REPORT.md`: project report.
- `docs/CONTRIBUTIONS.md`: team contribution record.

## Team members

- Team member 1: Denia Maldonado-Dominguez, GitHub User: drujam24-debug
- Team member 2: Nehemiah Ector, GitHub User: Nmector

Update this section and `docs/CONTRIBUTIONS.md` with the team's actual names and verified contributions before submission.

## Limitations

- The application is a local command-line program; it does not synchronize contacts across devices.
- Phone validation checks formatting and digit count, not whether a number is active or reachable.
- The text format reserves `|` and newline as field delimiters and comma as the phone-number separator.
- The current implementation keeps the menu and several console interaction methods in `PhonebookSet`; separating all presentation code into a dedicated CLI class would be a reasonable future refactor.

## Generative-AI disclosure

OpenAI ChatGPT was used to assist with debugging, reviewing the assignment requirements, proposing test cases, and drafting documentation. The team is responsible for reviewing the generated suggestions, running the application and tests, and verifying all submitted code and claims. Update this disclosure if other tools, tutorials, external code, or datasets are used.
