// $Id: PXSessionUtility.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.sf.hibernate.HibernateException;
import net.sf.hibernate.ObjectNotFoundException;
import net.sf.hibernate.Session;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * utility methods for the Hibernate Session
 */
public class PXSessionUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXSessionUtility.class);

	private PXSessionUtility()
	{
	}

	/**
	 * the hibernate method throws an exception if a row doesn't exist for the
	 * id. Here we trap them and just return null
	 */
	public static Object tryLoad(Session session, Class clazz, Serializable id)
		throws SQLException, HibernateException
	{
		Object tryLoad = null;

		if (session != null)
		{
			try
			{
				tryLoad = session.load( clazz, id);
			}
			catch (ObjectNotFoundException anException)
			{
				LOG.debug( anException.getMessage());
			}
		}
		return tryLoad;
	}

	/**
	 * returns a List of PXPersistentObjects of type clazz, which match ids
	 */
	public static List getObjectsForIds(Session session, Class clazz, Set ids)
		throws HibernateException
	{
		List getObjectsForIds = null;

		if ((session != null) && (clazz != null) && (ids != null))
		{
			String aClassName = clazz.getName();
			String aSetString = getSetString( ids);
			String aQueryString = "from " + aClassName
				+ " object where object.id in " + aSetString;

			getObjectsForIds = session.find( aQueryString);
		}
		return getObjectsForIds;
	}

	/**
	 * given List of ids, turn it into a Set specifier suitable for use in a SQL
	 * 'IN' clause
	 */
	private static String getSetString(Set ids)
	{
		String getSetString = null;

		if (ids != null)
		{
			StringBuffer aBuffer = new StringBuffer();

			aBuffer.append( "(");

			Iterator anIdIterator = ids.iterator();
			while (anIdIterator.hasNext())
			{
				String anId = (String) anIdIterator.next();

				if (anId != null)
				{
					aBuffer.append( "'" + anId + "'");
					if (anIdIterator.hasNext())
					{
						aBuffer.append( ", ");
					}
				}
			}
			aBuffer.append( ")");

			getSetString = aBuffer.toString();
		}
		return getSetString;
	}
}