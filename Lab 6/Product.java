class Product{
    private int productId;
    private String productName;
    private float price;
    static float discountRate;
    static int totalProducts;

    Product(int productId,String productName,float price){
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        ++totalProducts;
    }


    public void setProductId(int a){
        productId = a;
    }

    public void setProductName(String a){
        productName = a;
    }
    public void setProductPrice(float a){
        price = a;
    }



    public int getProductId(){
        return productId;
    }

    public String getProductName(){
        return productName;
    }

    public float getProductPrice() {
        return price;
    }
    
    static public void SetDiscountRate(float a) {
        if (a <= 0 && a >= 100) {
            System.out.println("Discount rate should be between 0 and 100");
            return;
        }
        discountRate = a;

    }



    

    public float calculateDiscountedPrice(){
        float discount = getProductPrice() * (discountRate/100);
        return getProductPrice() - discount;
    }

    static public void UpdateDiscountRate(float a){
        discountRate = a;
    }

    public void displayProductInfo(){
        System.out.println("Product ID: "+getProductId());
        System.out.println("Product Name: "+getProductName());
        System.out.println("Product Price: " + getProductPrice());
        System.out.println("Discounted Product Price: " + calculateDiscountedPrice());
       

    }


}


