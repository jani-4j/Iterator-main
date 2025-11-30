package edu.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1 || args.length > 2) {
            printUsage();
            return;
        }

        String mode = args[0];
        String filename = args.length == 2 ? args[1] : null;

        try {
            String text = readText(filename);
            TextSource textSource = new TextSource(text);
            
            Iterator<String> iterator = getIterator(textSource, mode);
            if (iterator == null) {
                printUsage();
                return;
            }

            while (iterator.hasNext()) {
                System.out.println(iterator.next());
            }

        } catch (IOException e) {
            System.err.println("Błąd odczytu pliku: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Błąd: " + e.getMessage());
        }
    }

    private static String readText(String filename) throws IOException {
        if (filename == null) {
            Scanner scanner = new Scanner(System.in);
            StringBuilder content = new StringBuilder();
            while (scanner.hasNextLine()) {
                content.append(scanner.nextLine()).append("\n");
            }
            scanner.close();
            return content.toString();
        } else {
            return new String(Files.readAllBytes(Paths.get(filename)));
        }
    }

    private static Iterator<String> getIterator(TextSource textSource, String mode) {
        switch (mode) {
            case "c": return textSource.charIterator();
            case "w": return textSource.wordIterator();
            case "s": return textSource.sentenceIterator();
            case "n": return textSource.numberIterator();
            default: 
                if (mode.startsWith("r:")) {
                    String pattern = mode.substring(2);
                    return textSource.regexIterator(pattern);
                }
                return null;
        }
    }

    private static void printUsage() {
        System.out.println("Użycie: itx <tryb> [<nazwa_pliku>]");
        System.out.println("Tryby: ");
        System.out.println("  c -- iterowanie po znakach");
        System.out.println("  w -- iterowanie po słowach");
        System.out.println("  s -- iterowanie po zdaniach");
        System.out.println("  n -- iterowanie po liczbach (tylko zapis dziesiętny)");
        System.out.println("  r:<regex> -- iterowanie po własnym szablonie (regex)");
        System.out.println(" ");
        System.out.println("Jeśli nie podano nazwy pliku, program czyta ze standardowego wejścia.");
    }
}