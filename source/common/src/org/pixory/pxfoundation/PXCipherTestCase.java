// $Id: PXCipherTestCase.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

public class PXCipherTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXCipherTestCase.class);

	private static final String TEST_TEXT = "Tyger Tyger burning bright";
	private static final String CIPHER_TEST_FILE = "cipher.txt";

	public PXCipherTestCase(String name)
	{
		super( name);
	}

	/** not much we can do here except to ensure that the process is repeatable */
	public void testCipher()
	{
		String theCurrentPath = System.getProperty( "user.dir");
		File theCurrentDir = new File( theCurrentPath);
		File theTestDir = new File( theCurrentDir, PXFoundationTestSuite.TEST_DATA_DIR_NAME);
		File theCipherFile = new File( theTestDir, CIPHER_TEST_FILE);
		byte[] someCipherBytes = null;

		try
		{
			someCipherBytes = PXFileUtility.readContents( theCipherFile);
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		String theCipherString = new String( someCipherBytes);
		String aTestString = PXCipher.getCipherText( TEST_TEXT);

		assertEquals( theCipherString, aTestString);
	}

}