import java.util.Scanner;

public class Calculator {
    private static String expr = "";
    private static int pos;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Калькулятор. Поддерживаются: + - * / ^ ( ) и десятичные числа.");
        System.out.println("Пример: 2 + 3 * (4 - 1) ^ 2. Для выхода введите 'exit'.\n");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) break;
            String line = scanner.nextLine();
            if (line.trim().equalsIgnoreCase("exit")) break;
            if (line.trim().isEmpty()) continue;

            try {
                expr = line.replace(" ", "").replace(',', '.');
                pos = 0;
                double result = parseExpression();
                if (pos < expr.length())
                    throw new IllegalArgumentException("Неожиданный символ '" + expr.charAt(pos) + "'");
                if (result == Math.rint(result) && Math.abs(result) < 1e15)
                    System.out.println("= " + (long) result);
                else
                    System.out.println("= " + result);
            } catch (Exception ex) {
                System.out.println("Ошибка: " + ex.getMessage());
            }
        }
        scanner.close();
    }

    // выражение = слагаемое { (+|-) слагаемое }
    private static double parseExpression() {
        double value = parseTerm();
        while (pos < expr.length() && (expr.charAt(pos) == '+' || expr.charAt(pos) == '-')) {
            char op = expr.charAt(pos++);
            double right = parseTerm();
            value = (op == '+') ? value + right : value - right;
        }
        return value;
    }

    // слагаемое = степень { (*|/) степень }
    private static double parseTerm() {
        double value = parsePower();
        while (pos < expr.length() && (expr.charAt(pos) == '*' || expr.charAt(pos) == '/')) {
            char op = expr.charAt(pos++);
            double right = parsePower();
            if (op == '/') {
                if (right == 0) throw new ArithmeticException("Деление на ноль");
                value /= right;
            } else {
                value *= right;
            }
        }
        return value;
    }

    // степень = унарный [ ^ степень ]  (правоассоциативная)
    private static double parsePower() {
        double base = parseUnary();
        if (pos < expr.length() && expr.charAt(pos) == '^') {
            pos++;
            return Math.pow(base, parsePower());
        }
        return base;
    }

    // унарный = [-|+] первичный
    private static double parseUnary() {
        if (pos < expr.length() && expr.charAt(pos) == '-') { pos++; return -parseUnary(); }
        if (pos < expr.length() && expr.charAt(pos) == '+') { pos++; return parseUnary(); }
        return parsePrimary();
    }

    // первичный = число | ( выражение )
    private static double parsePrimary() {
        if (pos >= expr.length())
            throw new IllegalArgumentException("Неожиданный конец выражения");

        if (expr.charAt(pos) == '(') {
            pos++;
            double value = parseExpression();
            if (pos >= expr.length() || expr.charAt(pos) != ')')
                throw new IllegalArgumentException("Ожидалась закрывающая скобка ')'");
            pos++;
            return value;
        }

        int start = pos;
        while (pos < expr.length() && (Character.isDigit(expr.charAt(pos)) || expr.charAt(pos) == '.'))
            pos++;

        if (start == pos)
            throw new IllegalArgumentException("Неожиданный символ '" + expr.charAt(pos) + "'");

        return Double.parseDouble(expr.substring(start, pos));
    }
}
