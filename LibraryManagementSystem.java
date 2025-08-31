import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class LibraryManagementSystem {
    static final String DB_URL = "jdbc:mysql://localhost:3306/library";
    static final String USER = "root";
    static final String PASS = "apple123"; // Update with your password

    static Connection conn;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(DB_URL, USER, PASS);
            System.out.println("Connected to Database Successfully!");

            while (true) {
                System.out.println("\n--- Library Management System Menu ---");
                System.out.println("1. Add Book");
                System.out.println("2. Register User");
                System.out.println("3. Issue Book");
                System.out.println("4. Return Book");
                System.out.println("5. View ALL Books");
                System.out.println("6. View All Users");
                System.out.println("7. View Issued Books");
                System.out.println("8. Search Book");
                System.out.println("9. Delete Book");
                System.out.println("0. Exit");
                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1: addBook(); break;
                    case 2: registerUser(); break;
                    case 3: issueBook(); break;
                    case 4: returnBook(); break;
                    case 5: viewAllBooks(); break;
                    case 6: viewAllUsers(); break;
                    case 7: viewIssuedBooks(); break;
                    case 8: searchBook(); break;
                    case 9: deleteBook(); break;
                    case 0:
                        System.out.println("Exiting...");
                        conn.close();
                        return;
                    default: System.out.println("Invalid choice.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void addBook() {
        try {
            System.out.print("Enter Book Title: ");
            String title = sc.nextLine();
            System.out.print("Enter Author: ");
            String author = sc.nextLine();
            System.out.print("Enter Total Copies: ");
            int copies = sc.nextInt();

            LocalDate addedDate = LocalDate.now();

            String query = "INSERT INTO books (title, author, total_copies, available_copies, added_date) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, title);
            pst.setString(2, author);
            pst.setInt(3, copies);
            pst.setInt(4, copies); // Set available copies equal to total initially
            pst.setDate(5, java.sql.Date.valueOf(addedDate));
            pst.executeUpdate();

            System.out.println("Book added successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void registerUser() {
        try {
            System.out.print("Enter Name: ");
            String name = sc.nextLine();
            System.out.print("Enter Email: ");
            String email = sc.nextLine();
            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            LocalDate regDate = LocalDate.now();

            String query = "INSERT INTO users (name, email, password, registered_date) VALUES (?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, password);
            pst.setDate(4, java.sql.Date.valueOf(regDate));
            pst.executeUpdate();

            System.out.println("User registered successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void issueBook() {
        try {
            System.out.print("Enter User ID: ");
            int userId = sc.nextInt();
            System.out.print("Enter Book ID: ");
            int bookId = sc.nextInt();

            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(14);

            // Check if the book is available
            String checkQuery = "SELECT available_copies FROM books WHERE book_id = ?";
            PreparedStatement checkPst = conn.prepareStatement(checkQuery);
            checkPst.setInt(1, bookId);
            ResultSet rs = checkPst.executeQuery();

            if (rs.next()) {
                int available = rs.getInt("available_copies");
                if (available > 0) {
                    // Proceed to issue book
                    String issueQuery = "INSERT INTO issued_books (user_id, book_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
                    PreparedStatement pst = conn.prepareStatement(issueQuery);
                    pst.setInt(1, userId);
                    pst.setInt(2, bookId);
                    pst.setDate(3, java.sql.Date.valueOf(issueDate));
                    pst.setDate(4, java.sql.Date.valueOf(dueDate));
                    pst.executeUpdate();

                    // Update available copies
                    String updateQuery = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id = ?";
                    PreparedStatement updPst = conn.prepareStatement(updateQuery);
                    updPst.setInt(1, bookId);
                    updPst.executeUpdate();

                    System.out.println("Book issued successfully.");
                } else {
                    System.out.println("No copies available to issue.");
                }
            } else {
                System.out.println("Book ID not found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void returnBook() {
        try {
            System.out.print("Enter Issue ID to return: ");
            int issueId = sc.nextInt();

            // Get book ID from issue
            String fetchQuery = "SELECT book_id FROM issued_books WHERE issue_id = ?";
            PreparedStatement fetchPst = conn.prepareStatement(fetchQuery);
            fetchPst.setInt(1, issueId);
            ResultSet rs = fetchPst.executeQuery();

            if (rs.next()) {
                int bookId = rs.getInt("book_id");

                // Delete from issued_books
                String query = "DELETE FROM issued_books WHERE issue_id = ?";
                PreparedStatement pst = conn.prepareStatement(query);
                pst.setInt(1, issueId);
                pst.executeUpdate();

                // Increase available copies
                String updateQuery = "UPDATE books SET available_copies = available_copies + 1 WHERE book_id = ?";
                PreparedStatement updPst = conn.prepareStatement(updateQuery);
                updPst.setInt(1, bookId);
                updPst.executeUpdate();

                System.out.println("Book returned successfully.");
            } else {
                System.out.println("Invalid Issue ID.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void viewAllBooks() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books");
            System.out.println("--- All Books ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("book_id") +
                        ", Title: " + rs.getString("title") +
                        ", Author: " + rs.getString("author") +
                        ", Total: " + rs.getInt("total_copies") +
                        ", Available: " + rs.getInt("available_copies") +
                        ", Added: " + rs.getDate("added_date"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void viewAllUsers() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM users");
            System.out.println("--- All Users ---");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("user_id") +
                        ", Name: " + rs.getString("name") +
                        ", Email: " + rs.getString("email") +
                        ", Registered: " + rs.getDate("registered_date"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void viewIssuedBooks() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM issued_books");
            System.out.println("--- Issued Books ---");
            while (rs.next()) {
                System.out.println("Issue ID: " + rs.getInt("issue_id") +
                        ", User ID: " + rs.getInt("user_id") +
                        ", Book ID: " + rs.getInt("book_id") +
                        ", Issued: " + rs.getDate("issue_date") +
                        ", Due: " + rs.getDate("due_date"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void searchBook() {
        try {
            System.out.print("Enter title keyword: ");
            String keyword = sc.nextLine();

            String query = "SELECT * FROM books WHERE title LIKE ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, "%" + keyword + "%");

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                System.out.println("Book ID: " + rs.getInt("book_id") + ", Title: " + rs.getString("title"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void deleteBook() {
        try {
            System.out.print("Enter Book ID to delete: ");
            int bookId = sc.nextInt();

            String query = "DELETE FROM books WHERE book_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, bookId);
            pst.executeUpdate();

            System.out.println("Book deleted successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

