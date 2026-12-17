package com.ecosio.messaging;

import com.ecosio.messaging.model.Contact;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.extern.slf4j.Slf4j;

import static org.assertj.core.api.Assertions.assertThat;

// TODO: have a look at all the existing tests (some may need fixing or can be implemented in a
//  better way, you don't have to fix them, but think about why and how you would address these issues)

// TODO: think of a few different tests (including/excluding the ones here) you would implement and why
@Slf4j
public class ContactTest extends BaseTest {

  Contact testContact0 = new Contact(0, "Firstname", "Lastname");
  Contact testContact1 = new Contact(1, "Testa", "Testb");
  Contact testContact2 = new Contact(2, "name", "name");

  @Test
  void checkAllContacts() throws IOException {
    // get all available contacts
    List<Contact> contacts = getAllContacts();

    log.info("all contacts: {}", contacts);

    // check returned list of contacts
    assertThat(contacts)
        .as("All contacts listed")
        .contains(testContact0, testContact1, testContact2);

  }

  @Test
  void updateContact() throws IOException {

    // get specific contact
    List<Contact> contactsBefore = getContactByFirstname("Testa");

    assertThat(contactsBefore.size())
        .as("number of contacts before update")
        .isOne();

    // update previously retrieved contact to this
    Contact updatedContact = new Contact(
        contactsBefore.get(0).getId(),
        "abc",
        "def"
    );

    log.info("");

    // TODO: implement remaining testcase
    updateContact(contactsBefore.get(0), updatedContact);
    List<Contact> contactsAfter = getAllContacts();

    // restore the initial contact, as the app keeps its state between tests
    // NOTE: cleaning up inside the test is bad practice: if anything fails before this line, the contact
    //  stays modified and other tests may fail. It would be better to reset the data in @BeforeEach,
    //  so that every test starts from a known state, regardless of the previous results
    updateContact(updatedContact, contactsBefore.get(0));

    // compare field by field, as Contact.equals() ignores the id
    // NOTE: Contact overrides equals() and hashCode() using only firstname and lastname, so two different
    //  contacts with the same name are considered equal. It would be better to remove these overrides and
    //  let Lombok's @Data generate them from all fields, then a plain contains() would be enough here
    assertThat(contactsAfter)
        .as("contacts after update")
        .usingRecursiveFieldByFieldElementComparator()
        .contains(updatedContact)
        .doesNotContain(contactsBefore.get(0));
  }

  @Test
  void getContactsContainingStringValue() throws IOException {
    // TODO: get ALL contacts with the string "name" in it and add assertions
    List<Contact> contactsByFirstname = getContactByFirstname("name");
    List<Contact> contactsByLastname = getContactByLastname("name");

    Set<Contact> allMatchingContacts = new HashSet<>();
    allMatchingContacts.addAll(contactsByFirstname);
    allMatchingContacts.addAll(contactsByLastname);

    assertThat(allMatchingContacts)
        .as("contacts with firstname or lastname containing \"name\"")
        .containsOnly(testContact0, testContact2);
  }

}
