public class Circle {
    float radius;
    final float PI = 3.14f;

    Circle(float radius) {
        this.radius = radius;
    }

    float circumference() {
        return 2 * PI * radius;
    }
}
