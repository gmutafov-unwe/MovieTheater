import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class MainAppFrame extends JFrame {

    private final ScreeningDAO screeningDAO = new ScreeningDAO();
    private final JTabbedPane tabbedPane;

    private final MoviesTabPanel moviesTabPanel;
    private final TicketsTabPanel ticketsTabPanel;
    private final ManageTabPanel manageTabPanel;

    public MainAppFrame() {
        setTitle("Movie Theater - Система за филми, зали и резервации");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        createMenuBar();

        moviesTabPanel = new MoviesTabPanel(this);
        ticketsTabPanel = new TicketsTabPanel(this);
        manageTabPanel = new ManageTabPanel(this);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Всички филми и зали", moviesTabPanel);
        tabbedPane.addTab("Резервирани билети и зали", ticketsTabPanel);
        tabbedPane.addTab("Резервация и управление", manageTabPanel);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0 || tabbedPane.getSelectedIndex() == 1) {
                moviesTabPanel.loadData();
                ticketsTabPanel.loadData();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        refreshAllTabs();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu mainMenu = new JMenu("Меню");

        JMenu subMenuViews = new JMenu("Изгледи");
        JMenuItem itemTabMovies = new JMenuItem("Всички филми и зали");
        JMenuItem itemTabTickets = new JMenuItem("Резервирани билети по зали");

        itemTabMovies.addActionListener(e -> switchToTab(0));
        itemTabTickets.addActionListener(e -> switchToTab(1));

        subMenuViews.add(itemTabMovies);
        subMenuViews.add(itemTabTickets);

        JMenu subMenuOperations = new JMenu("Операции с данни");
        JMenuItem itemInsert = new JMenuItem("Нова резервация");
        JMenuItem itemUpdate = new JMenuItem("Редактирай избрана резервация");
        JMenuItem itemDelete = new JMenuItem("Изтрий избрана резервация");
        JMenuItem itemClear = new JMenuItem("Изчисти полетата");

        itemInsert.addActionListener(e -> openNewReservation());

        itemUpdate.addActionListener(e -> {
            if (!manageTabPanel.hasSelectedId()) {
                JOptionPane.showMessageDialog(this, "Първо изберете резервация от таб 'Резервирани билети и зали'!",
                        "Внимание", JOptionPane.WARNING_MESSAGE);
                switchToTab(1);
            } else {
                switchToTab(2);
            }
        });

        itemDelete.addActionListener(e -> deleteSelectedScreening());
        itemClear.addActionListener(e -> {
            manageTabPanel.clearFields();
            switchToTab(2);
        });

        subMenuOperations.add(itemInsert);
        subMenuOperations.add(itemUpdate);
        subMenuOperations.add(itemDelete);
        subMenuOperations.addSeparator();
        subMenuOperations.add(itemClear);

        JMenuItem itemExit = new JMenuItem("Изход");
        itemExit.addActionListener(e -> System.exit(0));

        mainMenu.add(subMenuViews);
        mainMenu.add(subMenuOperations);
        mainMenu.addSeparator();
        mainMenu.add(itemExit);

        JMenu menuHelp = new JMenu("Помощ");
        JMenuItem itemAbout = new JMenuItem("За програмата");
        itemAbout.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Курсова работа по Основи на програмирането с Java\nТема: Movie Theater (Киносалон)",
                "Информация", JOptionPane.INFORMATION_MESSAGE));
        menuHelp.add(itemAbout);

        menuBar.add(mainMenu);
        menuBar.add(menuHelp);
        setJMenuBar(menuBar);
    }

    public void refreshAllTabs() {
        moviesTabPanel.loadData();
        ticketsTabPanel.loadData();
        manageTabPanel.reloadMovieDropdown();
    }

    public void switchToTab(int index) {
        tabbedPane.setSelectedIndex(index);
    }

    public void openNewReservation() {
        manageTabPanel.clearFields();
        switchToTab(2);
    }

    public void openReservationForMovie(String movieTitle) {
        manageTabPanel.selectMovieForNewReservation(movieTitle);
        switchToTab(2);
    }

    public void loadScreeningForEdit(int id, boolean switchTab) {
        try {
            Screening s = screeningDAO.getScreeningById(id);
            if (s != null) {
                manageTabPanel.populateForm(s);
                if (switchTab) {
                    switchToTab(2);
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при зареждане на записа: " + ex.getMessage(), "Грешка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void deleteSelectedScreening() {
        manageTabPanel.handleDelete();
    }

    public void clearTableSelections() {
        moviesTabPanel.clearSelection();
        ticketsTabPanel.clearSelection();
    }
}