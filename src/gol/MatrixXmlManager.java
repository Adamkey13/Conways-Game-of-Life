package gol;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.LinkedHashMap;

/**
 * mátrixok és xml kezelése
 */
public class MatrixXmlManager {

    public static final String BIG_MATRIX_FILE_PATH = "D:/3.felev/prog3/NHF/XML/big_matrix.xml";

    // Save matrix configuration to the big XML file

    /**
     * mátrix kimentése xml fájlba
     * @param matrix kimentendő mátrix
     * @param matrixName mátrix neve
     */
    public static void saveMatrixConfiguration(boolean[][] matrix, String matrixName) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();

            // Check if the big matrix file exists
            File bigMatrixFile = new File(BIG_MATRIX_FILE_PATH);
            Document document;
            Element rootElement;

            if (bigMatrixFile.exists()) {
                document = builder.parse(bigMatrixFile);
                rootElement = document.getDocumentElement();
            } else {
                document = builder.newDocument();
                rootElement = document.createElement("matrices");
                document.appendChild(rootElement);
            }

            Element matrixElement = document.createElement("matrix");
            rootElement.appendChild(matrixElement);

            Element nameElement = document.createElement("name");
            nameElement.appendChild(document.createTextNode(matrixName));
            matrixElement.appendChild(nameElement);

            Element rowsElement = document.createElement("rows");
            matrixElement.appendChild(rowsElement);

            for (boolean[] row : matrix) {
                Element rowElement = document.createElement("row");
                rowsElement.appendChild(rowElement);

                for (boolean cellValue : row) {
                    Element cellElement = document.createElement("cell");
                    cellElement.appendChild(document.createTextNode(String.valueOf(cellValue)));
                    rowElement.appendChild(cellElement);
                }
            }

            // Save the updated big matrix to the file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(document);

            StreamResult result = new StreamResult(bigMatrixFile);
            transformer.transform(source, result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * egész xml beolvasása
     * @return mátrixkonfiguráció
     */
    public static MatrixConfiguration readAllMatrices() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new File(BIG_MATRIX_FILE_PATH));

            NodeList matrixNodes = document.getElementsByTagName("matrix");

            if (matrixNodes.getLength() == 0) {
                System.out.println("No matrices found in the big matrix file.");
                return null;
            }

            int bigMatrixRows = 0;
            int bigMatrixCols = 0;

            for (int i = 0; i < matrixNodes.getLength(); i++) {
                Node matrixNode = matrixNodes.item(i);

                NodeList rowNodes = ((Element) matrixNode).getElementsByTagName("row");
                int rows = rowNodes.getLength();
                int cols = ((Element) rowNodes.item(0)).getElementsByTagName("cell").getLength();

                bigMatrixRows += rows;
                bigMatrixCols = Math.max(bigMatrixCols, cols);
            }

            boolean[][] bigMatrix = new boolean[bigMatrixRows][bigMatrixCols];

            int currentRow = 0;

            for (int i = 0; i < matrixNodes.getLength(); i++) {
                Node matrixNode = matrixNodes.item(i);

                NodeList rowNodes = ((Element) matrixNode).getElementsByTagName("row");
                int rows = rowNodes.getLength();
                int cols = ((Element) rowNodes.item(0)).getElementsByTagName("cell").getLength();

                for (int j = 0; j < rows; j++) {
                    Node rowNode = rowNodes.item(j);
                    NodeList cellNodes = ((Element) rowNode).getElementsByTagName("cell");

                    for (int k = 0; k < cols; k++) {
                        String cellValue = cellNodes.item(k).getTextContent();
                        bigMatrix[currentRow][k] = Boolean.parseBoolean(cellValue);
                    }

                    currentRow++;
                }
            }

            return new MatrixConfiguration("BigMatrix", bigMatrix);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    /**
     * egyesével szeparálva beolvassa a mátrixokat xmlből
     * @return LinkedHashMap<String, boolean[][]> mátrixnévvel és mátrixxal
     */
    public static LinkedHashMap<String, boolean[][]> readAllMatricesSeparately() {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new File(BIG_MATRIX_FILE_PATH));

            NodeList matrixNodes = document.getElementsByTagName("matrix");

            LinkedHashMap<String, boolean[][]> matricesMap = new LinkedHashMap<>();

            for (int i = 0; i < matrixNodes.getLength(); i++) {
                Node matrixNode = matrixNodes.item(i);

                String matrixName = ((Element) matrixNode).getElementsByTagName("name").item(0).getTextContent();

                NodeList rowNodes = ((Element) matrixNode).getElementsByTagName("row");
                int rows = rowNodes.getLength();
                int cols = ((Element) rowNodes.item(0)).getElementsByTagName("cell").getLength();

                boolean[][] matrix = new boolean[rows][cols];

                for (int j = 0; j < rows; j++) {
                    Node rowNode = rowNodes.item(j);
                    NodeList cellNodes = ((Element) rowNode).getElementsByTagName("cell");

                    for (int k = 0; k < cols; k++) {
                        String cellValue = cellNodes.item(k).getTextContent();
                        matrix[j][k] = Boolean.parseBoolean(cellValue);
                    }
                }

                matricesMap.put(matrixName, matrix);
            }

            return matricesMap;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    // Read a specific matrix by name

    /**
     * név szerint olvas be egy mátrixot
     * @param matrixName eszerint a név szerint
     * @return visszaadja a mátrixkonfigurációt ami megfelel a névnek
     */
    public static MatrixConfiguration readMatrixByName(String matrixName) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new File(BIG_MATRIX_FILE_PATH));

            NodeList matrixNodes = document.getElementsByTagName("matrix");

            for (int i = 0; i < matrixNodes.getLength(); i++) {
                Node matrixNode = matrixNodes.item(i);

                // Retrieve the matrix name from the XML
                String currentMatrixName = ((Element) matrixNode).getElementsByTagName("name").item(0).getTextContent();

                // Check if the current matrix has the desired name
                if (matrixName.equals(currentMatrixName)) {
                    NodeList rowNodes = ((Element) matrixNode).getElementsByTagName("row");
                    int rows = rowNodes.getLength();
                    int cols = ((Element) rowNodes.item(0)).getElementsByTagName("cell").getLength();

                    boolean[][] matrix = new boolean[rows][cols];

                    for (int j = 0; j < rows; j++) {
                        Node rowNode = rowNodes.item(j);
                        NodeList cellNodes = ((Element) rowNode).getElementsByTagName("cell");

                        for (int k = 0; k < cols; k++) {
                            String cellValue = cellNodes.item(k).getTextContent();
                            matrix[j][k] = Boolean.parseBoolean(cellValue);
                        }
                    }

                    return new MatrixConfiguration(matrixName, matrix);
                }
            }

            // Matrix with the specified name not found
            System.out.println("Matrix with name " + matrixName + " not found.");
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
