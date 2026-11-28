package com.rahulshinde.automation.common;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public final class ExcelDataUtils {
	private ExcelDataUtils() {
	}

	public static String readCell(Path file, String sheetName, int rowIndex, int columnIndex) throws IOException {
		try (InputStream input = Files.newInputStream(file); Workbook workbook = WorkbookFactory.create(input)) {
			Sheet sheet = requireSheet(workbook, sheetName);
			Row row = sheet.getRow(rowIndex);
			Cell cell = row == null ? null : row.getCell(columnIndex);
			return cell == null ? "" : new DataFormatter().formatCellValue(cell);
		}
	}

	public static List<String> readColumn(Path file, String sheetName, int columnIndex) throws IOException {
		List<String> values = new ArrayList<>();
		try (InputStream input = Files.newInputStream(file); Workbook workbook = WorkbookFactory.create(input)) {
			Sheet sheet = requireSheet(workbook, sheetName);
			DataFormatter formatter = new DataFormatter();
			for (int rowIndex = sheet.getFirstRowNum(); rowIndex <= sheet.getLastRowNum(); rowIndex++) {
				Row row = sheet.getRow(rowIndex);
				Cell cell = row == null ? null : row.getCell(columnIndex);
				values.add(cell == null ? "" : formatter.formatCellValue(cell));
			}
		}
		return values;
	}

	public static void writeCell(Path file, String sheetName, int rowIndex, int columnIndex, String value)
			throws IOException {
		Path absoluteFile = file.toAbsolutePath();
		Path temporary = Files.createTempFile(absoluteFile.getParent(), "workbook-", ".xlsx");
		try {
			try (Workbook workbook = WorkbookFactory.create(absoluteFile.toFile())) {
				Sheet sheet = requireSheet(workbook, sheetName);
				Row row = sheet.getRow(rowIndex);
				if (row == null)
					row = sheet.createRow(rowIndex);
				Cell cell = row.getCell(columnIndex);
				if (cell == null)
					cell = row.createCell(columnIndex);
				cell.setCellValue(value);
				try (OutputStream output = Files.newOutputStream(temporary)) {
					workbook.write(output);
				}
			}
			try {
				Files.move(temporary, absoluteFile, StandardCopyOption.REPLACE_EXISTING,
						StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(temporary, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
			}
		} finally {
			Files.deleteIfExists(temporary);
		}
	}

	private static Sheet requireSheet(Workbook workbook, String sheetName) {
		Sheet sheet = workbook.getSheet(sheetName);
		if (sheet == null)
			throw new IllegalArgumentException("Workbook does not contain sheet: " + sheetName);
		return sheet;
	}
}
