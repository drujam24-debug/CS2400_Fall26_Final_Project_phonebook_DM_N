# Team Contributions

| Team member | Verified contributions | Evidence (commit hashes, files, or tests) |
|---|---|---|
| Denia Maldonado-Dominguez / drujam24-debug | Implemented the initial `Node` contact model and main-program structure; added contact creation and fixture loading; implemented removal; built the initial menu flow and test coverage; maintained the synthetic input fixture; improved README identity information; strengthened phone validation for malformed punctuation and tab characters. | `891d52a`, `fa8fc5e`, `38c2a97`, `565831f`, `d7ff318`, `8c7b850`, `e392004`, `d490a93`, `da4b957`, `b92a3cc`; [src/main/java/Node.java](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/src/main/java/Node.java), [src/main/java/PhonebookSet.java](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/src/main/java/PhonebookSet.java), [src/test/java/PhonebookTest.java](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/src/test/java/PhonebookTest.java), [input.txt](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/input.txt), [README.md](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/README.md) |


| Nehemiah Ector / Nmector | Expanded the contact model for multiple fields; implemented contact loading and menu interaction, editing, searching, merge sorting, persistence, manual entry, and immediate phone/email validation; reorganized the project into Maven's source layout; added JUnit coverage and project documentation. | `b27f967`, `ec6a1ac`, `ed170e7`, `c9952ef`, `beb6082`, `89978c7`, `76c735d`, `67df243`, `20486d2`, `2070393`, `9bb5e64`; [src/main/java/Node.java](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/src/main/java/Node.java), [src/main/java/PhonebookSet.java](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/src/main/java/PhonebookSet.java), [src/test/java/PhonebookTest.java](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/src/test/java/PhonebookTest.java), [pom.xml](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/pom.xml), [docs/](/workspaces/CS2400_Fall26_Final_Project_phonebook_DM_N/docs/) |

## Contribution summary

### Denia Maldonado-Dominguez

- Implemented and improved the contact node/model, add and remove operations, ID reassignment behavior, file-fixture loading, console menu flow, and strict phone validation.
- Added and maintained JUnit cases covering contact fields, duplicate IDs and phones, removal, malformed phones, and later edit behavior.
- Updated team identity in the README and corrected phone-validation documentation and test expectations.
- Commits authored or merged are `891d52a`, `fa8fc5e`, `38c2a97`, `565831f`, `d7ff318`, `8c7b850`, `e392004`, `646ac6c`, `d490a93`, `565831f`, `d7ff318`, `da4b957`, and `b92a3cc`.

### Nehemiah Ector

- Implemented contact fields beyond the initial model, loading and menu interaction, editing by ID, exact-phone and name search, name/phone merge sorting, save/load persistence, manual entry, and immediate validation.
- Expanded JUnit test coverage for the Maven project and reorganized the application under `src/main/java` and `src/test/java`.
- Added the Maven configuration, synthetic fixture, and project documentation under `docs/`.
- Commits authored are `b27f967`, `ec6a1ac`, `ed170e7`, `c9952ef`, `beb6082`, `89978c7`, `76c735d`, `67df243`, `20486d2`, `2070393`, and `9bb5e64`.

We ran `mvn clean test` on 2026-12-06 with Java 25.0.5.0.2 and Maven 3.10.0. The run completed successfully with 22 tests, 0 failures, 0 errors, and 0 skips.

We have been preparing to explain the complete design, including the contact model, both hash maps, merge sort, phone normalization, index consistency, and persistence.

## Tool disclosure

OpenAI ChatGPT assisted with code review, debugging, test design, and documentation drafting. The team reviewed the proposed changes and is responsible for testing and understanding the submitted implementation. Add any other tools or external resources used by either member.
