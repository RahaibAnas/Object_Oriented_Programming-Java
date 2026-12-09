public class Student extends Person {

    private String status;

    Student() {
        super();
        status = "unkown";

    }

    Student(String name, String address, String phone_number, String email,String status) {
        super(name, address, phone_number, email);
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void display() {
        super.display();
        System.out.println("Office: " + status);

    }
}
