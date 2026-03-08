# Plagiarism Checker Pro

A sophisticated desktop application built in Java to detect plagiarism across a large dataset of documents by utilizing Binary Search Trees (BST).

## Features
- **Efficient Searching**: Organizes and indexes large datasets (like the `reuters21578` test set) using Binary Search Trees for optimally fast lookups.
- **Line-by-Line Comparison**: Splits the suspect file and runs advanced checks to ensure accurate detection.
- **Multithreaded GUI**: The modern user interface executes algorithms asynchronously, preventing the UI from freezing during heavy workloads.
- **Native Look and Feel**: Implements `UIManager` to render the GUI elegantly depending on the operating system.

## Project Structure
- `src/`: Contains all the `.java` source code.
    - `datastructures/`: Houses the underlying algorithms (BinaryTree, Node, BST implementation).
    - `PlagiarismChecker.java`: Parses the files and populates the BSTs.
    - `ResultChecker.java`: Contains the logic that compares the file against the datasets.
    - `PlagiarismCheckerGUI.java`: Main entry point containing the Swing User Interface.
    - `Main.java`: Alternative command-line interface entry point.

## How to Build and Run

1. Open a terminal or command prompt in the project root directory.
2. Compile the source code:
   ```bash
   javac -d bin -sourcepath src src/*.java src/datastructures/binarytree/*.java src/datastructures/queue/*.java
   ```
3. Run the GUI:
   ```bash
   java -cp bin PlagiarismCheckerGUI
   ```

## How to use the Plagiarism Checker UI
1. Click **Seleccionar Base de Datos** and select the folder containing the texts you want to use as a database (for example, the provided `reuters21578` folder).
2. Click **Seleccionar Archivo** and select your suspect `.txt` file.
3. Click **Iniciar Verificación** to start comparing. The multithreaded algorithm will process the files and display a clean status log indicating either `[V] Limpio` (Clean) or `[X] PLAGIO DETECTADO` (Plagiarism Detected) for each file in the database.