// $Id: PXAlbumContentTestCase.java,v 1.4 2004/11/17 21:52:22 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004 Joe Panico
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

package org.pixory.pxmodel;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXExtensionFileFilter;
import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXObjectUtility;

import org.pixory.pximage.PXFileImage;
import org.pixory.pximage.PXImage;
import org.pixory.pximage.PXManagedThumbnail;

import org.pixory.pxmodel.types.PageOrdering;

public class PXAlbumContentTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXAlbumContentTestCase.class);

	private static final String TEMPORARY_ALBUM_NAME = "_album_";
	private static final String TEST_THUMBNAIL_NAME = "thumbnail_test.JPG";
	private static final int TEST_THUMBNAIL_SIZE = 100;

	private static File _testDataDirectory;
	private static File _testAlbumDirectory;

	public PXAlbumContentTestCase(String name)
	{
		super( name);
	}

	private static File getAlbumXMLFile(PXAlbumContent albumContent)
		throws IOException
	{
		File getAlbumXML = null;
		if (albumContent != null)
		{
			File anAlbumPath = albumContent.getAlbumPath();
			File anAlbumMetaDir = new File(
				anAlbumPath,
				PXAlbumContent.ALBUM_META_DIRECTORY);

			getAlbumXML = PXFileUtility.fileMatching( anAlbumMetaDir, ".*\\.alb");
		}
		return getAlbumXML;
	}

	private static File getTemporaryAlbumDirectory()
	{
		String aCurrentPath = System.getProperty( "user.dir");
		File aCurrentDir = new File( aCurrentPath);

		return new File( aCurrentDir, TEMPORARY_ALBUM_NAME);
	}

	public void testAlbumInitialization() throws IOException, PXAlbumException
	{
		File aTestAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		File aTemporaryAlbumDir = getTemporaryAlbumDirectory();
		FileFilter anImageFileFilter = PXFileFilters.getPXImageFileFilter();

		PXFileUtility.copyFilesFromDirectory(
			aTestAlbumDirectory,
			aTemporaryAlbumDir,
			anImageFileFilter);

		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTemporaryAlbumDir);
		File anAlbumXML = getAlbumXMLFile( anAlbumContent);

		assertNotNull( anAlbumXML);

		// schemaVersion2 introduced shareMethod property; make sure this
		// defaults properly
		assertEquals(
			PXAlbumContent.DEFAULT_SHARE_METHOD,
			anAlbumContent.getShareMethod());

		PXFileUtility.delete( aTemporaryAlbumDir);
	}

	public void testEmptyAlbumInitialization() throws Exception
	{
		File aRandomFileDirectory = PXModelTestSuite.getRandomFileDirectory();
		File aTemporaryAlbumDir = getTemporaryAlbumDirectory();
		// just need some arbitrary non-image files
		FileFilter anHTMLFileFilter = new PXExtensionFileFilter( "html");

		PXFileUtility.copyFilesFromDirectory(
			aRandomFileDirectory,
			aTemporaryAlbumDir,
			anHTMLFileFilter);

		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTemporaryAlbumDir);

		assertEquals( TEMPORARY_ALBUM_NAME, anAlbumContent.getDisplayName());
		assertTrue( anAlbumContent.getPhotoCount() == 0);

		File anAlbumXML = getAlbumXMLFile( anAlbumContent);

		assertNotNull( anAlbumXML);
		assertEquals(
			PageOrdering.IMAGEDATE,
			anAlbumContent.getExternalPageOrdering());
		PXFileUtility.delete( aTemporaryAlbumDir);
	}

	public void testAlbumRead() throws Exception
	{
		File aTestAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTestAlbumDirectory);

		assertEquals(
			anAlbumContent.getDisplayName(),
			PXModelTestSuite.TEST_ALBUM_NAME);
		assertTrue( anAlbumContent.getPhotoCount() == 4);
		assertEquals( anAlbumContent.getPhoto( 3).getName(), "04.jpg");

		assertTrue( anAlbumContent.getIsPublic().booleanValue());
		assertEquals(
			PXAlbumContent.PUBLIC_SHARE_METHOD,
			anAlbumContent.getShareMethod());
	}

	public void testPhotoImageFile() throws Exception
	{
		File anTestAlbumDir = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( anTestAlbumDir);
		PXPhoto aPhoto = anAlbumContent.getPhotoAt( 0);
		String anImageName = "01.jpg";

		assertEquals( anImageName, aPhoto.getName());

		PXFileImage anImage = (PXFileImage) aPhoto.getImage();
		File anExpectedImageFile = new File( anTestAlbumDir, anImageName);

		assertEquals( anExpectedImageFile, new File( anImage.getPath()));
	}

	public void testAlbumThumbnail() throws Exception
	{
		File aTestAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		File aTemporaryAlbumDir = getTemporaryAlbumDirectory();
		FileFilter anImageFileFilter = PXFileFilters.getPXImageFileFilter();

		PXFileUtility.copyFilesFromDirectory(
			aTestAlbumDirectory,
			aTemporaryAlbumDir,
			anImageFileFilter);

		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTemporaryAlbumDir);
		PXPhoto aPhoto = anAlbumContent.getPhotoNamed( "03.jpg");
		PXImage aThumbnail = anAlbumContent.getThumbnailForPhoto(
			aPhoto,
			TEST_THUMBNAIL_SIZE,
			null);

		assertTrue( aThumbnail.getClass() == PXManagedThumbnail.class);

		PXFileUtility.delete( aTemporaryAlbumDir);
	}

	public void testPhotoDimensions() throws Exception
	{
		File aTestAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTestAlbumDirectory);
		PXPhoto aPhoto = anAlbumContent.getPhotoAt( 0);
		PXImage anImage = aPhoto.getImage();

		assertTrue( anImage.getWidth() == 1280);
		assertTrue( anImage.getHeight() == 960);
	}

	/**
	 * tests 'isPrivate' on photos, the 'nonPrivate' photo collection view and
	 * decaching of that view
	 * 
	 * @throws Exception
	 */
	public void testPrivatePhotos() throws Exception
	{
		File aTestAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent anAlbum = PXAlbumContent.albumAtPath( aTestAlbumDirectory);

		List somePhotos = anAlbum.getPhotos();
		List someNonPrivatePhotos = anAlbum.getNonPrivatePhotos();

		assertNotNull( somePhotos);
		assertEquals( 4, somePhotos.size());

		assertNotNull( someNonPrivatePhotos);
		assertEquals( 3, someNonPrivatePhotos.size());

		PXPhoto aPhoto = anAlbum.getPhotoAt( 0);

		aPhoto.setIsPrivate( Boolean.TRUE);

		someNonPrivatePhotos = anAlbum.getNonPrivatePhotos();

		assertNotNull( someNonPrivatePhotos);
		assertEquals( 2, someNonPrivatePhotos.size());

		// was at 0, move to 3
		anAlbum.movePhoto( aPhoto, 3);

		aPhoto = anAlbum.getNonPrivatePhotoAt( 3);

		assertNull( aPhoto);

		aPhoto = anAlbum.getNonPrivatePhotoAt( 2);
		assertEquals( "04.jpg", aPhoto.getName());

		aPhoto = anAlbum.getPhotoAt( 3);

		int aDisplayNumber = anAlbum.getNonPrivateDisplayNumber( aPhoto);

		assertEquals( -1, aDisplayNumber);
	}

	public void testPhotoTrash() throws Exception
	{
		File aTestAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		File aTemporaryAlbumDir = getTemporaryAlbumDirectory();
		FileFilter anImageFileFilter = PXFileFilters.getPXImageFileFilter();

		PXFileUtility.copyFilesFromDirectory(
			aTestAlbumDirectory,
			aTemporaryAlbumDir,
			anImageFileFilter);

		String aPhotoName = "02.jpg";
		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTemporaryAlbumDir);
		PXPhoto aPhoto = anAlbumContent.getPhotoNamed( aPhotoName);

		aPhoto.setCaption( "hello world");
		PXObjectUtility.invokeTargetMethod(
			"trashPhoto",
			new Object[] { aPhoto },
			anAlbumContent);

		assertNull( anAlbumContent.getPhotoNamed( aPhotoName));

		File aMetaDirectory = new File(
			aTemporaryAlbumDir,
			PXAlbumContent.ALBUM_META_DIRECTORY);
		File aTrashDirectory = new File(
			aMetaDirectory,
			PXAlbumContent.ALBUM_TRASH_DIRECTORY_NAME);

		String[] someFileNames = aTrashDirectory.list();
		//PXLog.log( this, "testPhotoTrash", "someFileNames: " + someFileNames,
		// PXLog.WARN);

		PXFileUtility.delete( aTemporaryAlbumDir);
	}

}