// $Id: PXCacheMapTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

public class PXCacheMapTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXCacheMapTestCase.class);

	public PXCacheMapTestCase(String name)
	{
		super( name);
	}

	public void testCacheMap()
	{
		PXCacheMap aCacheMap = new PXCacheMap( 3);

		assertNull( aCacheMap.get( "key0"));

		aCacheMap.put( "key0", "value0");
		aCacheMap.put( "key1", "value1");
		aCacheMap.put( "key2", "value2");
		aCacheMap.put( "key3", "value3");

		assertNull( aCacheMap.get( "key0"));

		aCacheMap.get( "key1");
		aCacheMap.put( "key4", "value4");

		assertTrue( aCacheMap.get( "key1").equals( "value1"));
		assertNull( aCacheMap.get( "key2"));
	}
}