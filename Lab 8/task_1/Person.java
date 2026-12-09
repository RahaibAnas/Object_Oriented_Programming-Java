/**
 * Person
 */
public class Person {
    protected String name;
    protected String address;
    protected String phone_number;
    protected String email;

    Person() {
        name = "unknown";
        address = "unknown";
        phone_number = "0300-0000000";
        email = "unknown.gmail.com";

    }
    
    Person(String name, String address, String phone_number, String email) {
        this.name = name;
        this.address = address;
        this.phone_number = phone_number;
        this.email = email;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getPhone_number() {
        return phone_number;
    }
    
    public void display() {
        System.out.println("Name: "+name);
        System.out.println("Address: " + address);
        System.out.println("Phone Number: " + phone_number);
        System.out.println("Email: " + email);

    }
}
