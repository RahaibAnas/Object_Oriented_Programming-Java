public class Faculty extends Employee {
    private int office_hours;
    private String rank;
    
    Faculty() {
        super();
        office_hours = 0;
        rank = "unknown";
    }

    Faculty(String name, String address, String phone_number, String email, String office, int salary,
            String hire_date,int office_hours,String rank) {
        super(name, address, phone_number, email, office, salary, hire_date);
        this.office_hours = office_hours;
        this.rank = rank;
    }

    public int getOffice_hours() {
        return office_hours;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public void setOffice_hours(int office_hours) {
        this.office_hours = office_hours;
    }
    
    public void display() {
        super.display();
        System.out.println("Office hours: " + office_hours);
        System.out.println("Rank: " + rank);

    }

}
