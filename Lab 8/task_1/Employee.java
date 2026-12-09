public class Employee extends Person {
    protected String office;
    protected int salary;
    protected String hire_date;

    Employee() {
        super();
        office = "unknown";
        salary = 0;
        hire_date = null;
    }

    Employee(String name, String address, String phone_number, String email, String office, int salary,
            String hire_date) {
        super(name, address, phone_number, email);
        this.office = office;
        this.salary = salary;
        this.hire_date = hire_date;

    }

    public int getSalary() {
        return salary;
    }

    public String getOffice() {
        return office;
    }

    public String getHire_date() {
        return hire_date;
    }

    public void setHire_date(String hire_date) {
        this.hire_date = hire_date;
    }

    public void setSalary(int salary) {
        this.salary = salary;
    }

    public void setOffice(String office) {
        this.office = office;
    }

    public void display() {
        super.display();
        System.out.println("Office: " + office);
        System.out.println("Salary: " + salary);
        System.out.println("Hire date: " + hire_date);

    }
}
