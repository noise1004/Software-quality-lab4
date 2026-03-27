package com.ontariotechu.sofe3980U;
import java.io.FileReader; 
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 */
public class App 
{
    public static void main( String[] args )
    {
        String filePath = "model.csv";
        FileReader filereader;
        List<String[]> allData;
        try {
            filereader = new FileReader(filePath); 
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build(); 
            allData = csvReader.readAll();
        }
        catch(Exception e) {
            System.out.println("Error reading the CSV file");
            return;
        }

        // Initialize confusion matrix (5x5 for classes 1-5)
        int[][] confusionMatrix = new int[5][5];
        double totalCE = 0.0;
        int count = 0;

        for (String[] row : allData) { 
            int y_true = Integer.parseInt(row[0]);
            float[] y_predicted = new float[5];

            for (int i = 0; i < 5; i++) {
                y_predicted[i] = Float.parseFloat(row[i + 1]);
            }

            // Calculate Cross-Entropy for this sample
            // CE = -log(probability of the true class)
            double ce = -Math.log(y_predicted[y_true - 1]);
            totalCE += ce;

            // Determine predicted class (argmax of predicted probabilities)
            int y_hat = 0;
            for (int i = 1; i < 5; i++) {
                if (y_predicted[i] > y_predicted[y_hat]) {
                    y_hat = i;
                }
            }

            // Update confusion matrix
            // Rows = predicted (y^), Columns = actual (y)
            confusionMatrix[y_hat][y_true - 1]++;
            count++;
        }

        // Calculate mean CE
        double meanCE = totalCE / count;

        // Print CE
        System.out.printf("CE =%.7f%n", meanCE);

        // Print Confusion Matrix
        System.out.println("Confusion matrix");
        System.out.printf("%15s %8s %8s %8s %8s%n", "y=1", "y=2", "y=3", "y=4", "y=5");
        for (int i = 0; i < 5; i++) {
            System.out.printf("    y^=%d", (i + 1));
            for (int j = 0; j < 5; j++) {
                System.out.printf("%8d", confusionMatrix[i][j]);
            }
            System.out.println();
        }
    }
}