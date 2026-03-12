import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.*;

public class LibraryManagementSystem extends JFrame {

    // Panels
    JPanel loginPanel, libraryPanel, registerPanel;

    // Files
    File userFile = new File("users.txt");
    File borrowedFile = new File("borrowed_books.txt");

    // Logged-in user
    String loggedInUser = "";

    // Global book availability map
    Map<String, Integer> bookAvailability = new HashMap<>();

    public LibraryManagementSystem() {
        setTitle("Library Management System");
        setSize(750, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new CardLayout());

        // --- LOGIN PANEL ---
        loginPanel = new JPanel(null);
        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Create Account");

        userLabel.setBounds(100, 100, 100, 30);
        userField.setBounds(200, 100, 150, 30);
        passLabel.setBounds(100, 150, 100, 30);
        passField.setBounds(200, 150, 150, 30);
        loginBtn.setBounds(130, 210, 100, 30);
        registerBtn.setBounds(250, 210, 150, 30);

        loginPanel.add(userLabel);
        loginPanel.add(userField);
        loginPanel.add(passLabel);
        loginPanel.add(passField);
        loginPanel.add(loginBtn);
        loginPanel.add(registerBtn);

        // --- LIBRARY PANEL ---
        libraryPanel = new JPanel(new BorderLayout(10, 10));
        JLabel welcomeLabel = new JLabel("Welcome to Library Management System", JLabel.CENTER);
        libraryPanel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        // Category dropdown
        JPanel categoryPanel = new JPanel(new FlowLayout());
        JLabel categoryLabel = new JLabel("Select Category:");
        String[] categories = {"Fiction", "Science", "History", "Technology", "Comics"};
        JComboBox<String> categoryDropdown = new JComboBox<>(categories);
        categoryPanel.add(categoryLabel);
        categoryPanel.add(categoryDropdown);
        centerPanel.add(categoryPanel, BorderLayout.NORTH);

        // --- BOOK TABLE ---
        String[] columnNames = {"Select", "Book Name", "Available Copies"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                if (column == 0) {
                    int copies = Integer.parseInt(getValueAt(row, 2).toString());
                    return copies > 0;
                }
                return false;
            }
        };
        JTable bookTable = new JTable(tableModel);
        bookTable.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(bookTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JButton selectBtn = new JButton("Borrow Selected Books");
        centerPanel.add(selectBtn, BorderLayout.SOUTH);
        libraryPanel.add(centerPanel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        libraryPanel.add(logoutBtn, BorderLayout.SOUTH);

        // --- REGISTER PANEL ---
        registerPanel = new JPanel(null);
        JLabel newUserLabel = new JLabel("New Username:");
        JLabel newPassLabel = new JLabel("New Password:");
        JTextField newUserField = new JTextField();
        JPasswordField newPassField = new JPasswordField();
        JButton createBtn = new JButton("Create Account");
        JButton backBtn = new JButton("Back");

        newUserLabel.setBounds(100, 100, 120, 30);
        newUserField.setBounds(230, 100, 150, 30);
        newPassLabel.setBounds(100, 150, 120, 30);
        newPassField.setBounds(230, 150, 150, 30);
        createBtn.setBounds(130, 210, 140, 30);
        backBtn.setBounds(280, 210, 100, 30);

        registerPanel.add(newUserLabel);
        registerPanel.add(newUserField);
        registerPanel.add(newPassLabel);
        registerPanel.add(newPassField);
        registerPanel.add(createBtn);
        registerPanel.add(backBtn);

        // --- BOOK DATA ---
        Map<String, String[]> booksByCategory = new HashMap<>();
        booksByCategory.put("Fiction", new String[]{"The Great Gatsby", "Pride and Prejudice", "1984", "To Kill a Mockingbird", "The Alchemist"});
        booksByCategory.put("Science", new String[]{"A Brief History of Time", "The Selfish Gene", "The Origin of Species", "Astrophysics for People in a Hurry", "The Gene"});
        booksByCategory.put("History", new String[]{"Sapiens", "The Silk Roads", "The Wright Brothers", "Team of Rivals", "The Diary of a Young Girl"});
        booksByCategory.put("Technology", new String[]{"Clean Code", "The Pragmatic Programmer", "Code Complete", "Artificial Intelligence Basics", "Introduction to Algorithms"});
        booksByCategory.put("Comics", new String[]{"Batman: Year One", "Watchmen", "The Avengers", "Spider-Man: Homecoming", "X-Men: Days of Future Past"});

        // Initialize book stock (5 copies each)
        for (String[] books : booksByCategory.values()) {
            for (String book : books) {
                bookAvailability.put(book, 5);
            }
        }

        // --- CATEGORY SELECTION ---
        categoryDropdown.addActionListener(e -> {
            tableModel.setRowCount(0);
            String selectedCategory = (String) categoryDropdown.getSelectedItem();
            String[] books = booksByCategory.get(selectedCategory);
            for (String book : books) {
                int available = bookAvailability.get(book);
                tableModel.addRow(new Object[]{false, book, String.valueOf(available)});
            }
        });
        categoryDropdown.setSelectedIndex(0);

        // --- BORROW BUTTON ---
        selectBtn.addActionListener(e -> {
            java.util.List<String> selectedBooks = new ArrayList<>();
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                Boolean checked = (Boolean) tableModel.getValueAt(i, 0);
                if (checked != null && checked) {
                    String bookName = tableModel.getValueAt(i, 1).toString();
                    int available = bookAvailability.get(bookName);
                    if (available > 0) {
                        bookAvailability.put(bookName, available - 1);
                        tableModel.setValueAt(String.valueOf(available - 1), i, 2);
                        selectedBooks.add(bookName);
                    }
                }
            }

            if (selectedBooks.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least one available book!");
                return;
            }

            try (FileWriter fw = new FileWriter(borrowedFile, true)) {
                fw.write("Username:" + loggedInUser + "\n");
                fw.write("Books:" + selectedBooks + "\n");
                fw.write("-----------------------------\n");
            } catch (IOException ex) {
                ex.printStackTrace();
            }

            JOptionPane.showMessageDialog(this, " You have borrowed: " + selectedBooks);
        });

        // --- LOGIN BUTTON ---
        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword()).trim();

            if (authenticateUser(user, pass)) {
                loggedInUser = user;
                String[] options = {"Get Book", "Return Book"};
                int choice = JOptionPane.showOptionDialog(this,
                        "Choose an action:",
                        "Library Options",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        options,
                        options[0]);

                if (choice == 0) {
                    if (hasBorrowedBooks(user)) {
                        JOptionPane.showMessageDialog(this, " You already borrowed books! Please return them first.");
                    } else {
                        switchPanel(libraryPanel);
                    }
                } else if (choice == 1) {
                    if (hasBorrowedBooks(user)) {
                        restoreBookCopies(user);
                        returnBooks(user);
                        JOptionPane.showMessageDialog(this, " Books returned successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "You have no borrowed books to return.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!");
            }
        });

        // --- OTHER BUTTONS ---
        registerBtn.addActionListener(e -> switchPanel(registerPanel));
        createBtn.addActionListener(e -> {
            String newUser = newUserField.getText().trim();
            String newPass = new String(newPassField.getPassword()).trim();
            if (newUser.isEmpty() || newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty!");
                return;
            }
            if (isUserExist(newUser)) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }
            saveUser(newUser, newPass);
            JOptionPane.showMessageDialog(this, "Account created successfully!");
            newUserField.setText("");
            newPassField.setText("");
            switchPanel(loginPanel);
        });

        backBtn.addActionListener(e -> switchPanel(loginPanel));
        logoutBtn.addActionListener(e -> switchPanel(loginPanel));

        add(loginPanel);
        setVisible(true);
    }

    // --- Helper Methods ---
    private void switchPanel(JPanel panel) {
        getContentPane().removeAll();
        getContentPane().add(panel);
        revalidate();
        repaint();
    }

    private boolean isUserExist(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2 && parts[0].equals(username)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    private boolean authenticateUser(String username, String password) {
        try (BufferedReader br = new BufferedReader(new FileReader(userFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 2 && parts[0].equals(username) && parts[1].equals(password)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    private void saveUser(String username, String password) {
        try (FileWriter fw = new FileWriter(userFile, true)) {
            fw.write(username + ":" + password + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean hasBorrowedBooks(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader(borrowedFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("Username:" + username)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    private void restoreBookCopies(String username) {
        java.util.List<String> restoredBooks = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(borrowedFile))) {
            String line;
            boolean foundUser = false;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("Username:" + username)) foundUser = true;
                else if (foundUser && line.startsWith("Books:")) {
                    String booksLine = line.replace("Books:", "").replace("[", "").replace("]", "");
                    String[] books = booksLine.split(",");
                    for (String b : books) {
                        String book = b.trim();
                        bookAvailability.put(book, bookAvailability.getOrDefault(book, 0) + 1);
                        restoredBooks.add(book);
                    }
                    break;
                }
            }
        } catch (IOException ignored) {}
    }

    private void returnBooks(String username) {
        try {
            java.util.List<String> lines = new ArrayList<>(java.nio.file.Files.readAllLines(borrowedFile.toPath()));
            java.util.List<String> updated = new ArrayList<>();
            boolean skip = false;
            for (String line : lines) {
                if (line.startsWith("Username:" + username)) skip = true;
                else if (skip && line.startsWith("-----------------------------")) skip = false;
                else if (!skip) updated.add(line);
            }
            java.nio.file.Files.write(borrowedFile.toPath(), updated);
        } catch (IOException ignored) {}
    }

    public static void main(String[] args) {
        new LibraryManagementSystem();
    }
}
