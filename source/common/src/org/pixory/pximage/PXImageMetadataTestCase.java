// $Id: PXImageMetadataTestCase.java,v 1.2 2005/01/14 21:49:48 jpanico Exp $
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

import java.io.File;
import java.util.Locale;
import java.util.Map;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXImageMetadataTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXImageMetadataTestCase.class);

	private static final String TEST_DATA_DIRECTORY_NAME = "test.data";
	private static final String TEST_IMAGE_NAME = "test.jpg";

	private static File _testDataDirectory;

	public PXImageMetadataTestCase(String name)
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

	public void testMetadata() throws Exception
	{
		File imageFile = getTestImageFile();
		PXFileImage image = new PXFileImage( imageFile);
		// first try unlocalized, raw keys
		PXImageMetadata metadata = PXImageMetadata.extractMetadata( image);

		assertNotNull( metadata);

		LOG.debug( "metadata: " + metadata);

		assertTrue( metadata.hasExif().booleanValue());

		assertEquals(
			"upper left",
			metadata.getValue( PXImageMetadata.EXTENDED_ORIENTATION_KEY));
		assertEquals(
			"sRGB",
			metadata.getValue( PXImageMetadata.EXTENDED_COLORSPACE_KEY));
		assertEquals(
			"1/30",
			metadata.getValue( PXImageMetadata.EXTENDED_EXPOSURE_TIME_KEY));

		assertEquals( "File Date", metadata.getLocalizedKey(
			PXImageMetadata.BASIC_FILE_DATE_KEY,
			Locale.getDefault()));

		Map basicDisplayMap = metadata.getBasicDisplayMap( Locale.getDefault());

		assertNotNull( basicDisplayMap);
		assertEquals( "1280", basicDisplayMap.get( "Width"));

		Map extendedDisplayMap = metadata.getExtendedDisplayMap( Locale.getDefault());

		assertNotNull( extendedDisplayMap);
		LOG.debug( "extendedDisplayMap: " + extendedDisplayMap);

		assertEquals( "sRGB", extendedDisplayMap.get( "ColorSpace"));
		assertEquals( "1280", extendedDisplayMap.get( "Pixel X Dimension"));

		basicDisplayMap = metadata.getBasicDisplayMap( Locale.GERMANY);

		assertNotNull( basicDisplayMap);
		assertEquals( "1280", basicDisplayMap.get( "Breite"));

		extendedDisplayMap = metadata.getExtendedDisplayMap( Locale.GERMANY);

		assertNotNull( extendedDisplayMap);

		LOG.debug( "extendedDisplayMap: " + extendedDisplayMap);

		assertEquals( "sRGB", extendedDisplayMap.get( "Farbraum"));
		assertEquals( "4.50", extendedDisplayMap.get( "Brennweite"));
	}
}