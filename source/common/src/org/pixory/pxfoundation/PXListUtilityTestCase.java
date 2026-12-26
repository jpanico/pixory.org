// $Id: PXListUtilityTestCase.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import java.util.ArrayList;
import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXListUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXListUtilityTestCase.class);

	public PXListUtilityTestCase(String name)
	{
		super( name);
	}

	public void testSubList()
	{
		List aSourceList = null;
		List aTargetList = null;

		assertTrue( !PXListUtility.isSubList( aSourceList, aTargetList));

		aSourceList = new ArrayList();
		aTargetList = new ArrayList();

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));

		aTargetList.add( "hello");

		assertTrue( !PXListUtility.isSubList( aSourceList, aTargetList));

		aSourceList.add( "hello");

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));

		aTargetList.clear();

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));

		aTargetList.add( "world");

		assertTrue( !PXListUtility.isSubList( aSourceList, aTargetList));

		aSourceList.add( "world");

		assertTrue( !PXListUtility.isSubList( aSourceList, aTargetList));

		aSourceList.clear();
		aSourceList.add( "hello");
		aSourceList.add( "world");

		aTargetList.clear();
		aTargetList.add( "hello");

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));

		aTargetList.add( "world");

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));

		aTargetList.add( "world");

		assertTrue( !PXListUtility.isSubList( aSourceList, aTargetList));

		// test nulls
		aSourceList.clear();
		aSourceList.add( "hello");
		aSourceList.add( null);
		aSourceList.add( "world");

		aTargetList.clear();
		aTargetList.add( "hello");
		aTargetList.add( null);

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));

		aTargetList.add( "world");

		assertTrue( PXListUtility.isSubList( aSourceList, aTargetList));
	}

	public void testDifference()
	{
		List aSourceList = null;
		List aTargetList = null;

		try
		{
			PXListUtility.getDifference( null, null);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException e)
		{
		}

		aSourceList = new ArrayList();
		aTargetList = new ArrayList();

		assertNull( PXListUtility.getDifference( aSourceList, aTargetList));

		aTargetList.add( "hello");
		try
		{
			PXListUtility.getDifference( null, null);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException e)
		{
		}

		aSourceList.add( "world");
		try
		{
			PXListUtility.getDifference( null, null);
			fail( "expected IllegalArgumentException");
		}
		catch (IllegalArgumentException e)
		{
		}

		aSourceList.clear();
		aSourceList.add( "hello");

		assertNull( PXListUtility.getDifference( aSourceList, aTargetList));

		aTargetList.add( "world");

		List aDifference = new ArrayList();
		aDifference.add( "world");

		assertEquals( aDifference, PXListUtility.getDifference(
			aSourceList,
			aTargetList));
		assertEquals( aDifference, PXListUtility.getDifference(
			aTargetList,
			aSourceList));
	}

	public void testAddUnique()
	{
		assertTrue( !PXListUtility.addUnique( null, null));

		List targetList = new ArrayList();

		assertTrue( PXListUtility.addUnique( targetList, null));
		assertTrue( !PXListUtility.addUnique( targetList, null));

		assertTrue( PXListUtility.addUnique( targetList, "hello"));
		assertTrue( PXListUtility.addUnique( targetList, "hell"));
		assertTrue( !PXListUtility.addUnique( targetList, "hello"));
	}

}