```java
import java.util.*;

public class SLRParser {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter input string: ");
        String input = sc.nextLine();

        input = input.replaceAll("\\s+", "") + "$";

        Stack<Integer> stack = new Stack<>();

        stack.push(0);

        int i = 0;

        System.out.println("\nSTACK\tINPUT\tACTION");

        while (true) {

            int state = stack.peek();
            char ch = input.charAt(i);

            String action = "";

            // State 0
            if (state == 0 && ch == 'a') {
                action = "s3";
            }

            // State 1
            else if (state == 1 && ch == '+') {
                action = "s4";
            }
            else if (state == 1 && ch == '$') {
                action = "accept";
            }

            // State 2
            else if (state == 2 && (ch == '+' || ch == '$')) {
                action = "r2";
            }

            // State 3
            else if (state == 3 && (ch == '+' || ch == '$')) {
                action = "r3";
            }

            // State 4
            else if (state == 4 && ch == 'a') {
                action = "s3";
            }

            // State 5
            else if (state == 5 && (ch == '+' || ch == '$')) {
                action = "r1";
            }

            else {
                System.out.println("String Rejected");
                break;
            }

            if (action.equals("accept")) {
                System.out.println("String Accepted");
                break;
            }

            if (action.charAt(0) == 's') {

                int nextState = Integer.parseInt(action.substring(1));

                stack.push(nextState);

                System.out.println(stack + "\t" +
                        input.substring(i) + "\tSHIFT " + ch);

                i++;
            }

            else if (action.charAt(0) == 'r') {

                int production = Integer.parseInt(action.substring(1));

                if (production == 1) {
                    // E -> E+T
                    stack.pop();
                    stack.pop();
                    stack.pop();
                }

                else if (production == 2) {
                    // E -> T
                    stack.pop();
                }

                else if (production == 3) {
                    // T -> a
                    stack.pop();
                }

                int top = stack.peek();

                if (production == 1 || production == 2) {

                    if (top == 0) {
                        stack.push(1);
                    } else if (top == 4) {
                        stack.push(5);
                    }
                }

                else if (production == 3) {

                    if (top == 0) {
                        stack.push(2);
                    } else if (top == 4) {
                        stack.push(2);
                    }
                }

                System.out.println(stack + "\t" +
                        input.substring(i) +
                        "\tREDUCE using production " + production);
            }
        }

        sc.close();
    }
}
```
