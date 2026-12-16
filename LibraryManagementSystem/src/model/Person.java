package model;

import util.ValidationUtil;
import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class representing a human entity in the library system.
 * Demonstrates OOP Inheritance and Encapsulation.
 */
public abstract class Person implements Serializable {

    private static final long serialVersionUID = 1L;

    private String fullName;
    private String email;
    private String phoneNumber;
    private String address;

    /**
     * Default constructor for serialization support.
     */
    public Person() {
        this.fullName = "";
        this.email = "";
        this.phoneNumber = "";
        this.address = "";
    }

    /**
     * Parameterized constructor.
     */
    public Person(String fullName, String email, String phoneNumber, String address) {
        setFullName(fullName);
        setEmail(email);
        setPhoneNumber(phoneNumber);
        setAddress(address);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = ValidationUtil.cleanString(fullName);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = ValidationUtil.cleanString(email);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = ValidationUtil.cleanString(phoneNumber);
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = ValidationUtil.cleanString(address);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Person))
            return false;
        Person person = (Person) o;
        return Objects.equals(email.toLowerCase(), person.email.toLowerCase()) &&
                Objects.equals(phoneNumber, person.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email.toLowerCase(), phoneNumber);
    }

    @Override
    public String toString() {
        return "Person{" +
                "fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}