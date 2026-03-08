import java.awt.*;
import java.awt.event.*;
import java.io.File;
import javax.swing.*;

/**
 * Main Graphical User Interface (GUI) for the Plagiarism Checker Pro.
 * Provides a user-friendly way to select the reference dataset folder
 * and the suspect file, displaying the comparison results asynchronously.
 */
public class PlagiarismCheckerGUI extends JFrame {
    private String path = "./reuters21578";
    private String[] paths;
    private String pathFile = "./texto.txt";
    private JButton btnSelectDir;
    private JButton btnChecker;
    private JButton btnSelectFile;
    private JTextField pathTextField;
    private JTextField pathDataBase;

    public static PlagiarismChecker pc;

    private JTextArea resultsArea;

    /**
     * Constructs the main window, sets up the native OS look and feel, 
     * and initializes all UI components.
     */
    public PlagiarismCheckerGUI() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setTitle("Plagiarism Checker Pro");
        setSize(1000, 700);
        setLocationRelativeTo(null); // Center on screen
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        // Add some padding around the whole window
        ((JPanel)getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        createContents();
        setVisible(true);
    }

    /**
     * Helper method to instantiate and arrange all the Swing components (buttons, text fields, 
     * text areas) within the layout of the JFrame.
     */
    private void createContents() {
        Font titleFont = new Font("SansSerif", Font.BOLD, 16);
        Font textFont = new Font("SansSerif", Font.PLAIN, 14);

        btnSelectDir = new JButton("Seleccionar Base de Datos");
        btnSelectFile = new JButton("Seleccionar Archivo");
        btnChecker = new JButton("Iniciar Verificación");
        
        btnSelectDir.setFont(textFont);
        btnSelectFile.setFont(textFont);
        btnChecker.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnChecker.setBackground(new Color(60, 130, 250));
        btnChecker.setForeground(Color.WHITE);

        JTextArea instrucciones = new JTextArea("Instrucciones de uso:\n" +
                "1. Seleccionar Base de Datos : Elige la carpeta con los documentos (Ej. reuters21578)\n" +
                "2. Seleccionar Archivo : Elige el documento (.txt) que deseas evaluar.\n" +
                "3. Iniciar Verificación : Compara tu documento contra la base de datos.");
        instrucciones.setEditable(false);
        instrucciones.setFont(textFont);
        instrucciones.setBackground(getBackground());
        instrucciones.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        pathTextField = new JTextField(pathFile, 24);
        pathDataBase = new JTextField(path, 24);
        pathTextField.setFont(textFont);
        pathDataBase.setFont(textFont);

        // Paneles de selección
        JPanel dirPanel = new JPanel(new BorderLayout(10, 0));
        dirPanel.add(new JLabel("Base de Datos: "), BorderLayout.WEST);
        dirPanel.add(pathDataBase, BorderLayout.CENTER);
        dirPanel.add(btnSelectDir, BorderLayout.EAST);

        JPanel filePanel = new JPanel(new BorderLayout(10, 0));
        filePanel.add(new JLabel("Archivo: "), BorderLayout.WEST);
        filePanel.add(pathTextField, BorderLayout.CENTER);
        filePanel.add(btnSelectFile, BorderLayout.EAST);

        JPanel selectionPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Configuración"));
        selectionPanel.add(dirPanel);
        selectionPanel.add(filePanel);

        // Panel de Control (Boton)
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        controlPanel.add(btnChecker);

        // Panel Superior consolidado
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.add(instrucciones, BorderLayout.NORTH);
        topPanel.add(selectionPanel, BorderLayout.CENTER);
        topPanel.add(controlPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);

        // Area de Resultados
        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultsArea.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Resultados del Análisis"));
        add(scrollPane, BorderLayout.CENTER);

        Listener listener = new Listener();
        btnSelectFile.addActionListener(listener);
        btnSelectDir.addActionListener(listener);
        btnChecker.addActionListener(listener);
    }

    /**
     * Action mapping for the GUI buttons. Handles folder/file selection dialogues
     * and initiates the multi-threaded plagiarism verification process.
     */
    private class Listener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == btnSelectDir) {
                JFileChooser chooser = new JFileChooser();
                chooser.setCurrentDirectory(new java.io.File("."));
                chooser.setDialogTitle("Seleccionar Base de Datos (Carpeta)");
                chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                chooser.setAcceptAllFileFilterUsed(false);

                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    pathDataBase.setText(chooser.getSelectedFile().getAbsolutePath());
                    path = pathDataBase.getText();
                }
            } else if (source == btnSelectFile) {
                JFileChooser chooser = new JFileChooser();
                chooser.setCurrentDirectory(new java.io.File("."));
                chooser.setDialogTitle("Seleccionar Archivo a Comprobar (.txt)");
                chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                chooser.setAcceptAllFileFilterUsed(false);

                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    pathTextField.setText(chooser.getSelectedFile().getAbsolutePath());
                    pathFile = pathTextField.getText();
                }
            } else if (source == btnChecker) {
                // ... logic
                resultsArea.setText("Iniciando análisis... Por favor espere.\n");
                btnChecker.setEnabled(false);
                
                // Realizar en un thread separado para no congelar la GUI
                new Thread(() -> {
                    try {
                        pc = new PlagiarismChecker();
                        File folder = new File(path);
                        File[] listOfFiles = folder.listFiles();
                        
                        if (listOfFiles == null) {
                            SwingUtilities.invokeLater(() -> {
                                resultsArea.setText("Error: No se pudo leer el directorio de la base de datos.");
                                btnChecker.setEnabled(true);
                            });
                            return;
                        }
                        
                        paths = new String[listOfFiles.length];
                        int i = 0;
                        for (File file : listOfFiles) {
                            if (file.isFile()) {
                                paths[i] = file.getPath();
                            }
                            i++;
                        }

                        pc.loadFiles(paths);
                        ResultChecker results = pc.verifyPlagiarism(pathFile);
                        
                        int size = results.getResult().length; 
                        
                        SwingUtilities.invokeLater(() -> {
                            resultsArea.setText("=== RESULTADOS DE LA VERIFICACIÓN ===\n\n");
                            resultsArea.append(String.format("%-40s | %s\n", "ARCHIVO DE BASE DE DATOS", "ESTADO"));
                            resultsArea.append("------------------------------------------------------------\n");
                            
                            for (int j = 0; j < size; j++) {
                                File checkedFile = new File(paths[j]);
                                String fileName = checkedFile.getName();
                                boolean isPlagiarized = results.getResult()[j];
                                String status = isPlagiarized ? "[X] PLAGIO DETECTADO" : "[V] Limpio";
                                resultsArea.append(String.format("%-40s | %s\n", fileName, status));
                            }
                            btnChecker.setEnabled(true);
                        });
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() -> {
                            resultsArea.setText("Ocurrió un error inesperado durante el análisis:\n" + ex.getMessage());
                            btnChecker.setEnabled(true);
                        });
                    }
                }).start();
            }
        }
    }

    /**
     * Main entry point to launch the Plagiarism Checker Pro Graphical Interface.
     * 
     * @param args Command line arguments (unused).
     */
    public static void main(String[] args) {
        new PlagiarismCheckerGUI();

    }
}
