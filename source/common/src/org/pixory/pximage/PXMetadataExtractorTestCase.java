// $Id: PXMetadataExtractorTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
import java.util.Map;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXMetadataExtractorTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXMetadataExtractorTestCase.class);

	private static final String TEST_DATA_DIRECTORY_NAME = "test.data";
	private static final String TEST_IMAGE_NAME = "test.jpg";

	private static File _testDataDirectory;

	public PXMetadataExtractorTestCase(String name)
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

	public void testExtractMetadata() throws Exception
	{
		File imageFile = getTestImageFile();
		PXFileImage image = new PXFileImage( imageFile);

		Map metadata = PXMetadataExtractor.extractMetadata( image);

		LOG.debug( "imageMetadata: " + metadata);

		assertNotNull( metadata);

		assertEquals(
			"upper left",
			metadata.get( PXImageMetadata.EXTENDED_ORIENTATION_KEY));
		assertEquals(
			"sRGB",
			metadata.get( PXImageMetadata.EXTENDED_COLORSPACE_KEY));
		assertEquals(
			"1/30",
			metadata.get( PXImageMetadata.EXTENDED_EXPOSURE_TIME_KEY));
	}
}