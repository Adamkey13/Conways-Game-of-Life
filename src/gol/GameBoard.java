package gol;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Random;


/**
 * osztály a tábla kezelésére
 */
public class GameBoard extends JPanel {
    public final int height;
    public final int width;
    private boolean[][] cellsMap;
    private CellButton[][] cells;

    /**
     * alap tábla létrehozása
     * @param height egy oszlop magassága gombok számában
     * @param width egy sor szélessége gombok számában
     * @param cellActionListener gombhoz actionlistener
     */
    public GameBoard(int height, int width, ActionListener cellActionListener) {
        this.height = height;
        this.width = width;
        this.cellsMap = new boolean[height][width];
        this.cells = new CellButton[height][width];

        setLayout(new GridLayout(height, width));

        initializeCells(cellActionListener);
    }

    /**
     * gombok (cellák) inicializálása
     * @param cellActionListener milyen actionlistener szerint működjön a gomb
     */
    private void initializeCells(ActionListener cellActionListener) {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                CellButton cellButton = new CellButton(i, j, cellActionListener);
                add(cellButton);
                cells[i][j] = cellButton;
            }
        }
    }

    /**
     * visszaadja az i. sor j. celláját
     * @param i sorszám
     * @param j oszlopszám
     * @return egy gombbal tér vissza
     */
    public CellButton getCells(int i, int j) {
        return cells[i][j];
    }

    /**
     * a row sorból és col oszlopból a cella értékét állítja state bool értékre
     * @param row sorszám
     * @param col oszlopszám
     * @param state bool értéke a cellának, amit adni akarunk
     */
    public void setCellState(int row, int col, boolean state) {
        cellsMap[row][col] = state;
    }

    /**
     * visszaadja a row sorból és col oszlopból a cella bool értékét
     * @param row sorszám
     * @param col oszlopszám
     * @return cella bool értéke
     */
    public boolean getCellState(int row, int col) {
        return cellsMap[row][col];
    }

    /**
     * visszaadja a kétdimenziós bool cellamátrixot
     * @return cellsMap, cellák bool értékeit tartalmazó kétdimenziós mátrix
     */
    public boolean[][] getCellsMap() {
        return cellsMap;
    }

    /**
     * új értéket ad a cellsMap mátrixnak
     * @param matrix erre a bool mátrixra állítja a cellsMap mátrixot
     */
    public void setCellsMap(boolean[][] matrix) {
        cellsMap = matrix;
    }

    /**
     * random bool értéket állít minden cellának
     * @param rnd random érték
     */
    public void randomizeCells(Random rnd) {
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                setCellState(i, j, rnd.nextInt(100) < 30);
                cells[i][j].setBackground(cellsMap[i][j] ? Color.BLACK : Color.WHITE);
            }
        }

    }

    /**
     * visszaadja hány igaz értékkel rendelkező cella van
     * @return egy int értéket ad vissza
     */
    public int getAliveCellCount() {
        int count = 0;
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                if(this.getCellState(i, j))
                    count++;
            }
        }
        return count;
    }


}
