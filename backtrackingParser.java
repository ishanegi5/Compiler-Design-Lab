import java.util.*;

public class BacktrackingParser {

    static String input;
    static int pos = 0;

    // Grammar:
    // S -> cAd
    // A -> ab | a

    static boolean match(char ch) {
        if (pos < input.length() && input.charAt(pos) == ch) {
            pos++;
            return true;
        }
        return false;
    }

    static boolean S() {
        return match('c') && A() && match('d');
    }

    static boolean A() {

        int backup = pos;

        // First production: A -> ab
        if (match('a') && match('b')) {
            return true;
        }

        // Backtracking
        pos = backup;

        // Second production: A -> a
        if (match('a')) {
            return true;
        }

        pos = backup;
        return false;
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter input string: ");
        input = sc.nextLine();

        if (S() && pos == input.length()) {
            System.out.println("String Accepted");
        } else {
            System.out.println("String Rejected");
        }

        sc.close();
    }
}
