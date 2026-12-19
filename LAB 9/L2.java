import java.awt.FlowLayout;
import java.awt.LayoutManager;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class L2 {
    public static void main(String[] args) {
        JFrame window = new JFrame("Main Window");
        window.setSize(600, 500);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);
        // window.setLayout(null);

        JPanel panel = new JPanel();

        JButton b1 = new JButton("B1");
        // JButton b2 = new JButton("B1");
        b1.setBounds(10, 20,10, 10);

        panel.add(b1);
        // panel.add(b2);

        window.add(panel);

        window.setVisible(true);
    }
}
