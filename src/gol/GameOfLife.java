package gol;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.MenuKeyEvent;
import javax.swing.event.MenuKeyListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;

public class GameOfLife extends JFrame {
    public static final int WIDTH = 50; // Set your WIDTH
    public static final int HEIGHT = 25; // Set your HEIGHT
    GameBoard gameBoard;
    Timer timer;
    private JPanel upperPanel;
    private JPanel bottomPanel;
    JTextField exportname;
    JTextField importname;
    HashMap<String, boolean[][]> matrixmap = new HashMap<>();
    DefaultComboBoxModel<String> comboBoxModel = new DefaultComboBoxModel<>(matrixmap.keySet().toArray(new String[0]));
    JComboBox<String> matrixbox;
    JRadioButton fade;
    int[][] color = new int[HEIGHT][WIDTH];
    JTextField bornRuleField;
    JTextField surviveRuleField;
    String bornRules;
    String surviveRules;


    /**
     * fő élet játeka osztály
     */
    public GameOfLife() {

        bornRuleField = new JTextField("3", 10);
        surviveRuleField = new JTextField("23", 10);

        bornRules = bornRuleField.getText();
        surviveRules = surviveRuleField.getText();

        fillHashmap();

        updateComboBoxModel();

        Random rnd = new Random();

        upperPanel = new JPanel(new BorderLayout());
        bottomPanel = new JPanel(new BorderLayout());

        JMenuBar menubar = new JMenuBar();
        JMenu menu = new JMenu("File");
        JMenuItem item1 = new JMenuItem("Open");
        JMenuItem item2 = new JMenuItem("Save");
        JMenuItem item3 = new JMenuItem("Save and Exit");
        JMenuItem item4 = new JMenuItem("Exit");

        item1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String result = JOptionPane.showInputDialog(GameOfLife.this, "Enter Filename");

                boolean[][] importedMatrix = matrixmap.get(result);

                boolean[][] originalMatrixCopy = new boolean[HEIGHT][WIDTH];
                for (int i = 0; i < HEIGHT; i++) {
                    System.arraycopy(importedMatrix[i], 0, originalMatrixCopy[i], 0, WIDTH);
                }

                gameBoard.setCellsMap(originalMatrixCopy);

                for (int i = 0; i < HEIGHT; i++) {
                    for (int j = 0; j < WIDTH; j++) {
                        if (gameBoard.getCellState(i, j)) {
                            gameBoard.getCells(i, j).setBackground(Color.BLACK);
                        } else {
                            gameBoard.getCells(i, j).setBackground(Color.WHITE);
                        }
                    }
                }
            }
        });

        item2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                String result = JOptionPane.showInputDialog(GameOfLife.this, "Enter Filename");

                String matrixName = result;
                MatrixXmlManager.saveMatrixConfiguration(gameBoard.getCellsMap(), matrixName);

                MatrixConfiguration matrixConfig = MatrixXmlManager.readMatrixByName(matrixName);

                if (matrixConfig != null) {
                    matrixmap.put(result, matrixConfig.getMatrix());
                    comboBoxModel.addElement(matrixConfig.getMatrixName());
                }
            }
        });

        item3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String result = JOptionPane.showInputDialog(GameOfLife.this, "Enter Filename");

                String matrixName = result;
                MatrixXmlManager.saveMatrixConfiguration(gameBoard.getCellsMap(), matrixName);

                MatrixConfiguration matrixConfig = MatrixXmlManager.readMatrixByName(matrixName);

                if (matrixConfig != null) {
                    matrixmap.put(result, matrixConfig.getMatrix());
                    comboBoxModel.addElement(matrixConfig.getMatrixName());
                }
                System.exit(0);
            }
        });

        item4.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(GameOfLife.this, "Do you really want to exit?", "Exit Confirmation", JOptionPane.YES_NO_OPTION);
                if (result == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });


        setJMenuBar(menubar);
        menubar.add(menu);
        menu.add(item1);
        menu.add(item2);
        menu.add(item3);
        menu.add(item4);

        add(upperPanel, BorderLayout.NORTH);
        add(gameBoard = new GameBoard(HEIGHT, WIDTH, this::cellButtonClicked), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setTitle("Game of Life");
        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        timer = new Timer(100, this::timerAction);

        initializeUIComponents();
    }

    /**
     * létrehozza a felületet
     */
    public void initializeUIComponents() {
        JSlider slider = new JSlider(0, 20, 1);
        upperPanel.add(slider, BorderLayout.SOUTH);
        slider.setMajorTickSpacing(1);
        slider.setSnapToTicks(false);
        slider.setPaintTicks(false);
        slider.setPaintLabels(true);

        slider.addChangeListener(this::sliderStateChanged);


        fade = new JRadioButton("Fadeout");
        upperPanel.add(fade, BorderLayout.WEST);

        JButton generate = new JButton("Generate");
        generate.addActionListener(e -> generateButtonClicked());

        JButton start = new JButton("Start");
        start.addActionListener(this::toggleTimer);

        JButton next = new JButton("Next");
        next.addActionListener(e -> nextButtonClicked());

        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> clearButtonClicked());

        matrixbox = new JComboBox<>(comboBoxModel);

        JButton mtximport = new JButton("Import");
        mtximport.addActionListener(e -> mtximportButtonClicked());

        exportname = new JTextField();
        JButton mtxexport = new JButton("Export");
        mtxexport.addActionListener(e -> mtxexportButtonClicked());

        JPanel importpanel = new JPanel(new BorderLayout());
        importpanel.add(matrixbox, BorderLayout.CENTER);
        importpanel.add(mtximport, BorderLayout.EAST);

        JPanel exportpanel = new JPanel(new BorderLayout());
        exportpanel.add(exportname, BorderLayout.CENTER);
        exportpanel.add(mtxexport, BorderLayout.EAST);

        bottomPanel.add(importpanel, BorderLayout.NORTH);
        bottomPanel.add(exportpanel, BorderLayout.SOUTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        upperPanel.add(buttons, BorderLayout.CENTER);

        buttons.add(start);
        buttons.add(next);
        buttons.add(clear);
        buttons.add(generate);

        JPanel rulePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rulePanel.add(new JLabel("B"));
        rulePanel.add(bornRuleField);
        rulePanel.add(new JLabel("/S"));
        rulePanel.add(surviveRuleField);

        upperPanel.add(rulePanel, BorderLayout.EAST);

        pack();
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }

    /**
     * animáció sebesség állítása csúszkával
     * @param e esemény a sebességállytásra
     */
    public void sliderStateChanged(ChangeEvent e) {
        timer.setDelay(100 * ((JSlider) e.getSource()).getValue());
    }

    /**
     * ha rányomnak egy gombra (cellára) akkor az az ellenkező állapotra és színre vált
     * @param e esemény a gomb megnyomására
     */
    public void cellButtonClicked(ActionEvent e) {
        CellButton cellButton = (CellButton) e.getSource();
        int row = cellButton.getRow();
        int col = cellButton.getCol();

        if (gameBoard.getCellState(row, col)) {
            cellButton.setBackground(Color.WHITE);
            color[row][col] = 1;
        } else {
            cellButton.setBackground(Color.BLACK);
            color[row][col] = 5;
        }

        gameBoard.setCellState(row, col, !gameBoard.getCellState(row, col));
    }

    /**
     * ez alapján frissül a program, ez szimulálja hozzá az "idő múlását", ezzel indítjuk azt és állytjuk meg, és ennek megfelelően változik a hozzá tartozó gomb szövege is
     * @param e esemény az idő múlásának indítására és megállítására
     */
    public void toggleTimer(ActionEvent e) {
        if (!timer.isRunning()) {
            timer.start();
            ((JButton) e.getSource()).setText("Stop");
        } else {
            timer.stop();
            ((JButton) e.getSource()).setText("Start");
        }
    }

    /**
     * ha a generate gombra nyomunk akkor generál egy random felosztást a randomizeCells(rnd) segítségével
     */
    public void generateButtonClicked() {
        Random rnd = new Random();
        gameBoard.randomizeCells(rnd);
        resetColor();
    }

    /**
     * megadott szabály alapján történő időbeli frissítése a táblának
     * @param e esemény a frissítésre
     */
    public void timerAction(ActionEvent e) {
        bornRules = bornRuleField.getText();
        surviveRules = surviveRuleField.getText();
        checkRulesAndUpdateBoard(bornRules, surviveRules);
    }

    /**
     * next gombra nyomással egy iterációt lépünk az időben
     */
    public void nextButtonClicked() {
        bornRules = bornRuleField.getText();
        surviveRules = surviveRuleField.getText();
        checkRulesAndUpdateBoard(bornRules, surviveRules);
    }

    /**
     * clear gombra nyomja az egész táblát fehérr és hamisra állítja
     */
    public void clearButtonClicked() {
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                gameBoard.getCells(i, j).setBackground(Color.WHITE);
                gameBoard.setCellState(i, j, false);
            }
        }
        resetColor();
    }

    public void updateComboBoxModel() {
        comboBoxModel.removeAllElements(); // Clear existing elements

        for (String matrixName : matrixmap.keySet()) {
            comboBoxModel.addElement(matrixName);
        }
    }

    /**
     * hashmap feltöltése
     */
    public void fillHashmap() {
        File file = new File("big_matrix.xml");

        if (file.exists()) {
            matrixmap = MatrixXmlManager.readAllMatricesSeparately();
        } else {
            MatrixXmlManager.saveMatrixConfiguration(new boolean[HEIGHT][WIDTH], "Empty_Matrix");
            matrixmap = MatrixXmlManager.readAllMatricesSeparately();
        }
    }


    /**
     * import gombra nyomva a comboboxból ami ki van választva név, az ahhoz tartozó mátrix betöltése
     */
    public void mtximportButtonClicked() {
        String selectedItem = (String) matrixbox.getSelectedItem();
        boolean[][] importedMatrix = matrixmap.get(selectedItem);

        boolean[][] originalMatrixCopy = new boolean[HEIGHT][WIDTH];
        for (int i = 0; i < HEIGHT; i++) {
            System.arraycopy(importedMatrix[i], 0, originalMatrixCopy[i], 0, WIDTH);
        }

        gameBoard.setCellsMap(originalMatrixCopy);

        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                if (gameBoard.getCellState(i, j)) {
                    gameBoard.getCells(i, j).setBackground(Color.BLACK);
                } else {
                    gameBoard.getCells(i, j).setBackground(Color.WHITE);
                }
            }
        }
    }


    /**
     * export gomb nyomásánál a mellette lévő szövegdoboz tartalmát névnek megadva mátrix mentése hashmapbe és aközös xml-be
     */
    public void mtxexportButtonClicked() {
        String matrixName = exportname.getText();
        MatrixXmlManager.saveMatrixConfiguration(gameBoard.getCellsMap(), matrixName);

        MatrixConfiguration matrixConfig = MatrixXmlManager.readMatrixByName(matrixName);

        if (matrixConfig != null) {
            matrixmap.put(exportname.getText(), matrixConfig.getMatrix());
            comboBoxModel.addElement(matrixConfig.getMatrixName());
        }
    }

    /**
     * color tömb frissítése a halványodás megvalósításához
     */
    public void resetColor() {
        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                color[i][j] = 1;
            }
        }
    }
    public void updateBoard() {

        boolean[][] temp = new boolean[HEIGHT][WIDTH];


        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                int count = countNeighbours(i, j);

                if (gameBoard.getCellState(i, j)) {
                    temp[i][j] = (count == 2 || count == 3);
                    color[i][j] = 5;
                } else {
                    temp[i][j] = (count == 3);
                }
            }
        }

        if (fade.isSelected()) {
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    gameBoard.setCellState(i, j, temp[i][j]);
                    if (temp[i][j]) {
                        gameBoard.getCells(i, j).setBackground(Color.BLACK);
                        color[i][j] = 5;
                    } else {
                        if (color[i][j] == 5) {
                            gameBoard.getCells(i, j).setBackground(new Color(51, 51, 51));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 4) {
                            gameBoard.getCells(i, j).setBackground(new Color(102, 102, 102));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 3) {
                            gameBoard.getCells(i, j).setBackground(new Color(153, 153, 153));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 2) {
                            gameBoard.getCells(i, j).setBackground(new Color(204, 204, 204));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 1) {
                            gameBoard.getCells(i, j).setBackground(new Color(255, 255, 255));
                        }
                    }
                }
            }
        } else {
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    gameBoard.setCellState(i, j, temp[i][j]);
                    if (temp[i][j]) {
                        gameBoard.getCells(i, j).setBackground(Color.BLACK);
                    } else {
                        gameBoard.getCells(i, j).setBackground(Color.WHITE);
                    }
                }
            }
        }
    }

    /**
     * frissíti a táblát az éppen beírva lévő szabályok szerint
     * @param bornRules születést szabályozó érték
     * @param surviveRules túlélést szabályozó érték
     */
    public void checkRulesAndUpdateBoard(String bornRules, String surviveRules) {
        // Parse the rules and implement the logic accordingly
        int[] bornNumbers = bornRules.chars().filter(Character::isDigit).map(Character::getNumericValue).toArray();
        int[] surviveNumbers = surviveRules.chars().filter(Character::isDigit).map(Character::getNumericValue).toArray();


        // Continue with additional logic based on the rules
        boolean[][] temp = new boolean[HEIGHT][WIDTH];

        for (int i = 0; i < HEIGHT; i++) {
            for (int j = 0; j < WIDTH; j++) {
                int count = countNeighbours(i, j);

                if (gameBoard.getCellState(i, j)) {
                    temp[i][j] = Arrays.stream(surviveNumbers).anyMatch(num -> num == count);
                } else {
                    temp[i][j] = Arrays.stream(bornNumbers).anyMatch(num -> num == count);
                }
            }
        }
        // Update the game board based on the calculated state
        if (fade.isSelected()) {
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    gameBoard.setCellState(i, j, temp[i][j]);
                    if (temp[i][j]) {
                        gameBoard.getCells(i, j).setBackground(Color.BLACK);
                        color[i][j] = 5;
                    } else {
                        if (color[i][j] == 5) {
                            gameBoard.getCells(i, j).setBackground(new Color(51, 51, 51));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 4) {
                            gameBoard.getCells(i, j).setBackground(new Color(102, 102, 102));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 3) {
                            gameBoard.getCells(i, j).setBackground(new Color(153, 153, 153));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 2) {
                            gameBoard.getCells(i, j).setBackground(new Color(204, 204, 204));
                            color[i][j] = color[i][j] - 1;
                        } else if (color[i][j] == 1) {
                            gameBoard.getCells(i, j).setBackground(new Color(255, 255, 255));
                        }
                    }
                }
            }
        } else {
            for (int i = 0; i < HEIGHT; i++) {
                for (int j = 0; j < WIDTH; j++) {
                    gameBoard.setCellState(i, j, temp[i][j]);
                    if (temp[i][j]) {
                        gameBoard.getCells(i, j).setBackground(Color.BLACK);
                        color[i][j] = 5;
                    } else {
                        gameBoard.getCells(i, j).setBackground(Color.WHITE);
                        color[i][j] = 1;
                    }
                }
            }
        }
    }


    /**
     * szomszédokat számol egy bizonyos cellának
     * @param x sorszám
     * @param y oszlopszám
     * @return int érték, szomszédok száma
     */
    public int countNeighbours(int x, int y) {
        int count = 0;

        // Check the eight neighboring cells
        for (int i = x - 1; i <= x + 1; i++) {
            for (int j = y - 1; j <= y + 1; j++) {
                if (!(i == x && j == y) && i >= 0 && i < HEIGHT && j >= 0 && j < WIDTH && gameBoard.getCellState(i, j)) {
                    count++;
                }
            }
        }

        return count;
    }


    public static void main(String[] args) {
        new GameOfLife();
    }
}
