# Complexity Analysis

## Input-size variables

- `n`: number of contacts stored in the phonebook.
- `p`: total number of phone-number entries across all contacts.
- `k`: maximum number of characters in a normalized phone number or name key examined by a comparison.
- `L`: total number of characters in a file being saved or loaded.

HashMap operations are average-case O(1), assuming a reasonable hash distribution. Their theoretical worst case can be worse because of collisions.

## Operation analysis

| Operation | Time complexity | Explanation |
|---|---:|---|
| View by contact ID | Average O(1) | One lookup in `phonebook`; printing the contact additionally takes O(k + number of displayed fields). |
| Add contact | Average O(k + n) worst for ID reassignment | Validates and normalizes the submitted phone numbers; checks `phoneIndex` for duplicates in average O(1) per phone. Finding the first unused ID after an ID collision can scan up to O(n) IDs. |
| Exact phone search | O(k) normalization + average O(1) lookup | Normalize the entered number, then use `phoneIndex` to find its owner. |
| Name prefix search | O(nk) | Scans each contact name and compares the prefix. |
| Name keyword search | O(nk) | Scans each contact name for the keyword. |
| Edit contact | O(k) for phone-key changes | Finds the contact by ID in average O(1), validates proposed values, checks the phone index, and replaces the contact's phone keys. |
| Delete contact | O(k) | Finds the contact by ID and removes each of its phone-number keys from the index. |
| List all contacts | O(n + p) | Visits each contact and prints its phone numbers. |
| Sort by name or phone | O(n log n * k) | Merge sort performs O(n log n) comparisons; each comparison can examine up to O(k) characters. |
| Save contacts | O(L) | Writes the serialized contact records. |
| Load contacts | O(L) expected | Reads and parses the file; duplicate phone checks use average O(1) index lookups per phone entry. |

## Auxiliary space

- Primary contact storage: O(n + p) for contact records and phone strings.
- Phone index: O(p) entries.
- Name/phone sorting: O(n) temporary references for merge sort, plus O(log n) recursion depth.
- Prefix and keyword searches: O(r) result references, where `r` is the number of matches (up to `n`).
- Save: O(1) extra working space beyond buffered file-writing internals.
- Load: O(p) contact and index storage for the records accepted from the file.

## Trade-offs

Keeping both maps uses additional O(p) space but changes exact phone lookup from a linear scan through contacts and their phone numbers to an average O(1) hash lookup after normalization. The index adds update work: every phone key must be inserted, replaced, or removed consistently during add, edit, and delete. The invariant is documented in `DESIGN.md` and is checked by tests.

The Easy project uses synthetic, small-to-medium data. A reproducible benchmark is not required for this implementation; the complexity claims above are analytical, not measured performance results. No doubling-ratio measurements are claimed.
