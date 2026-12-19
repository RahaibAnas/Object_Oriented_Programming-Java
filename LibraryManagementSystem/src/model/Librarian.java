package model;

/**
 * A librarian (staff account). Inherits personal details from Person
 * and adds login credentials.
 *
 * Encapsulation note: the password has NO getter and NO setter.
 * It is fixed at creation and can only be checked through authenticate().
 */
public class Librarian extends Person {

    private String username;
    private String password;

    public Librarian(String id, String name, String contact,
                     String username, String password) {
        super(id, name, contact);
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    /**
     * Checks whether the given username and password match this librarian.
     * Returns false instead of crashing when nulls are passed in.
     */
    public boolean authenticate(String inputUsername, String inputPassword) {
        if (inputUsername == null || inputPassword == null) {
            return false;
        }
        return this.username.equals(inputUsername)
                && this.password.equals(inputPassword);
    }

    @Override
    public String getPersonType() {
        return "Librarian";
    }

    @Override
    public String toString() {
        return getId() + " | " + getName() + " | " + getPersonType()
                + " | Username: " + username;   // password is never printed
    }
}