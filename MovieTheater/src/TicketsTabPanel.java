import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

public class TicketsTabPanel extends JPanel {

    private final ScreeningDAO screeningDAO = new ScreeningDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public TicketsTabPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = { "ID", "Клиент (Резервация)", "Филм", "Зала", "Резервирани билети", "Дата и час" };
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
                if (row != -1) {
                    int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    mainFrame.loadScreeningForEdit(id, e.getClickCount() == 2);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JLabel lblHint = new JLabel("Съвет: Двоен клик върху резервация я отваря за редакция.");
        JButton btnRefresh = new JButton("Обнови резервациите (SELECT)");
        JButton btnDeleteSelected = new JButton("Изтрий избраната (DELETE)");

        btnRefresh.addActionListener(e -> mainFrame.refreshAllTabs());
        btnDeleteSelected.addActionListener(e -> mainFrame.deleteSelectedScreening());

        bottomPanel.add(lblHint);
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnDeleteSelected);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        try {
            for (Screening s : screeningDAO.getAllScreenings()) {
                tableModel.addRow(new Object[] {
                        s.getId(),
                        s.getCustomerName(),
                        s.getMovie().getTitle(),
                        "Зала " + s.getHallNumber(),
                        s.getSeatsCount() + " бр.",
                        s.getScreeningTime()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при зареждане на резервации: " + ex.getMessage(), "Грешка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void clearSelection() {
        table.clearSelection();
    }
}