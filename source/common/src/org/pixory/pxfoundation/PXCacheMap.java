// $Id: PXCacheMap.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.

package org.pixory.pxfoundation;

import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * A fixed length Cache based on least frequently accessed elements first out;
 */
public class PXCacheMap extends LinkedHashMap
{
	private static final Log LOG = LogFactory.getLog( PXCacheMap.class);

	private static final int INITIAL_CAPACITY = 16;
	private static final float LOAD_FACTOR = (float) 0.75;

	private int _cacheSize;

	public PXCacheMap(int cacheSize)
	{
		super( INITIAL_CAPACITY, LOAD_FACTOR, true);

		_cacheSize = cacheSize;
	}

	protected boolean removeEldestEntry(Map.Entry eldest)
	{
		return size() > _cacheSize;
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer( "PXCacheMap@");
		aBuffer.append( Integer.toHexString( hashCode()));

		aBuffer.append( "[cacheSize=");
		aBuffer.append( _cacheSize);

		aBuffer.append( ']');

		return aBuffer.toString();
	}
}