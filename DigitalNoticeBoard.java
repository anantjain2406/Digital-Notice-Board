import java.util.*;
import java.time.LocalDate;

// ENUMS

enum Department {
    CSE, ECE, ME, CIVIL, MANAGEMENT, ALL
}

enum Priority {
    HIGH, MEDIUM, LOW
}

enum NoticeStatus {
    UPCOMING, ACTIVE, EXPIRED
}


// NOTICE CLASS

class Notice {

    private int noticeId;
    private String title;
    private String description;
    private Department department;
    private Priority priority;
    private LocalDate publishDate;
    private LocalDate expiryDate;

    // Constructor
    public Notice(int noticeId, String title, String description,
                  Department department, Priority priority,
                  LocalDate publishDate, LocalDate expiryDate) {

        this.noticeId = noticeId;
        this.title = title;
        this.description = description;
        this.department = department;
        this.priority = priority;
        this.publishDate = publishDate;
        this.expiryDate = expiryDate;
    }

    // Getters

    public int getNoticeId() {
        return noticeId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Department getDepartment() {
        return department;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getPublishDate() {
        return publishDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    // Setters

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setPublishDate(LocalDate publishDate) {
        this.publishDate = publishDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    // Check notice status

    public NoticeStatus getStatus() {

        LocalDate today = LocalDate.now();

        if (today.isBefore(publishDate)) {
            return NoticeStatus.UPCOMING;
        }

        if (today.isAfter(expiryDate)) {
            return NoticeStatus.EXPIRED;
        }

        return NoticeStatus.ACTIVE;
    }

    // Display notice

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


// INTERFACE

interface NoticeOperations {

    void createNotice();

    void viewAllNotices();

    void editNotice();

    void searchNotice();

    void filterByDepartment();

    void filterByPriority();
}


// MAIN APPLICATION CLASS

public class DigitalNoticeBoard implements NoticeOperations {

    Scanner sc = new Scanner(System.in);

    // Collection to store notices
    ArrayList<Notice> notices = new ArrayList<>();

    int nextId = 1;


    // CREATE NOTICE

    @Override
    public void createNotice() {

        System.out.println("\nEnter Notice Title:");
        String title = sc.nextLine();

        System.out.println("Enter Description:");
        String description = sc.nextLine();

        Department department = readDepartment();

        Priority priority = readPriority();

        LocalDate publishDate = readDate("Enter Publish Date (YYYY-MM-DD):");

        LocalDate expiryDate = readDate("Enter Expiry Date (YYYY-MM-DD):");

        if (expiryDate.isBefore(publishDate)) {
            System.out.println("Expiry date cannot be before publish date.");
            return;
        }

        Notice notice = new Notice(
                nextId,
                title,
                description,
                department,
                priority,
                publishDate,
                expiryDate
        );

        notices.add(notice);

        System.out.println("\nNotice Created Successfully!");
        System.out.println("Notice ID: " + nextId);

        nextId++;
    }


    // VIEW ALL NOTICES

    @Override
    public void viewAllNotices() {

        if (notices.isEmpty()) {
            System.out.println("\nNo notices available.");
            return;
        }

        for (Notice notice : notices) {
            notice.displayNotice();
        }
    }


    // EDIT NOTICE

    @Override
public void editNotice() {

    System.out.println("Enter Notice ID:");
    int id = Integer.parseInt(sc.nextLine());

    Notice found = findNotice(id);

    if (found == null) {
        System.out.println("Notice not found.");
        return;
    }

    while (true) {

        System.out.println("\n========== EDIT NOTICE ==========");
        System.out.println("1. Edit Title");
        System.out.println("2. Edit Description");
        System.out.println("3. Edit Department");
        System.out.println("4. Edit Priority");
        System.out.println("5. Edit Publish Date");
        System.out.println("6. Edit Expiry Date");
        System.out.println("0. Back");

        System.out.println("Enter your choice:");

        int choice;

        try {
            choice = Integer.parseInt(sc.nextLine());
        } 
        catch (NumberFormatException e) {
            System.out.println("Invalid choice.");
            continue;
        }

        switch (choice) {

            case 1:
                System.out.println("Enter New Title:");
                found.setTitle(sc.nextLine());
                System.out.println("Title Updated Successfully!");
                break;

            case 2:
                System.out.println("Enter New Description:");
                found.setDescription(sc.nextLine());
                System.out.println("Description Updated Successfully!");
                break;

            case 3:
                found.setDepartment(readDepartment());
                System.out.println("Department Updated Successfully!");
                break;

            case 4:
                found.setPriority(readPriority());
                System.out.println("Priority Updated Successfully!");
                break;

            case 5:
                LocalDate newPublishDate = readDate(
                    "Enter New Publish Date (YYYY-MM-DD):"
                );

                if (newPublishDate.isAfter(found.getExpiryDate())) {
                    System.out.println("Publish date cannot be after expiry date.");
                } else {
                    found.setPublishDate(newPublishDate);
                    System.out.println("Publish Date Updated Successfully!");
                }
                break;

            case 6:
                LocalDate newExpiryDate = readDate(
                    "Enter New Expiry Date (YYYY-MM-DD):"
                );

                if (newExpiryDate.isBefore(found.getPublishDate())) {
                    System.out.println("Expiry date cannot be before publish date.");
                } else {
                    found.setExpiryDate(newExpiryDate);
                    System.out.println("Expiry Date Updated Successfully!");
                }
                break;

            case 0:
                return;

            default:
                System.out.println("Invalid choice.");
        }
    }
}

    // SEARCH NOTICE USING KEYWORD

    @Override
public void searchNotice() {

    System.out.println("\nEnter Notice ID to search:");

    int id;

    try {
        id = Integer.parseInt(sc.nextLine());
    }
    catch (NumberFormatException e) {
        System.out.println("Invalid Notice ID.");
        return;
    }

    Notice found = findNotice(id);

    if (found != null) {
        System.out.println("\nNotice Found!");
        found.displayNotice();
    }
    else {
        System.out.println("\nNo notice found with ID: " + id);
    }
}


    // FILTER BY DEPARTMENT

    @Override
    public void filterByDepartment() {

        Department department = readDepartment();

        boolean found = false;

        for (Notice notice : notices) {

            if (notice.getDepartment() == department ||
                notice.getDepartment() == Department.ALL) {

                notice.displayNotice();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No notices found for this department.");
        }
    }


    // FILTER BY PRIORITY

    @Override
    public void filterByPriority() {

        Priority priority = readPriority();

        boolean found = false;

        for (Notice notice : notices) {

            if (notice.getPriority() == priority) {

                notice.displayNotice();
                found = true;
            }
        }

        if (!found) {
            System.out.println("No notices found for this priority.");
        }
    }


    // FIND NOTICE USING ID

    private Notice findNotice(int id) {

        for (Notice notice : notices) {

            if (notice.getNoticeId() == id) {
                return notice;
            }
        }

        return null;
    }


    // READ DEPARTMENT

    private Department readDepartment() {

        while (true) {

            try {
                System.out.println("\nSelect Department:");
                System.out.println("CSE, ECE, ME, CIVIL, MANAGEMENT, ALL");

                return Department.valueOf(sc.nextLine().toUpperCase());

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid Department. Try again.");
            }
        }
    }


    // READ PRIORITY

    private Priority readPriority() {

        while (true) {

            try {
                System.out.println("\nSelect Priority:");
                System.out.println("HIGH, MEDIUM, LOW");

                return Priority.valueOf(sc.nextLine().toUpperCase());

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid Priority. Try again.");
            }
        }
    }


    // READ DATE

    private LocalDate readDate(String message) {

        while (true) {

            try {
                System.out.println(message);

                return LocalDate.parse(sc.nextLine());

            } catch (Exception e) {

                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }


    // MAIN MENU

    public void startApplication() {

        while (true) {

            System.out.println("\n========== DIGITAL NOTICE BOARD ==========");

            System.out.println("1. Create Notice");
            System.out.println("2. View All Notices");
            System.out.println("3. Edit Notice");
            System.out.println("4. Search Notice");
            System.out.println("5. Filter by Department");
            System.out.println("6. Filter by Priority");
            System.out.println("0. Exit");

            System.out.println("\nEnter your choice:");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {

                case 1:
                    createNotice();
                    break;

                case 2:
                    viewAllNotices();
                    break;

                case 3:
                    editNotice();
                    break;

                case 4:
                    searchNotice();
                    break;

                case 5:
                    filterByDepartment();
                    break;

                case 6:
                    filterByPriority();
                    break;

                case 0:
                    System.out.println("Exiting Digital Notice Board...");
                    return;

                default:
                    System.out.println("Invalid choice.");
            }
        }
    }


    // MAIN METHOD

    public static void main(String[] args) {

        DigitalNoticeBoard application = new DigitalNoticeBoard();

        application.startApplication();
    }
}
