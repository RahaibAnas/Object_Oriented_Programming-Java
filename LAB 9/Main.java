
import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        JFrame frame = new JFrame("JCheckBox Example");

        frame.setSize(400, 250);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();

        JCheckBox python = new JCheckBox("Python");
        JCheckBox java = new JCheckBox("Java");
        JCheckBox cpp = new JCheckBox("C++");

        JButton button = new JButton("Submit");

        button.addActionListener(e -> {

            String skills = "";

            if (python.isSelected()) {
                skills += "Python ";
            }

            if (java.isSelected()) {
                skills += "Java ";
            }

            if (cpp.isSelected()) {
                skills += "C++ ";
            }

            JOptionPane.showMessageDialog(
                    frame,
                    "Selected Skills: " + skills);

        });

        panel.add(python);
        panel.add(java);
        panel.add(cpp);
        panel.add(button);

        frame.add(panel);

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
