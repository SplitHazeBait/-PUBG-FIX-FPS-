using System;
using System.Globalization;

class Calculator
{
    static string expr = "";
    static int pos;

    static void Main()
    {
        Console.WriteLine("Калькулятор. Поддерживаются: + - * / ^ ( ) и десятичные числа.");
        Console.WriteLine("Пример: 2 + 3 * (4 - 1) ^ 2. Для выхода введите 'exit'.\n");

        while (true)
        {
            Console.Write("> ");
            string? line = Console.ReadLine();
            if (line == null || line.Trim().ToLower() == "exit") break;
            if (string.IsNullOrWhiteSpace(line)) continue;

            try
            {
                expr = line.Replace(" ", "").Replace(',', '.');
                pos = 0;
                double result = ParseExpression();
                if (pos < expr.Length)
                    throw new Exception($"Неожиданный символ '{expr[pos]}'");
                Console.WriteLine("= " + result.ToString(CultureInfo.InvariantCulture));
            }
            catch (Exception ex)
            {
                Console.WriteLine("Ошибка: " + ex.Message);
            }
        }
    }

    // выражение = слагаемое { (+|-) слагаемое }
    static double ParseExpression()
    {
        double value = ParseTerm();
        while (pos < expr.Length && (expr[pos] == '+' || expr[pos] == '-'))
        {
            char op = expr[pos++];
            double right = ParseTerm();
            value = op == '+' ? value + right : value - right;
        }
        return value;
    }

    // слагаемое = степень { (*|/) степень }
    static double ParseTerm()
    {
        double value = ParsePower();
        while (pos < expr.Length && (expr[pos] == '*' || expr[pos] == '/'))
        {
            char op = expr[pos++];
            double right = ParsePower();
            if (op == '/')
            {
                if (right == 0) throw new DivideByZeroException("Деление на ноль");
                value /= right;
            }
            else value *= right;
        }
        return value;
    }

    // степень = унарный [ ^ степень ]  (правоассоциативная)
    static double ParsePower()
    {
        double baseValue = ParseUnary();
        if (pos < expr.Length && expr[pos] == '^')
        {
            pos++;
            return Math.Pow(baseValue, ParsePower());
        }
        return baseValue;
    }

    // унарный = [-|+] первичный
    static double ParseUnary()
    {
        if (pos < expr.Length && expr[pos] == '-') { pos++; return -ParseUnary(); }
        if (pos < expr.Length && expr[pos] == '+') { pos++; return ParseUnary(); }
        return ParsePrimary();
    }

    // первичный = число | ( выражение )
    static double ParsePrimary()
    {
        if (pos >= expr.Length) throw new Exception("Неожиданный конец выражения");

        if (expr[pos] == '(')
        {
            pos++;
            double value = ParseExpression();
            if (pos >= expr.Length || expr[pos] != ')')
                throw new Exception("Ожидалась закрывающая скобка ')'");
            pos++;
            return value;
        }

        int start = pos;
        while (pos < expr.Length && (char.IsDigit(expr[pos]) || expr[pos] == '.')) pos++;

        if (start == pos) throw new Exception($"Неожиданный символ '{expr[pos]}'");

        return double.Parse(expr.Substring(start, pos - start), CultureInfo.InvariantCulture);
    }
}
