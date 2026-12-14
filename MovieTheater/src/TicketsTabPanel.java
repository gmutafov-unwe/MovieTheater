import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

public class TicketsTabPanel extends JPanel {

    private final ScreeningDAO screeningDAO = new ScreeningDAO();
    private final MainAppFrame mainFrame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JPopupMenu popupMenu;

    public TicketsTabPanel(MainAppFrame mainFrame) {
        this.mainFrame = mainFrame;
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

        createContextMenu();

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseEvent(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                handleMouseEvent(e);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1 && SwingUtilities.isLeftMouseButton(e)) {
                    int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    mainFrame.loadScreeningForEdit(id, e.getClickCount() == 2);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JLabel lblHint = new JLabel("Съвет: Десен клик върху резервация за редакция или изтриване.");
        JButton btnDeleteSelected = new JButton("Изтрий избраната");

        btnDeleteSelected.addActionListener(e -> mainFrame.deleteSelectedScreening());

        bottomPanel.add(lblHint);
        bottomPanel.add(btnDeleteSelected);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void createContextMenu() {
        popupMenu = new JPopupMenu();

        JMenuItem itemEdit = new JMenuItem("Редактирай резервацията");
        JMenuItem itemDelete = new JMenuItem("Изтрий резервацията");
        JMenuItem itemNew = new JMenuItem("Нова резервация");

        itemEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                mainFrame.loadScreeningForEdit(id, true);
            }
        });

        itemDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                mainFrame.loadScreeningForEdit(id, false);
                mainFrame.deleteSelectedScreening();
            }
        });

        itemNew.addActionListener(e -> mainFrame.openNewReservation());

        popupMenu.add(itemEdit);
        popupMenu.add(itemDelete);
        popupMenu.addSeparator();
        popupMenu.add(itemNew);
    }

    private void handleMouseEvent(MouseEvent e) {
        if (e.isPopupTrigger() || SwingUtilities.isRightMouseButton(e)) {
            int row = table.rowAtPoint(e.getPoint());
            if (row >= 0 && row < table.getRowCount()) {
                table.setRowSelectionInterval(row, row);
                int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                mainFrame.loadScreeningForEdit(id, false);
                popupMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        }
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