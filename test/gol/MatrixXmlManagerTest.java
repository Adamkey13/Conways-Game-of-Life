package gol;

import gol.MatrixConfiguration;
import gol.MatrixXmlManager;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.*;

class MatrixXmlManagerTest {

    @Test
    void saveMatrixConfiguration() {
        // Create a sample matrix configuration
        boolean[][] matrix = {
                {true, false, true},
                {false, true, false},
                {true, false, true}
        };
        MatrixConfiguration matrixConfiguration = new MatrixConfiguration("SampleMatrix", matrix);

        // Save the matrix configuration
        MatrixXmlManager.saveMatrixConfiguration(matrixConfiguration.getMatrix(), matrixConfiguration.getMatrixName());

        // Check if the file was created
        File bigMatrixFile = new File(MatrixXmlManager.BIG_MATRIX_FILE_PATH);
        assertTrue(bigMatrixFile.exists(), "Big matrix file should be created");

        // Cleanup: Delete the file after the test
        bigMatrixFile.delete();
    }
}
