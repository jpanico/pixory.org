// $Id: PXRegexFilenameFilterTestCase.java,v 1.2 2004/11/16 15:29:37 jpanico Exp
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

package org.pixory.pxfoundation;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXRegexFilenameFilterTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXRegexFilenameFilterTestCase.class);

	private static final String TEST_DIRECTORY_NAME = "_test_";
	private static final String TEST_EXTENSION = "txt";
	private static final String RESULT_FILE_NAME = "cipher.txt";

	public PXRegexFilenameFilterTestCase(String name)
	{
		super( name);
	}

	public void testFilter() throws IOException
	{
		String aCurrentPath = System.getProperty( "user.dir");
		File aCurrentDir = new File( aCurrentPath);
		String aTestDirName = "_testFilter_";
		File aTestDir = new File( aCurrentDir, aTestDirName);

		aTestDir.mkdir();

		ArrayList someFilenames = new ArrayList( 8);

		someFilenames.add( "xxxfilteryyy.zzz");
		someFilenames.add( "filteryyy.zzz");
		someFilenames.add( "filte.zzz");
		someFilenames.add( "xxx.filter");

		Iterator aFilenameIterator = someFilenames.iterator();
		while (aFilenameIterator.hasNext())
		{
			File aTestFile = new File( aTestDir, (String) aFilenameIterator.next());

			aTestFile.createNewFile();
		}

		String aRegex = ".*filter.*";
		PXRegexFilenameFilter aFilter = new PXRegexFilenameFilter( aRegex);

		String[] someFilteredNames = aTestDir.list( aFilter);
		List aFilteredNamesList = Arrays.asList( someFilteredNames);

		assertEquals( 3, aFilteredNamesList.size());
		assertTrue( !aFilteredNamesList.contains( "filte.zzz"));

		PXFileUtility.delete( aTestDir);
	}

}