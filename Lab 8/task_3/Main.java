package task_3;


class Main {
    public static void main(String[] args) {
        System.out.println("--- Default Laptop Details ---");
        Laptop basicLaptop = new Laptop();
        basicLaptop.display();

        System.out.println("\n--- Custom Laptop Details ---");
        Laptop gamingLaptop = new Laptop(64, 16384, 512000, 3200, 35.5, 25.0, 2.0, 2.5);
        gamingLaptop.display();
    }
}
