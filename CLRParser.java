```java
import java.util.*;

public class CLRParser {

    static String[] lhs = {"S", "E", "E", "T"};
    static String[] rhs = {"E", "E+T", "T", "a"};

    static class Item {
        int production, dot;
        char lookahead;

        Item(int p, int d, char l) {
            production = p;
            dot = d;
            lookahead = l;
        }

        public boolean equals(Object obj) {
            if (!(obj instanceof Item)) return false;

            Item x = (Item) obj;

            return production == x.production &&
                   dot == x.dot &&
                   lookahead == x.lookahead;
        }

        public int hashCode() {
            return Objects.hash(production, dot, lookahead);
        }
    }

    static Map<String, String> action = new HashMap<>();
    static Map<String, Integer> goTo = new HashMap<>();

    static List<Set<Item>> states = new ArrayList<>();

    static String key(int state, char symbol) {
        return state + "," + symbol;
    }

    static boolean isNonTerminal(char ch) {
        return ch == 'E' || ch == 'T';
    }

    static Set<Character> first(String str) {

        Set<Character> result = new HashSet<>();

        if (str.isEmpty()) return result;

        char ch = str.charAt(0);

        if (isNonTerminal(ch)) {
            result.add('a');
        } else {
            result.add(ch);
        }

        return result;
    }

    static Set<Item> closure(Set<Item> items) {

        Set<Item> result = new LinkedHashSet<>(items);

        boolean changed;

        do {
            changed = false;

            List<Item> list = new ArrayList<>(result);

            for (Item item : list) {

                String production = rhs[item.production];

                if (item.dot < production.length()) {

                    char symbol = production.charAt(item.dot);

                    if (isNonTerminal(symbol)) {

                        String beta =
                            production.substring(item.dot + 1)
                            + item.lookahead;

                        Set<Character> lookaheads = first(beta);

                        for (int p = 1; p < lhs.length; p++) {

                            if (lhs[p].charAt(0) == symbol) {

                                for (char la : lookaheads) {

                                    Item newItem = new Item(p, 0, la);

                                    if (result.add(newItem)) {
                                        changed = true;
                                    }
                                }
                            }
                        }
                    }
                }
            }

        } while (changed);

        return result;
    }

    static Set<Item> goTo(Set<Item> items, char symbol) {

        Set<Item> result = new LinkedHashSet<>();

        for (Item item : items) {

            String production = rhs[item.production];

            if (item.dot < production.length() &&
                production.charAt(item.dot) == symbol) {

                result.add(new Item(
                    item.production,
                    item.dot + 1,
                    item.lookahead
                ));
            }
        }

        return closure(result);
    }

    static void addAction(int state, char symbol, String value) {

        String k = key(state, symbol);

        if (action.containsKey(k) &&
            !action.get(k).equals(value)) {

            throw new RuntimeException("CLR Parsing Conflict!");
        }

        action.put(k, value);
    }

    static void buildParser() {

        Set<Item> initial = new LinkedHashSet<>();

        initial.add(new Item(0, 0, '$'));

        states.add(closure(initial));

        String symbols = "ETa+";

        for (int i = 0; i < states.size(); i++) {

            Set<Item> current = states.get(i);

            for (char symbol : symbols.toCharArray()) {

                Set<Item> next = goTo(current, symbol);

                if (next.isEmpty()) continue;

                int index = states.indexOf(next);

                if (index == -1) {
                    index = states.size();
                    states.add(next);
                }

                if (isNonTerminal(symbol)) {

                    goTo.put(key(i, symbol), index);

                } else {

                    addAction(i, symbol, "s" + index);
                }
            }

            for (Item item : current) {

                String production = rhs[item.production];

                if (item.dot == production.length()) {

                    if (item.production == 0) {

                        addAction(i, '$', "acc");

                    } else {

                        addAction(
                            i,
                            item.lookahead,
                            "r" + item.production
                        );
                    }
                }
            }
        }
    }

    static boolean parse(String input) {

        Stack<Integer> stack = new Stack<>();

        stack.push(0);

        int pos = 0;

        input = input + "$";

        System.out.println("\nSTACK\tINPUT\tACTION");

        while (true) {

            int state = stack.peek();

            char symbol = input.charAt(pos);

            String currentAction =
                action.get(key(state, symbol));

            if (currentAction == null) {
                System.out.println("String Rejected");
                return false;
            }

            if (currentAction.equals("acc")) {

                System.out.println(stack + "\t" +
                    input.substring(pos) + "\tACCEPT");

                System.out.println("String Accepted");

                return true;
            }

            if (currentAction.startsWith("s")) {

                int nextState = Integer.parseInt(
                    currentAction.substring(1)
                );

                stack.push(nextState);

                System.out.println(stack + "\t" +
                    input.substring(pos) +
                    "\tSHIFT " + symbol);

                pos++;
            }

            else if (currentAction.startsWith("r")) {

                int p = Integer.parseInt(
                    currentAction.substring(1)
                );

                int length = rhs[p].length();

                for (int j = 0; j < length; j++) {
                    stack.pop();
                    stack.pop();
                }

                int top = stack.peek();

                char nonTerminal = lhs[p].charAt(0);

                Integer nextState =
                    goTo.get(key(top, nonTerminal));

                if (nextState == null) {
                    System.out.println("String Rejected");
                    return false;
                }

                stack.push(nextState);

                System.out.println(stack + "\t" +
                    input.substring(pos) +
                    "\tREDUCE " + nonTerminal +
                    " -> " + rhs[p]);
            }
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter input string: ");

        String input = sc.nextLine().replaceAll("\\s+", "");

        if (!input.matches("a(\\+a)*")) {

            System.out.println("Invalid Input");
            sc.close();
            return;
        }

        buildParser();

        System.out.println("\nCanonical LR(1) States: "
                           + states.size());

        parse(input);

        sc.close();
    }
}
```
