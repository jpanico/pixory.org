// $Id: PXSqlUtility.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/** utility methods for the JDBC */
public class PXSqlUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXSqlUtility.class);

	private PXSqlUtility()
	{
	}

	/**
	 * @param query
	 * @param connection
	 * @return List of Maps, 1 Map/row of the result set
	 */
	public static List executeQuery(String query, Connection connection)
	{
		List executeQuery = null;

		if ((query != null) && (connection != null))
		{
			try
			{
				Statement aStatement = connection.createStatement();

				ResultSet aResultSet = aStatement.executeQuery( query);

				if (aResultSet != null)
				{
					executeQuery = asDictionaries( aResultSet);
				}
			}
			catch (SQLException e)
			{
				LOG.warn( null, e);
			}
		}
		return executeQuery;
	}

	/**
	 * converts a result set into a List of Maps, where the Map keys are jdbc
	 * column names, and each entry in the List represents one row in the
	 * ResultSet; assumes that the ResultSet cursor has not yet been manipulated;
	 * traps all SQLExceptions
	 */
	public static List asDictionaries(ResultSet resultSet)
	{
		List asDictionaries = null;
		if (resultSet != null)
		{
			try
			{
				ResultSetMetaData aMetaData = resultSet.getMetaData();
				int aColumnCount = aMetaData.getColumnCount();
				String[] someColumnNames = null;

				if (aColumnCount > 0)
				{
					someColumnNames = new String[aColumnCount];
					for (int i = 0; i < aColumnCount; i++)
					{
						someColumnNames[i] = aMetaData.getColumnName( i + 1);
					}
				}

				asDictionaries = new ArrayList();
				while (resultSet.next())
				{
					HashMap aRow = new HashMap( someColumnNames.length);
					for (int i = 0; i < someColumnNames.length; i++)
					{
						aRow.put(
							someColumnNames[i],
							resultSet.getObject( someColumnNames[i]));
					}
					asDictionaries.add( aRow);
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return asDictionaries;
	}

	private static String printResultSet(ResultSet resultSet)
	{
		String printResultSet = null;

		if (resultSet != null)
		{
			try
			{
				StringBuffer aBuffer = new StringBuffer();
				ResultSetMetaData aMetaData = resultSet.getMetaData();
				int aColumnCount = aMetaData.getColumnCount();

				for (int i = 1; i <= aColumnCount; i++)
				{
					aBuffer.append( aMetaData.getColumnLabel( i) + "\t");
				}
				aBuffer.append( "\n----------------------------------------------------------\n");

				int rowCount = 0;
				while (resultSet.next())
				{
					for (int i = 1; i <= aColumnCount; i++)
					{
						aBuffer.append( resultSet.getObject( i) + "\t");
					}
					aBuffer.append( "\n");
					rowCount++;
				}
				aBuffer.insert( 0, "\n" + rowCount + " rows\n");
				printResultSet = aBuffer.toString();
			}
			catch (Exception anException)
			{
				LOG.debug( anException);
			}
		}
		return printResultSet;
	}

}