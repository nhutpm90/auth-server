package com.ilogic.microservices.auth.service.file.parser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OriflameExcelParser {

	private Integer sheetIdx;
	private Integer startRow;
	private List<Integer> colIndexes;

	private Map<Integer, Map<String, String>> dataMapping;

	private String outputFormat;

	private List<String> data;
	
	public OriflameExcelParser() {
		this.sheetIdx = 0;
		this.startRow = 2;
		this.colIndexes = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
		
		this.dataMapping = new HashMap<Integer, Map<String,String>>();
		Map<String, String> rowMapping = new HashMap<>();
		rowMapping.put("iLogic-Oriflame1", "HPN-02");
		rowMapping.put("iLogic-Oriflame2", "HPN-03");
		this.dataMapping.put(4, rowMapping);
		
		this.outputFormat = "%s;%s;%s;%s;%s;%s;;%s";
	}
	
	public List<String> output(List<List<String>> data, String outputFormat) {
		List<String> outputData = new ArrayList<>();
    	for(List<String> row : data) {
    		for(int colIdx=0; colIdx<row.size(); colIdx++) {
    			if(dataMapping.containsKey(colIdx)) {
    				Map<String, String> colMapping = dataMapping.get(colIdx);
    				String mappedData = colMapping.get(row.get(colIdx));
    				if(mappedData != null) {
    					row.set(colIdx, mappedData);
    				}
    			}
    		}
    	}
    	
    	for(List<String> row : data) {
    		String formattedRow = String.format(outputFormat, row.toArray());
    		outputData.add(formattedRow);
    	}
		
    	return outputData;
	}

	public Integer getSheetIdx() {
		return sheetIdx;
	}

	public void setSheetIdx(Integer sheetIdx) {
		this.sheetIdx = sheetIdx;
	}

	public Integer getStartRow() {
		return startRow;
	}

	public void setStartRow(Integer startRow) {
		this.startRow = startRow;
	}

	public List<Integer> getColIndexes() {
		return colIndexes;
	}

	public void setColIndexes(List<Integer> colIndexes) {
		this.colIndexes = colIndexes;
	}

	public Map<Integer, Map<String, String>> getDataMapping() {
		return dataMapping;
	}

	public void setDataMapping(Map<Integer, Map<String, String>> dataMapping) {
		this.dataMapping = dataMapping;
	}

	public String getOutputFormat() {
		return outputFormat;
	}

	public void setOutputFormat(String outputFormat) {
		this.outputFormat = outputFormat;
	}

	public List<String> getData() {
		return data;
	}

	public void setData(List<String> data) {
		this.data = data;
	}
}
