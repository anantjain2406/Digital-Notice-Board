import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Enumerations restrict values to valid choices.
enum Department { CSE, ECE, ME, CIVIL, MANAGEMENT, ALL }
enum Priority { HIGH, MEDIUM, LOW }
enum NoticeStatus { UPCOMING, ACTIVE, EXPIRED }

// Model: stores the state and behaviour of one notice.
class Notice {
    private final int noticeId;
    private String title;
    private String description;
    private Department department;
    private Priority priority;
    private LocalDate publishDate;
    private LocalDate expiryDate;

    public Notice(int noticeId, String title, String description,
                  Department department, Priority priority,
                  LocalDate publishDate, LocalDate expiryDate) {
        if (publishDate.isAfter(expiryDate)) {
            throw new IllegalArgumentException("Invalid date range.");
        }
        this.noticeId = noticeId;
        setTitle(title);
        setDescription(description);
        setDepartment(department);
        setPriority(priority);
        this.publishDate = publishDate;
        this.expiryDate = expiryDate;
    }

    public int getNoticeId() { return noticeId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Department getDepartment() { return department; }
    public Priority getPriority() { return priority; }
    public LocalDate getPublishDate() { return publishDate; }
    public LocalDate getExpiryDate() { return expiryDate; }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }
        this.description = description.trim();
    }

    public void setDepartment(Department department) {
        if (department == null) throw new IllegalArgumentException("Invalid department.");
        this.department = department;
    }

    public void setPriority(Priority priority) {
        if (priority == null) throw new IllegalArgumentException("Invalid priority.");
        this.priority = priority;
    }

    public void setPublishDate(LocalDate date) {
        if (date.isAfter(expiryDate)) {
            throw new IllegalArgumentException("Publish date cannot be after expiry date.");
        }
        publishDate = date;
    }

    public void setExpiryDate(LocalDate date) {
        if (date.isBefore(publishDate)) {
            throw new IllegalArgumentException("Expiry date cannot be before publish date.");
        }
        expiryDate = date;
    }

    public NoticeStatus getStatus() {
        LocalDate today = LocalDate.now();
        if (today.isBefore(publishDate)) return NoticeStatus.UPCOMING;
        if (today.isAfter(expiryDate)) return NoticeStatus.EXPIRED;
        return NoticeStatus.ACTIVE;
    }

    public void displayNotice() {
        System.out.println("\n--------------------------------");
        System.out.println("Notice ID: " + noticeId);
        System.out.println("Title: " + title);
        System.out.println("Description: " + description);
        System.out.println("Department: " + department);
        System.out.println("Priority: " + priority);
        System.out.println("Publish Date: " + publishDate);
        System.out.println("Expiry Date: " + expiryDate);
        System.out.println("Status: " + getStatus());
        System.out.println("--------------------------------");
    }
}

// Storage: uses arrays rather than ArrayList or other collections.
class NoticeStore {
    private Notice[] notices = new Notice[5];
    private int size = 0;
    private int nextId = 1;

    public Notice add(String title, String description, Department department,
                      Priority priority, LocalDate publish, LocalDate expiry) {
        Notice notice = new Notice(nextId, title, description, department,
                                   priority, publish, expiry);
        if (size == notices.length) grow();
        notices[size] = notice;
        size++;
        nextId++;
        return notice;
    }

    private void grow() {
        Notice[] larger = new Notice[notices.length * 2];
        for (int i = 0; i < size; i++) larger[i] = notices[i];
        notices = larger;
    }

    public int size() { return size; }
    public Notice get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        return notices[index];
    }

    public Notice findById(int id) {
        for (int i = 0; i < size; i++) {
            if (notices[i].getNoticeId() == id) return notices[i];
        }
        return null;
    }

    public boolean deleteById(int id) {
        for (int i = 0; i < size; i++) {
            if (notices[i].getNoticeId() == id) {
                for (int j = i; j < size - 1; j++) {
                    notices[j] = notices[j + 1];
                }
                size--;
                notices[size] = null;
                return true;
            }
        }
        return false;
    }
}

// Input helper: keeps repeated validation in one place.
class ConsoleInput {
    private final Scanner sc = new Scanner(System.in);

    public String readText(String prompt) {
        while (true) {
            System.out.println(prompt);
            String value = sc.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Input cannot be empty. Try again.");
        }
    }

    public int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) return value;
            System.out.println("Enter a number between " + min + " and " + max + ".");
        }
    }

    public Department readDepartment() {
        while (true) {
            try {
                return Department.valueOf(readText(
                    "Department (CSE, ECE, ME, CIVIL, MANAGEMENT, ALL):").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid department. Try again.");
            }
        }
    }

    public Priority readPriority() {
        while (true) {
            try {
                return Priority.valueOf(readText("Priority (HIGH, MEDIUM, LOW):").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid priority. Try again.");
            }
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt + " (YYYY-MM-DD):"));
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Try again using YYYY-MM-DD.");
            }
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String answer = readText(prompt + " (Y/N):");
            if (answer.equalsIgnoreCase("Y")) return true;
            if (answer.equalsIgnoreCase("N")) return false;
            System.out.println("Enter Y or N.");
        }
    }

    public void close() { sc.close(); }
}

// Contract for the application operations.
interface NoticeOperations {
    void createNotice();
    void viewAllNotices();
    void editNotice();
    void searchNotice();
    void filterByDepartment();
    void filterByPriority();
    void deleteNotice();
    void filterByStatus();
}

// Application: coordinates the model, storage and console input.
public class DigitalNoticeBoard implements NoticeOperations {
    private final ConsoleInput input = new ConsoleInput();
    private final NoticeStore store = new NoticeStore();

    @Override
    public void createNotice() {
        String title = input.readText("Enter Notice Title:");
        String description = input.readText("Enter Description:");
        Department department = input.readDepartment();
        Priority priority = input.readPriority();
        LocalDate publish = input.readDate("Enter Publish Date");
        LocalDate expiry;
        do {
            expiry = input.readDate("Enter Expiry Date");
            if (expiry.isBefore(publish)) {
                System.out.println("Expiry date cannot be before publish date.");
            }
        } while (expiry.isBefore(publish));

        Notice notice = store.add(title, description, department, priority, publish, expiry);
        System.out.println("Notice created successfully! ID: " + notice.getNoticeId());
    }

    private boolean hasNotices() {
        if (store.size() == 0) {
            System.out.println("No notices available.");
            return false;
        }
        return true;
    }

    @Override
    public void viewAllNotices() {
        if (!hasNotices()) return;
        for (int i = 0; i < store.size(); i++) store.get(i).displayNotice();
    }

    private Notice selectNotice() {
        int id = input.readInt("Enter Notice ID:", 1, Integer.MAX_VALUE);
        Notice notice = store.findById(id);
        if (notice == null) System.out.println("No notice found with ID: " + id);
        return notice;
    }

    @Override
    public void editNotice() {
        if (!hasNotices()) return;
        Notice notice = selectNotice();
        if (notice == null) return;
        while (true) {
            System.out.println("\n1. Title\n2. Description\n3. Department\n4. Priority"
                + "\n5. Publish Date\n6. Expiry Date\n0. Back");
            int choice = input.readInt("Choose field to edit:", 0, 6);
            try {
                switch (choice) {
                    case 1: notice.setTitle(input.readText("New title:")); break;
                    case 2: notice.setDescription(input.readText("New description:")); break;
                    case 3: notice.setDepartment(input.readDepartment()); break;
                    case 4: notice.setPriority(input.readPriority()); break;
                    case 5: notice.setPublishDate(input.readDate("New publish date")); break;
                    case 6: notice.setExpiryDate(input.readDate("New expiry date")); break;
                    case 0: return;
                }
                System.out.println("Notice updated successfully!");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    @Override
    public void searchNotice() {
        if (!hasNotices()) return;
        int choice = input.readInt("1. Search by ID\n2. Search by keyword\n0. Back", 0, 2);
        if (choice == 0) return;
        if (choice == 1) {
            Notice notice = selectNotice();
            if (notice != null) notice.displayNotice();
        } else {
            String keyword = input.readText("Enter keyword:").toLowerCase();
            boolean found = false;
            for (int i = 0; i < store.size(); i++) {
                Notice notice = store.get(i);
                if (notice.getTitle().toLowerCase().contains(keyword) ||
                    notice.getDescription().toLowerCase().contains(keyword)) {
                    notice.displayNotice();
                    found = true;
                }
            }
            if (!found) System.out.println("No matching notices.");
        }
    }

    @Override
    public void filterByDepartment() {
        if (!hasNotices()) return;
        Department department = input.readDepartment();
        boolean found = false;
        for (int i = 0; i < store.size(); i++) {
            Notice notice = store.get(i);
            // ALL as a filter means every department; ALL notices are campus-wide.
            if (department == Department.ALL || notice.getDepartment() == department ||
                notice.getDepartment() == Department.ALL) {
                notice.displayNotice();
                found = true;
            }
        }
        if (!found) System.out.println("No notices for this department.");
    }

    @Override
    public void filterByPriority() {
        if (!hasNotices()) return;
        Priority priority = input.readPriority();
        boolean found = false;
        for (int i = 0; i < store.size(); i++) {
            Notice notice = store.get(i);
            if (notice.getPriority() == priority) {
                notice.displayNotice();
                found = true;
            }
        }
        if (!found) System.out.println("No notices for this priority.");
    }

    @Override
    public void filterByStatus() {
        if (!hasNotices()) return;
        NoticeStatus status;
        while (true) {
            try {
                status = NoticeStatus.valueOf(input.readText(
                    "Status (UPCOMING, ACTIVE, EXPIRED):").toUpperCase());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status. Try again.");
            }
        }
        boolean found = false;
        for (int i = 0; i < store.size(); i++) {
            Notice notice = store.get(i);
            if (notice.getStatus() == status) {
                notice.displayNotice();
                found = true;
            }
        }
        if (!found) System.out.println("No notices with this status.");
    }

    @Override
    public void deleteNotice() {
        if (!hasNotices()) return;
        Notice notice = selectNotice();
        if (notice == null) return;
        notice.displayNotice();
        if (input.confirm("Delete this notice?")) {
            store.deleteById(notice.getNoticeId());
            System.out.println("Notice deleted successfully.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void displayMenu() {
        System.out.println("\n========== DIGITAL NOTICE BOARD ==========");
        System.out.println("1. Create Notice\n2. View All Notices\n3. Edit Notice");
        System.out.println("4. Search Notice\n5. Filter by Department\n6. Filter by Priority");
        System.out.println("7. Delete Notice\n8. Filter by Status\n0. Exit");
    }

    public void startApplication() {
        while (true) {
            displayMenu();
            int choice = input.readInt("Enter your choice:", 0, 8);
            switch (choice) {
                case 1: createNotice(); break;
                case 2: viewAllNotices(); break;
                case 3: editNotice(); break;
                case 4: searchNotice(); break;
                case 5: filterByDepartment(); break;
                case 6: filterByPriority(); break;
                case 7: deleteNotice(); break;
                case 8: filterByStatus(); break;
                case 0:
                    System.out.println("Exiting Digital Notice Board...");
                    input.close();
                    return;
            }
        }
    }

    public static void main(String[] args) {
        DigitalNoticeBoard application = new DigitalNoticeBoard();
        application.startApplication();
    }
}
