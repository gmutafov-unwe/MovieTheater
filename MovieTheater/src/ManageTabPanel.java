import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class ManageTabPanel extends JPanel {

    private final MovieDAO movieDAO = new MovieDAO();
    private final ScreeningDAO screeningDAO = new ScreeningDAO();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    private final MainAppFrame mainFrame;

    private JTextField txtId;
    private JComboBox<String> cmbMovieTitle;
    private JTextField txtGenre;
    private JTextField txtDuration;
    private JTextField txtAgeRestriction;
    private JTextField txtRating;
    private JSpinner dateSpinner;
    private JComboBox<String> cmbTime;
    private JComboBox<Integer> cmbHall;
    private JTextField txtCustomer;
    private JSpinner spnSeats;

    public ManageTabPanel(MainAppFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));

        initForm();
        initButtons();
    }

    private void initForm() {
        JPanel formPanel = new JPanel(new GridLayout(11, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Данни за прожекция и резервация"));

        txtId = new JTextField();
        txtId.setEditable(false);

        cmbMovieTitle = new JComboBox<>();
        cmbMovieTitle.setEditable(false);
        cmbMovieTitle.addActionListener(e -> onMovieSelected());

        txtGenre = new JTextField();
        txtGenre.setEditable(false);

        txtDuration = new JTextField();
        txtDuration.setEditable(false);

        txtAgeRestriction = new JTextField();
        txtAgeRestriction.setEditable(false);

        txtRating = new JTextField();
        txtRating.setEditable(false);

        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd");
        dateEditor.getTextField().setEditable(false);
        dateSpinner.setEditor(dateEditor);

        JButton btnCalendar = new JButton("Календар...");
        btnCalendar.addActionListener(e -> openCalendarDialog());

        JPanel datePanel = new JPanel(new BorderLayout(5, 0));
        datePanel.add(dateSpinner, BorderLayout.CENTER);
        datePanel.add(btnCalendar, BorderLayout.EAST);

        cmbTime = new JComboBox<>();
        cmbTime.setEditable(false);

        cmbHall = new JComboBox<>(new Integer[] { 1, 2, 3, 4, 5, 6 });
        cmbHall.setEditable(false);

        txtCustomer = new JTextField();

        spnSeats = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        ((JSpinner.DefaultEditor) spnSeats.getEditor()).getTextField().setEditable(false);

        formPanel.add(new JLabel("ID на резервация:"));
        formPanel.add(txtId);

        formPanel.add(new JLabel("Изберете филм:"));
        formPanel.add(cmbMovieTitle);

        formPanel.add(new JLabel("Жанр:"));
        formPanel.add(txtGenre);

        formPanel.add(new JLabel("Продължителност (минути):"));
        formPanel.add(txtDuration);

        formPanel.add(new JLabel("Възрастово ограничение:"));
        formPanel.add(txtAgeRestriction);

        formPanel.add(new JLabel("Рейтинг:"));
        formPanel.add(txtRating);

        formPanel.add(new JLabel("Дата на прожекция:"));
        formPanel.add(datePanel);

        formPanel.add(new JLabel("Час на излъчване:"));
        formPanel.add(cmbTime);

        formPanel.add(new JLabel("Зала:"));
        formPanel.add(cmbHall);

        formPanel.add(new JLabel("Име на клиент:"));
        formPanel.add(txtCustomer);

        formPanel.add(new JLabel("Брой резервирани билети:"));
        formPanel.add(spnSeats);

        add(formPanel, BorderLayout.CENTER);
    }

    private void initButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));

        JButton btnInsert = new JButton("Добави резервация");
        JButton btnUpdate = new JButton("Запази промените");
        JButton btnDelete = new JButton("Изтрий");
        JButton btnClear = new JButton("Изчисти полетата");

        btnInsert.addActionListener(e -> handleInsert());
        btnUpdate.addActionListener(e -> handleUpdate());
        btnDelete.addActionListener(e -> handleDelete());
        btnClear.addActionListener(e -> clearFields());

        buttonPanel.add(btnInsert);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void reloadMovieDropdown() {
        try {
            Object currentSelection = cmbMovieTitle.getSelectedItem();
            cmbMovieTitle.removeAllItems();
            for (String title : movieDAO.getDistinctMovieTitles()) {
                cmbMovieTitle.addItem(title);
            }
            if (currentSelection != null && cmbMovieTitle.getItemCount() > 0) {
                cmbMovieTitle.setSelectedItem(currentSelection);
            } else if (cmbMovieTitle.getItemCount() > 0) {
                cmbMovieTitle.setSelectedIndex(0);
            }
            onMovieSelected();
        } catch (SQLException ignored) {
        }
    }

    public void selectMovieForNewReservation(String title) {
        clearFields();
        if (title != null && !title.isEmpty()) {
            cmbMovieTitle.setSelectedItem(title);
        }
        onMovieSelected();
    }

    public void populateForm(Screening s) {
        txtId.setText(String.valueOf(s.getId()));
        Movie m = s.getMovie();
        cmbMovieTitle.setSelectedItem(m.getTitle());
        onMovieSelected();

        txtGenre.setText(m.getGenre());
        txtDuration.setText(String.valueOf(m.getDuration()));
        txtAgeRestriction.setText(m.getAgeRestriction() + "+");
        txtRating.setText(String.valueOf(m.getRating()));
        cmbHall.setSelectedItem(s.getHallNumber());
        txtCustomer.setText(s.getCustomerName());
        spnSeats.setValue(s.getSeatsCount());

        String dateTime = s.getScreeningTime().trim();
        if (dateTime.contains(" ")) {
            String[] parts = dateTime.split("\\s+");
            try {
                dateSpinner.setValue(dateFormat.parse(parts[0]));
            } catch (ParseException ignored) {
            }
            cmbTime.setSelectedItem(parts[1]);
        }
    }

    public boolean hasSelectedId() {
        return !txtId.getText().trim().isEmpty();
    }

    private void onMovieSelected() {
        Object selectedObj = cmbMovieTitle.getSelectedItem();
        if (selectedObj == null)
            return;
        String title = selectedObj.toString().trim();
        if (title.isEmpty())
            return;

        try {
            List<String> showtimes = screeningDAO.getShowtimesForMovie(title);
            cmbTime.removeAllItems();
            for (String time : showtimes) {
                cmbTime.addItem(time);
            }

            Movie m = movieDAO.getMovieByTitle(title);
            if (m != null) {
                txtGenre.setText(m.getGenre());
                txtDuration.setText(String.valueOf(m.getDuration()));
                txtAgeRestriction.setText(m.getAgeRestriction() + "+");
                txtRating.setText(String.valueOf(m.getRating()));
            }

            if (txtId.getText().isEmpty()) {
                int defaultHall = screeningDAO.getDefaultHallForMovie(title);
                if (defaultHall > 0) {
                    cmbHall.setSelectedItem(defaultHall);
                }
            }
        } catch (SQLException ignored) {
        }
    }

    public void handleInsert() {
        if (!validateInputs())
            return;
        try {
            String title = cmbMovieTitle.getSelectedItem().toString().trim();
            Movie movie = movieDAO.getMovieByTitle(title);
            if (movie == null) {
                JOptionPane.showMessageDialog(this, "Избраният филм не е намерен в базата данни!", "Грешка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Screening s = new Screening(
                    0,
                    movie,
                    getCombinedDateTime(),
                    (Integer) cmbHall.getSelectedItem(),
                    txtCustomer.getText().trim(),
                    (Integer) spnSeats.getValue());
            screeningDAO.insertScreening(s);
            JOptionPane.showMessageDialog(this, "Резервацията е добавена успешно!");
            clearFields();
            mainFrame.refreshAllTabs();
            mainFrame.switchToTab(1);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при добавяне: " + ex.getMessage(), "Грешка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleUpdate() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Първо изберете резервация от таб 'Резервирани билети и зали'!",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            mainFrame.switchToTab(1);
            return;
        }
        if (!validateInputs())
            return;
        try {
            String title = cmbMovieTitle.getSelectedItem().toString().trim();
            Movie movie = movieDAO.getMovieByTitle(title);
            if (movie == null) {
                JOptionPane.showMessageDialog(this, "Избраният филм не е намерен в базата данни!", "Грешка",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Screening s = new Screening(
                    Integer.parseInt(txtId.getText().trim()),
                    movie,
                    getCombinedDateTime(),
                    (Integer) cmbHall.getSelectedItem(),
                    txtCustomer.getText().trim(),
                    (Integer) spnSeats.getValue());
            screeningDAO.updateScreening(s);
            JOptionPane.showMessageDialog(this, "Записът е обновен успешно!");
            clearFields();
            mainFrame.refreshAllTabs();
            mainFrame.switchToTab(1);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при редакция: " + ex.getMessage(), "Грешка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleDelete() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Изберете резервация от таб 'Резервирани билети и зали' за изтриване!",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            mainFrame.switchToTab(1);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Сигурни ли сте, че искате да изтриете тази резервация?",
                "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        try {
            int id = Integer.parseInt(txtId.getText().trim());
            screeningDAO.deleteScreening(id);
            JOptionPane.showMessageDialog(this, "Резервацията е изтрита успешно!");
            clearFields();
            mainFrame.refreshAllTabs();
            mainFrame.switchToTab(1);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Грешка при изтриване: " + ex.getMessage(), "Грешка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void clearFields() {
        txtId.setText("");
        if (cmbMovieTitle.getItemCount() > 0) {
            cmbMovieTitle.setSelectedIndex(0);
        }
        dateSpinner.setValue(new Date());
        txtCustomer.setText("");
        spnSeats.setValue(1);
        mainFrame.clearTableSelections();
        onMovieSelected();
    }

    private String getCombinedDateTime() {
        String datePart = dateFormat.format((Date) dateSpinner.getValue());
        Object timeObj = cmbTime.getSelectedItem();
        String timePart = (timeObj != null) ? timeObj.toString().trim() : "";
        return datePart + " " + timePart;
    }

    private boolean validateInputs() {
        if (cmbMovieTitle.getSelectedItem() == null || cmbTime.getSelectedItem() == null ||
                cmbHall.getSelectedItem() == null || txtCustomer.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Моля, въведете име на клиент и изберете филм и час!", "Валидация",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void openCalendarDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Избор на дата", true);
        dialog.setSize(320, 280);
        dialog.setLocationRelativeTo(dateSpinner);
        dialog.setLayout(new BorderLayout(5, 5));

        Date currentVal = (Date) dateSpinner.getValue();
        LocalDate initialDate = currentVal.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        final YearMonth[] currentYM = { YearMonth.of(initialDate.getYear(), initialDate.getMonth()) };

        JLabel lblMonthYear = new JLabel("", SwingConstants.CENTER);
        lblMonthYear.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton btnPrev = new JButton("<");
        JButton btnNext = new JButton(">");

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(btnPrev, BorderLayout.WEST);
        topPanel.add(lblMonthYear, BorderLayout.CENTER);
        topPanel.add(btnNext, BorderLayout.EAST);

        JPanel daysGrid = new JPanel(new GridLayout(0, 7, 3, 3));
        daysGrid.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        Runnable renderCalendar = () -> {
            daysGrid.removeAll();
            lblMonthYear.setText(currentYM[0].getMonth().toString() + " " + currentYM[0].getYear());

            String[] weekDays = { "Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Нд" };
            for (String wd : weekDays) {
                JLabel lbl = new JLabel(wd, SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
                daysGrid.add(lbl);
            }

            LocalDate firstOfMonth = currentYM[0].atDay(1);
            int emptyCells = firstOfMonth.getDayOfWeek().getValue() - 1;
            for (int i = 0; i < emptyCells; i++) {
                daysGrid.add(new JLabel(""));
            }

            int daysInMonth = currentYM[0].lengthOfMonth();
            for (int day = 1; day <= daysInMonth; day++) {
                final int d = day;
                JButton dayBtn = new JButton(String.valueOf(day));
                dayBtn.setMargin(new Insets(2, 2, 2, 2));
                dayBtn.addActionListener(ev -> {
                    LocalDate chosen = currentYM[0].atDay(d);
                    dateSpinner.setValue(Date.from(chosen.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                    dialog.dispose();
                });
                daysGrid.add(dayBtn);
            }

            daysGrid.revalidate();
            daysGrid.repaint();
        };

        btnPrev.addActionListener(e -> {
            currentYM[0] = currentYM[0].minusMonths(1);
            renderCalendar.run();
        });

        btnNext.addActionListener(e -> {
            currentYM[0] = currentYM[0].plusMonths(1);
            renderCalendar.run();
        });

        renderCalendar.run();
        dialog.add(topPanel, BorderLayout.NORTH);
        dialog.add(daysGrid, BorderLayout.CENTER);
        dialog.setVisible(true);
    }
}