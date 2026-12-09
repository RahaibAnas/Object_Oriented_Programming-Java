import java.util.Scanner;

/**
 * Main
 */
public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // Circle c1 = new Circle(100f);
        // System.out.println(c1.circumference());
        System.out.print("Enter hour: ");
        int a = input.nextInt();
        System.out.print("Enter minutes: ");
        int b = input.nextInt();
        System.out.print("Enter second: ");
        int c = input.nextInt();

        Time t1 = new Time(a, b, c);
        t1.display_time();

        // Distance d1 = new Distance(12, 3);
        // d1.display();

        // Marks s1 = new Marks(12f, 15.5f, 10f);
        // System.out.println(s1.sum());

        // Account a1 = new Account(100);
        // a1.current_balance();
        // a1.withdraw(20);
        // a1.deposit(40);

    }
}