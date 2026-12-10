import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

public class MoviesTabPanel extends JPanel {

    private final MovieDAO movieDAO = new MovieDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public MoviesTabPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = { "Филм", "Жанр", "Продължителност", "Възраст", "Рейтинг", "Дата и час",
                "Излъчва се в зали" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1 && e.getClickCount() == 2) {
                    String title = tableModel.getValueAt(row, 0).toString();
                    mainFrame.openReservationForMovie(title);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JLabel lblHint = new JLabel("Съвет: Двоен клик върху филм отваря формата за резервация.");
        JButton btnRefresh = new JButton("Обнови филмите (SELECT)");
        btnRefresh.addActionListener(e -> mainFrame.refreshAllTabs());

        bottomPanel.add(lblHint);
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        try {
            for (Object[] row : movieDAO.getMoviesWithHalls()) {
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при зареждане на филми: " + ex.getMessage(), "Грешка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void clearSelection() {
        table.clearSelection();
    }
}