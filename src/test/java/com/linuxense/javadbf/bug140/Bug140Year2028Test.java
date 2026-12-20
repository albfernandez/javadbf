package com.linuxense.javadbf.bug140;

import java.io.File;
import java.io.InputStream;
import java.util.Calendar;
import java.util.Date;

import org.junit.Assert;
import org.junit.Test;

import com.linuxense.javadbf.DBFReader;
import com.linuxense.javadbf.DBFRow;
import com.linuxense.javadbf.DBFUtils;

public class Bug140Year2028Test {
	

	
	public Bug140Year2028Test() {
		super();
	}
	
	@Test
	public void test2026() throws Exception {
		testModificationDateHeader(2026);
	}
	
	@Test
	public void test2027() throws Exception {
		testModificationDateHeader(2027);
	}
	
	@Test
	public void test2028() throws Exception {
		testModificationDateHeader(2028);
	}
	@Test
	public void test2029() throws Exception {
		testModificationDateHeader(2029);
	}
	@Test
	public void test2030() throws Exception {
		testModificationDateHeader(2030);
	}

	private void testModificationDateHeader(int year) throws Exception {
		File srcDir = new File("src/test/resources/bug-140-year-2028");
		File file = new File(srcDir, "date_" + year + ".dbf");
		
		
		InputStream is = null;
		DBFReader reader = null;
		
		try {
			is = new java.io.FileInputStream(file);
			reader = new com.linuxense.javadbf.DBFReader(is);
			
			DBFRow row = reader.nextRow();
			Assert.assertNotNull(row);
			Date d1 = row.getDate("DATE");
			DBFRow row2 = reader.nextRow();
			Date d2 = row2.getDate("DATE");
			Assert.assertEquals(year, getYearFromDate(d1));
			Assert.assertEquals(2027, getYearFromDate(d2));
			Date mod = reader.getLastModificationDate();
			Assert.assertNotNull(mod);
			Assert.assertEquals(year, getYearFromDate(mod));
			String str = reader.toString();
			String[] parts = str.split("/");
			Assert.assertEquals(year, Integer.parseInt(parts[0]));
			
		} catch (Exception e) {
			Assert.fail("Failed to read DBF file: " + file.getName() + " - " + e.getMessage());
		}
		finally {
			DBFUtils.close(reader);
			DBFUtils.close(is);
		}
		
	}
	
	private int getYearFromDate(Date date) {
		if (date == null) {
			return -1;
		}
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		return cal.get(Calendar.YEAR);
	}
	

	
	
		
			
}
