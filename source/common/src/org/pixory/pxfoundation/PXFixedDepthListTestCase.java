// $Id: PXFixedDepthListTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXFixedDepthListTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXFixedDepthListTestCase.class);

	public PXFixedDepthListTestCase(String name)
	{
		super( name);
	}

	public void testList()
	{
		PXFixedDepthList aList = new PXFixedDepthList( 3);

		aList.add( "0");
		aList.add( "1");
		aList.add( "2");
		aList.addFirst( "3");

		String aLast = (String) aList.getLast();

		assertEquals( "1", aLast);

		aList.moveFirst( 2);

		String aFirst = (String) aList.get( 0);

		aLast = (String) aList.getLast();

		assertEquals( "1", aFirst);
		assertEquals( "0", aLast);
	}

}