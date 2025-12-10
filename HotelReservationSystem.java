import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class HotelReservationSystem extends JFrame {

    static class DataStore {
        static List<Booking> bookings = new ArrayList<>();
        static List<Booking> checkoutHistory = new ArrayList<>();
        static List<AdminDashboard> adminObservers = new ArrayList<>();
        static int totalRevenue = 0;
        static int mealRevenue = 0;
        static int taxiRevenue = 0;
        static int peakSeasonRevenue = 0;
        static int advancePaymentTotal = 0;
        static int checkoutPaymentTotal = 0;
        static int totalRooms = 30;
        static int totalCheckouts = 0;
        static Set<Integer> occupiedRooms = new HashSet<>();

        static void addBooking(Booking b) {
            bookings.add(b);
            occupiedRooms.add(b.roomNumber);
            totalRevenue += b.total;
            advancePaymentTotal += b.advancePayment;
            if (b.hasMeals)
                mealRevenue += 500;
            if (b.hasTaxi)
                taxiRevenue += 1000;
            if (b.isPeakSeason)
                peakSeasonRevenue += (int) (b.basePrice * b.days * 0.2);
            notifyAdmins();
        }

        static void checkoutBooking(Booking b, int paidAmount) {
            if (bookings.remove(b)) {
                occupiedRooms.remove(b.roomNumber);
                b.checkoutPayment = paidAmount;
                b.checkoutTime = new java.text.SimpleDateFormat("HH:mm:ss").format(new Date());
                b.checkoutDate = new java.text.SimpleDateFormat("dd/MM/yyyy").format(new Date());
                checkoutHistory.add(b);
                totalCheckouts++;
                checkoutPaymentTotal += paidAmount;
                notifyAdmins();
            }
        }

        static void registerAdmin(AdminDashboard admin) {
            adminObservers.add(admin);
        }

        static void unregisterAdmin(AdminDashboard admin) {
            adminObservers.remove(admin);
        }

        static void notifyAdmins() {
            for (AdminDashboard admin : adminObservers) {
                admin.refreshData();
            }
        }

        static int getBookedRooms() {
            return bookings.size();
        }

        static int getAvailableRooms() {
            return totalRooms - getBookedRooms();
        }

        static double getOccupancyRate() {
            return (getBookedRooms() * 100.0) / totalRooms;
        }

        static int getTodayCheckouts() {
            String today = new java.text.SimpleDateFormat("dd/MM/yyyy").format(new Date());
            int count = 0;
            for (Booking b : checkoutHistory) {
                if (b.checkoutDate != null && b.checkoutDate.equals(today)) {
                    count++;
                }
            }
            return count;
        }

        static List<Integer> getAvailableRoomNumbers() {
            List<Integer> available = new ArrayList<>();
            for (int i = 101; i <= 101 + totalRooms - 1; i++) {
                if (!occupiedRooms.contains(i)) {
                    available.add(i);
                }
            }
            return available;
        }
    }

    static class Booking {
        String customerName;
        String roomType;
        int roomNumber;
        int days;
        boolean isPeakSeason;
        boolean hasMeals;
        boolean hasTaxi;
        int basePrice;
        int total;
        int advancePayment;
        int checkoutPayment;
        int balance;
        String timestamp;
        String checkoutTime;
        String checkoutDate;
        String receptionistName;

        Booking(String name, String room, int roomNum, int days, boolean peak, boolean meals, boolean taxi,
                int base, int total, int advance, String receptionist) {
            this.customerName = name;
            this.roomType = room;
            this.roomNumber = roomNum;
            this.days = days;
            this.isPeakSeason = peak;
            this.hasMeals = meals;
            this.hasTaxi = taxi;
            this.basePrice = base;
            this.total = total;
            this.advancePayment = advance;
            this.balance = total - advance;
            this.timestamp = new java.text.SimpleDateFormat("HH:mm:ss").format(new Date());
            this.receptionistName = receptionist;
            this.checkoutTime = null;
            this.checkoutDate = null;
            this.checkoutPayment = 0;
        }
    }

    public HotelReservationSystem() {
        new LoginFrame();
    }

    class LoginFrame extends JFrame implements ActionListener {
        private JTextField userField;
        private JPasswordField passField;
        private JComboBox<String> roleBox;
        private JButton loginBtn, clearBtn;

        LoginFrame() {
            setTitle("Hotel Login");
            setSize(400, 300);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setLayout(null);

            JLabel title = new JLabel("Hotel Management Login", SwingConstants.CENTER);
            title.setFont(new Font("Arial", Font.BOLD, 18));
            title.setBounds(50, 20, 300, 30);
            add(title);

            JLabel userLabel = new JLabel("Username:");
            userLabel.setBounds(60, 80, 100, 25);
            add(userLabel);
            userField = new JTextField();
            userField.setBounds(160, 80, 150, 25);
            add(userField);

            JLabel passLabel = new JLabel("Password:");
            passLabel.setBounds(60, 120, 100, 25);
            add(passLabel);
            passField = new JPasswordField();
            passField.setBounds(160, 120, 150, 25);
            add(passField);

            JLabel roleLabel = new JLabel("Role:");
            roleLabel.setBounds(60, 160, 100, 25);
            add(roleLabel);
            roleBox = new JComboBox<>(new String[] { "Admin", "Receptionist" });
            roleBox.setBounds(160, 160, 150, 25);
            add(roleBox);

            loginBtn = new JButton("Login");
            loginBtn.setBounds(80, 210, 100, 30);
            loginBtn.addActionListener(this);
            add(loginBtn);

            clearBtn = new JButton("Clear");
            clearBtn.setBounds(200, 210, 100, 30);
            clearBtn.addActionListener(this);
            add(clearBtn);

            setVisible(true);
        }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == loginBtn) {
                String user = userField.getText();
                String pass = new String(passField.getPassword());
                String role = roleBox.getSelectedItem().toString();

                if (role.equals("Admin") && user.equals("admin") && pass.equals("admin123")) {
                    JOptionPane.showMessageDialog(this, "Welcome Admin!");
                    new AdminDashboard();
                    dispose();
                } else if (role.equals("Receptionist") && user.equals("reception") && pass.equals("recep123")) {
                    JOptionPane.showMessageDialog(this, "Welcome Receptionist!");
                    new ReceptionistDashboard(user);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else if (e.getSource() == clearBtn) {
                userField.setText("");
                passField.setText("");
            }
        }
    }

    class ReceptionistDashboard extends JFrame implements ActionListener {
        private JTable table;
        private DefaultTableModel model;
        private JTextField nameField, daysField, advanceField;
        private JComboBox<String> roomTypeBox, seasonBox, roomNumberBox;
        private JCheckBox mealBox, taxiBox;
        private JButton bookBtn, checkoutBtn, logoutBtn, viewHistoryBtn, refreshRoomsBtn;
        private String receptionistName;

        ReceptionistDashboard(String receptionist) {
            this.receptionistName = receptionist;
            setTitle("Receptionist Dashboard - " + receptionist);
            setSize(1100, 600);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLayout(new BorderLayout());

            JLabel header = new JLabel("Receptionist - Manage Bookings (" + receptionist + ")", SwingConstants.CENTER);
            header.setFont(new Font("Arial", Font.BOLD, 18));
            add(header, BorderLayout.NORTH);

            model = new DefaultTableModel(
                    new String[] { "Customer", "Room #", "Type", "Days", "Total", "Advance", "Balance", "Time" }, 0);
            table = new JTable(model);
            add(new JScrollPane(table), BorderLayout.CENTER);

            loadBookings();

            JPanel panel = new JPanel();
            panel.setLayout(new GridLayout(6, 4, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            nameField = new JTextField();
            daysField = new JTextField();
            advanceField = new JTextField();
            roomTypeBox = new JComboBox<>(new String[] { "Standard - Rs 2000", "Deluxe - Rs 3500", "Suite - Rs 5000" });
            seasonBox = new JComboBox<>(new String[] { "Regular", "Peak Season (+20%)" });
            roomNumberBox = new JComboBox<>();
            updateAvailableRooms();

            mealBox = new JCheckBox("Meals (+Rs 500)");
            taxiBox = new JCheckBox("Taxi (+Rs 1000)");

            bookBtn = new JButton("Book Room");
            checkoutBtn = new JButton("Checkout");
            viewHistoryBtn = new JButton("View History");
            logoutBtn = new JButton("Logout");
            refreshRoomsBtn = new JButton("Refresh Rooms");

            bookBtn.addActionListener(this);
            checkoutBtn.addActionListener(this);
            viewHistoryBtn.addActionListener(this);
            logoutBtn.addActionListener(this);
            refreshRoomsBtn.addActionListener(this);

            panel.add(new JLabel("Customer Name:"));
            panel.add(nameField);
            panel.add(new JLabel("Days:"));
            panel.add(daysField);
            panel.add(new JLabel("Room Type:"));
            panel.add(roomTypeBox);
            panel.add(new JLabel("Room Number:"));
            panel.add(roomNumberBox);
            panel.add(new JLabel("Season:"));
            panel.add(seasonBox);
            panel.add(new JLabel("Advance Payment:"));
            panel.add(advanceField);
            panel.add(mealBox);
            panel.add(taxiBox);
            panel.add(refreshRoomsBtn);
            panel.add(new JLabel(""));
            panel.add(bookBtn);
            panel.add(checkoutBtn);
            panel.add(viewHistoryBtn);
            panel.add(logoutBtn);

            add(panel, BorderLayout.SOUTH);
            setVisible(true);
        }

        void updateAvailableRooms() {
            roomNumberBox.removeAllItems();
            List<Integer> available = DataStore.getAvailableRoomNumbers();
            if (available.isEmpty()) {
                roomNumberBox.addItem("No rooms available");
            } else {
                for (Integer room : available) {
                    roomNumberBox.addItem(String.valueOf(room));
                }
            }
        }

        void loadBookings() {
            model.setRowCount(0);
            for (Booking b : DataStore.bookings) {
                model.addRow(new Object[] {
                        b.customerName, b.roomNumber, b.roomType, b.days,
                        "Rs " + b.total, "Rs " + b.advancePayment, "Rs " + b.balance, b.timestamp
                });
            }
        }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == bookBtn) {
                String name = nameField.getText();
                String room = roomTypeBox.getSelectedItem().toString();
                String season = seasonBox.getSelectedItem().toString();
                boolean meals = mealBox.isSelected();
                boolean taxi = taxiBox.isSelected();

                if (name.isEmpty() || daysField.getText().isEmpty() || advanceField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter all booking details!");
                    return;
                }

                if (roomNumberBox.getItemCount() == 0
                        || roomNumberBox.getSelectedItem().toString().equals("No rooms available")) {
                    JOptionPane.showMessageDialog(this, "No rooms available for booking!");
                    return;
                }

                try {
                    int days = Integer.parseInt(daysField.getText());
                    int advance = Integer.parseInt(advanceField.getText());
                    int roomNum = Integer.parseInt(roomNumberBox.getSelectedItem().toString());
                    int rate = room.contains("Standard") ? 2000 : room.contains("Deluxe") ? 3500 : 5000;
                    boolean isPeak = season.contains("Peak");

                    if (isPeak)
                        rate = (int) (rate * 1.2);

                    int total = rate * days;
                    if (meals)
                        total += 500;
                    if (taxi)
                        total += 1000;

                    if (advance > total) {
                        JOptionPane.showMessageDialog(this, "Advance payment cannot exceed total bill!");
                        return;
                    }

                    if (advance < 0) {
                        JOptionPane.showMessageDialog(this, "Advance payment must be positive!");
                        return;
                    }

                    int baseRate = room.contains("Standard") ? 2000 : room.contains("Deluxe") ? 3500 : 5000;
                    Booking booking = new Booking(name, room, roomNum, days, isPeak, meals, taxi, baseRate, total,
                            advance, receptionistName);
                    DataStore.addBooking(booking);

                    model.addRow(new Object[] { name, roomNum, room, days, "Rs " + total, "Rs " + advance,
                            "Rs " + booking.balance, booking.timestamp });

                    String receiptMsg = String.format(
                            "Booking Successful!\n\nCustomer: %s\nRoom Number: %d\nTotal Bill: Rs %,d\nAdvance Paid: Rs %,d\nBalance Due: Rs %,d",
                            name, roomNum, total, advance, booking.balance);
                    JOptionPane.showMessageDialog(this, receiptMsg);

                    nameField.setText("");
                    daysField.setText("");
                    advanceField.setText("");
                    mealBox.setSelected(false);
                    taxiBox.setSelected(false);
                    updateAvailableRooms();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Enter valid numbers!");
                }
            } else if (e.getSource() == checkoutBtn) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    Booking booking = DataStore.bookings.get(row);

                    String balanceInfo = String.format(
                            "Customer: %s\nRoom Number: %d\nTotal Bill: Rs %,d\nAdvance Paid: Rs %,d\nBalance Due: Rs %,d\n\nEnter amount to collect at checkout:",
                            booking.customerName, booking.roomNumber, booking.total, booking.advancePayment,
                            booking.balance);

                    String input = JOptionPane.showInputDialog(this, balanceInfo, "Checkout Payment",
                            JOptionPane.QUESTION_MESSAGE);

                    if (input != null) {
                        try {
                            int paidAmount = Integer.parseInt(input);

                            if (paidAmount < 0) {
                                JOptionPane.showMessageDialog(this, "Payment amount must be positive!");
                                return;
                            }

                            int totalPaid = booking.advancePayment + paidAmount;
                            int difference = totalPaid - booking.total;

                            String confirmMsg;
                            if (difference < 0) {
                                confirmMsg = String.format(
                                        "WARNING: Underpayment!\n\nTotal Bill: Rs %,d\nTotal Paid: Rs %,d\nShortfall: Rs %,d\n\nProceed with checkout?",
                                        booking.total, totalPaid, Math.abs(difference));
                            } else if (difference > 0) {
                                confirmMsg = String.format(
                                        "Total Bill: Rs %,d\nTotal Paid: Rs %,d\nChange to return: Rs %,d\n\nProceed with checkout?",
                                        booking.total, totalPaid, difference);
                            } else {
                                confirmMsg = String.format(
                                        "Total Bill: Rs %,d\nTotal Paid: Rs %,d\nPayment Complete!\n\nProceed with checkout?",
                                        booking.total, totalPaid);
                            }

                            int confirm = JOptionPane.showConfirmDialog(this, confirmMsg, "Confirm Checkout",
                                    JOptionPane.YES_NO_OPTION);

                            if (confirm == JOptionPane.YES_OPTION) {
                                DataStore.checkoutBooking(booking, paidAmount);
                                model.removeRow(row);
                                updateAvailableRooms();

                                String receiptMsg = String.format(
                                        "Checkout Successful!\n\nCustomer: %s\nRoom Number: %d\nTotal Bill: Rs %,d\nAdvance: Rs %,d\nCheckout Payment: Rs %,d\nTotal Paid: Rs %,d\n%s",
                                        booking.customerName, booking.roomNumber, booking.total, booking.advancePayment,
                                        paidAmount, totalPaid,
                                        (difference > 0 ? "Change: Rs " + difference
                                                : difference < 0 ? "Shortfall: Rs " + Math.abs(difference)
                                                        : "Payment Complete!"));
                                JOptionPane.showMessageDialog(this, receiptMsg);
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(this, "Enter a valid amount!");
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a booking to checkout!");
                }
            } else if (e.getSource() == refreshRoomsBtn) {
                updateAvailableRooms();
                loadBookings();
                JOptionPane.showMessageDialog(this, "Room list refreshed!");
            } else if (e.getSource() == viewHistoryBtn) {
                new CheckoutHistoryDialog(this);
            } else if (e.getSource() == logoutBtn) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    JOptionPane.showMessageDialog(this, "Receptionist logged out successfully!");
                    new LoginFrame();
                    dispose();
                }
            }
        }
    }

    class CheckoutHistoryDialog extends JDialog {
        private JTable historyTable;
        private DefaultTableModel historyModel;

        CheckoutHistoryDialog(JFrame parent) {
            super(parent, "Checkout History", true);
            setSize(1150, 400);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());

            JLabel header = new JLabel("Checkout History", SwingConstants.CENTER);
            header.setFont(new Font("Arial", Font.BOLD, 16));
            header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            add(header, BorderLayout.NORTH);

            historyModel = new DefaultTableModel(new String[] { "Customer", "Room #", "Type", "Days", "Total",
                    "Advance", "Checkout Pay", "Check-In", "Check-Out", "By" }, 0);
            historyTable = new JTable(historyModel);
            add(new JScrollPane(historyTable), BorderLayout.CENTER);

            loadHistory();

            JPanel btnPanel = new JPanel();
            JButton closeBtn = new JButton("Close");
            closeBtn.addActionListener(e -> dispose());
            btnPanel.add(closeBtn);
            add(btnPanel, BorderLayout.SOUTH);

            setVisible(true);
        }

        void loadHistory() {
            historyModel.setRowCount(0);
            for (Booking b : DataStore.checkoutHistory) {
                historyModel.addRow(new Object[] { b.customerName, b.roomNumber, b.roomType, b.days, "Rs " + b.total,
                        "Rs " + b.advancePayment, "Rs " + b.checkoutPayment, b.timestamp,
                        b.checkoutTime + " " + b.checkoutDate, b.receptionistName });
            }
        }
    }

    class AdminDashboard extends JFrame implements ActionListener {
        private JButton occupancyBtn, financeBtn, bookingsBtn, checkoutBtn, logoutBtn, refreshBtn, roomStatusBtn;
        private JTextArea reportArea;
        private JLabel statusLabel;
        private Timer autoRefreshTimer;

        AdminDashboard() {
            setTitle("Admin Dashboard - Real-Time Reports");
            setSize(850, 600);
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            JLabel header = new JLabel("Admin - Real-Time Analytics", SwingConstants.CENTER);
            header.setFont(new Font("Arial", Font.BOLD, 18));
            add(header, BorderLayout.NORTH);

            reportArea = new JTextArea();
            reportArea.setEditable(false);
            reportArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            add(new JScrollPane(reportArea), BorderLayout.CENTER);

            JPanel statusPanel = new JPanel(new BorderLayout());
            statusLabel = new JLabel("Last Updated: " + new java.text.SimpleDateFormat("HH:mm:ss").format(new Date()));
            statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            statusPanel.add(statusLabel, BorderLayout.WEST);

            JPanel btnPanel = new JPanel();
            occupancyBtn = new JButton("Occupancy");
            financeBtn = new JButton("Finance");
            bookingsBtn = new JButton("Active Bookings");
            checkoutBtn = new JButton("Checkout History");
            roomStatusBtn = new JButton("Room Status");
            refreshBtn = new JButton("Refresh");
            logoutBtn = new JButton("Logout");

            btnPanel.add(occupancyBtn);
            btnPanel.add(financeBtn);
            btnPanel.add(bookingsBtn);
            btnPanel.add(checkoutBtn);
            btnPanel.add(roomStatusBtn);
            btnPanel.add(refreshBtn);
            btnPanel.add(logoutBtn);

            occupancyBtn.addActionListener(this);
            financeBtn.addActionListener(this);
            bookingsBtn.addActionListener(this);
            checkoutBtn.addActionListener(this);
            roomStatusBtn.addActionListener(this);
            refreshBtn.addActionListener(this);
            logoutBtn.addActionListener(this);

            statusPanel.add(btnPanel, BorderLayout.CENTER);
            add(statusPanel, BorderLayout.SOUTH);

            DataStore.registerAdmin(this);

            autoRefreshTimer = new Timer(5000, e -> refreshData());
            autoRefreshTimer.start();

            showOccupancyReport();
            setVisible(true);
        }

        void refreshData() {
            statusLabel.setText("Last Updated: " + new java.text.SimpleDateFormat("HH:mm:ss").format(new Date()));
            String currentText = reportArea.getText();
            if (currentText.contains("Occupancy Report"))
                showOccupancyReport();
            else if (currentText.contains("Financial Summary"))
                showFinancialReport();
            else if (currentText.contains("Active Bookings"))
                showBookingsReport();
            else if (currentText.contains("Checkout History"))
                showCheckoutReport();
            else if (currentText.contains("Room Status"))
                showRoomStatusReport();
        }

        void showOccupancyReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("REAL-TIME OCCUPANCY REPORT\n=======================================\n\n");
            sb.append(String.format("Total Rooms:          %d\n", DataStore.totalRooms));
            sb.append(String.format("Booked Rooms:         %d\n", DataStore.getBookedRooms()));
            sb.append(String.format("Available Rooms:      %d\n", DataStore.getAvailableRooms()));
            sb.append(String.format("Occupancy Rate:       %.1f%%\n\n", DataStore.getOccupancyRate()));

            int standard = 0, deluxe = 0, suite = 0;
            for (Booking b : DataStore.bookings) {
                if (b.roomType.contains("Standard"))
                    standard++;
                else if (b.roomType.contains("Deluxe"))
                    deluxe++;
                else if (b.roomType.contains("Suite"))
                    suite++;
            }

            sb.append("Room Type Distribution:\n---------------------------------------\n");
            sb.append(String.format("  Standard Rooms:     %d booked\n", standard));
            sb.append(String.format("  Deluxe Rooms:       %d booked\n", deluxe));
            sb.append(String.format("  Suite Rooms:        %d booked\n\n", suite));
            sb.append(String.format("Total Checkouts:      %d\n", DataStore.totalCheckouts));
            sb.append(String.format("Today's Checkouts:    %d\n\n", DataStore.getTodayCheckouts()));

            double occupancy = DataStore.getOccupancyRate();
            String status = occupancy >= 80 ? "HIGH" : occupancy >= 50 ? "MODERATE" : "LOW";
            sb.append(String.format("Status: %s Occupancy\n", status));
            reportArea.setText(sb.toString());
        }

        void showFinancialReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("REAL-TIME FINANCIAL SUMMARY\n=======================================\n\n");
            sb.append(String.format("Total Revenue:        Rs %,d\n", DataStore.totalRevenue));
            sb.append(String.format("Advance Payments:     Rs %,d\n", DataStore.advancePaymentTotal));
            sb.append(String.format("Checkout Payments:    Rs %,d\n", DataStore.checkoutPaymentTotal));

            int pending = 0;
            for (Booking b : DataStore.bookings) {
                pending += b.balance;
            }
            sb.append(String.format("Pending Balance:      Rs %,d\n\n", pending));

            sb.append("Revenue Sources:\n---------------------------------------\n");
            sb.append(String.format("  Meal Add-ons:       Rs %,d\n", DataStore.mealRevenue));
            sb.append(String.format("  Taxi Add-ons:       Rs %,d\n", DataStore.taxiRevenue));
            sb.append(String.format("  Peak Season Bonus:  Rs %,d\n\n", DataStore.peakSeasonRevenue));

            int baseRevenue = DataStore.totalRevenue - DataStore.mealRevenue - DataStore.taxiRevenue
                    - DataStore.peakSeasonRevenue;
            sb.append("Revenue Breakdown:\n---------------------------------------\n");
            sb.append(String.format("  Room Bookings:      Rs %,d (%.1f%%)\n", baseRevenue,
                    (baseRevenue * 100.0) / Math.max(DataStore.totalRevenue, 1)));
            sb.append(String.format("  Add-ons:            Rs %,d (%.1f%%)\n",
                    DataStore.mealRevenue + DataStore.taxiRevenue,
                    ((DataStore.mealRevenue + DataStore.taxiRevenue) * 100.0) / Math.max(DataStore.totalRevenue, 1)));
            sb.append(String.format("  Peak Season:        Rs %,d (%.1f%%)\n\n", DataStore.peakSeasonRevenue,
                    (DataStore.peakSeasonRevenue * 100.0) / Math.max(DataStore.totalRevenue, 1)));

            int totalBookings = DataStore.bookings.size() + DataStore.checkoutHistory.size();
            if (totalBookings > 0) {
                sb.append(String.format("Average per Booking:  Rs %,d\n", DataStore.totalRevenue / totalBookings));
            }
            sb.append(String.format("\nTotal Transactions:   %d\n", totalBookings));
            sb.append(String.format("Active Bookings:      %d\n", DataStore.bookings.size()));
            sb.append(String.format("Completed:            %d\n", DataStore.checkoutHistory.size()));
            reportArea.setText(sb.toString());
        }

        void showBookingsReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("ACTIVE BOOKINGS (LIVE)\n=======================================\n\n");

            if (DataStore.bookings.isEmpty()) {
                sb.append("No active bookings at this time.\n");
            } else {
                sb.append(String.format("Total Active Bookings: %d\n\n", DataStore.bookings.size()));
                int count = 1;
                for (Booking b : DataStore.bookings) {
                    sb.append(String.format("%d. %s (Room %d)\n", count++, b.customerName, b.roomNumber));
                    sb.append(String.format("   Type: %s | %d days\n", b.roomType, b.days));
                    sb.append(String.format("   Total: Rs %,d | Advance: Rs %,d | Balance: Rs %,d\n", b.total,
                            b.advancePayment, b.balance));
                    sb.append(String.format("   Check-in: %s | By: %s\n", b.timestamp, b.receptionistName));
                    if (b.hasMeals || b.hasTaxi) {
                        String addons = "   Add-ons: ";
                        if (b.hasMeals)
                            addons += "Meals ";
                        if (b.hasTaxi)
                            addons += "Taxi";
                        sb.append(addons + "\n");
                    }
                    if (b.isPeakSeason)
                        sb.append("   [Peak Season Pricing]\n");
                    sb.append("\n");
                }
            }
            reportArea.setText(sb.toString());
        }

        void showCheckoutReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("CHECKOUT HISTORY\n=======================================\n\n");

            if (DataStore.checkoutHistory.isEmpty()) {
                sb.append("No checkout history available.\n");
            } else {
                sb.append(String.format("Total Checkouts: %d\n", DataStore.checkoutHistory.size()));
                sb.append(String.format("Today's Checkouts: %d\n\n", DataStore.getTodayCheckouts()));

                int count = 1;
                for (Booking b : DataStore.checkoutHistory) {
                    sb.append(String.format("%d. %s (Room %d)\n", count++, b.customerName, b.roomNumber));
                    sb.append(String.format("   Type: %s | %d days | Rs %,d\n", b.roomType, b.days, b.total));
                    sb.append(String.format("   Advance: Rs %,d | Checkout: Rs %,d\n", b.advancePayment,
                            b.checkoutPayment));
                    sb.append(String.format("   Check-in: %s | Checkout: %s %s\n", b.timestamp, b.checkoutTime,
                            b.checkoutDate));
                    sb.append(String.format("   Handled by: %s\n", b.receptionistName));

                    if (b.hasMeals || b.hasTaxi) {
                        String addons = "   Services: ";
                        if (b.hasMeals)
                            addons += "Meals ";
                        if (b.hasTaxi)
                            addons += "Taxi";
                        sb.append(addons + "\n");
                    }
                    sb.append("\n");
                }
            }
            reportArea.setText(sb.toString());
        }

        void showRoomStatusReport() {
            StringBuilder sb = new StringBuilder();
            sb.append("ROOM STATUS REPORT\n=======================================\n\n");
            sb.append(String.format("Total Rooms: %d (101-%d)\n", DataStore.totalRooms, 100 + DataStore.totalRooms));
            sb.append(String.format("Occupied: %d | Available: %d\n\n", DataStore.occupiedRooms.size(),
                    DataStore.getAvailableRooms()));

            sb.append("OCCUPIED ROOMS:\n---------------------------------------\n");
            if (DataStore.occupiedRooms.isEmpty()) {
                sb.append("  All rooms are available\n\n");
            } else {
                List<Integer> occupied = new ArrayList<>(DataStore.occupiedRooms);
                Collections.sort(occupied);
                for (Integer roomNum : occupied) {
                    Booking booking = null;
                    for (Booking b : DataStore.bookings) {
                        if (b.roomNumber == roomNum) {
                            booking = b;
                            break;
                        }
                    }
                    if (booking != null) {
                        sb.append(
                                String.format("  Room %d: %s (%s)\n", roomNum, booking.customerName, booking.roomType));
                    }
                }
                sb.append("\n");
            }

            sb.append("AVAILABLE ROOMS:\n---------------------------------------\n");
            List<Integer> available = DataStore.getAvailableRoomNumbers();
            if (available.isEmpty()) {
                sb.append("  No rooms available\n");
            } else {
                sb.append("  ");
                for (int i = 0; i < available.size(); i++) {
                    sb.append(available.get(i));
                    if (i < available.size() - 1)
                        sb.append(", ");
                    if ((i + 1) % 10 == 0 && i < available.size() - 1)
                        sb.append("\n  ");
                }
                sb.append("\n");
            }

            reportArea.setText(sb.toString());
        }

        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == occupancyBtn) {
                showOccupancyReport();
            } else if (e.getSource() == financeBtn) {
                showFinancialReport();
            } else if (e.getSource() == bookingsBtn) {
                showBookingsReport();
            } else if (e.getSource() == checkoutBtn) {
                showCheckoutReport();
            } else if (e.getSource() == roomStatusBtn) {
                showRoomStatusReport();
            } else if (e.getSource() == refreshBtn) {
                refreshData();
                JOptionPane.showMessageDialog(this, "Data refreshed successfully!");
            } else if (e.getSource() == logoutBtn) {
                int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                        "Confirm Admin Logout",
                        JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    autoRefreshTimer.stop();
                    DataStore.unregisterAdmin(this);
                    JOptionPane.showMessageDialog(this, "Admin logged out successfully!");
                    new LoginFrame();
                    dispose();
                }
            }
        }
    }

    public static void main(String[] args) {
        new HotelReservationSystem();
    }
}