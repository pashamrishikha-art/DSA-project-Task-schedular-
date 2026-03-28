package project;

import java.util.Scanner;
import java.io.*;

import java.io.*;
class Task {
    int id;
    String name;
    int priority;
    int completePercent;
    String assignedTo;
    String deadline;
    Task next;

    Task(int id, String name, int priority,
         int completePercent, String assignedTo, String deadline) {
        this.id = id;
        this.name = name;
        this.priority = priority;
        this.completePercent = completePercent;
        this.assignedTo = assignedTo;
        this.deadline = deadline;
        this.next = null;
    }
}

class TaskStack {
    Task[] stack;
    int top;
    int size;

    TaskStack(int size) {
        this.size = size;
        stack = new Task[size];
        top = -1;
    }

    void push(Task t) {
        if (top == size - 1) {
            System.out.println("Stack is Overflow");
            return;
        }
        stack[++top] = t;
    }

    Task pop() {
        if (top == -1) {
            System.out.println("Nothing to Undo");
            return null;
        }
        return stack[top--];
    }
}

class TaskQueue {
    Task front, rear;

    void enqueue(Task t) {
        Task newNode = new Task(t.id, t.name, t.priority,
                t.completePercent, t.assignedTo, t.deadline);

        if (rear == null) {
            front = rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
    }

    Task dequeue() {
        if (front == null) {
            System.out.println("Queue Empty");
            return null;
        }

        Task cnode = front;
        front = front.next;

        if (front == null)
            rear = null;
        return cnode;
    }
}

class TaskManager {

    Task head = null;
    TaskStack stack = new TaskStack(100);
    TaskStack redoStack = new TaskStack(100);
    TaskQueue queue = new TaskQueue();

    String fileName = "tasks.txt";
    void loadTasksFromFile() {
        try {
            File file = new File(fileName);
            if (!file.exists()) return;

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                int id = Integer.parseInt(data[0]);
                String name = data[1];
                int priority = Integer.parseInt(data[2]);
                int percent = Integer.parseInt(data[3]);
                String assigned = data[4];
                String deadline = data[5];

                addSavedTask(id, name, priority, percent, assigned, deadline);
            }

            br.close();
        } catch (Exception e) {
            System.out.println("Error loading file");
        }
    }

    void saveTaskToFile(int id, String name, int priority,
                        int percent, String assigned, String deadline) {
        try {
            FileWriter fw = new FileWriter(fileName, true);
            fw.write(id + "," + name + "," + priority + ","
                    + percent + "," + assigned + "," + deadline + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Error saving file");
        }
    }

    int countNodes() {
        int count = 0;
        Task cnode = head;
        while (cnode != null) {
            count++;
            cnode = cnode.next;
        }
        return count;
    }

    void addSavedTask(int id, String name, int priority,
                      int percent, String assigned, String deadline) {

        Task newTask = new Task(id, name, priority,
                percent, assigned, deadline);

        if (head == null) {
            head = newTask;
        } else {
            Task cnode = head;
            while (cnode.next != null)
                cnode = cnode.next;
            cnode.next = newTask;
        }

        queue.enqueue(newTask);
        stack.push(newTask);
    }

    void addTask(int id, String name, int priority,
                 int percent, String assigned, String deadline) {

        addSavedTask(id, name, priority, percent, assigned, deadline);

        saveTaskToFile(id, name, priority, percent, assigned, deadline);
        
        redoStack.top = -1;
        
        System.out.println("Task Added Successfully!");
    }

    void displayTasks() {
        if (head == null) {
            System.out.println("No Tasks Available");
            return;
        }

        System.out.println("\n================ TASK LIST ===================================================");
        System.out.printf("%-8s %-20s %-10s %-12s %-15s %-12s\n",
                "TaskID", "TaskName", "Priority",
                "Complete%", "AssignedTo", "Deadline");
        System.out.println("--------------------------------------------------------------------------------");

        Task cnode = head;

        while (cnode != null) {
            System.out.printf("%-8d %-20s %-10d %-12d %-15s %-12s\n",
                    cnode.id,
                    cnode.name,
                    cnode.priority,
                    cnode.completePercent,
                    cnode.assignedTo,
                    cnode.deadline);

            cnode = cnode.next;
        }

        System.out.println("==============================================================================\n");
    }

    void searchById(int searchId) {

        Task cnode = head;

        while (cnode != null) {

            if (cnode.id == searchId) {

                System.out.println("Task Found!");
                System.out.println("----------------------");
                System.out.println("ID: " + cnode.id);
                System.out.println("Name: " + cnode.name);
                System.out.println("Priority: " + cnode.priority);
                System.out.println("Completion: " + cnode.completePercent + "%");
                System.out.println("Assigned To: " + cnode.assignedTo);
                System.out.println("Deadline: " + cnode.deadline);
                return;
            }

            cnode = cnode.next;
        }

        System.out.println("Task Not Found!");
    }

    void sortByPriority() {

        if (head == null)
            return;

        for (int round = 1; round <= countNodes(); round++) {

            Task cnode = head;

            while (cnode.next != null) {

                if (cnode.priority > cnode.next.priority) {

                    int temp_id = cnode.id;
                    String temp_name = cnode.name;
                    int temp_priority = cnode.priority;
                    int temp_percent = cnode.completePercent;
                    String temp_assigned = cnode.assignedTo;
                    String temp_deadline = cnode.deadline;

                    cnode.id = cnode.next.id;
                    cnode.name = cnode.next.name;
                    cnode.priority = cnode.next.priority;
                    cnode.completePercent = cnode.next.completePercent;
                    cnode.assignedTo = cnode.next.assignedTo;
                    cnode.deadline = cnode.next.deadline;

                    cnode.next.id = temp_id;
                    cnode.next.name = temp_name;
                    cnode.next.priority = temp_priority;
                    cnode.next.completePercent = temp_percent;
                    cnode.next.assignedTo = temp_assigned;
                    cnode.next.deadline = temp_deadline;
                }

                cnode = cnode.next;
            }
        }

        System.out.println("Tasks Sorted by Priority!");
    }

    void sortByDeadline() {

        if (head == null || head.next == null)
            return;

        Task N1 = null;
        Task cnode = head;

        while (cnode != null) {

            Task next = cnode.next;

            if (N1 == null ||
                cnode.deadline.compareTo(N1.deadline) < 0) {

                cnode.next = N1;
                N1 = cnode;

            } else {

                Task key = N1;

                while (key.next != null &&
                       cnode.deadline.compareTo(key.next.deadline) > 0) {

                    key = key.next;
                }

                cnode.next = key.next;
                key.next = cnode;
            }

            cnode = next;
        }

        head = N1;

        System.out.println("Tasks Sorted by Deadline!");
    }

    void undoTask() {
        Task removed = stack.pop();

        if (removed == null)
            return;
        if (head == removed) {
            head = head.next;
        } else {
            Task cnode = head;
            while (cnode != null && cnode.next != removed)
                cnode = cnode.next;

            if (cnode != null)
                cnode.next = removed.next;
        }
        redoStack.push(removed);

        System.out.println("Last Task Undone!");
    }
    void redoTask() {

        Task task = redoStack.pop();

        if (task == null) {
            System.out.println("Nothing to Redo");
            return;
        }
        if (head == null) {
            head = task;
            task.next = null;
        } else {
            Task cnode = head;
            while (cnode.next != null)
                cnode = cnode.next;

            cnode.next = task;
            task.next = null;
        }

        stack.push(task);

        System.out.println("Task Redone Successfully!");
    }
    void processTask() {
        Task t = queue.dequeue();
        if (t != null) {
            System.out.println("Processing Task: " + t.name);
        }
    }

    void searchByCompletion(int percent) {

        Task cnode = head;
        boolean found = false;

        while (cnode != null) {

            if (cnode.completePercent == percent) {

                System.out.println("Task Found!");
                System.out.println("----------------------");
                System.out.println("ID: " + cnode.id);
                System.out.println("Name: " + cnode.name);
                System.out.println("Priority: " + cnode.priority);
                System.out.println("Completion: " + cnode.completePercent + "%");
                System.out.println("Assigned To: " + cnode.assignedTo);
                System.out.println("Deadline: " + cnode.deadline);

                found = true;
            }

            cnode = cnode.next;
        }

        if (!found) {
            System.out.println("No Task Found with " + percent + "% completion.");
        }
    }
}


public class Example_To_Do_List {

    public static void main(String[] args) {

    	 Scanner sc = new Scanner(System.in);
         TaskManager obs = new TaskManager();
         obs.loadTasksFromFile();
         obs.displayTasks();

         int choice;
         String opt;

         do {
             System.out.println("\n1. Add Task");
             System.out.println("2. Display Tasks");
             System.out.println("3. Sort by Priority");
             System.out.println("4. Undo Last Task");
             System.out.println("5. Redo Task");
             System.out.println("6. Search Task by ID");
             System.out.println("7. Search Task by complete Percent");
             System.out.println("8. Sort by deadline");
             System.out.println("9. Process Task (FIFO)");
             System.out.print("Enter choice: ");
             choice = sc.nextInt();
             sc.nextLine();

             switch (choice) {

                 case 1:
                     System.out.print("Enter ID: ");
                     int id = sc.nextInt();
                     sc.nextLine();

                     System.out.print("Enter Name: ");
                     String name = sc.nextLine();

                     System.out.print("Enter Priority: ");
                     int priority = sc.nextInt();

                     System.out.print("Enter Completion %: ");
                     int percent = sc.nextInt();
                     sc.nextLine();

                     System.out.print("Assigned To: ");
                     String assigned = sc.nextLine();

                     System.out.print("Deadline(yyyy-mm-dd): ");
                     String deadline = sc.nextLine();

                     obs.addTask(id, name, priority,
                             percent, assigned, deadline);
                     break;

                 case 2:
                     obs.displayTasks();
                     break;

                 case 3:
                     obs.sortByPriority();
                     break;

                 case 4:
                     obs.undoTask();
                     break;

                 case 9:
                     obs.processTask();
                     break;

                 case 6:
                     System.out.print("Enter ID to search: ");
                     int searchId = sc.nextInt();
                     obs.searchById(searchId);
                     break;

                 case 7:
                     System.out.print("Enter Completion % to search: ");
                     int p = sc.nextInt();
                     obs.searchByCompletion(p);
                     break;

                 case 8:
                     obs.sortByDeadline();
                     break;
                 case 5:
                     obs.redoTask();
                     break;
             }

             System.out.println("Enter (y/Y) to continue");
             opt = sc.next();

         } while (opt.equalsIgnoreCase("y"));
     }
}
