// $Id: PXImageReaderUtilityTestCase.java,v 1.2 2004/11/16 15:29:39 jpanico Exp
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

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXImageReaderUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXImageReaderUtilityTestCase.class);

	private static final String TEST_DATA_DIRECTORY_NAME = "test.data";
	private static final String TEST_IMAGE_NAME = "test.JPG";

	private static File _testDataDirectory;

	public PXImageReaderUtilityTestCase(String name)
	{
		super( name);
	}

	public static File getCurrentDirectory()
	{
		String aCurrentPath = System.getProperty( "user.dir");

		return new File( aCurrentPath);
	}

	public static File getTestDataDirectory()
	{
		if (_testDataDirectory == null)
		{
			File aCurrentDir = getCurrentDirectory();

			_testDataDirectory = new File( aCurrentDir, TEST_DATA_DIRECTORY_NAME);
		}
		return _testDataDirectory;
	}

	public static File getTestImageFile()
	{
		File getTestImageFile = null;
		File aTestDataDir = getTestDataDirectory();

		if (aTestDataDir != null)
		{
			getTestImageFile = new File( aTestDataDir, TEST_IMAGE_NAME);
		}
		return getTestImageFile;
	}

	public void testGetDestinationRegion() throws IOException
	{
		File anImageFile = getTestImageFile();
		BufferedImage aSourceImage = ImageIO.read( anImageFile);

		assertNotNull( aSourceImage);

		int aTestWidth = 2 * aSourceImage.getWidth();
		int aTestHeight = 2 * aSourceImage.getWidth();
		int aTestType = aSourceImage.getType();

		BufferedImage aTestBuffer = new BufferedImage(
			aTestWidth,
			aTestHeight,
			aTestType);
		ImageReadParam anImageReadParam = new ImageReadParam();

		anImageReadParam.setSourceSubsampling( 4, 4, 0, 0);

		Rectangle aDestinationRegion = PXImageReaderUtility.getDestinationRegion(
			anImageReadParam,
			aSourceImage.getWidth(),
			aSourceImage.getHeight(),
			aTestBuffer);

		Rectangle anExpectedRectangle = new Rectangle( 0, 0, 320, 240);

		assertEquals( anExpectedRectangle, aDestinationRegion);
	}
}