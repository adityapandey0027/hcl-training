import java.util.function.Supplier;

import java.util.function.Supplier;

public class SupplierPractice {
    public static void main(String[] args) {
        java.util.function.Supplier<String> supplier = () -> "Hello, World!";
        System.out.println(supplier.get());

        java.util.function.Supplier<Double> randomSupplier = () -> Math.random();
        System.out.println(randomSupplier.get());

        // current date and time

        Supplier<String> dateTimeSupplier = () -> {
            return "Current date " + java.time.LocalDate.now() + " Current time " + java.time.LocalTime.now();
        };

        System.out.println(dateTimeSupplier.get());
    }
}
