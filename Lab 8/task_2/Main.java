import java.util.Scanner;



public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        Book myBook = new Book();
        System.out.println("--- Enter Book Details ---");
        System.out.print("Enter Title: ");
        myBook.setTitle(input.nextLine());
        System.out.print("Enter Price: ");
        myBook.setPrice(input.nextDouble());
        System.out.print("Enter Page Count: ");
        myBook.setPageCount(input.nextInt());
        input.nextLine();

        Tape myTape = new Tape();
        System.out.println("\n--- Enter Tape Details ---");
        System.out.print("Enter Title: ");
        myTape.setTitle(input.nextLine());
        System.out.print("Enter Price: ");
        myTape.setPrice(input.nextDouble());
        System.out.print("Enter Playing Time (mins): ");
        myTape.setPlayingTime(input.nextDouble());

        System.out.println("\n--- Book Information ---");
        myBook.display();

        System.out.println("\n--- Tape Information ---");
        myTape.display();
        
        input.close();
    }
}