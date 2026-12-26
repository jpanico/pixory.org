// $Id: PXIntegerIteratorTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

public class PXIntegerIteratorTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXIntegerIteratorTestCase.class);

	public PXIntegerIteratorTestCase(String name)
	{
		super( name);
	}

	public void testIntegerIterator()
	{
		PXIntegerIterator anIterator = new PXIntegerIterator( 10);

		assertTrue( anIterator.hasNext());

		Integer aValue = (Integer) anIterator.next();

		assertEquals( new Integer( 0), aValue);

		while (anIterator.hasNext())
		{
			aValue = (Integer) anIterator.next();
		}

		assertEquals( new Integer( 9), aValue);
	}

}