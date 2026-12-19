import javax.swing.*;
import java.awt.*;

/**
 * Main
 */
public class L1 {

    public static void main(String[] args) {

        JFrame jf = new JFrame("Student Application");
        jf.setSize(500, 500);
        jf.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        jf.setLocationRelativeTo(null);

        JPanel jp = new JPanel();
        jp.setBackground(Color.LIGHT_GRAY);
        JPanel jp1 = new JPanel();
        jp.setBackground(Color.YELLOW);

        JLabel l = new JLabel("Student Registration");
        JLabel l1 = new JLabel("Faculty Registration");

        JButton b1 = new JButton("Register");
        JButton b2 = new JButton("Login");

        jp.add(l);
        jp.add(b2);
        jp.add(b1);

        jp1.add(l1);
        jp1.add(b1);
        jp1.add(b2);
        

        jf.add(jp);
        jf.add(jp1);
        jf.setVisible(true);
    }
}