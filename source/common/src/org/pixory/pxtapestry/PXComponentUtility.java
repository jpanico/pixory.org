// $Id: PXComponentUtility.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.apache.tapestry.IComponent;
import org.apache.tapestry.spec.IComponentSpecification;

public class PXComponentUtility
{
	private PXComponentUtility()
	{
	}

	/**
	 * TODO used only by PXDatePicker-- get rid of this if we switch DatePickers
	 */
	public static Map getInformalBindings(IComponent component)
	{
		Map getInformalBindings = null;

		if (component != null)
		{
			Map someBindings = component.getBindings();
			if ((someBindings != null) && (!someBindings.isEmpty()))
			{
				IComponentSpecification aSpecification = component.getSpecification();
				Iterator anEntryIterator = someBindings.entrySet().iterator();

				while (anEntryIterator.hasNext())
				{
					Map.Entry entry = (Map.Entry) anEntryIterator.next();
					String name = (String) entry.getKey();

					// Skip over formal parameters stored in the bindings
					// Map. We're just interested in informal parameters.

					if (aSpecification.getParameter( name) != null)
					{
						continue;
					}

					if (getInformalBindings == null)
					{
						getInformalBindings = new HashMap();
					}

					getInformalBindings.put( name, entry.getValue());
				}
			}
		}
		return getInformalBindings;
	}
}