abstract class Shape {
    public abstract double area();

    @Override
    public String toString() {
        return String.format("area = %.2f", area());   // calls the subclass's area()
    }
}

class Circle extends Shape {
    private final double radius;

    Circle(double radius) {
        if (radius <= 0) throw new IllegalArgumentException("Radius must be positive");
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public String toString() {
        return "Circle (radius " + radius + "), " + super.toString();
    }
}

class Rectangle extends Shape {
    private final double width, height;

    Rectangle(double width, double height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Sides must be positive");
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public String toString() {
        return "Rectangle (" + width + " x " + height + "), " + super.toString();
    }
}

class Triangle extends Shape {
    private final double a, b, c;

    Triangle(double a, double b, double c) {
        if (a <= 0 || b <= 0 || c <= 0 || a + b <= c || a + c <= b || b + c <= a) {
            throw new IllegalArgumentException("Not a valid triangle");
        }
        this.a = a;
        this.b = b;
        this.c = c;
    }

    @Override
    public double area() {
        double s = (a + b + c) / 2;                    // Heron's formula
        return Math.sqrt(s * (s - a) * (s - b) * (s - c));
    }

    @Override
    public String toString() {
        return "Triangle (" + a + ", " + b + ", " + c + "), " + super.toString();
    }
}

public class ShapeDemo {
    public static void main(String[] args) {
        Shape[] shapes = { new Circle(5), new Rectangle(4, 6), new Triangle(3, 4, 5) };

        double total = 0;
        Shape largest = shapes[0];

        for (Shape shape : shapes) {
            System.out.println(shape);                 // the object's type picks the method
            total += shape.area();
            if (shape.area() > largest.area()) largest = shape;
        }

        System.out.printf("Total area = %.2f%n", total);
        System.out.println("Largest: " + largest);
    }
}
