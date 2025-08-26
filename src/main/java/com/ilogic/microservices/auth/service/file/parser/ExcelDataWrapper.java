package com.ilogic.microservices.auth.service.file.parser;

import java.util.List;

public class ExcelDataWrapper {

	private boolean success;
	private List<List<String>> data;
	private List<Integer> errorRows;

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public List<List<String>> getData() {
		return data;
	}

	public void setData(List<List<String>> data) {
		this.data = data;
	}

	public List<Integer> getErrorRows() {
		return errorRows;
	}

	public void setErrorRows(List<Integer> errorRows) {
		this.errorRows = errorRows;
	}

}
