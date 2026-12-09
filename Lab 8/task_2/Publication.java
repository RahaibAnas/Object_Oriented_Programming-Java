class Publication {
    String title;
    double price;


    public void setTitle(String title) { this.title = title; }
    public void setPrice(double price) { this.price = price; }

    public String getTitle() { return title; }
    public double getPrice() { return price; }

    public void display() {
        System.out.println("Title: " + title);
        System.out.println("Price: $" + price);
    }
}