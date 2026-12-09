public class Distance {
    private float inch;
    private float feet;
    
    Distance() {
        inch = 0.0f;
        feet = 0.0f;
    }

    Distance(float inch, float feet) {
        this.inch = inch;
        this.feet = feet;
    }
    
    public float getFeet() {
        return feet;
    }

    public void setFeet(float feet) {
        this.feet = feet;
    }

    public float getInch() {
        return inch;
    }

    public void setInch(float inch) {
        this.inch = inch;
    }

    public void display() {
        System.out.printf("inch: %.2f\nfeet: %.2f\n", inch, feet);
    }
    
    public Distance add(Distance distance) {
        Distance new_dis = new Distance(this.feet + distance.feet, this.inch + distance.inch);
        return new_dis;
    }
}
