import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

public class MoviesTabPanel extends JPanel {

    private final MovieDAO movieDAO = new MovieDAO();
    private final MainAppFrame mainFrame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JPopupMenu popupMenu;

    public MoviesTabPanel(MainAppFrame mainFrame) {
        this.mainFrame = mainFrame;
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
                if (row != -1 && SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2) {
                    String title = tableModel.getValueAt(row, 0).toString();
                    mainFrame.openReservationForMovie(title);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JLabel lblHint = new JLabel("Съвет: Десен клик или двоен клик върху филм за резервация.");
        JButton btnRefresh = new JButton("Обнови филмите (SELECT)");
        btnRefresh.addActionListener(e -> mainFrame.refreshAllTabs());

        bottomPanel.add(lblHint);
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void createContextMenu() {
        popupMenu = new JPopupMenu();

        JMenuItem itemReserve = new JMenuItem("Направи резервация за този филм");
        JMenuItem itemRefresh = new JMenuItem("Обнови списъка (SELECT)");

        itemReserve.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String title = tableModel.getValueAt(row, 0).toString();
                mainFrame.openReservationForMovie(title);
            }
        });

        itemRefresh.addActionListener(e -> mainFrame.refreshAllTabs());

        popupMenu.add(itemReserve);
        popupMenu.addSeparator();
        popupMenu.add(itemRefresh);
    }

    private void handleMouseEvent(MouseEvent e) {
        if (e.isPopupTrigger() || SwingUtilities.isRightMouseButton(e)) {
            int row = table.rowAtPoint(e.getPoint());
            if (row >= 0 && row < table.getRowCount()) {
                table.setRowSelectionInterval(row, row);
                popupMenu.show(e.getComponent(), e.getX(), e.getY());
            }
        }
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