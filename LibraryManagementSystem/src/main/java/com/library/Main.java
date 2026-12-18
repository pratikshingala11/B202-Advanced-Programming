package com.library;

import com.library.repository.CsvDataRepository;
import com.library.repository.DataRepository;
import com.library.service.LibraryService;
import com.library.ui.ConsoleUI;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Path dataDir = Paths.get("data");
        Scanner scanner = new Scanner(System.in);
        try {
            DataRepository repository = new CsvDataRepository(dataDir.toString());
            LibraryService service = new LibraryService(repository);
            ConsoleUI ui = new ConsoleUI(service, scanner);
            ui.start();
        } catch (Exception e) {
            System.err.println("Fatal error during startup: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
