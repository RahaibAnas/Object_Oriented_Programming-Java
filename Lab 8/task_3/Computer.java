package task_3;
class Computer {
    int wordSize; 
    int memorySize; 
    int storageSize;
    int speed; 

    public Computer() {
        this.wordSize = 0;
        this.memorySize = 0;
        this.storageSize = 0;
        this.speed = 0;
    }

    public Computer(int wordSize, int memorySize, int storageSize, int speed) {
        this.wordSize = wordSize;
        this.memorySize = memorySize;
        this.storageSize = storageSize;
        this.speed = speed;
    }

    public void display() {
        System.out.println("Word Size: " + wordSize + " bits");
        System.out.println("Memory Size: " + memorySize + " MB");
        System.out.println("Storage Size: " + storageSize + " MB");
        System.out.println("Speed: " + speed + " MHz");
    }
}
