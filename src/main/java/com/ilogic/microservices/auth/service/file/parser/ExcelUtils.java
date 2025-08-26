package com.ilogic.microservices.auth.service.file.parser;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtils {

	public static ExcelDataWrapper readExcel(InputStream inputStream, 
			Integer sheetIdx, Integer startRow, List<Integer> colIndexes) throws IOException {
		boolean success = true;
		List<Integer> errorRows = new ArrayList<>();
		List<List<String>> data = new ArrayList<>();

		Workbook workbook = new XSSFWorkbook(inputStream);
		Sheet sheet = workbook.getSheetAt(sheetIdx);

		// Get all rows
		Iterator<Row> iterator = sheet.iterator();
		while (iterator.hasNext()) {
			Row row = iterator.next();
			int rowNum = row.getRowNum();
			if (rowNum < startRow) {
				continue;
			}
			boolean result = false;
			List<String> rowData = new ArrayList<>();
			try {
				for (Integer colIdx : colIndexes) {
					try {
						Cell cell = row.getCell(colIdx);
						Object cellValue = getCellValue(cell);
						if(cellValue != null && !cellValue.toString().isEmpty()) {
							rowData.add(cellValue.toString().trim());
						} else {
							result = true;
							break;
						}
					} catch (Exception ex) {
						ex.printStackTrace();
						result = true;
						success = false;
						break;
					}
				}
			} catch (Exception ex) {
				result = true;
				success = false;
				ex.printStackTrace();
			}
			if (result) {
				errorRows.add(rowNum);
			} else {
				data.add(rowData);
			}
		}

		workbook.close();
		inputStream.close();

		ExcelDataWrapper result = new ExcelDataWrapper();
		result.setSuccess(success);
		result.setData(data);
		result.setErrorRows(errorRows);
		return result;
	}

	public static ExcelDataWrapper readExcel(String path, 
			Integer sheetIdx, Integer startRow, List<Integer> colIndexes) throws IOException {
		InputStream inputStream = new FileInputStream(new File(path));
		return readExcel(inputStream, sheetIdx, startRow, colIndexes);
	}

	private static Object getCellValue(Cell cell) {
		CellType cellType = cell.getCellTypeEnum();
		Object cellValue = null;
		switch (cellType) {
		case BOOLEAN:
			cellValue = cell.getBooleanCellValue();
			break;
		case FORMULA:
			CellAddress  cellAddress = cell.getAddress();
			try {
				cellValue =  new DecimalFormat("#").format(cell.getNumericCellValue());
				if(cellAddress.formatAsString().indexOf("D")==0) {
					cellValue = "0"+ cellValue;
				}
			} catch (Exception ex) {
				cellValue =  cell.getStringCellValue();
			}
			break;
		case NUMERIC:
			cellValue = new DecimalFormat("#").format(cell.getNumericCellValue());
			break;
		case STRING:
			cellValue = cell.getStringCellValue();
			break;
		case _NONE:
		case BLANK:
		case ERROR:
			break;
		default:
			break;
		}
		return cellValue;
	}
}
