// $Id: PXArrayUtilityTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXArrayUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXArrayUtilityTestCase.class);

	public PXArrayUtilityTestCase(String name)
	{
		super( name);
	}

	private String getSomething()
	{
		return null;
	}

	private void setSomething(String value)
	{
	}

	public void runTests()
	{
		this.testArrayListFromArray();
		this.testSubarray();
	}

	public void testSubarray()
	{
		LOG.debug( "testing");

		Random aRandom = new Random();
		byte[] someBytes = new byte[123];

		aRandom.nextBytes( someBytes);
		List aByteList = new ArrayList( someBytes.length);

		for (int i = 0; i < someBytes.length; i++)
		{
			aByteList.add( new Byte( someBytes[i]));
		}

		List aSubList = aByteList.subList( 11, 100);
		byte[] aControlArray = new byte[aSubList.size()];

		for (int i = 0; i < aSubList.size(); i++)
		{
			aControlArray[i] = ((Byte) aSubList.get( i)).byteValue();
		}

		byte[] aTestArray = PXArrayUtility.subarray( someBytes, 11, 100);

		LOG.debug( "aControlArray.length: " + aControlArray.length
			+ "aTestArray.length: " + aTestArray.length);

		assertTrue( Arrays.equals( aControlArray, aTestArray));
	}

	public void testArrayListFromArray()
	{

		assertNull( PXArrayUtility.arrayListFromArray( null, 0, 0));

		try
		{
			Object[] anEmptyArray = new Object[0];
			PXArrayUtility.arrayListFromArray( anEmptyArray, 0, 1);
			fail( "expected ArrayIndexOutOfBoundsException");
		}
		catch (ArrayIndexOutOfBoundsException anException)
		{
		}

		try
		{
			String[] anArray = new String[] { "hello", "world" };
			PXArrayUtility.arrayListFromArray( anArray, 1, 0);
			fail( "expected ArrayIndexOutOfBoundsException");
		}
		catch (ArrayIndexOutOfBoundsException anException)
		{
		}

		try
		{
			String[] anArray = new String[] { "hello", "world" };
			PXArrayUtility.arrayListFromArray( anArray, 0, 3);
			fail( "expected ArrayIndexOutOfBoundsException");
		}
		catch (ArrayIndexOutOfBoundsException anException)
		{
		}

		String[] anArray = new String[] { "hello", "world" };
		ArrayList aList = new ArrayList();

		aList.add( "hello");
		aList.add( "world");

		assertEquals( PXArrayUtility.arrayListFromArray( anArray, 0, 2), aList);

		aList.remove( 0);
		assertEquals( PXArrayUtility.arrayListFromArray( anArray, 1, 2), aList);
	}
}