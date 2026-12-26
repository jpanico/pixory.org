// $Id: PXPathUtilityTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXPathUtilityTestCase extends PXTestCase
{
	private static final Log LOG = LogFactory.getLog( PXPathUtilityTestCase.class);

	private static String FILE_SEPARATOR = System.getProperty( "file.separator");

	private String _aPathComponent;
	private String _aPath;
	private String _lastPathComponent;

	public PXPathUtilityTestCase()
	{
	}

	protected void setUp()
	{
		_lastPathComponent = "age";
		_aPath = "this" + FILE_SEPARATOR + _lastPathComponent;
		_aPathComponent = "era";
	}

	protected void tearDown()
	{
		_lastPathComponent = null;
		_aPath = null;
		_aPathComponent = null;
	}

	public void runTests() throws Exception
	{
		this.testAppendingComponent();
		this.testLastPathComponent();
		this.testPathBaseName();
		this.testPathExtension();
		this.testRemovingComponent();
		this.testReplacingComponent();
	}

	public void testAppendingComponent()
	{
		String aResultPath = PXPathUtility.pathByAppendingPathComponent(
			_aPath,
			_aPathComponent);

		assertEquals( _aPath + FILE_SEPARATOR + _aPathComponent, aResultPath);
		assertEquals( _aPath, "this" + FILE_SEPARATOR + "age");
		assertEquals( _aPathComponent, "era");

		aResultPath = PXPathUtility.pathByAppendingPathComponent( _aPath, null);
		assertEquals( _aPath, aResultPath);

		aResultPath = PXPathUtility.pathByAppendingPathComponent(
			"",
			_aPathComponent);
		assertEquals( _aPathComponent, aResultPath);

		aResultPath = PXPathUtility.pathByAppendingPathComponent(
			null,
			_aPathComponent);
		assertEquals( _aPathComponent, aResultPath);

		assertNull( PXPathUtility.pathByAppendingPathComponent( null, null));
		assertNotNull( PXPathUtility.pathByAppendingPathComponent( "", ""));
		assertNotNull( PXPathUtility.pathByAppendingPathComponent( null, ""));
		assertNotNull( PXPathUtility.pathByAppendingPathComponent( "", null));

		String aPath = "org.pixory.blah.blah";
		String aComponent = "hello";
		String aSeparator = ".";

		aResultPath = PXPathUtility.pathByAppendingPathComponent(
			aPath,
			aComponent,
			aSeparator);
		assertEquals( aPath + aSeparator + aComponent, aResultPath);
	}

	public void testRemovingComponent()
	{
		assertNull( PXPathUtility.pathByRemovingLastPathComponent( null));
		assertEquals( PXPathUtility.pathByRemovingLastPathComponent( ""), null);
		assertEquals(
			PXPathUtility.pathByRemovingLastPathComponent( System.getProperty( "file.separator")),
			"");
		assertEquals(
			PXPathUtility.pathByRemovingLastPathComponent( "aaaaa"),
			null);

		String aResultPath = PXPathUtility.pathByAppendingPathComponent(
			_aPath,
			_aPathComponent);
		assertEquals(
			PXPathUtility.pathByRemovingLastPathComponent( aResultPath),
			_aPath);

		String aPath = "org.pixory.blah.blah";
		String aSeparator = ".";

		aResultPath = PXPathUtility.pathByRemovingLastPathComponent(
			aPath,
			aSeparator);
		assertEquals( "org.pixory.blah", aResultPath);

		aPath = "com\\pixory";
		aResultPath = PXPathUtility.pathByRemovingLastPathComponent(
			aPath,
			aSeparator);

		assertNull( aResultPath);

		try
		{
			aResultPath = PXPathUtility.pathByRemovingLastPathComponent(
				aPath,
				null);
			fail( "expecting IllegalArgumentException");
		}
		catch (IllegalArgumentException anException)
		{
		}
	}

	public void testReplacingComponent()
	{
		assertNull( PXPathUtility.pathByReplacingLastPathComponent( null, null));
		assertNull( PXPathUtility.pathByReplacingLastPathComponent(
			null,
			_aPathComponent));
		assertEquals( PXPathUtility.pathByReplacingLastPathComponent(
			"",
			_aPathComponent), _aPathComponent);

		String aPath = PXPathUtility.pathByAppendingPathComponent(
			_aPath,
			_aPathComponent);
		String aReplacementComponent = "hello";
		String anExceptedPath = PXPathUtility.pathByAppendingPathComponent(
			_aPath,
			aReplacementComponent);
		String aResultPath = PXPathUtility.pathByReplacingLastPathComponent(
			aPath,
			aReplacementComponent);

		assertEquals( anExceptedPath, aResultPath);

		String aSeparator = ".";

		aPath = "org.pixory.pxfoundation";
		aReplacementComponent = "pxmodel";

		aResultPath = PXPathUtility.pathByReplacingLastPathComponent(
			aPath,
			aReplacementComponent,
			aSeparator);

		assertEquals( "org.pixory.pxmodel", aResultPath);

		aPath = "pixory\\pxfoundation";
		aReplacementComponent = "pxmodel";
		aResultPath = PXPathUtility.pathByReplacingLastPathComponent(
			aPath,
			aReplacementComponent,
			aSeparator);

		assertEquals( aResultPath, aReplacementComponent);
	}

	public void testLastPathComponent()
	{
		assertNull( PXPathUtility.lastPathComponent( null));
		assertNull( PXPathUtility.lastPathComponent( ""));

		assertEquals( PXPathUtility.lastPathComponent( "aaa"), "aaa");

		String aPath = "c:" + File.separator + "aaaa" + File.separator + "bbbb"
			+ File.separator + "cccc";

		assertEquals( PXPathUtility.lastPathComponent( aPath), "cccc");

		String aSeparator = ".";
		String aResultPath = PXPathUtility.lastPathComponent( aPath, aSeparator);

		assertEquals( aPath, aResultPath);

		aPath = "org.pixory.pxfoundation";
		aResultPath = PXPathUtility.lastPathComponent( aPath, aSeparator);

		assertEquals( "pxfoundation", aResultPath);
	}

	public void testPathBaseName()
	{
		assertNull( PXPathUtility.filePathBaseName( null));
		assertNull( PXPathUtility.filePathBaseName( ""));

		assertEquals( PXPathUtility.filePathBaseName( "aaa"), "aaa");

		String aPath = "c:" + File.separator + "aaaa" + File.separator + "bbbb"
			+ File.separator + "cccc";
		assertEquals( PXPathUtility.filePathBaseName( aPath), "cccc");
		assertEquals( PXPathUtility.filePathBaseName( aPath + ".ext"), "cccc");
	}

	public void testPathExtension()
	{
		assertNull( PXPathUtility.filePathExtension( null));
		assertNull( PXPathUtility.filePathExtension( ""));
		assertNull( PXPathUtility.filePathExtension( "aaa"));
		assertNull( PXPathUtility.filePathExtension( "c:\\aaaa\\bbbb\\cccc"));
		assertNull( PXPathUtility.filePathExtension( "aaa."));
		assertNull( PXPathUtility.filePathExtension( "."));

		assertEquals( PXPathUtility.filePathExtension( "aaa.txt"), "txt");
		assertEquals( PXPathUtility.filePathExtension( ".txt"), "txt");
		assertEquals(
			PXPathUtility.filePathExtension( "c:\\aaaa\\bbbb\\cccc.txt"),
			"txt");
	}
}