package com.linuxense.javadbf;

import java.io.File;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.linuxense.javadbf.utils.DBFUtils;

public class DBFWriterModDateTest {
	
	@TempDir
	protected File tempDir;
	
	public DBFWriterModDateTest() {
		super();
	}
	
	@Test
	public void testWrite1800() throws Exception {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.YEAR, 1800);
		cal.set(Calendar.MONTH, Calendar.JANUARY);
		cal.set(Calendar.DAY_OF_MONTH, 1);
		testWrite(cal, 1901, cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
	}
	
	@Test
	public void testWrite2200() throws Exception {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.YEAR, 2200);
		cal.set(Calendar.MONTH, Calendar.JANUARY);
		cal.set(Calendar.DAY_OF_MONTH, 1);
		testWrite(cal, 2155, cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
	}
	
	
	@Test
	public void testWrite2028() throws Exception {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.YEAR, 2028);
		cal.set(Calendar.MONTH, Calendar.JANUARY);
		cal.set(Calendar.DAY_OF_MONTH, 1);
		testWrite(cal, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
	}
	
	@Test
	public void testWrite2026() throws Exception {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.YEAR, 2026);
		cal.set(Calendar.MONTH, Calendar.JANUARY);
		cal.set(Calendar.DAY_OF_MONTH, 1);
		testWrite(cal, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
	}
	
	@Test
	public void testWrite2026December() throws Exception {
		Calendar cal = Calendar.getInstance();
		cal.set(Calendar.YEAR, 2026);
		cal.set(Calendar.MONTH, Calendar.DECEMBER);
		cal.set(Calendar.DAY_OF_MONTH, 1);
		testWrite(cal,cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
	}

	
	private void testWrite(Calendar calendar, int year, int month, int day) throws Exception {
		File f = File.createTempFile("bug140", ".dbf", tempDir);
		write(f, calendar);

		try (InputStream is = new java.io.FileInputStream(f); 
				DBFReader reader = new com.linuxense.javadbf.DBFReader(is)) {
			Date mod = reader.getLastModificationDate();
			Assertions.assertNotNull(mod);
			
			Assertions.assertEquals(year, getYearFromDate(mod));
			Assertions.assertEquals(month, getMonthFromDate(mod));
			Assertions.assertEquals(day, getDayFromDate(mod));
		}
		
	}
	
	private Integer getDayFromDate(Date mod) {
		if (mod == null) {
			return null;
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(mod);
		return cal.get(Calendar.DAY_OF_MONTH);
	}

	private Integer getMonthFromDate(Date mod) {
		if (mod == null) {
			return null;
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(mod);
		return cal.get(Calendar.MONTH) + 1;
	}

	private void write(File file, Calendar c) throws Exception {
		DBFWriter writer = null;
		try {
			writer = new DBFWriter(file);
			writer.setModificationDate(c);
			DBFField field = new DBFField();
			field.setName("emp_name"); // give a name to the field
			field.setType(DBFDataType.CHARACTER); // and set its type
			field.setLength(25); // and length of the field
			writer.setFields(new DBFField[] { field });
			writer.addRecord(new Object[] { "John Doe" });
		}
		finally {
			DBFUtils.close(writer);
		}
	}
	
	private Integer getYearFromDate(Date date) {
		if (date == null) {
			return null;
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		return cal.get(Calendar.YEAR);
	}

}
