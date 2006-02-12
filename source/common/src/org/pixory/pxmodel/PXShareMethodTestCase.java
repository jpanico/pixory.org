// $Id: PXShareMethodTestCase.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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

import java.util.List;

import junit.framework.TestCase;
import org.hibernate.Criteria;
import org.hibernate.Hibernate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXUUIDHexGenerator;

/**
 */
public class PXShareMethodTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXShareMethodTestCase.class);

	public PXShareMethodTestCase(String name)
	{
		super( name);
	}

	protected void setUp() throws Exception
	{
		PXModelTestSuite.doSetUp();
		PXModelTestSuite.deleteTestDBs();
	}

	protected void tearDown() throws Exception
	{
		PXModelTestSuite.doTearDown();
	}

	public void testFromString() throws Exception
	{
		PXShareMethod aMethod = PXShareMethod.fromString( "list");

		assertEquals( PXShareMethod.LIST, aMethod);
	}

	/**
	 * see that the PXObjectStoreVersion2 performed DML installation properly
	 */
	public void testVersion2Dml() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.createSession();
		Criteria aCriteria = aSession.createCriteria( PXShareMethod.class);

		// we should start out life with reference Entity ConfigurationAttribute
		// populated
		List someMethods = aCriteria.list();

		assertNotNull( someMethods);
		assertEquals( 4, someMethods.size());

		aSession.close();
	}

	/**
	 * check that new PXAlbum face gets correct default value and that you can
	 * reset it
	 */
	public void testAlbumShareMethod() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testAlbumShareMethod");
		anAlbum.setName( "testAlbumShareMethod");
		aSession.save( anAlbum);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);
		aCriteria.add( Expression.eq( "name", "testAlbumShareMethod"));

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		anAlbum = (PXAlbumFace) someAlbums.get( 0);
		assertEquals( "testAlbumShareMethod", anAlbum.getName());
		assertEquals( PXShareMethod.URL, anAlbum.getShareMethod());

		anAlbum.setShareMethod( PXShareMethod.PUBLIC);

		aSession.flush();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXAlbumFace.class);
		aCriteria.add( Expression.eq( "name", "testAlbumShareMethod"));

		someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		anAlbum = (PXAlbumFace) someAlbums.get( 0);
		assertEquals( "testAlbumShareMethod", anAlbum.getName());
		assertEquals( PXShareMethod.PUBLIC, anAlbum.getShareMethod());

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		String findQuery = "from org.pixory.pxmodel.PXAlbumFace as album where album.shareMethod = :shareMethod";
		someAlbums = aSession.createQuery(findQuery).setEntity("shareMethod",PXShareMethod.PUBLIC).list();
			
		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		anObjectStore.closeThreadSession();

	}
}