// $Id: PXImageManagerTestCase.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;

public class PXImageManagerTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXImageManagerTestCase.class);

	private static final String TEST_DATA_DIRECTORY_NAME = "test.data";
	private static final String TEST_IMAGE_NAME = "test.jpg";
	private static final String TEST_THUMBNAIL_NAME = "thumbnail_test.JPG";
	private static final String IMAGE_DIRECTORY_NAME = "_images_";
	private static final String THUMBNAIL_DIRECTORY_NAME = "_thumbnails_";
	private static final int THUMBNAIL_SIZE = 100;

	private static File _testDataDirectory;
	private static File _imageDirectory;
	private static File _thumbnailDirectory;
	private static File _testThumbnailFile;
	private static PXImageManager _imageManager;

	public PXImageManagerTestCase(String name)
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

	public static File getImageDirecotry()
	{
		if (_imageDirectory == null)
		{
			File aCurrentDir = getCurrentDirectory();
			_imageDirectory = new File( aCurrentDir, IMAGE_DIRECTORY_NAME);
		}
		return _imageDirectory;
	}

	public static File getThumbnailDirectory()
	{
		if (_thumbnailDirectory == null)
		{
			File aCurrentDir = getCurrentDirectory();
			_thumbnailDirectory = new File( aCurrentDir, THUMBNAIL_DIRECTORY_NAME);
		}
		return _thumbnailDirectory;
	}

	public static File getTestThumbnailFile()
	{
		if (_testThumbnailFile == null)
		{
			File aTestDataDirectory = getTestDataDirectory();

			_testThumbnailFile = new File( aTestDataDirectory, TEST_THUMBNAIL_NAME);
		}
		return _testThumbnailFile;
	}

	public static PXImageManager getImageManager()
		throws PXImageManagerException
	{
		if (_imageManager == null)
		{
			File anImageDirectory = getImageDirecotry();
			File aThumbnailDirectory = getThumbnailDirectory();

			_imageManager = new PXImageManager(
				anImageDirectory,
				aThumbnailDirectory);
		}
		return _imageManager;
	}

	private static int getMaxDimension(PXImage image)
	{
		int getMaxDimension = -1;

		if (image != null)
		{
			try
			{
				int aWidth = image.getWidth();
				int aHeight = image.getHeight();

				getMaxDimension = (aWidth > aHeight) ? aWidth : aHeight;
			}
			catch (PXImageException e)
			{
				LOG.warn( null, e);
			}
		}
		return getMaxDimension;
	}

	protected void setUp()
	{
		File aTestDataDirectory = getTestDataDirectory();
		File aTestSource = new File( aTestDataDirectory, TEST_IMAGE_NAME);
		File anImageDirectory = getImageDirecotry();
		File aTestDestination = new File( anImageDirectory, TEST_IMAGE_NAME);

		try
		{
			anImageDirectory.mkdir();
			PXFileUtility.copyFile( aTestSource, aTestDestination);
		}
		catch (Exception e)
		{
			fail( e.toString());
		}
	}

	protected void tearDown()
	{
		File anImageDirectory = getImageDirecotry();
		File aThumbnailDirectory = getThumbnailDirectory();

		if (!PXFileUtility.delete( anImageDirectory))
		{
			fail( "delete failed on: " + anImageDirectory);
		}
		if (!PXFileUtility.delete( aThumbnailDirectory))
		{
			//fail("delete failed on: " + aThumbnailDirectory);
		}

		_imageDirectory = null;
		_imageManager = null;
		_testDataDirectory = null;
		_testThumbnailFile = null;
		_thumbnailDirectory = null;

	}

	public void testDirectThumbnail() throws Exception
	{
		PXImageManager anImageManager = getImageManager();
		PXThumbnailParam aThumbnailParam = new PXThumbnailParam(
			THUMBNAIL_SIZE,
			PXImageRotator.ROTATE_0);

		PXFileImage aThumbnailImage = anImageManager.getThumbnailFileForImageNamed(
			TEST_IMAGE_NAME,
			aThumbnailParam);

		assertNotNull( aThumbnailImage);
		assertTrue( aThumbnailImage.getLength() > 0);

		int aThumbMaxSize = getMaxDimension( aThumbnailImage);
		assertEquals( THUMBNAIL_SIZE, aThumbMaxSize);

		File aThumbnailFile = aThumbnailImage.getFile();

		assertNotNull( aThumbnailFile);
		assertTrue( aThumbnailFile.isFile());

		BufferedImage anImage = PXImageReaderUtility.read( aThumbnailFile);

		assertNotNull( anImage);
		assertEquals( aThumbnailImage.getWidth(), anImage.getWidth());
		assertEquals( aThumbnailImage.getHeight(), anImage.getHeight());

		aThumbnailImage.close();

		// now test that second request for same thumbnail gets served from
		// cache
		long theThumbnailCreated = aThumbnailFile.lastModified();

		File anImageDirectory = getImageDirecotry();
		File aThumbnailDirectory = getThumbnailDirectory();

		anImageManager = new PXImageManager(
			anImageDirectory,
			aThumbnailDirectory);
		aThumbnailImage = anImageManager.getThumbnailFileForImageNamed(
			TEST_IMAGE_NAME,
			aThumbnailParam);

		aThumbnailFile = aThumbnailImage.getFile();

		assertNotNull( aThumbnailFile);

		long theThumbnailLastModified = aThumbnailFile.lastModified();

		assertEquals( theThumbnailCreated, theThumbnailLastModified);

		aThumbnailImage.close();
	}

	/**
	 * N.B. PXManagedThumbnails are always created in the default thumbnail
	 * directory of the ImageManager (under the imageDirectory)
	 */
	public void testDeferredThumbnail() throws Exception
	{
		File anImageDirectory = getImageDirecotry();
		File aThumbnailDirectory = new File(
			anImageDirectory,
			THUMBNAIL_DIRECTORY_NAME);

		PXImageManager anImageManager = new PXImageManager(
			anImageDirectory,
			aThumbnailDirectory);

		PXThumbnailParam aThumbnailParam = new PXThumbnailParam(
			THUMBNAIL_SIZE,
			PXImageRotator.ROTATE_0);

		PXImage aThumbnail = anImageManager.getThumbnailForImageNamed(
			TEST_IMAGE_NAME,
			aThumbnailParam);

		assertNotNull( aThumbnail);
		assertEquals( PXManagedThumbnail.class, aThumbnail.getClass());

		assertTrue( !aThumbnailDirectory.exists());

		aThumbnail.getPath();

		assertEquals( "image/jpeg", aThumbnail.getMIMEType());
		assertEquals( THUMBNAIL_SIZE, getMaxDimension( aThumbnail));

		assertTrue( !aThumbnailDirectory.exists());

		// this triggers actual thumbnail generation
		assertTrue( aThumbnail.getLength() > 0);
		assertTrue( aThumbnailDirectory.isDirectory());
		assertTrue( !PXFileUtility.isDirectoryEmpty( aThumbnailDirectory));

		aThumbnail.close();
	}

}