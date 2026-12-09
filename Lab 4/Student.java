public class Student {
    private String name;
    private float[] marks = new float[5];

    public void set_name_and_marks(String name, float a, float b, float c, float d, float e) {
        this.name = name;
        marks[0] = a;
        marks[1] = b;
        marks[2] = c;
        marks[3] = d;
        marks[4] = e;
    }

    public String getName() {
        return name;
    }
    public float[] getMarks() {
        return marks;
    }

    public float average_marks() {
        float sum = 0;
        for (int i = 0; i < marks.length; i++) {
            sum += marks[i];
        }
        return sum / marks.length;
    }
    
    public void display_info() {
        System.out.println(name);
        for (int i = 0; i < marks.length; i++) {
            System.out.println("marks "+(i+1)+" is "+marks[i]);
        }
    }


}
