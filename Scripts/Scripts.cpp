#include <iostream>
#include <cmath>
#include <limits>

using namespace std;

int main() {
    char op;
    double a, b;
    char again;

    cout << "=== Калькулятор на C++ ===\n";
    cout << "Операции: +  -  *  /  ^ (степень)  % (остаток)\n\n";

    do {
        cout << "Введите выражение (например, 5 + 3): ";

        if (!(cin >> a >> op >> b)) {
            cout << "Ошибка: неверный ввод.\n";
            cin.clear();
            cin.ignore(numeric_limits<streamsize>::max(), '\n');
            continue;
        }

        switch (op) {
            case '+':
                cout << "Результат: " << a + b << "\n";
                break;
            case '-':
                cout << "Результат: " << a - b << "\n";
                break;
            case '*':
                cout << "Результат: " << a * b << "\n";
                break;
            case '/':
                if (b == 0)
                    cout << "Ошибка: деление на ноль!\n";
                else
                    cout << "Результат: " << a / b << "\n";
                break;
            case '^':
                cout << "Результат: " << pow(a, b) << "\n";
                break;
            case '%':
                if (b == 0)
                    cout << "Ошибка: деление на ноль!\n";
                else
                    cout << "Результат: " << fmod(a, b) << "\n";
                break;
            default:
                cout << "Ошибка: неизвестная операция '" << op << "'\n";
        }

        cout << "\nПосчитать ещё? (y/n): ";
        cin >> again;
        cout << "\n";

    } while (again == 'y' || again == 'Y');

    cout << "До свидания!\n";
    return 0;
}