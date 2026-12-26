// $Id: PXRationalTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

public class PXRationalTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXRationalTestCase.class);

	public PXRationalTestCase(String name)
	{
		super( name);
	}

	public void testRational()
	{
		PXRational aRational = new PXRational( 30, 1, 2);

		assertEquals( "30", aRational.toString());

		aRational = new PXRational( 1, 30, 0);
		assertEquals( "1/30", aRational.toString());

		aRational = new PXRational( 5, 3, 2);
		assertEquals( "1.66", aRational.toString());
	}
}