// $Id: PXFilePathTestCase.java,v 1.5 2004/11/17 23:27:06 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.lang.SystemUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXFilePathTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXFilePathTestCase.class);

	public PXFilePathTestCase(String name)
	{
		super( name);
	}

	public void testGetPathElements()
	{
		try
		{
			PXFilePath aNullFilePath = new PXFilePath( (String) null);
			fail( "Expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}

		String aPath = "c:" + File.separator + "aaaa" + File.separator + "bbbb"
			+ File.separator + "cccc";

		PXFilePath aFilePath = new PXFilePath( aPath);
		String[] anElementArray = new String[] {
			"/",
			"c:",
			"aaaa",
			"bbbb",
			"cccc" };
		List anElementList = Arrays.asList( anElementArray);
		String aResultPath = "/c:/aaaa/bbbb/cccc";

		assertEquals( aFilePath.getPathElements(), anElementList);
		assertEquals( aFilePath.getPath(), aResultPath);

		aPath = "c:";
		aFilePath = new PXFilePath( aPath);
		anElementArray = new String[] { "/", "c:" };
		anElementList = Arrays.asList( anElementArray);

		assertEquals( aFilePath.getPathElements(), anElementList);

	}

	public void testLastPathElement()
	{
		if ( SystemUtils.IS_OS_WINDOWS)
		{
			String aPath = "c:\\aaa\\bbb\\ccc";
			PXFilePath aFilePath = new PXFilePath( aPath);

			assertEquals( "ccc", aFilePath.getLastPathElement());

			aPath = "c:\\aaa\\bbb\\ccc\\hello.jpg";
			aFilePath = new PXFilePath( aPath);

			assertEquals( "hello.jpg", aFilePath.getLastPathElement());
		}
		else
		{
			String aPath = "/aaa/bbb/ccc";
			PXFilePath aFilePath = new PXFilePath( aPath);

			assertEquals( "ccc", aFilePath.getLastPathElement());

			aPath = "/aaa/bbb/ccc/";
			aFilePath = new PXFilePath( aPath);

			assertEquals( "ccc", aFilePath.getLastPathElement());

			aPath = "/aaa/bbb/ccc/hello.jpg";
			aFilePath = new PXFilePath( aPath);

			assertEquals( "hello.jpg", aFilePath.getLastPathElement());
		}
	}

	public void testNativePath()
	{
		String theCurrentPath = System.getProperty( "user.dir");
		PXFilePath theCurrentPXPath = new PXFilePath( theCurrentPath);
		String theNativePath = theCurrentPXPath.getNativePath();

		assertEquals( theCurrentPath, theNativePath);
	}

	public void testDifference()
	{
		String aSourcePathString = null;
		String aTargetPathString = null;

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aSourcePathString = "c:\\aaaa\\bbbb";
			aTargetPathString = "c:\\aaaa\\bbbb\\";
		}
		else
		{
			aSourcePathString = "/aaaa/bbbb";
			aTargetPathString = "/aaaa/bbbb/";
		}

		PXFilePath aSourcePath = new PXFilePath( aSourcePathString);
		PXFilePath aTargetPath = new PXFilePath( aTargetPathString);
		List aDifference = new ArrayList();

		assertNull( aSourcePath.getDifference( aTargetPath));

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aTargetPathString = "c:\\aaaa\\bbbb\\cccc.dddd";
		}
		else
		{
			aTargetPathString = "/aaaa/bbbb/cccc.dddd";
		}

		aTargetPath = new PXFilePath( aTargetPathString);
		aDifference.add( "cccc.dddd");

		assertEquals( aDifference, aSourcePath.getDifference( aTargetPath));
	}

	public void testPathByAppending()
	{
		String aSourcePathString = null;
		String aTargetPathString = null;

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aSourcePathString = "c:\\aaaa\\bbbb";
			aTargetPathString = "c:\\aaaa\\bbbb\\";
		}
		else
		{
			aSourcePathString = "/aaaa/bbbb";
			aTargetPathString = "/aaaa/bbbb/";
		}
		PXFilePath aSourcePath = new PXFilePath( aSourcePathString);
		PXFilePath aTargetPath = new PXFilePath( aTargetPathString);

		assertEquals( aTargetPath, aSourcePath.pathByAppendingPathElements( null));

		List someElements = new ArrayList();

		assertEquals(
			aTargetPath,
			aSourcePath.pathByAppendingPathElements( someElements));

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aSourcePathString = "c:\\aaaa\\bbbb";
			aTargetPathString = "c:\\aaaa\\bbbb\\cccc";
		}
		else
		{
			aSourcePathString = "/aaaa/bbbb";
			aTargetPathString = "/aaaa/bbbb/cccc";
		}
		aSourcePath = new PXFilePath( aSourcePathString);
		aTargetPath = new PXFilePath( aTargetPathString);

		someElements.add( "cccc");
		assertEquals(
			aTargetPath,
			aSourcePath.pathByAppendingPathElements( someElements));

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aSourcePathString = "c:\\aaaa\\bbbb";
			aTargetPathString = "c:\\aaaa\\bbbb\\cccc\\dddd";
		}
		else
		{
			aSourcePathString = "/aaaa/bbbb";
			aTargetPathString = "/aaaa/bbbb/cccc/dddd";
		}
		aSourcePath = new PXFilePath( aSourcePathString);
		aTargetPath = new PXFilePath( aTargetPathString);

		someElements.clear();
		someElements.add( "cccc");
		someElements.add( "dddd");

		assertEquals(
			aTargetPath,
			aSourcePath.pathByAppendingPathElements( someElements));
	}

	public void testPathByRemoving()
	{
		String aSourcePathString = null;
		String aTargetPathString = null;

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aSourcePathString = "c:\\aaaa\\bbbb";
			aTargetPathString = "c:\\aaaa\\";
		}
		else
		{
			aSourcePathString = "/aaaa/bbbb";
			aTargetPathString = "/aaaa/";
		}

		PXFilePath aSourcePath = new PXFilePath( aSourcePathString);
		PXFilePath aTargetPath = new PXFilePath( aTargetPathString);

		assertEquals( aTargetPath, aSourcePath.pathByRemovingLastPathElement());

		aSourcePathString = "/";

		aSourcePath = new PXFilePath( aSourcePathString);

		assertNull( aSourcePath.pathByRemovingLastPathElement());
	}

	public void testIsParent()
	{
		PXFilePath aCurrentPath = PXFilePath.getCurrentFilePath();
		PXFilePath aTestPath = null;

		assertTrue( !aCurrentPath.isParent( aTestPath));

		File aCurrentFile = aCurrentPath.getFile();

		aTestPath = new PXFilePath( aCurrentFile);

		assertTrue( !aCurrentPath.isParent( aTestPath));

		File aParentFile = aCurrentFile.getParentFile();

		aTestPath = new PXFilePath( aParentFile);

		assertTrue( aCurrentPath.isParent( aTestPath));

		File aTempDirectory = PXFileUtility.getTempDirectory();

		aTestPath = new PXFilePath( aTempDirectory);

		assertTrue( !aCurrentPath.isParent( aTestPath));
		assertTrue( !aTestPath.isParent( aCurrentPath));

	}

	public void testGetParent()
	{
		String aChildPathString = null;
		String aParentPathString = null;

		if (SystemUtils.IS_OS_WINDOWS)
		{
			aChildPathString = "c:\\aaaa\\bbbb";
			aParentPathString = "c:\\aaaa\\";
		}
		else
		{
			aChildPathString = "/aaaa/bbbb";
			aParentPathString = "/aaaa/";
		}

		PXFilePath aChildPath = new PXFilePath( aChildPathString);
		PXFilePath aParentPath = new PXFilePath( aParentPathString);

		PXFilePath aTestPath = aChildPath.getParent();

		assertEquals( aParentPath, aTestPath);
	}
}