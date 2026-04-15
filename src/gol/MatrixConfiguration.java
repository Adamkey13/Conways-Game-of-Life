package gol;

public class MatrixConfiguration {
    private String matrixName;
    private boolean[][] matrix;

    /**
     * mátrixkonfiguráció tárolása
     * @param matrixName mátrixkonfigurációhoz tartozó név
     * @param matrix mátrixkonfigurációhoz tartozó mátrix
     */
    public MatrixConfiguration(String matrixName, boolean[][] matrix) {
        this.matrixName = matrixName;
        this.matrix = matrix;
    }

    public String getMatrixName() {
        return matrixName;
    }

    public boolean[][] getMatrix() {
        return matrix;
    }
}
