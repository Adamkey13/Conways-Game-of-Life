package gol;

import gol.GameBoard;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameBoardTest {

    @Test
    void randomizeCells() {
        // Create a GameBoard instance
        GameBoard gameBoard = new GameBoard(5, 5, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

            }
        });

        // Create a random object with a fixed seed for consistent results in the test
        Random random = new Random(42);

        // Call randomizeCells method
        gameBoard.randomizeCells(random);

        // Get the cells map after randomization
        boolean[][] cellsMap = gameBoard.getCellsMap();

        // Check if the cells map has been randomized
        int count = 0;
        for (int i = 0; i < gameBoard.height; i++) {
            for (int j = 0; j < gameBoard.width; j++) {
                if(gameBoard.getCellState(i, j))
                    count++;
            }
        }

        assertTrue(count > 0);

        // Check if the colors of the cells are set correctly
        for (int i = 0; i < gameBoard.getHeight(); i++) {
            for (int j = 0; j < gameBoard.getWidth(); j++) {
                Color expectedColor = gameBoard.getCellState(i, j) ? Color.BLACK : Color.WHITE;
                assertEquals(expectedColor, gameBoard.getCells(i, j).getBackground(),
                        "Cell color should match the state after randomization");
            }
        }
    }

    @Test
    void getAliveCellCount() {
        // Create a GameBoard instance
        GameBoard gameBoard = new GameBoard(3, 3, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

            }
        });

        // Set specific cell states for testing
        gameBoard.setCellState(0, 0, true);
        gameBoard.setCellState(1, 1, true);
        gameBoard.setCellState(2, 2, true);

        // Call getAliveCellCount method
        int aliveCellCount = gameBoard.getAliveCellCount();

        // Assert the expected count of alive cells
        assertEquals(3, aliveCellCount, "Incorrect count of alive cells");
    }
}
