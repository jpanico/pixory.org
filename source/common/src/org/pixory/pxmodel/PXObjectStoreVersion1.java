// $Id: PXObjectStoreVersion1.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.ListIterator;

import net.sf.hibernate.HibernateException;
import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 */
public class PXObjectStoreVersion1 extends PXObjectStoreVersion
{
	private static final Log LOG = LogFactory.getLog( PXObjectStoreVersion1.class);

	/**
	 * specifies tables that just hold many-to-many joins. The FK constraints on
	 * these tables need to be removed to workaround a bug in hsqldb 1.7.1
	 */
	private static final String[] JOIN_TABLES = { "PX_CONTACT", "PX_MEMBERSHIP" };

	private static PXObjectStoreVersion1 _instance = new PXObjectStoreVersion1();

	private List _addedPersistentClasses = Arrays.asList( new Object[] {
		PXSystem.class,
		PXIdentity.class, // PXIdentity encompasses PXPerson and PXGroup
		PXEmailAddress.class,
		PXUserAccount.class,
		PXConfigurationValue.class,
		PXConfigurationAttribute.class });

	private PXObjectStoreVersion1()
	{
	}

	public static PXObjectStoreVersion1 getInstance()
	{
		return _instance;
	}

	List getAddedPersistentClasses()
	{
		return _addedPersistentClasses;
	}

	protected void applyDML(PXObjectStore objectStore)
	{

		try
		{
			this.ensureSystem( objectStore);
			this.ensureConfigurationAttributes( objectStore);
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	/**
	 * we need to reorder the table creation statements in order to work around
	 * an HSQLDB 1.7.1 bug
	 */
	protected List willExecuteSchemaCreationStatements(List statements)
	{
		List willExecute = null;

		if ((statements != null) && (statements.size() > 0))
		{
			List someStatements = super.willExecuteSchemaCreationStatements( statements);

			if ((someStatements != null))
			{
				willExecute = new ArrayList( someStatements);

				for (int i = 0; i < JOIN_TABLES.length; i++)
				{
					removeTableAlterationStatements( JOIN_TABLES[i], willExecute);
				}
			}
		}
		return willExecute;
	}

	private static void removeTableAlterationStatements(
		String tableName,
		List statements)
	{
		if ((tableName != null) && (statements != null)
			&& (statements.size() > 0))
		{
			String aStartString = "alter table " + tableName;
			aStartString = aStartString.toLowerCase();

			ListIterator aStatementIterator = statements.listIterator();
			while (aStatementIterator.hasNext())
			{
				String aStatement = (String) aStatementIterator.next();
				aStatement = aStatement.toLowerCase();

				if (aStatement.startsWith( aStartString))
				{
					aStatementIterator.remove();
				}
			}
		}
	}

	private void ensureSystem(PXObjectStore objectStore)
		throws HibernateException, PXObjectStoreException
	{
		Session aSession = objectStore.createSession();

		Transaction aTransaction = aSession.beginTransaction();

		PXSystem aSystem = new PXSystem();
		Date aToday = new Date();

		aSystem.setSchemaVersion( new Integer( 1));
		aSystem.setSchemaUpdateDate( aToday);
		aSystem.setCreationDate( aToday);

		aSession.save( aSystem);
		aTransaction.commit();

		aSession.close();
	}

	private void ensureConfigurationAttributes(PXObjectStore objectStore)
		throws HibernateException, PXObjectStoreException
	{
		PXConfigurationAttribute[] theAttributes = PXConfigurationAttribute.CONFIGURATION_ATTRIBUTES;
		Session aSession = objectStore.createSession();
		Transaction aTransaction = aSession.beginTransaction();
		for (int i = 0; i < theAttributes.length; i++)
		{
			aSession.save( theAttributes[i]);
		}

		aTransaction.commit();
		aSession.close();
	}

}