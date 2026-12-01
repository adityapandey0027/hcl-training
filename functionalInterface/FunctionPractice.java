import java.util.function.Function;

public class FunctionPractice {
    public static void main(String[] args) {

        Function<Integer, Integer> square = (x) -> x * x;

        System.out.println(square.apply(5)); // Output: 25
        System.out.println(square.apply(10)); // Output: 100



        // andthen method

        Function<Integer, Integer> multiplyByTwo = (x) -> x * 2;

        Function<Integer, Integer> addTen = (x) -> x + 10;

        Function<Integer, Integer> combinedFunction = multiplyByTwo.andThen(addTen);

        System.out.println(combinedFunction.apply(5)); // Output: 20 (5 * 2 + 10)
        System.out.println(combinedFunction.apply(10)); // Output: 30 (10 * 2 + 10)


        // method reference

        Function<String, Integer> convert = Integer::parseInt;

        System.out.println(convert.apply("123")); // Output: 123
        System.out.println(convert.apply("456")); // Output: 456
    }
}
