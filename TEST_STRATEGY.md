# Test strategy: Contact API

How I would test the Contact endpoint, from the feature request to the Definition of Done.

## 1. Requirements

QA joins before any code is written. The goal is to agree on clear acceptance criteria with examples.

Questions I would ask:
- Who assigns the ID: the client or the server?
- Which fields are required, and what are their length and character rules?
- Should creating and updating be separate operations?
- What should deleting a non-existing contact return?
- Should search work on parts of names, ignore case, and return all matches?
- Who is allowed to read, change or delete contacts?

## 2. Design review

- Review the OpenAPI contract together with the developers before implementation: endpoints, status codes and error format.
- Identify the main risks, highest first:
  1. data loss or overwriting the wrong contact,
  2. wrong search results,
  3. invalid data being saved,
  4. unauthorized access.

## 3. Test levels

- **Unit tests** (developers): search, create and update logic. Cheapest place to catch bugs 1–3 from `BUGS.md`.
- **Controller tests** (developers): status codes, validation and error format.
- **API tests** (QA, this project): main flows against a running application, independent of each other.
- **Contract tests**: responses match the OpenAPI definition.
- **Exploratory testing** (QA): unusual data and sequences of operations. Bug 1 shows up only after a delete followed by a create.
- **Non-functional checks**: authentication and access, logging, basic performance with many contacts.

## 4. Test cases for the API

Priority 1, core functionality and data safety:
- Get all contacts returns exactly the expected contacts.
- Create a contact, then check it is stored and other contacts are unchanged.
- Create a contact after deleting another one, and no data is lost.
- Update a contact, and only that contact changes.
- Delete an existing contact, and it is no longer returned.
- Search by firstname and by lastname return all matching contacts.

Priority 2, rules from the specification:
- Search is case-insensitive and matches parts of names.
- Search with no matches returns an empty list.
- Mismatching IDs in the URL and body return 400 and change nothing.
- Deleting a non-existing contact returns the agreed response.

Priority 3, invalid input and edge cases:
- Empty, missing or too long names return 400.
- Malformed JSON, missing body or a wrong content type return 4xx.
- Special characters, spaces and non-Latin letters in names are stored and found correctly.

Priority 4:
- Concurrent creates do not lose or overwrite contacts.

## 5. Test data and environment

- Every test prepares its own data and does not depend on other tests or on previous runs.
- Tests run against a fresh application instance, for example started in CI or in a container.
- Test data uses different values for firstname and lastname, so a search on the wrong field is detected.

## 6. Automation and CI

- API tests run automatically on every pull request.
- A failing test blocks the merge.
- The build fails if no tests were executed.
- Every bug found in production gets a regression test.

## 7. Definition of Done

- Acceptance criteria are met and covered by tests.
- Code review is done.
- All tests pass in CI.
- No open critical or high bugs; lower ones are consciously accepted.
- The OpenAPI documentation matches the actual behaviour.
- Validation, access control and logging have been checked.

With the current findings, the Contact API does not meet this Definition of Done because of bugs 1–3.
