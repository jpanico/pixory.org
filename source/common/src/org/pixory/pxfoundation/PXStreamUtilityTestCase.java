// $Id: PXStreamUtilityTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004-2005 Joe Panico
//
// This program is free software; you can redistribute it and/or modify
// it under the terms of the GNU General Public License, version 2, as
// published by the Free Software Foundation.
//
// This program is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxfoundation;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Random;

import junit.framework.TestCase;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXStreamUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXStreamUtilityTestCase.class);

	public PXStreamUtilityTestCase(String name)
	{
		super( name);
	}

	public void testReadFully() throws IOException
	{
		byte[] aByteArray = new byte[256];
		Random aRandom = new Random();

		aRandom.nextBytes( aByteArray);

		ByteArrayInputStream anInputStream = new ByteArrayInputStream( aByteArray);

		byte[] someTestBytes = PXStreamUtility.readFully( anInputStream);

		assertTrue( Arrays.equals( aByteArray, someTestBytes));
	}
	
	public void testReadFullyAsString() throws IOException
	{
		String searchString = "ありがと";
		File currentDir = PXFileUtility.getCurrentDirectory();
		File testDataDir = new File( currentDir, PXFoundationTestSuite.TEST_DATA_DIR_NAME);
		File testFile = new File(testDataDir, "arigato.html");
		InputStream inputStream = new FileInputStream(testFile);
		
		String result = PXStreamUtility.readFullyAsString(inputStream, "UTF-8");
		
		assertNotNull( result);
		
		assertTrue( StringUtils.contains(result, searchString));		
	}
}