// $Id: PXHsqlDbTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
import java.sql.DriverManager;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * This class was meant to demonstrate a bug in hsqldb 1.7.1 where a request to
 * open a new connection onto a standalone db, while an existing connection is
 * in use, produces an Exception that says the DB is in use by another process.
 * Unfortunately, it doesn't reproduce it very often at all.
 */
public class PXHsqlDbTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXHsqlDbTestCase.class);

	public PXHsqlDbTestCase(String name)
	{
		super( name);
	}

	public void testSchemaCreation() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		anObjectStore.teardown();

	}

	//	public void testMultiConnectionBug() throws Exception
	//	{
	//		for(int i=0;i<20;i++)
	//		{
	//			DbConnector aForegroundConnector = new DbConnector();
	//			DbConnector aBackgroundConnector = new DbConnector();
	//// Thread aBackgroundThread = new Thread( aBackgroundConnector);
	////
	//// aBackgroundThread.start();
	//		
	//			aBackgroundConnector.getConnection();
	//			aForegroundConnector.getConnection();
	//		}
	//	}

	private static final class DbConnector implements Runnable
	{
		public void run()
		{
			this.getConnection();
		}

		public void getConnection()
		{
			try
			{
				Class.forName( "org.hsqldb.jdbcDriver");

				Connection aConnection = DriverManager.getConnection(
					"jdbc:hsqldb:.\\test\\test",
					"sa",
					"");
				// hold connection open for 7 secs
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}

		}
	}
}