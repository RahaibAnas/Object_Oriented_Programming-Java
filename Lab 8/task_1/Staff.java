public class Staff extends Employee {
    private String title;

    Staff() {
        super();
        title = "unknown";
    }

    Staff(String name, String address, String phone_number, String email, String office, int salary, String hire_date,
            String title) {
        super(name, address, phone_number, email, office, salary, hire_date);
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    
    public void display() {
        super.display();
        System.out.println("title: " + title);

    }
}
