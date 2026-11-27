import java.util.Scanner;

public class codebase {
    static class Patient {
        int id, age, priority;
        String name, problem;
        boolean treated;
        Patient next;

        Patient(int id, String name, int age, String problem, int priority) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.problem = problem;
            this.priority = priority;
        }

        String priorityName() {
            if (priority == 1) return "Critical";
            if (priority == 2) return "Urgent";
            return "Normal";
        }

        public String toString() {
            return "[" + id + "] " + name + " | Age: " + age + " | " + problem
                + " | " + priorityName() + " | " + (treated ? "Treated" : "Waiting");
        }
    }

    static class PatientList {
        Patient head, tail;
        int size;

        void addLast(Patient p) {
            if (head == null) head = p;
            else tail.next = p;
            tail = p;
            size++;
        }

        void remove(int id) {
            Patient current = head;
            Patient previous = null;
            while (current != null) {
                if (current.id == id) {
                    if (previous == null) head = current.next;
                    else previous.next = current.next;
                    if (tail == current) tail = previous;
                    current.next = null;
                    size--;
                    return;
                }
                previous = current;
                current = current.next;
            }
        }

        void display() {
            if (head == null) System.out.println("No patients registered.");
            Patient current = head;
            while (current != null) {
                System.out.println(current);
                current = current.next;
            }
        }
    }

    static class HashEntry {
        Patient patient;
        HashEntry next;

        HashEntry(Patient patient) {
            this.patient = patient;
        }
    }

    static class PatientIndex {
        HashEntry[] buckets = new HashEntry[11];
        int size;

        Patient get(int id) {
            HashEntry current = buckets[id % buckets.length];
            while (current != null) {
                if (current.patient.id == id) return current.patient;
                current = current.next;
            }
            return null;
        }

        void put(Patient p) {
            if ((size + 1) * 4 > buckets.length * 3) grow();
            int position = p.id % buckets.length;
            HashEntry entry = new HashEntry(p);
            entry.next = buckets[position];
            buckets[position] = entry;
            size++;
        }

        void grow() {
            HashEntry[] old = buckets;
            buckets = new HashEntry[old.length * 2 + 1];
            for (int i = 0; i < old.length; i++) {
                HashEntry current = old[i];
                while (current != null) {
                    HashEntry following = current.next;
                    int position = current.patient.id % buckets.length;
                    current.next = buckets[position];
                    buckets[position] = current;
                    current = following;
                }
            }
        }

        void remove(int id) {
            int position = id % buckets.length;
            HashEntry current = buckets[position];
            HashEntry previous = null;
            while (current != null) {
                if (current.patient.id == id) {
                    if (previous == null) buckets[position] = current.next;
                    else previous.next = current.next;
                    size--;
                    return;
                }
                previous = current;
                current = current.next;
            }
        }
    }

    static class QueueNode {
        Patient patient;
        QueueNode next;

        QueueNode(Patient patient) {
            this.patient = patient;
        }
    }

    static class PatientQueue {
        QueueNode front;

        boolean before(Patient a, Patient b) {
            if (a.priority != b.priority) return a.priority < b.priority;
            return a.id < b.id;
        }

        void add(Patient p) {
            QueueNode node = new QueueNode(p);
            if (front == null || before(p, front.patient)) {
                node.next = front;
                front = node;
                return;
            }
            QueueNode current = front;
            while (current.next != null && !before(p, current.next.patient)) {
                current = current.next;
            }
            node.next = current.next;
            current.next = node;
        }

        Patient poll() {
            if (front == null) return null;
            Patient p = front.patient;
            front = front.next;
            return p;
        }

        void remove(int id) {
            QueueNode current = front;
            QueueNode previous = null;
            while (current != null) {
                if (current.patient.id == id) {
                    if (previous == null) front = current.next;
                    else previous.next = current.next;
                    return;
                }
                previous = current;
                current = current.next;
            }
        }

        void display() {
            if (front == null) System.out.println("No patients waiting.");
            QueueNode current = front;
            while (current != null) {
                System.out.println(current.patient);
                current = current.next;
            }
        }
    }

    static Scanner input = new Scanner(System.in);
    static PatientList patients = new PatientList();
    static PatientIndex index = new PatientIndex();
    static PatientQueue queue = new PatientQueue();
    static int nextId = 1;

    static int readInt(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) return -1;
            String line = input.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= minimum && value <= maximum) return value;
                System.out.println("Enter a value from " + minimum + " to " + maximum + ".");
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) return null;
            String text = input.nextLine().trim();
            if (!text.isEmpty()) return text;
            System.out.println("This field cannot be empty.");
        }
    }

    static void registerPatient() {
        String name = readText("Name: ");
        if (name == null) return;
        int age = readInt("Age (0-120): ", 0, 120);
        if (age == -1) return;
        String problem = readText("Problem: ");
        if (problem == null) return;
        int priority = readInt("Priority (1=Critical, 2=Urgent, 3=Normal): ", 1, 3);
        if (priority == -1) return;
        Patient p = new Patient(nextId++, name, age, problem, priority);
        patients.addLast(p);
        index.put(p);
        queue.add(p);
        System.out.println("Registered: " + p);
    }

    static void treatNext() {
        Patient p = queue.poll();
        if (p == null) System.out.println("No patients waiting.");
        else {
            p.treated = true;
            System.out.println("Treated: " + p);
        }
    }

    static void dischargePatient() {
        int id = readInt("Patient ID: ", 1, Integer.MAX_VALUE);
        if (id == -1) return;
        Patient p = index.get(id);
        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }
        queue.remove(id);
        patients.remove(id);
        index.remove(id);
        System.out.println("Discharged: " + p.name);
    }

    static void searchPatient() {
        int id = readInt("Patient ID: ", 1, Integer.MAX_VALUE);
        if (id == -1) return;
        Patient p = index.get(id);
        if (p == null) System.out.println("Patient not found.");
        else System.out.println("Found: " + p);
    }

    static void sortByName() {
        if (patients.size == 0) {
            System.out.println("No patients registered.");
            return;
        }
        Patient[] sorted = new Patient[patients.size];
        Patient current = patients.head;
        for (int i = 0; i < sorted.length; i++) {
            sorted[i] = current;
            current = current.next;
        }
        for (int i = 0; i < sorted.length - 1; i++) {
            for (int j = 0; j < sorted.length - 1 - i; j++) {
                if (sorted[j].name.compareToIgnoreCase(sorted[j + 1].name) > 0) {
                    Patient temporary = sorted[j];
                    sorted[j] = sorted[j + 1];
                    sorted[j + 1] = temporary;
                }
            }
        }
        for (int i = 0; i < sorted.length; i++) System.out.println(sorted[i]);
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== HOSPITAL MANAGEMENT SYSTEM =====");
            System.out.println("1. Register patient");
            System.out.println("2. View all patients");
            System.out.println("3. View waiting queue");
            System.out.println("4. Treat next patient");
            System.out.println("5. Discharge patient");
            System.out.println("6. Search by ID");
            System.out.println("7. Sort by name");
            System.out.println("8. Exit");
            int choice = readInt("Choose: ", 1, 8);
            if (choice == -1 || choice == 8) break;
            switch (choice) {
                case 1: registerPatient(); break;
                case 2: patients.display(); break;
                case 3: queue.display(); break;
                case 4: treatNext(); break;
                case 5: dischargePatient(); break;
                case 6: searchPatient(); break;
                case 7: sortByName(); break;
            }
        }
        System.out.println("Goodbye!");
        input.close();
    }
}
