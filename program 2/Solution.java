class Employee {
    int id;
    String name;
    double salary;
    public Employee(int id, String name, double salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }
    void display() {
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Salary: " + salary);
    }
}
public class Solution {
    public static void main(String[] args) {
        Employee e1 = new Employee(101, "RAMU", 400000);
        Employee e2 = new Employee(202, "TEJA", 400000);
        Employee e3 = new Employee(303, "Suresh", 400000);
        e1.display();
        e2.display();
        e3.display();
    }
}