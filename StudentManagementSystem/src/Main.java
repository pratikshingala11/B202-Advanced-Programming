import repository.StudentFileRepository;
import repository.StudentRepository;
import service.StudentService;
import ui.ConsoleMenu;
import ui.InputHandler;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        StudentRepository repository = new StudentFileRepository();
        StudentService    service    = new StudentService(repository);
        InputHandler      input      = new InputHandler(new Scanner(System.in));
        ConsoleMenu       menu       = new ConsoleMenu(service, input);

        menu.start();
        input.close();
    }
}
