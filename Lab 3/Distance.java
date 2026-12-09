public class Distance {
    float inch, feet;

    Distance() {
    }

    Distance(float inch,float feet) {
        this.inch = inch;
        this.feet = feet;
    }


    void display(){
        System.out.printf("inch: %f\nfeet: %f\n",inch,feet);
    }
}
