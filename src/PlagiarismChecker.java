import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.HashSet;
import java.util.Scanner;

/**
 * Core engine for processing text files and loading them into structures for fast lookup.
 * Generates HashSet algorithms to support plagiarism detection matching.
 */
public class PlagiarismChecker {
    private HashSet<String>[] textFiles;
    private HashSet<String> textToChecker;

    /**
     * Loads the target database files into memory line by line to support efficient lookup.
     * 
     * @param paths Array of absolute or relative file paths referencing the database files.
     * @return boolean True if all files were read correctly, False if an error occurred (e.g., FileNotFound).
     */
    public boolean loadFiles(String[] paths) {
        // Llenar las estructuras (recomendado)
        // Lectura del archivo (recomendado)
        textFiles = new HashSet[paths.length];
        try {
            Scanner fileIn;
            for (int i = 0; i < paths.length; i++) {
                if (paths[i] == null)
                    continue;
                fileIn = new Scanner(new FileReader(paths[i]));

                textFiles[i] = inputTreeText(fileIn);
                fileIn.close();
            }
        } catch (FileNotFoundException e) {
            System.out.println("No se pudo cargar los archivos " + e);
            return false;
        }

        return true;
    }

    /**
     * Analyzes a suspect file against the populated database of files.
     * 
     * @param path The filepath to the suspect text file to be evaluated.
     * @return ResultChecker Object containing the analysis results (which database files were plagiarized).
     */
    public ResultChecker verifyPlagiarism(String path) {
        textToChecker = new HashSet<String>();
        try {
            Scanner fileIn;
            fileIn = new Scanner(new FileReader(path));
            textToChecker = inputTreeText(fileIn);
            fileIn.close();
        } catch (FileNotFoundException e) {
            System.out.println("Archivo no encontrado");
        }

        ResultChecker result = new ResultChecker(textFiles.length, textFiles, textToChecker);
        // Retornar resultados del sistema (obligatorio)
        return result;
    }

    /**
     * Helper method to read a text file line by line and insert its non-empty strings into a HashSet.
     * 
     * @param fileIn An active Scanner instance pointing to the file to be read.
     * @return HashSet containing all the trimmed line texts from the file.
     */
    public HashSet<String> inputTreeText(Scanner fileIn) {
        HashSet<String> text = new HashSet<String>();
        String line;

        while (fileIn.hasNextLine()) {
            line = fileIn.nextLine();
            if (!line.trim().isEmpty()) {
                text.add(line.trim());
            }
        }
        return text;
    }

    /**
     * Gets the database representations loaded into the system.
     * 
     * @return Array of HashSets corresponding to the database files.
     */
    public HashSet<String>[] getTextFiles() {
        return this.textFiles;
    }

    /**
     * Gets the target suspect text representation loaded into the system.
     * 
     * @return HashSet representation of the suspect text.
     */
    public HashSet<String> getTextToChecker() {
        return this.textToChecker;
    }
}
