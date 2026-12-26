// $Id: PXZipTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.io.File;
import java.io.FilenameFilter;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXZipTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXZipTestCase.class);

	private static final String TEST_DESTINATION_DIRECTORY_NAME = "_unzip_";
	private static final String TEST_ZIP_INPUT_DIRECTORY_NAME = "toZip";
	private static final String TEST_FILE_NAME = "test.zip";
	private static final String TEST_ZIP_OUTPUT_NAME = "_test_.zip";

	public PXZipTestCase(String name)
	{
		super( name);
	}

	public File getTestSourceDirectory()
	{
		File aCurrentDirectory = PXFileUtility.getCurrentDirectory();

		return new File( aCurrentDirectory, PXFoundationTestSuite.TEST_DATA_DIR_NAME);
	}

	public File getTestZipInputDirectory()
	{
		File aSourceDirectory = this.getTestSourceDirectory();

		return new File( aSourceDirectory, TEST_ZIP_INPUT_DIRECTORY_NAME);
	}

	public File getTestDestinationDirectory()
	{
		File getTestDestinationDirectory = null;
		File aCurrentDirectory = PXFileUtility.getCurrentDirectory();

		getTestDestinationDirectory = new File(
			aCurrentDirectory,
			TEST_DESTINATION_DIRECTORY_NAME);

		getTestDestinationDirectory.mkdir();

		return getTestDestinationDirectory;
	}

	public File getTestFile()
	{
		File aTestDirectory = this.getTestSourceDirectory();

		return new File( aTestDirectory, TEST_FILE_NAME);
	}

	protected void tearDown()
	{
		File aDestinationDirectory = this.getTestDestinationDirectory();

		PXFileUtility.delete( aDestinationDirectory);
	}

	public void testUnzip()
	{
		File aTestFile = this.getTestFile();

		try
		{
			File aDestinationDirectory = this.getTestDestinationDirectory();

			LOG.debug( "start");

			PXZip.getInstance().unzip( null, aTestFile, aDestinationDirectory);

			LOG.debug( "end");
			String[] aFileList = aDestinationDirectory.list();

			assertEquals( 353, aFileList.length);

			PXFileUtility.delete( aDestinationDirectory);
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	public void testZip()
	{
		File aCurrentDirectory = PXFileUtility.getCurrentDirectory();
		File anInputDirectory = this.getTestZipInputDirectory();
		File anArchive = new File( aCurrentDirectory, TEST_ZIP_OUTPUT_NAME);

		try
		{
			File[] someInputFiles = anInputDirectory.listFiles();

			LOG.debug( "start");
			PXZip.getInstance().zip( null, someInputFiles, anArchive);
			LOG.debug( "end");

			anArchive.delete();
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	/**
	 * this is good for testing il18 because some of the filenames contain
	 * non-English characters
	 *  
	 */
	//	public void testRoundTrip()
	//	{
	//		File aCurrentDirectory = PXFileUtility.getCurrentDirectory();
	//		File anInputDirectory = this.getTestZipInputDirectory();
	//		File anArchive = new File(aCurrentDirectory, TEST_ZIP_OUTPUT_NAME);
	//
	//		try
	//		{
	//			File[] someInputFiles = anInputDirectory.listFiles();
	//			PXZip.getInstance().zip(null, someInputFiles, anArchive);
	//			File aDestinationDirectory = this.getTestDestinationDirectory();
	//
	//			PXFileUtility.delete( aDestinationDirectory);
	//			
	//			PXZip.getInstance().unzip(null, anArchive, aDestinationDirectory);
	//
	//			String[] someInFileNames =
	//				anInputDirectory.list(new NormalFilenameFilter());
	//			Set anInSet = PXArrayUtility.hashSetFromArray(someInFileNames);
	//			String[] someOutFileNames =
	//				aDestinationDirectory.list(new NormalFilenameFilter());
	//			Set anOutSet = PXArrayUtility.hashSetFromArray(someOutFileNames);
	//			
	//			assertEquals( anInSet, anOutSet);
	//			
	//			anArchive.delete();
	//			PXFileUtility.delete( aDestinationDirectory);
	//		}
	//		catch (Exception anException)
	//		{
	//			LOG.warn(null,anException);
	//		}
	//	}
	/**
	 * accepts non-directory (normal) files
	 */
	private static final class NormalFilenameFilter extends Object implements
		FilenameFilter
	{
		private static final Log LOG = LogFactory.getLog( NormalFilenameFilter.class);

		public NormalFilenameFilter()
		{
		}

		public boolean accept(File dir, String name)
		{
			boolean accept = false;

			if ((dir != null) && (name != null))
			{
				File aFile = new File( dir, name);

				if (aFile.exists() && aFile.isFile())
				{
					accept = true;
				}
			}
			return accept;
		}

	}
}