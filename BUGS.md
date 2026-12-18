# Findings: Contact API

## Application bugs

1. Creating a new contact after a delete silently overwrites another existing contact (critical, data loss):
    - Steps: start with the initial contacts 0, 1 and 2, delete contact 0, then create contact 7.
    - Expected: contacts 1, 2 and 7.
    - Actual: contacts 1 and 7. Contact 2 is gone, and the API still returns 200.
    - Likely cause: a new contact is stored under a key equal to the number of stored contacts, not under its own ID. After the delete there are 2 contacts, so contact 7 is stored under key 2 and replaces contact 2.
2. Search by firstname returns only the first match and never more than one contact (high):
    - Steps: with the initial contacts, call `GET /contact/firstname/name`.
    - Expected: contacts 0 (`Firstname`) and 2 (`name`).
    - Actual: contact 0 only.
    - Likely cause: the search stops at the first matching contact (`findFirst()`) instead of collecting all matches.
3. Search by lastname checks the firstname instead of the lastname (high):
    - Steps: with the initial contacts, call `GET /contact/lastname/Testb`.
    - Expected: contact 1 (`Testa Testb`).
    - Actual: an empty list.
    - Likely cause: the lastname search filters on the firstname field. With the initial data, `GET /contact/lastname/name` returns the correct contacts only by coincidence, because their firstnames also contain `name`.

## Inconsistencies and design issues

4. Deleting a non-existing ID returns 404, while the README says it "does nothing" and OpenAPI says an empty contact is returned. The 404 response is plain text instead of JSON, unlike other error responses, so clients expecting JSON cannot parse it.
5. OpenAPI describes list responses as a single contact and does not document the 400 and 404 responses.
6. One `POST` endpoint both creates and updates a contact, which breaks the Single Responsibility Principle (the "S" in SOLID); the client cannot tell which one happened. It would be better to use `POST` for creating and `PUT` for updating a contact.
7. There is no validation of the input fields. Invalid data is saved with 200 instead of being rejected with a 4xx error (for example 400 Bad Request with a message saying which field is invalid):
    - empty, whitespace-only, `null` or missing `firstname` and `lastname`,
    - negative IDs,
    - numbers and booleans as names (`123` is saved as `"123"`),
    - very long values (10,000 characters) and HTML such as `<script>`,
    - unknown fields, which are silently ignored,
    - a body without an `id` defaults to ID 0, so `{}` sent to `/createOrUpdateContact/0` clears the names of contact 0.
8. There is no authentication: anyone can modify or delete contacts.
9. Normal situations are logged as errors: an empty search result logs `[ERROR] no matching contact has been found`, and client errors such as mismatching IDs are also logged as ERROR. This floods monitoring and hides real failures; INFO or WARN would be more appropriate.

## Issues in the existing tests

10. Tests share and modify the same application data, so results depend on test order and previous runs.
11. `Contact.equals()` ignores the ID, so a contact with a wrong ID is treated as correct.
12. `checkAllContacts` uses `contains()`, so unexpected extra contacts are not detected.
13. `updateContact` prepares its data through the firstname search, so a search bug breaks the update test. This was already in the original test; I kept it unchanged to stay within the scope of the TODOs.
14. Empty test methods pass and suggest coverage that does not exist.
15. Path values are not URL-encoded, so searching for a value with a space throws an exception.
16. `getContactsContainingStringValue` passes despite bugs 2 and 3, because it combines the results of both searches. This was a deliberate choice on my side: the TODO asks for ALL contacts containing "name", so the test checks both fields. Separate tests for each search would detect bugs 2 and 3.
17. `pom.xml` uses pre-release versions of the main test libraries (JUnit `6.0.0-M2`, AssertJ `4.0.0-M1`); stable releases should be used. The compiler plugin version is not set either, so an old default is used.
18. `HttpClientHelper` trusts all SSL certificates and disables hostname verification. It is harmless with plain HTTP on localhost, but dangerous if the tests are run against a real HTTPS environment.
