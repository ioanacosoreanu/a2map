package interpreter;

import interpreter.controller.Controller;
import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;
import interpreter.repository.Repository;
import interpreter.view.Examples;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            printMenu();
            System.out.print("Optiune: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("La revedere!");
                break;
            }

            IStmt selectedProgram = switch (choice) {
                case "1" -> Examples.EX1;
                case "2" -> Examples.EX2;
                case "3" -> Examples.EX3;
                case "4" -> Examples.EX4;
                case "5" -> Examples.EX5;
                case "6" -> Examples.EX6;
                case "7" -> Examples.EX7;
                case "8" -> Examples.EX8;
                case "9" -> Examples.EX9;
                case "10" -> Examples.EX10;
                default -> null;
            };

            if (selectedProgram == null) {
                System.out.println("Optiune invalida!");
                continue;
            }

            try {
                PrgState prg = PrgState.of(selectedProgram);
                IRepository repo = new Repository(prg, "log" + choice + ".txt");
                Controller ctrl = new Controller(repo, true);
                ctrl.allStep();
            } catch (MyException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nToy Language Interpreter");
        System.out.println("0. Exit");
        System.out.println("1. EX1 ");
        System.out.println("2. EX2 ");
        System.out.println("3. EX3 ");
        System.out.println("4. EX4 (test.in)");
        System.out.println("5. EX5 ");
        System.out.println("6. EX6 (Heap allocation: new)");
        System.out.println("7. EX7 (Read heap: rH)");
        System.out.println("8. EX8 (Write heap: wH)");
        System.out.println("9. EX9 (Garbage Collector)");
        System.out.println("10. EX10 (While loop)");
    }
}