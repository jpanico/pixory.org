// $Id: PXImageWriterUtilityTestCase.java,v 1.2 2004/11/16 15:29:38 jpanico Exp
// $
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

package org.pixory.pximage;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;

public class PXImageWriterUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXImageWriterUtilityTestCase.class);

	private static final String TEST_DATA_DIRECTORY_NAME = "test.data";
	private static final String TEST_IMAGE_NAME = "test.JPG";

	private static File _testDataDirectory;

	public PXImageWriterUtilityTestCase(String name)
	{
		super( name);
	}

	public static File getCurrentDirectory()
	{
		String aCurrentPath = System.getProperty( "user.dir");

		return new File( aCurrentPath);
	}

	/**
	 * @return a new empty RGB BufferedImage
	 *  
	 */
	public static BufferedImage getTestImage()
	{
		return new BufferedImage( 100, 100, BufferedImage.TYPE_INT_RGB);
	}

	/**
	 * tests writing to a non-existent directory
	 */
	public void testWrite() throws IOException
	{
		BufferedImage anImage = getTestImage();
		File theCurrentDir = getCurrentDirectory();
		File anOutputFile = new File( theCurrentDir, "testWrite.jpg");

		PXImageWriterUtility.write( anImage, "jpg", anOutputFile);

		assertTrue( anOutputFile.exists());
		assertTrue( anOutputFile.delete());

		File aNonExistentDirectory = new File( theCurrentDir, "does_not_exist");
		anOutputFile = new File( aNonExistentDirectory, "testWrite.jpg");

		PXImageWriterUtility.write( anImage, "jpg", anOutputFile);

		assertTrue( anOutputFile.exists());
		assertTrue( PXFileUtility.delete( aNonExistentDirectory));
	}
}