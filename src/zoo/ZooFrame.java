// src/zoo/ZooFrame.java
package zoo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

public class ZooFrame extends JFrame {

    private final JTextField nameField = new JTextField(15);
    private final JTextField ageField  = new JTextField(6);

    private final JComboBox<String> typeCombo = new JComboBox<>(
            new String[] { "Generic Animal", "Generic Mammal", "Generic Bird" }
    );

    private final JPanel attrPanel = new JPanel(new CardLayout());
    private final JTextField furColorField = new JTextField(12);     // for Mammal
    private final JCheckBox  canFlyCheck   = new JCheckBox("Can Fly?"); // for Bird
    private final JPanel nonePanel = new JPanel(); // for Animal (no extra attr)

    private final JTextArea logArea = new JTextArea(12, 40);
    private final JButton addBtn = new JButton("Add Animal");

    // In-memory zoo (polymorphism: Animal list holds Mammal/Bird/etc.)
    private final List<Animal> zoo = new ArrayList<>();

    public ZooFrame() {
        super("Digital Zoo Manager");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent)getContentPane()).setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        // ===== Form Panel =====
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4,4,4,4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Name
        gc.gridx = 0; gc.gridy = 0; form.add(new JLabel("Name:"), gc);
        gc.gridx = 1; gc.gridy = 0; form.add(nameField, gc);

        // Row 1: Age
        gc.gridx = 0; gc.gridy = 1; form.add(new JLabel("Age:"), gc);
        gc.gridx = 1; gc.gridy = 1; form.add(ageField, gc);

        // Row 2: Type
        gc.gridx = 0; gc.gridy = 2; form.add(new JLabel("Type:"), gc);
        gc.gridx = 1; gc.gridy = 2; form.add(typeCombo, gc);

        // Row 3: Attribute (CardLayout)
        buildAttrPanel();
        gc.gridx = 0; gc.gridy = 3; form.add(new JLabel("Attribute:"), gc);
        gc.gridx = 1; gc.gridy = 3; form.add(attrPanel, gc);

        // Row 4: Button
        gc.gridx = 1; gc.gridy = 4; form.add(addBtn, gc);

        add(form, BorderLayout.NORTH);

        // ===== Log Area =====
        logArea.setEditable(false);
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        // ===== Events =====
        typeCombo.addActionListener(e -> switchAttrCard());
        addBtn.addActionListener(this::onAddAnimal);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildAttrPanel() {
        // Mammal card
        JPanel mammalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        mammalPanel.add(new JLabel("Fur Color:"));
        mammalPanel.add(furColorField);

        // Bird card
        JPanel birdPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        birdPanel.add(canFlyCheck);

        // Empty for Generic Animal
        nonePanel.add(new JLabel("-"));

        attrPanel.add(nonePanel, "Generic Animal");
        attrPanel.add(mammalPanel, "Generic Mammal");
        attrPanel.add(birdPanel,   "Generic Bird");
        switchAttrCard();
    }

    private void switchAttrCard() {
        String key = (String) typeCombo.getSelectedItem();
        CardLayout cl = (CardLayout) attrPanel.getLayout();
        cl.show(attrPanel, key);
    }

    private void onAddAnimal(ActionEvent evt) {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String type = (String) typeCombo.getSelectedItem();

        // Basic validation
        if (name.isEmpty()) {
            warn("Name cannot be empty.");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            warn("Age must be a non-negative integer.");
            return;
        }

        Animal a;
        String typeLabel;
        switch (type) {
            case "Generic Mammal" -> {
                String fur = furColorField.getText().trim();
                if (fur.isEmpty()) {
                    warn("Please provide Fur Color for a Mammal.");
                    return;
                }
                a = new Mammal(name, age, fur);
                typeLabel = "Mammal";
            }
            case "Generic Bird" -> {
                boolean canFly = canFlyCheck.isSelected();
                a = new Bird(name, age, canFly);
                typeLabel = "Bird";
            }
            default -> {
                a = new Animal(name, age);
                typeLabel = "Animal";
            }
        }

        zoo.add(a);
        appendLog(a, typeLabel);
        clearInputsKeepingType();
    }

    private void appendLog(Animal a, String typeLabel) {
        // Example: Added a new Mammal! Info: Name: Leo, Age: 5, Fur Color: Golden. Sound: The mammal makes a sound.
        String entry = String.format(
                "Added a new %s! Info: %s. Sound: %s%n",
                typeLabel,
                a.getInfo(),
                a.makeSound()
        );
        logArea.append(entry);
    }

    private void clearInputsKeepingType() {
        nameField.setText("");
        ageField.setText("");
        furColorField.setText("");
        canFlyCheck.setSelected(false);
        nameField.requestFocusInWindow();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ZooFrame::new);
    }
}
