public class Book {
    private String title;
    private String author;
    private float price;

    static private int totalBooks;

    Book(String title, String author, float price) {
        this.title = title;
        this.author = author;
        this.price = price;
        ++totalBooks;
    }
        
    public String getAuthor() {
        return author;
    }

    public float getPrice() {
        return price;
    }

    public String getTitle() {
        return title;
    }

    public static int getTotalBooks() {
        return totalBooks;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public static void setTotalBooks(int totalBooks) {
        Book.totalBooks = totalBooks;
    }
    

    public void DisplayBookInfo() {
        System.out.println("Book title: "+ getTitle());
        System.out.println("Book author: " + getAuthor());
        System.out.println("Book price: " + getPrice());

    }


}


