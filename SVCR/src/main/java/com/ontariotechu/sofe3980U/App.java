package com.ontariotechu.sofe3980U;


import java.io.FileReader; 
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App 
{
    public static void main( String[] args )
    {
		String filePath="model_1.csv";
		String filePath2= "model_2.csv";
		String filePath3= "model_3.csv";

		String bestMARE = "";
		String bestMAE = "";
		String bestMSE = "";

		FileReader filereader;
		List<String[]> allData;
		try{
			filereader = new FileReader(filePath); 
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build(); 
			allData = csvReader.readAll();
		}
		catch(Exception e){
			System.out.println( "Error reading the CSV file" );
			return;
		}
		double MSE=0;
		double MAE=0;
		double MARE=0;

		System.out.println("Evaluation of model_1.csv:");
		System.out.println("Mean Squared Error: " + MSE(allData));
		System.out.println("Mean Absolute Error: " + MAE(allData));
		System.out.println("Mean Absolute Relative Error: " + MARE(allData));
		System.out.println("-----------------------------");

		if(MSE(allData)<1000){
			MSE = MSE(allData);
			bestMSE = "model_1.csv";
		}
		if(MAE(allData)<30){
			MAE = MAE(allData);
			bestMAE = "model_1.csv";
		}
		 if(MARE(allData)<0.5){
			MARE = MARE(allData);
			bestMARE = "model_1.csv";
		}

		try{
			filereader = new FileReader(filePath2);
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		}
		catch(Exception e){
			System.out.println( "Error reading the CSV file" );
			return;
		}
		System.out.println("Evaluation of model_2.csv:");
		System.out.println("Mean Squared Error: " + MSE(allData));
		System.out.println("Mean Absolute Error: " + MAE(allData));
		System.out.println("Mean Absolute Relative Error: " + MARE(allData));
		System.out.println("-----------------------------");
		
		if(MSE(allData)<MSE){
			MSE = MSE(allData);
			bestMSE = "model_2.csv";
		}
		if(MAE(allData)<MAE){
			MAE = MAE(allData);
			bestMAE = "model_2.csv";
		}
		 if(MARE(allData)<MARE){
			MARE = MARE(allData);
			bestMARE = "model_2.csv";
		}

		try{
			filereader = new FileReader(filePath3);
			CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
			allData = csvReader.readAll();
		}
		catch(Exception e){
			System.out.println( "Error reading the CSV file" );
			return;
		}
		System.out.println("Evaluation of model_3.csv:");
		System.out.println("Mean Squared Error: " + MSE(allData));
		System.out.println("Mean Absolute Error: " + MAE(allData));
		System.out.println("Mean Absolute Relative Error: " + MARE(allData));
		System.out.println("-----------------------------");

		if(MSE(allData)<MSE){
			MSE = MSE(allData);
			bestMSE = "model_3.csv";
		}

		if(MAE(allData)<MAE){
			MAE = MAE(allData);
			bestMAE = "model_3.csv";
		}

		if(MARE(allData)<MARE){
			MARE = MARE(allData);
			bestMARE = "model_3.csv";
		}
		
		System.out.println("Best MSE: " + bestMSE + " with MSE: " + MSE);
		System.out.println("Best MAE: " + bestMAE + " with MAE: " + MAE);
		System.out.println("Best MARE: " + bestMARE + " with MARE: " + MARE);

    }


	static double MSE(List<String[]> data){
		double MSE=0;
		int count=0;
		for (String[] row : data) { 
			float y_true=Float.parseFloat(row[0]);
			float y_predicted=Float.parseFloat(row[1]);
			MSE+=Math.pow((y_true-y_predicted),2);

			count++;
			if (count==10){
				break;
			}
		}
		return MSE/data.size();
	}

	static double MAE(List<String[]> data){
		double MAE=0;
		int count=0;
		for (String[] row : data) { 
			float y_true=Float.parseFloat(row[0]);
			float y_predicted=Float.parseFloat(row[1]);
			MAE+=Math.abs(y_true-y_predicted);

			count++;
			if (count==10){
				break;
			}
		}
		return MAE/data.size();
	}

	static double MARE(List<String[]> data){
		double MARE=0;
		int count=0;
		for (String[] row : data) { 
			float y_true=Float.parseFloat(row[0]);
			float y_predicted=Float.parseFloat(row[1]);
			MARE+=Math.abs((y_true-y_predicted)/y_true);

			count++;
			if (count==10){
				break;
			}
		}
		return MARE/data.size();
	}


	static double BCE(List<String[]> data){
		double BCE=0;
		int count=0;
		for (String[] row : data) { 
			float y_true=Float.parseFloat(row[0]);
			float y_predicted=Float.parseFloat(row[1]);
			BCE+=-(y_true*Math.log(y_predicted)+(1-y_true)*Math.log(1-y_predicted));

			count++;
			if (count==10){
				break;
			}
		}
		return BCE/data.size();
	}
}

