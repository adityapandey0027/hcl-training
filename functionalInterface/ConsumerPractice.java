
import java.util.function.Consumer;
class Student{
    String name;
    int age;

    Student(String name , int age){
        this.name = name;
        this.age = age;
    }
}
public class ConsumerPractice {
    public static void main(String [] args){
        Consumer<Student> consumer = (s) -> System.out.println("Name is " + s.name + " Age is " + s.age);

        Student s1 = new Student("Aditya", 22);

        consumer.accept(s1);

        // and then method

        Consumer<String> consumer1 = (s) -> System.out.println("Hello " + s);
        Consumer<String> consumer2 = (s) -> System.out.println("Welcome to the world of Java");

        Consumer<String> combinedConsumer = consumer1.andThen(consumer2);

        combinedConsumer.accept("Aditya");
    }
}
