package task_3;

class Laptop extends Computer {
    double length;
    double width;
    double height;
    double weight;

    public Laptop() {
        super();
        this.length = 0.0;
        this.width = 0.0;
        this.height = 0.0;
        this.weight = 0.0;
    }

    public Laptop(int wordSize, int memorySize, int storageSize, int speed,
            double length, double width, double height, double weight) {
        super(wordSize, memorySize, storageSize, speed);
        this.length = length;
        this.width = width;
        this.height = height;
        this.weight = weight;
    }

    public void display() {
        super.display(); 
        System.out.println("Length: " + length);
        System.out.println("Width: " + width);
        System.out.println("Height: " + height);
        System.out.println("Weight: " + weight);
    }
}