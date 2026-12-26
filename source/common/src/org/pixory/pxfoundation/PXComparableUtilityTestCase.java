// $Id: PXComparableUtilityTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.util.Date;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXComparableUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXComparableUtilityTestCase.class);

	public PXComparableUtilityTestCase(String name)
	{
		super( name);
	}

	public void testComparableUtility()
	{
		Comparable aZero = new Integer( 0);
		Comparable aOne = new Integer( 1);
		Comparable aMinusOne = new Integer( -1);
		Comparable aDate = new Date();

		try
		{
			PXComparableUtility.isGreaterThan( null, aZero);
			fail( "expecting NullPointerException");
		}
		catch (Exception e)
		{
			if (!(e instanceof NullPointerException))
			{
				fail( "expecting NullPointerException");
			}
		}

		try
		{
			PXComparableUtility.isLessThan( aZero, null);
			fail( "expecting NullPointerException");
		}
		catch (Exception e)
		{
			if (!(e instanceof NullPointerException))
			{
				fail( "expecting NullPointerException");
			}
		}

		try
		{
			PXComparableUtility.isLessThan( aZero, aDate);
			fail( "expecting ClassCastException");
		}
		catch (Exception e)
		{
			if (!(e instanceof ClassCastException))
			{
				fail( "expecting ClassCastException");
			}
		}

		assertTrue( PXComparableUtility.isGreaterThan( aOne, aZero));
		assertTrue( !PXComparableUtility.isGreaterThan( aZero, aOne));
		assertTrue( !PXComparableUtility.isGreaterThan( aZero, aZero));
		assertTrue( !PXComparableUtility.isGreaterThan( aMinusOne, new Integer(
			-1)));

		assertTrue( PXComparableUtility.isGreaterThanOrEqualTo( aOne, aZero));
		assertTrue( !PXComparableUtility.isGreaterThanOrEqualTo( aZero, aOne));
		assertTrue( PXComparableUtility.isGreaterThanOrEqualTo( aZero, aZero));

		assertTrue( PXComparableUtility.isLessThan( aZero, aOne));
		assertTrue( !PXComparableUtility.isLessThan( aOne, aZero));
		assertTrue( !PXComparableUtility.isLessThan( aZero, aZero));

		assertTrue( PXComparableUtility.isLessThanOrEqualTo( aZero, aOne));
		assertTrue( !PXComparableUtility.isLessThanOrEqualTo( aOne, aZero));
		assertTrue( PXComparableUtility.isLessThanOrEqualTo( aZero, aZero));

	}

}