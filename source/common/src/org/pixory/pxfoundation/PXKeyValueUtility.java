// $Id: PXKeyValueUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/** probably not the highest performance implementation imagineable */
public class PXKeyValueUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXKeyValueUtility.class);

	private PXKeyValueUtility()
	{
	}

	/**
	 * the keyComparator is used to order the entries in the top level Map that
	 * is returned; groupComparator is used to order the entries within the Sets
	 * that represent each group
	 */
	public static Map objectsGroupedByValueForKey(
		List objects,
		String key,
		Comparator keyComparator,
		Comparator groupComparator)
	{
		Map objectsGroupedBy = null;

		if ((objects != null) && (key != null))
		{
			if (keyComparator != null)
			{
				objectsGroupedBy = new TreeMap( keyComparator);
			}
			else
			{
				objectsGroupedBy = new LinkedHashMap();
			}

			Iterator anObjectIterator = objects.iterator();
			while (anObjectIterator.hasNext())
			{
				Object anObject = anObjectIterator.next();
				Object aValue = SZKeyValue.valueForKey( anObject, key);

				if (aValue != null)
				{
					List aGroup = (List) objectsGroupedBy.get( aValue);
					if (aGroup == null)
					{
						aGroup = new ArrayList();
						objectsGroupedBy.put( aValue, aGroup);
					}

					aGroup.add( anObject);
				}
			}

			if ((!objectsGroupedBy.isEmpty()) && (groupComparator != null))
			{
				Iterator aGroupIterator = objectsGroupedBy.values().iterator();
				while (aGroupIterator.hasNext())
				{
					List aGroup = (List) aGroupIterator.next();
					Collections.sort( aGroup, groupComparator);
				}
			}
		}
		return objectsGroupedBy;
	}
}