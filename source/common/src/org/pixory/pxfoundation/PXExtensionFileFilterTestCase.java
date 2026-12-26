// $Id: PXExtensionFileFilterTestCase.java,v 1.2 2004/11/16 15:29:37 jpanico Exp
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

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXExtensionFileFilterTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXExtensionFileFilterTestCase.class);

	private static final String TEST_EXTENSION = "txt";
	private static final String RESULT_FILE_NAME = "cipher.txt";

	public PXExtensionFileFilterTestCase(String name)
	{
		super( name);
	}

	public void testFilter()
	{
		String aWorkingPath = System.getProperty( "user.dir");
		File aWorkingDirectory = new File( aWorkingPath);
		File aTestDirectory = new File(
			aWorkingDirectory,
			PXFoundationTestSuite.TEST_DATA_DIR_NAME);
		PXExtensionFileFilter aFilter = new PXExtensionFileFilter( "txt");

		File[] someFiles = aTestDirectory.listFiles( aFilter);

		assertEquals( 8, someFiles.length);

		assertEquals( RESULT_FILE_NAME, someFiles[0].getName());

	}

}