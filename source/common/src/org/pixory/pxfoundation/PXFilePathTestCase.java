// $Id: PXFilePathTestCase.java,v 1.3 2005/02/05 02:29:36 jpanico Exp $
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

	public void testPathByAppendingElements()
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

	public void testPathByAppendingElement()
	{
		String sourcePathString = "/aaaa/bbbb";
		PXFilePath sourcePath = new PXFilePath(sourcePathString);
		PXFilePath resultPath = sourcePath.pathByAppendingPathElement(null);
		
		assertEquals(sourcePath, resultPath);
		
		resultPath = sourcePath.pathByAppendingPathElement("cccc");
		if (SystemUtils.IS_OS_WINDOWS){
		   assertEquals("//aaaa/bbbb/cccc", resultPath.getPath());
		}else{
		   assertEquals("/aaaa/bbbb/cccc", resultPath.getPath());
		}
	}
	
	public void testPathByReplacing()
	{
		PXFilePath sourcePath = new PXFilePath("aaaa");
		PXFilePath resultPath = sourcePath.pathByReplacingLastPathElement("bbbb");
		PXFilePath referencePath = new PXFilePath("bbbb");
		
		assertEquals(referencePath, resultPath);
		
		sourcePath = new PXFilePath("/aaaaa");
		resultPath = sourcePath.pathByReplacingLastPathElement("bbbb");
		assertEquals(referencePath, resultPath);
		
		sourcePath = new PXFilePath("/aaaaa/bbbb");
		resultPath = sourcePath.pathByReplacingLastPathElement("cccc");
		referencePath = new PXFilePath("/aaaaa/cccc");
		assertEquals(referencePath, resultPath);
		
	}
	
	public void testPathByRemoving()
	{
		String sourcePathString = null;
		String targetPathString = null;

		if (SystemUtils.IS_OS_WINDOWS)
		{
			sourcePathString = "c:\\aaaa\\bbbb";
			targetPathString = "c:\\aaaa\\";
		}
		else
		{
			sourcePathString = "/aaaa/bbbb";
			targetPathString = "/aaaa/";
		}

		PXFilePath sourcePath = new PXFilePath( sourcePathString);
		PXFilePath targetPath = new PXFilePath( targetPathString);

		assertEquals( targetPath, sourcePath.pathByRemovingLastPathElement());

		sourcePathString = "/";

		sourcePath = new PXFilePath( sourcePathString);

		try
		{
			sourcePath.pathByRemovingLastPathElement();
			fail( "Expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}
	}

	public void testPathByTruncating()
	{
		PXFilePath sourcePath = new PXFilePath("/aaaa/bbbb/cccc/dddd/eeee");
		PXFilePath targetPath = new PXFilePath("/aaaa/bbbb/cccc/");
		PXFilePath resultPath = sourcePath.pathByTruncatingPathElements(2);
		
		assertEquals( targetPath, resultPath);
		
		targetPath = new PXFilePath("/aaaa/bbbb/cccc/dddd/eeee");
		resultPath = sourcePath.pathByTruncatingPathElements(0);
		
		assertEquals( targetPath, resultPath);
		
		targetPath = new PXFilePath("/aaaa");
		resultPath = sourcePath.pathByTruncatingPathElements(4);
		
		assertEquals( targetPath, resultPath);
		
		try
		{
			sourcePath.pathByTruncatingPathElements(6);
			fail( "Expected IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}
	}
	
	public void testIsSubPath()
	{
		PXFilePath currentPath = PXFilePath.getCurrentFilePath();
		PXFilePath testPath = null;

		assertTrue( !currentPath.isSubPath( testPath));

		File currentFile = currentPath.getFile();

		testPath = new PXFilePath( currentFile);

		assertTrue( currentPath.isSubPath( testPath));

		File parentFile = currentFile.getParentFile();

		testPath = new PXFilePath( parentFile);

		assertTrue( currentPath.isSubPath( testPath));

		File tempDirectory = PXFileUtility.getTempDirectory();

		testPath = new PXFilePath( tempDirectory);

		assertTrue( !currentPath.isSubPath( testPath));
		assertTrue( !testPath.isSubPath( currentPath));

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