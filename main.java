import java.io.*;
import java.util.*;
import java.time.LocalDateTime;

/**
 * Smart Task Manager (Single File Version)
 * Features:
 * - Add Task
 * - View Tasks
 * - Complete Task
 * - Delete Task
 * - File Persistence (auto-save/load)
 */

public class TaskManagerApp {

    // ===================== MODEL =====================
    static class Task implements Serializable {
        String id;
        String title;
        boolean completed;
        LocalDateTime createdAt;

        Task(String title) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.completed = false;
            this.createdAt = LocalDateTime.now();
        }

        public void markDone() {
            this.completed = true;
        }

        @Override
        public String toString() {
            return (completed ? "[✓] " : "[ ] ") + title + " | ID: " + id;
        }
    }

    // ===================== STORAGE =====================
    static class Storage {
        private static final String FILE_NAME = "tasks.dat";

        static void save(List<Task> tasks) {
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new FileOutputStream(FILE_NAME))) {
                out.writeObject(tasks);
            } catch (IOException e) {
                System.out.println("Save error: " + e.getMessage());
            }
        }

        static List<Task> load() {
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(FILE_NAME))) {
                return (List<Task>) in.readObject();
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }
    }

    // ===================== SERVICE =====================
    static class TaskService {
        List<Task> tasks;

        TaskService() {
            tasks = Storage.load();
        }

        void addTask(String title) {
            tasks.add(new Task(title));
            Storage.save(tasks);
        }

        List<Task> getTasks() {
            return tasks;
        }

        boolean completeTask(String id) {
            for (Task t : tasks) {
                if (t.id.equals(id)) {
                    t.markDone();
                    Storage.save(tasks);
                    return true;
                }
            }
            return false;
        }

        boolean deleteTask(String id) {
            boolean removed = tasks.removeIf(t -> t.id.equals(id));
            if (removed) Storage.save(tasks);
            return removed;
        }
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {

        TaskService service = new TaskService();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== TASK MANAGER =====");
            System.out.println("1. Add Task");
            System.out.println("2. View Tasks");
            System.out.println("3. Complete Task");
            System.out.println("4. Delete Task");
            System.out.println("5. Exit");

            System.out.print("Choose: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1 -> {
                    System.out.print("Enter task: ");
                    String title = sc.nextLine();
                    service.addTask(title);
                    System.out.println("Task added.");
                }

                case 2 -> {
                    System.out.println("\n--- TASK LIST ---");
                    for (Task t : service.getTasks()) {
                        System.out.println(t);
                    }
                }

                case 3 -> {
                    System.out.print("Enter task ID: ");
                    String id = sc.nextLine();
                    System.out.println(
                            service.completeTask(id)
                                    ? "Marked completed."
                                    : "Task not found."
                    );
                }

                case 4 -> {
                    System.out.print("Enter task ID: ");
                    String id = sc.nextLine();
                    System.out.println(
                            service.deleteTask(id)
                                    ? "Deleted."
                                    : "Not found."
                    );
                }

                case 5 -> {
                    System.out.println("Exiting...");
                    return;
                }

                default -> System.out.println("Invalid option.");
            }
        }
    }
}