import java.util.function.Predicate;
import java.util.Arrays;
import java.util.List;

public class PredicatePractice {
    public static void main(String[] args) {
        Predicate<Integer> resul = (x) -> x > 5;

        System.out.println(resul.test(10));

        // check if the number is even or not
        Predicate<Integer> even = (x) -> x % 2 == 0;
        System.out.println(even.test(10));

        // eligibility for voting
        Predicate<Integer> vote = (x) -> x >= 18;
        System.out.println(vote.test(20));

        // check number is greater than 10 and even

        Predicate<Integer> check = (x) -> x > 10;
        Predicate<Integer> checkEven = (x) -> x % 2 == 0;

        Predicate<Integer> finalCheck = check.and(checkEven);
        System.out.println(finalCheck.test(12));

        // combine predicate with stream
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        Predicate<Integer> checkEven1 = (x) -> x % 2 == 0;

        list.stream()
                .filter(checkEven1)
                .forEach(System.out::println);
    }
}
