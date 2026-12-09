import java.lang.reflect.Array;
import java.util.Arrays;

class Main {
    public static void main(String[] args) {
        // Product p1 = new Product(1, "mobile", 23);
        // Product p2 = new Product(2, "laptop", 24);
        // Product p3 = new Product(3, "monitor", 25);
        // Product.SetDiscountRate(20);

        // p1.displayProductInfo();
        // p2.displayProductInfo();
        // p3.displayProductInfo();


        // Book b1 = new Book("python", "faraz", 12.5f);
        // Book b2 = new Book("java", "anas", 12.52f);
        // Book b3 = new Book("c++", "ali", 11.5f);

        // b1.DisplayBookInfo();
        // b2.DisplayBookInfo();
        // b3.DisplayBookInfo();
        // int[] a2 = new int[5];
        // System.out.println(a2.length);
        int[] a1 = { 5,4,3,3,2,1};
        System.out.println(Arrays.toString(a1));
        int aa = a1.length-1;
        for (int j = 0; j <= a1.length ;j++ ){
            for (int i = 0; i < aa; i++) {
                if (a1[i] >= a1[i + 1]) {
                    int temp = a1[i];
                    a1[i] = a1[i + 1];
                    a1[i + 1] = temp;
                }

                
            }
            aa--;
        }
        

        System.out.println(Arrays.toString(a1));


    }
}