package task1;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class TaskOne {

    // Store all the output in this ArrayList for testing purposes
    private static final List<String> bufferOutput = new ArrayList<>();

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            TaskOne taskA = new TaskOne();

            System.out.println("Enter commands: cat, sort, uniq, wc or | ");
            while (true) {
                System.out.print(">> ");
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) { // if user doesn't enter anything
                    continue;
                }
                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Exiting program...");
                    break;
                }
                try {
                    taskA.executeCommands(input);
                    bufferOutput.forEach(System.out::println);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                } finally {
                    bufferOutput.clear();
                }
            }
        }
    }

    public void executeCommands(String inputString) {
        String[] commands = inputString.split("\\|");
        List<String> currentInput = new ArrayList<>();

        for (int i = 0; i < commands.length; i++) {
            String command = commands[i].trim();
            if (command.isEmpty()) {
                continue;
            }
            if (i == 0) {
                currentInput = executeCommand(command, null);
            } else {
                currentInput = executeCommand(command, currentInput);
            }
        }
        bufferOutput.clear();
        bufferOutput.addAll(currentInput);
    }

    public List<String> executeCommand(String inputString, List<String> input) {
        String[] parts = inputString.split(" ");
        String command = parts[0].trim();
        List<String> output = new ArrayList<>();
        boolean l = false;

        if ("wc".equals(command)) {
            for (int i = 1; i < parts.length; i++) {
                if ("-l".equals(parts[i])) {
                    l = true;
                    break;
                }
            }
        }

        switch (command) {
            case "cat": {
                String catFileName = parts.length >= 2 ? parts[1] : null;
                if (catFileName == null && input == null) {
                    throw new IllegalArgumentException("cat requires a file name or piped input");
                }
                executeCat(catFileName, output, input);
                break;
            }
            case "wc": {
                String wcFileName = null;
                for (int i = 1; i < parts.length; i++) {
                    if (!"-l".equals(parts[i])) {
                        wcFileName = parts[i];
                        break;
                    }
                }
                executeWC(wcFileName, l, output, input);
                break;
            }
            case "sort": {
                String sortFileName = parts.length >= 2 ? parts[1] : null;
                if (sortFileName == null && input == null) {
                    throw new IllegalArgumentException("sort requires a file name or piped input");
                }
                executeSort(sortFileName, output, input);
                break;
            }
            case "uniq": {
                String uniqFileName = parts.length >= 2 ? parts[1] : null;
                if (uniqFileName == null && input == null) {
                    throw new IllegalArgumentException("uniq requires a file name or piped input");
                }
                executeUniq(uniqFileName, output, input);
                break;
            }
            default:
                throw new IllegalArgumentException("invalid command " + command);
        }

        return output;
    }

    public void executeCat(String fileName, List<String> output, List<String> input) {
        if (input != null && !input.isEmpty()) {
            output.addAll(input);
        } else {
            if (fileName == null) {
                throw new IllegalArgumentException("cat requires a file name or piped input");
            }
            Path filePath = Paths.get(fileName);
            File file = filePath.toFile();

            if (!file.exists()) {
                throw new IllegalArgumentException("invalid file " + fileName);
            }
            if (file.isDirectory()) {
                throw new IllegalArgumentException(fileName + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("unable to read file " + fileName);
            }
        }
    }

    public void executeWC(String fileName, boolean l, List<String> output, List<String> input) {
        List<String> linesToProcess = new ArrayList<>();

        if (input != null && !input.isEmpty()) {
            linesToProcess = input;
        } else if (fileName != null) {
            Path filePath = Paths.get(fileName);
            File file = filePath.toFile();

            if (!file.exists()) {
                throw new IllegalArgumentException("Invalid file " + fileName);
            }
            if (file.isDirectory()) {
                throw new IllegalArgumentException(fileName + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    linesToProcess.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("unable to read file " + fileName);
            }
        }

        int lineCount = linesToProcess.size();
        int wordCount = 0;
        int byteCount = 0;

        for (String line : linesToProcess) {
            byteCount += line.getBytes(StandardCharsets.UTF_8).length;
            wordCount += line.trim().isEmpty() ? 0 : line.trim().split("\\s+").length;
        }

        if (l) {
            output.add(String.valueOf(lineCount));
        } else {
            output.add(lineCount + " " + wordCount + " " + byteCount);
        }
    }

    public void executeSort(String fileName, List<String> output, List<String> input) {
        List<String> linesToSort = new ArrayList<>();

        if (input != null && !input.isEmpty()) {
            linesToSort = input;
        } else {
            if (fileName == null) {
                throw new IllegalArgumentException("sort requires a file name or piped input");
            }
            Path filePath = Paths.get(fileName);
            File file = filePath.toFile();

            if (!file.exists()) {
                throw new IllegalArgumentException("Invalid file " + fileName);
            }
            if (file.isDirectory()) {
                throw new IllegalArgumentException(fileName + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    linesToSort.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("unable to read file " + fileName);
            }
        }

        if (linesToSort.isEmpty()) {
            output.add("File is empty nothing to sort");
            return;
        }
        Collections.sort(linesToSort);
        output.addAll(linesToSort);
    }

    public void executeUniq(String fileName, List<String> output, List<String> input) {
        List<String> linesToProcess = new ArrayList<>();

        if (input != null && !input.isEmpty()) {
            linesToProcess = input;
        } else {
            if (fileName == null) {
                throw new IllegalArgumentException("uniq requires a file name or piped input");
            }
            Path filePath = Paths.get(fileName);
            File file = filePath.toFile();

            if (!file.exists()) {
                throw new IllegalArgumentException("Invalid file " + fileName);
            }
            if (file.isDirectory()) {
                throw new IllegalArgumentException(fileName + " is a directory");
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    linesToProcess.add(line);
                }
            } catch (IOException e) {
                throw new IllegalArgumentException("unable to read file " + fileName);
            }
        }

        List<String> uniqLines = new ArrayList<>();
        String previousLine = null;

        for (String line : linesToProcess) {
            if (!line.equals(previousLine)) {
                uniqLines.add(line);
            }
            previousLine = line;
        }

        output.addAll(uniqLines);
    }

    public List<String> getCommandOutput() {
        return new ArrayList<>(bufferOutput);
    }
}
