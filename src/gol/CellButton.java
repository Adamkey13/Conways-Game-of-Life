package gol;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;


/**
 * osztály a gomb kezelésére és tárolására
 */
public class CellButton extends JButton {
    private int row;
    private int col;

    /**
     * gomb létrehozása a row-adik sorba, col-adik oszlopba, egy actionListener interakciókezelővel
     * @param row a sor száma ahol a CellButton van
     * @param col az oszlop száma ahol a CellButton van
     * @param actionListener ahhoz az interakcióhoz, hogy ha megnyomják a gombot, az ellenkező állapotra váltson
     */
    public CellButton(int row, int col, ActionListener actionListener) {
        this.row = row;
        this.col = col;
        this.setBackground(Color.WHITE);
        this.addActionListener(actionListener);
        this.setFocusable(false);
    }

    /**
     * visszatér a gomb sorszámával
     * @return row
     */
    public int getRow() {
        return row;
    }

    /**
     * visszatér a gomb oszlopszámával
     * @return row
     */
    public int getCol() {
        return col;
    }
}
