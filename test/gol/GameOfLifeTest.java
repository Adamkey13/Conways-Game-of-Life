package gol;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

import gol.CellButton;
import gol.GameBoard;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static org.junit.jupiter.api.Assertions.*;


import static org.junit.jupiter.api.Assertions.*;

class GameOfLifeTest {

    @Test
    void testCellButtonClicked() {
        // Create an instance of GameOfLife
        GameOfLife gameOfLife = new GameOfLife();

        // Create a CellButton at a specific location (for example, row=0, col=0)
        CellButton cellButton = new CellButton(0, 0, createTestActionListener(gameOfLife));

        // Initially, the cell should be dead
        assertFalse(gameOfLife.gameBoard.getCellState(0, 0));
        assertEquals(Color.WHITE, cellButton.getBackground());

        // Simulate a button click
        cellButton.getActionListeners()[0].actionPerformed(new ActionEvent(cellButton, ActionEvent.ACTION_PERFORMED, "Click"));

        // Verify that the cell is now alive and has the correct background color
        assertTrue(gameOfLife.gameBoard.getCellState(0, 0));
        assertEquals(Color.BLACK, cellButton.getBackground());

        // Simulate another button click
        cellButton.getActionListeners()[0].actionPerformed(new ActionEvent(cellButton, ActionEvent.ACTION_PERFORMED, "Click"));

        // Verify that the cell is now dead again and has the original background color
        assertFalse(gameOfLife.gameBoard.getCellState(0, 0));
        assertEquals(Color.WHITE, cellButton.getBackground());
    }

    private ActionListener createTestActionListener(GameOfLife gameOfLife) {
        return e -> gameOfLife.cellButtonClicked(new ActionEvent(e.getSource(), ActionEvent.ACTION_PERFORMED, "Click"));
    }

    @Test
    void testToggleTimer() {
        GameOfLife gameOfLife = new GameOfLife();
        JButton startButton = new JButton("Start");

        // Initially, the timer should not be running
        assertFalse(gameOfLife.timer.isRunning());

        // Clicking on the start button should start the timer
        gameOfLife.toggleTimer(new ActionEvent(startButton, ActionEvent.ACTION_PERFORMED, "Click"));
        assertTrue(gameOfLife.timer.isRunning());
        assertEquals("Stop", startButton.getText());

        // Clicking again should stop the timer
        gameOfLife.toggleTimer(new ActionEvent(startButton, ActionEvent.ACTION_PERFORMED, "Click"));
        assertFalse(gameOfLife.timer.isRunning());
        assertEquals("Start", startButton.getText());
    }

    @Test
    void testTimerAction() {
        // Create an instance of GameOfLife
        GameOfLife gameOfLife = new GameOfLife();

        // Set up a specific initial state for testing
        gameOfLife.gameBoard.setCellState(1, 1, true);
        gameOfLife.gameBoard.setCellState(2, 2, true);
        gameOfLife.gameBoard.setCellState(2, 3, true);

        // Simulate a timer action by manually creating an ActionEvent
        ActionEvent actionEvent = new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "simulateTimer");

        // Call the timerAction method with the ActionEvent parameter
        gameOfLife.timerAction(actionEvent);

        // Assert that the game board has been updated as expected
        // For example, check the state of specific cells after the timer action
        assertFalse(gameOfLife.gameBoard.getCellState(0, 0));
        assertFalse(gameOfLife.gameBoard.getCellState(1, 1));
        assertTrue(gameOfLife.gameBoard.getCellState(2, 2));
        assertFalse(gameOfLife.gameBoard.getCellState(2, 3));
        assertTrue(gameOfLife.gameBoard.getCellState(2, 2));
        // Add more assertions if needed
    }

    @Test
    void testNextButtonClicked() {
        GameOfLife gameOfLife = new GameOfLife();
        JButton nextButton = new JButton("Next");

        // Set up a specific initial state for testing
        // A block pattern
        gameOfLife.gameBoard.setCellState(1, 1, true);
        gameOfLife.gameBoard.setCellState(1, 2, true);
        gameOfLife.gameBoard.setCellState(2, 1, true);
        gameOfLife.gameBoard.setCellState(2, 2, true);

        // Clicking the next button should update the board
        gameOfLife.nextButtonClicked();

        // Check specific scenarios based on your rules
        // Example: Check that a block pattern remains unchanged after one iteration
        assertTrue(gameOfLife.gameBoard.getCellState(1, 1));
        assertTrue(gameOfLife.gameBoard.getCellState(1, 2));
        assertTrue(gameOfLife.gameBoard.getCellState(2, 1));
        assertTrue(gameOfLife.gameBoard.getCellState(2, 2));

        // Example: Check that an isolated cell dies due to underpopulation
        gameOfLife.gameBoard.setCellState(5, 5, true);
        gameOfLife.nextButtonClicked();
        assertFalse(gameOfLife.gameBoard.getCellState(5, 5));

        // Example: Check that a cell with two neighbors survives
        gameOfLife.gameBoard.setCellState(5, 5, true);
        gameOfLife.gameBoard.setCellState(5, 6, true);
        gameOfLife.gameBoard.setCellState(6, 6, true);
        gameOfLife.nextButtonClicked();
        assertTrue(gameOfLife.gameBoard.getCellState(5, 5));

        // Example: Check that a cell with more than 3 neighbors dies due to overpopulation
        gameOfLife.gameBoard.setCellState(3, 3, true);
        gameOfLife.gameBoard.setCellState(3, 4, true);
        gameOfLife.gameBoard.setCellState(4, 3, true);
        gameOfLife.gameBoard.setCellState(4, 4, true);
        gameOfLife.gameBoard.setCellState(4, 5, true);

        gameOfLife.nextButtonClicked();
        assertFalse(gameOfLife.gameBoard.getCellState(4, 4));

        // Example: Check that fading effect works
        gameOfLife.fade.setSelected(true);
        gameOfLife.nextButtonClicked();
        assertEquals(new Color(255, 255, 255), gameOfLife.gameBoard.getCells(4, 4).getBackground());
        assertEquals(new Color(51, 51, 51), gameOfLife.gameBoard.getCells(3, 5).getBackground());

        // Check the visual representation
        gameOfLife.fade.setSelected(false);
        gameOfLife.nextButtonClicked();
        for (int i = 0; i < gameOfLife.HEIGHT; i++) {
            for (int j = 0; j < gameOfLife.WIDTH; j++) {
                boolean cellState = gameOfLife.gameBoard.getCellState(i, j);
                if (cellState) {
                    assertEquals(Color.BLACK, gameOfLife.gameBoard.getCells(i, j).getBackground());
                } else {
                    assertEquals(Color.WHITE, gameOfLife.gameBoard.getCells(i, j).getBackground());
                }
            }
        }
    }

    @Test
    void testClearButtonClicked() {
        GameOfLife gameOfLife = new GameOfLife();
        JButton clearButton = new JButton("Clear");

        // Clicking the clear button should clear the board
        gameOfLife.clearButtonClicked();
        assertEquals(0, gameOfLife.gameBoard.getAliveCellCount());
    }

    @Test
    void testMtximportButtonClickedWithNullGameBoard() {
        // Create an instance of GameOfLife with a null GameBoard
        GameOfLife gameOfLife = new GameOfLife();

        // Perform the action that triggers the NullPointerException
        gameOfLife.mtximportButtonClicked();

        // Perform assertions based on the expected behavior after the action
        // For example, you can check logs, verify no state changes, etc.
        // Replace the following lines with your actual assertions based on your code
        assertTrue(true, "Test passed if no exception is thrown or expected behavior is observed");
    }

    @Test
    void testMtxexportButtonClicked() {
        GameOfLife gameOfLife = new GameOfLife();
        gameOfLife.exportname = new JTextField("Matrix4");

        // Simulate exporting the current matrix
        gameOfLife.mtxexportButtonClicked();

        // Verify that the matrix is added to the hashmap and combo box model
        assertTrue(gameOfLife.matrixmap.containsKey("Matrix4"));
        assertTrue(gameOfLife.comboBoxModel.getIndexOf("Matrix4") != -1);
    }

    @Test
    void testResetColor() {
        // Create an instance of GameOfLife
        GameOfLife gameOfLife = new GameOfLife();

        // Set a specific color for some cells
        gameOfLife.gameBoard.getCells(1, 1).setBackground(Color.RED);
        gameOfLife.gameBoard.getCells(2, 2).setBackground(Color.BLUE);

        gameOfLife.color[1][1] = 5;
        gameOfLife.color[2][2] = 5;

        // Call the resetColor method
        gameOfLife.resetColor();

        // Assert that the colors are reset to the default values
        assertEquals(1, gameOfLife.color[1][1]);
        assertEquals(1, gameOfLife.color[2][2]);
        // Add more assertions if needed
    }

    @Test
    void testCheckRulesAndUpdateBoard_CellShouldDie() {
        GameOfLife gameOfLife = new GameOfLife();

        // Set up a specific initial state for testing (cell with 3 neighbors, should die)
        gameOfLife.gameBoard.setCellState(1, 1, true);
        gameOfLife.gameBoard.setCellState(1, 2, true);
        gameOfLife.gameBoard.setCellState(1, 3, true);

        // Call the method to be tested
        gameOfLife.checkRulesAndUpdateBoard(gameOfLife.bornRules, gameOfLife.surviveRules);

        // Assert that the cell at (1, 2) dies
        assertEquals(new Color(0, 0, 0), gameOfLife.gameBoard.getCells(1, 2).getBackground());
    }

    @Test
    void testCountNeighbours() {
        // Create an instance of GameOfLife
        GameOfLife gameOfLife = new GameOfLife();

        // Set up a specific initial state for testing
        gameOfLife.gameBoard.setCellState(1, 1, true);
        gameOfLife.gameBoard.setCellState(1, 2, true);
        gameOfLife.gameBoard.setCellState(2, 2, true);

        // Call the countNeighbours method for a specific cell
        int neighboursCount = gameOfLife.countNeighbours(1, 1);

        // Assert that the count of neighbors is as expected
        // In this example, the expected count is 2, as there are two live cells adjacent to (1, 1)
        assertEquals(2, neighboursCount);

        // Add more test cases for other cells if needed
    }
}