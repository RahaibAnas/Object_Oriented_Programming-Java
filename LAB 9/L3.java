import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class L3 {
    public static void main(String[] args) {
        JFrame window = new JFrame();
        window.setSize(500, 500);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);
        // window.setLayout(null);

        JPanel panel = new JPanel();

        // JLabel jl_1 = new JLabel("Name");
        // JTextField jtf_1 = new JTextField(30);
        // jl_1.setBounds(100,75,200,25);

        // JLabel jl_2 = new JLabel("Email");
        // JTextField jtf_2 = new JTextField(30);
        // jtf_2.setBounds(100, 75, 200, 25);

        // JLabel jl_3 = new JLabel("Password");
        // JPasswordField jpf_3 = new JPasswordField(30);
        // jpf_3.setBounds(100, 75, 200, 25);

        // JLabel jl_4 = new JLabel("Descrption");
        // JTextArea jta_4 = new JTextArea();  
        // jta_4.setBounds(100, 75, 200, 25);

        // panel.add(jl_1);
        // panel.add(jtf_1);
        // panel.add(jl_2);
        // panel.add(jtf_2);
        // panel.add(jl_3);
        // panel.add(jpf_3);
        // panel.add(jl_4);
        // panel.add(jta_4);
        window.add(panel);
        window.setVisible(true);
    }
}
