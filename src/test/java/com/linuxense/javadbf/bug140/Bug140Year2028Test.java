package com.linuxense.javadbf.bug140;

import java.io.File;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.linuxense.javadbf.DBFReader;
import com.linuxense.javadbf.DBFRow;

public class Bug140Year2028Test {
	

	
	public Bug140Year2028Test() {
		super();
	}
	
	
	@ParameterizedTest
	@ValueSource(ints = {2026, 2027, 2028, 2029, 2030})		
	
	public void testModificationDateHeader(int year) throws Exception {
		File srcDir = new File("src/test/resources/bug-140-year-2028");
		File file = new File(srcDir, "date_" + year + ".dbf");
		
		
		try (InputStream is = new java.io.FileInputStream(file); 
				DBFReader reader = new com.linuxense.javadbf.DBFReader(is)) {
			
			DBFRow row = reader.nextRow();
			Assertions.assertNotNull(row, "Row should not be null for file: " + file.getName());
			Date d1 = row.getDate("DATE");
			DBFRow row2 = reader.nextRow();
			Date d2 = row2.getDate("DATE");
			Assertions.assertEquals(year, getYearFromDate(d1));
			Assertions.assertEquals(2027, getYearFromDate(d2));
			Date mod = reader.getLastModificationDate();
			Assertions.assertNotNull(mod);
			Assertions.assertEquals(year, getYearFromDate(mod));
			String str = reader.toString();
			String[] parts = str.split("/");
			Assertions.assertEquals(year, Integer.parseInt(parts[0]));
			
		} catch (Exception e) {
			Assertions.fail("Failed to read DBF file: " + file.getName(), e);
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
