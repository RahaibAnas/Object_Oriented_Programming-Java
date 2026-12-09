// class Marks {
//     private float marks1, marks2, marks3;
    
//     public void setMarks1(float marks1) {
//         this.marks1 = marks1;
//     }

//     public void setMarks2(float marks2) {
//         this.marks2 = marks2;
//     }

//     public void setMarks3(float marks3) {
//         this.marks3 = marks3;
//     }

//     public float getMarks1() {
//         return marks1;
//     }

//     public float getMarks2() {
//         return marks2;
//     }

//     public float getMarks3() {
//         return marks3;
//     }

//     public void display_marks() {
//         System.out.printf("marks1: %f\nmarks2: %f\nmarks3: %f\n", marks1, marks2, marks3);
//     }
    
//     public float average_marks() {
//         return (marks1 + marks2 + marks3) / 3;
//     }
// }




class Circle {
    private int radius;
    
    public Circle() {
        radius = 7;
    }

    public Circle(int r) {
        radius = r;
    }

    public void setradius(int r) {
        radius = r;
    }

    public int getradius() {
        return radius;
    }

    public void display() {
        System.out.println("radius = " + radius);
    }

    public double CalculateCircumfernce() {
        double a = 3.14 * radius * radius;
        return a;
    }
}