//package com.ilogic.microservices.auth.service.file.parser;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//import com.google.gson.Gson;
// 
//public class Testing {
// 
//	private String path;
//	private Integer sheetIdx = 0;
//	private Integer startRow = 2;
//	private List<Integer> colIndexes = Arrays.asList(1,2,3,4,5,6,7,8);
//	
//    public static void main(String[] args) throws IOException {
//        final String path = "D:\\working\\documents\\Oriflame\\Orders_From_Oriflame\\200806_02.xlsx";
//        
//        OriflameExcelParser oriflameExcelParser = new OriflameExcelParser(path);
//        
//        Integer sheetIdx = oriflameExcelParser.getSheetIdx();
//        Integer startRow = oriflameExcelParser.getStartRow();
//        List<Integer> colIndexes = oriflameExcelParser.getColIndexes();
//        ExcelDataWrapper excelDataWrapper = ExcelUtils.readExcel(path, sheetIdx, startRow, colIndexes);
//        
//        if(excelDataWrapper.isSuccess()) {
//        	String outputFormat = "%s;%s;%s;%s;%s;%s;;%s";
//        	List<String> outputData = oriflameExcelParser.output(excelDataWrapper.getData(), outputFormat);
//			for (String output : outputData) {
//				System.out.println(output);
//			}
//        }
////        
////        List<String> outputData = new ArrayList<>();
////        String outputFormat = "%s;%s;%s;%s;%s;%s;;%s";
////        if(excelDataWrapper.isSuccess()) {
////        	List<List<String>> data = excelDataWrapper.getData();
////        	for(List<String> row : data) {
////        		String formattedRow = String.format(outputFormat, row.toArray());
////        		outputData.add(formattedRow);
////        	}
////        }
////        
//////        System.out.println(new Gson().toJson(outputData));
////        for(String output : outputData) {
////        	System.out.println(output);
////        }
////        
//////        String output = String.format("%s;%s;%s", Arrays.asList(1,2,3).toArray());
//////		System.out.println(output);
//		
//    }
// 
//}
