import java.io.*;
import java.time.*;
import java.util.*;

class BookIssue {
    String studentId;
    String studentName;
    String bookName;
    LocalDate issueDate;

    BookIssue(String id, String name, String book, String date) {
        this.studentId = id;
        this.studentName = name;
        this.bookName = book;
        this.issueDate = LocalDate.parse(date);
    }
}

class BookReturn {
    String studentId;
    String studentName;
    String bookName;
    LocalDate returnDate;

    BookReturn(String id, String name, String book, String date) {
        this.studentId = id;
        this.studentName = name;
        this.bookName = book;
        this.returnDate = LocalDate.parse(date);
    }
}

public class LibraryFineSystem {

    static final int ALLOWED_DAYS = 14;
    static final int FINE_PER_DAY = 2;

    public static void main(String[] args) {
        String issuedFile = "issued_books.csv";
        String returnedFile = "returned_books.csv";

        List<BookIssue> issuedList = readIssuedData(issuedFile);
        List<BookReturn> returnedList = readReturnedData(returnedFile);

        Scanner sc = new Scanner(System.in);
        System.out.println("========= LIBRARY FINE SYSTEM =========");
        System.out.println("1. Check Fine by Student ID");
        System.out.println("2. Show All Transactions");
        System.out.print("Enter your choice: ");
        int choice = sc.nextInt();
        sc.nextLine(); // consume newline

        if (choice == 1) {
            System.out.print("Enter Student ID: ");
            String id = sc.nextLine().trim();
            System.out.print("Enter Student Name: ");
            String name = sc.nextLine().trim();
            showStudentFine(id, name, issuedList, returnedList);
        } else if (choice == 2) {
            showAllTransactions(issuedList, returnedList);
        } else {
            System.out.println("Invalid choice!");
        }
        sc.close();
    }

    static void showStudentFine(String id, String name, List<BookIssue> issuedList, List<BookReturn> returnedList) {
        Optional<BookIssue> issued = issuedList.stream()
                .filter(i -> i.studentId.equals(id) && i.studentName.equalsIgnoreCase(name))
                .findFirst();

        Optional<BookReturn> returned = returnedList.stream()
                .filter(r -> r.studentId.equals(id) && r.studentName.equalsIgnoreCase(name))
                .findFirst();

        if (issued.isPresent() && returned.isPresent()) {
            BookIssue i = issued.get();
            BookReturn r = returned.get();
            long fine = calculateFine(i.issueDate, r.returnDate);
            System.out.println("\n===== STUDENT TRANSACTION =====");
            System.out.println("Student ID   : " + i.studentId);
            System.out.println("Student Name : " + i.studentName);
            System.out.println("Book Name    : " + i.bookName);
            System.out.println("Issued Date  : " + i.issueDate);
            System.out.println("Returned Date: " + r.returnDate);
            System.out.println("Fine Amount  : ₹" + fine);
        } else {
            System.out.println("❌ No matching record found for given student ID and name!");
        }
    }

    static void showAllTransactions(List<BookIssue> issuedList, List<BookReturn> returnedList) {
        System.out.println("\n===== ALL TRANSACTIONS =====");
        System.out.printf("%-6s %-12s %-25s %-12s %-12s %-5s%n",
                "ID", "Name", "Book", "Issued", "Returned", "Fine");
        System.out.println("---------------------------------------------------------------");

        for (BookIssue issue : issuedList) {
            for (BookReturn ret : returnedList) {
                if (issue.studentId.equals(ret.studentId) || issue.bookName.equals(ret.bookName)) {
                    long fine = calculateFine(issue.issueDate, ret.returnDate);
                    System.out.printf("%-6s %-12s %-25s %-12s %-12s ₹%-5d%n",
                            issue.studentId, issue.studentName, issue.bookName,
                            issue.issueDate, ret.returnDate, fine);
                }
            }
        }
    }

    static long calculateFine(LocalDate issue, LocalDate ret) {
        long days = Duration.between(issue.atStartOfDay(), ret.atStartOfDay()).toDays();
        long late = Math.max(0, days - ALLOWED_DAYS);
        return late * FINE_PER_DAY;
    }

    static List<BookIssue> readIssuedData(String filename) {
        List<BookIssue> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                line = line.replace("\r", "");

                String[] d = line.split(",");
                if (d.length >= 4) list.add(new BookIssue(d[0].trim(), d[1].trim(), d[2].trim(), d[3].trim()));
            }
        } catch (IOException e) {
            System.out.println("⚠️ Error reading " + filename + ": " + e.getMessage());
        }
        return list;
    }

    static List<BookReturn> readReturnedData(String filename) {
        List<BookReturn> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 4) list.add(new BookReturn(d[0].trim(), d[1].trim(), d[2].trim(), d[3].trim()));
            }
        } catch (IOException e) {
            System.out.println("⚠️ Error reading " + filename + ": " + e.getMessage());
        }
        return list;
    }
}
