```java
import java.util.*;

public class ShiftReduceParser {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter input string: ");
        String input = sc.nextLine();

        Stack<Character> stack = new Stack<>();

        input = input + "$";

        int i = 0;

        System.out.println("\nSTACK\t\tINPUT\t\tACTION");

        while (true) {

            StringBuilder stackStr = new StringBuilder();

            for (char ch : stack) {
                stackStr.append(ch);
            }

            String remaining = input.substring(i);

            // Accept condition
            if (stack.size() == 1 && stack.peek() == 'E'
                    && input.charAt(i) == '$') {

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tACCEPT");

                break;
            }

            // Reduce: F -> a
            if (!stack.isEmpty() && stack.peek() == 'a') {

                stack.pop();
                stack.push('F');

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tREDUCE F->a");

            }

            // Reduce: T -> F
            else if (!stack.isEmpty() && stack.peek() == 'F') {

                stack.pop();
                stack.push('T');

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tREDUCE T->F");

            }

            // Reduce: E -> T
            else if (!stack.isEmpty() && stack.peek() == 'T'
                    && (input.charAt(i) == '+' || input.charAt(i) == '$')) {

                stack.pop();
                stack.push('E');

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tREDUCE E->T");

            }

            // Reduce: T -> T*F
            else if (stack.size() >= 3
                    && stack.get(stack.size() - 3) == 'T'
                    && stack.get(stack.size() - 2) == '*'
                    && stack.get(stack.size() - 1) == 'F') {

                stack.pop();
                stack.pop();
                stack.pop();
                stack.push('T');

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tREDUCE T->T*F");

            }

            // Reduce: E -> E+T
            else if (stack.size() >= 3
                    && stack.get(stack.size() - 3) == 'E'
                    && stack.get(stack.size() - 2) == '+'
                    && stack.get(stack.size() - 1) == 'T') {

                stack.pop();
                stack.pop();
                stack.pop();
                stack.push('E');

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tREDUCE E->E+T");

            }

            // Shift
            else if (i < input.length() - 1) {

                char ch = input.charAt(i);
                stack.push(ch);
                i++;

                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tSHIFT " + ch);

            }

            else {
                System.out.println(stackStr + "\t\t" +
                        remaining + "\t\tREJECT");
                break;
            }
        }

        sc.close();
    }
}
```
