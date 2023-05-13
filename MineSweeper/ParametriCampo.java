package MineSweeper;

import javax.swing.*;
import java.util.Objects;

public class ParametriCampo {
    public int rows;
    public int columns;
    public int bombs;

    private ParametriCampo(int rows, int columns, int bombs) {
        this.rows = rows;
        this.columns = columns;
        this.bombs = bombs;
    }
    static ParametriCampo getDialog() {
        String[] difficulties = {"Facile", "Normale", "Difficile"};
        JComboBox<String> difficulty = new JComboBox<>(difficulties);
        JTextField rows = new JTextField();
        JTextField columns = new JTextField();
        JTextField mines = new JTextField();
        difficulty.addActionListener((actionEvent) -> {
            JComboBox<String> jComboBox = (JComboBox<String>) actionEvent.getSource();
            switch ((String) Objects.requireNonNull(jComboBox.getSelectedItem())) {
                case "Facile":
                    rows.setText("9");
                    columns.setText("9");
                    mines.setText("10");
                    break;
                case "Normale":
                    rows.setText("16");
                    columns.setText("16");
                    mines.setText("40");
                    break;
                case "Difficile":
                    rows.setText("30");
                    columns.setText("16");
                    mines.setText("99");
                    break;
            }
        });
        difficulty.setSelectedItem("Facile");
        final JComponent[] inputs = new JComponent[] {
                difficulty,
                new JLabel("Rows"),
                rows,
                new JLabel("Columns"),
                columns,
                new JLabel("Mines"),
                mines,
        };
        int result = JOptionPane.showConfirmDialog(null, inputs, "Parametri Campo Minato", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            return new ParametriCampo(Integer.parseInt(rows.getText()), Integer.parseInt(columns.getText()), Integer.parseInt(mines.getText()));
        } else {
            return null;
        }
    }

    @Override
    public String toString() {
        return "Mine: " + bombs + "\nColonne " + columns + "\nRighe " + rows;
    }
}