package model;

/**
 * Abstract parent class for every person connected to the library
 * (members and librarians). Gives both subclasses shared fields
 * and shared validation.
 */
public abstract class Person {

    private String id;
    private String name;
    private String contact;

    public Person(String id, String name, String contact) {
        setId(id);
        setName(name);
        setContact(contact);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        if (contact == null || contact.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact cannot be empty.");
        }
        this.contact = contact;
    }

    /**
     * Every person subclass must report its own type.
     */
    public abstract String getPersonType();
}