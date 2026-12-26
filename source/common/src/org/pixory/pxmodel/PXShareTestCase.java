// $Id: PXShareTestCase.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import junit.framework.TestCase;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXUUIDHexGenerator;

/**
 */
public class PXShareTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXShareTestCase.class);

	public PXShareTestCase(String name)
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

	/**
	 */
	public void testRawShare() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXPerson aSharer = new PXPerson( "testRawShare.sharer", null);
		PXPerson aSharee = new PXPerson( "testRawShare.sharee", null);

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testRawShare");
		anAlbum.setName( "testRawShare");

		aSession.save( aSharer);
		aSession.save( aSharee);
		aSession.save( anAlbum);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSharer = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testRawShare.sharer");
		assertNotNull( aSharer);
		assertEquals( "testRawShare.sharer", aSharer.getName());

		aSharee = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testRawShare.sharee");
		assertNotNull( aSharee);
		assertEquals( "testRawShare.sharee", aSharee.getName());

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testRawShare");
		assertNotNull( anAlbum);
		assertEquals( "testRawShare", anAlbum.getName());

		aSession = anObjectStore.getThreadSession();

		PXShare aShare = new PXShare();

		aShare.setAlbum( anAlbum);
		aShare.setSharer( aSharer);
		aShare.setSharee( aSharee);

		aSession.save( aShare);
		aSession.flush();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		Criteria aCriteria = aSession.createCriteria( PXShare.class);

		List someShares = aCriteria.list();

		assertNotNull( someShares);
		assertEquals( 1, someShares.size());

		aShare = (PXShare) someShares.get( 0);

		assertEquals( aSharer, aShare.getSharer());
		assertEquals( aSharee, aShare.getSharee());
		assertEquals( anAlbum, aShare.getAlbum());

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXShare.class);
		aCriteria.add( Expression.eq( "sharee", aSharee));

		someShares = aCriteria.list();

		assertNotNull( someShares);
		assertEquals( 1, someShares.size());

		aShare = (PXShare) someShares.get( 0);

		assertEquals( aSharee, aShare.getSharee());
		assertEquals( anAlbum, aShare.getAlbum());

		anObjectStore.closeThreadSession();
	}

	public void testAlbumAddRemove() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXPerson aSharer = new PXPerson( "testAlbumAddRemove.sharer", null);
		PXPerson aSharee = new PXPerson( "testAlbumAddRemove.sharee", null);

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testAlbumAddRemove");
		anAlbum.setName( "testAlbumAddRemove");

		aSession.save( aSharer);
		aSession.save( aSharee);
		aSession.save( anAlbum);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSharer = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAlbumAddRemove.sharer");
		assertNotNull( aSharer);

		aSharee = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAlbumAddRemove.sharee");
		assertNotNull( aSharee);

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testAlbumAddRemove");
		assertNotNull( anAlbum);

		assertEquals( 0, anAlbum.getShares().size());
		assertEquals( 0, anAlbum.getAllSharees().size());

		aSession = anObjectStore.getThreadSession();
		aTransaction = aSession.beginTransaction();

		anAlbum.addShare( aSharee, aSharer);
		anAlbum.addShare( aSharer, aSharer);

		assertEquals( 2, anAlbum.getShares().size());
		assertEquals( 2, anAlbum.getAllSharees().size());

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testAlbumAddRemove");
		assertNotNull( anAlbum);

		assertEquals( 2, anAlbum.getShares().size());
		assertEquals( 2, anAlbum.getAllSharees().size());

		aSession = anObjectStore.getThreadSession();
		aTransaction = aSession.beginTransaction();

		anAlbum.removeShare( aSharer, aSession);
		assertEquals( 1, anAlbum.getShares().size());
		assertEquals( 1, anAlbum.getAllSharees().size());

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testAlbumAddRemove");
		assertNotNull( anAlbum);

		assertEquals( 1, anAlbum.getShares().size());
		assertEquals( 1, anAlbum.getAllSharees().size());

		anObjectStore.closeThreadSession();
	}

	public void testSetShares() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXPerson aSharer = new PXPerson( "testSetShares.sharer", null);
		PXPerson aSharee0 = new PXPerson( "testSetShares.sharee0", null);
		PXPerson aSharee1 = new PXPerson( "testSetShares.sharee1", null);

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testSetShares");
		anAlbum.setName( "testSetShares");

		aSession.save( aSharer);
		aSession.save( aSharee0);
		aSession.save( aSharee1);
		aSession.save( anAlbum);

		aTransaction.commit();
		anObjectStore.closeThreadSession();
		aSession = anObjectStore.getThreadSession();
		aTransaction = aSession.beginTransaction();
		
		aSharer = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testSetShares.sharer");
		assertNotNull( aSharer);

		aSharee0 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testSetShares.sharee0");
		assertNotNull( aSharee0);

		aSharee1 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testSetShares.sharee1");
		assertNotNull( aSharee1);

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testSetShares");
		assertNotNull( anAlbum);

		Set someSharees = new HashSet();
		someSharees.add( aSharee0);
		someSharees.add( aSharee1);

		anAlbum.setShares( someSharees, aSharer);
		assertEquals( 2, anAlbum.getShares().size());
		assertEquals( 2, anAlbum.getAllSharees().size());
		aTransaction.commit();
		anObjectStore.closeThreadSession();
		
		aSession = anObjectStore.getThreadSession();
		aTransaction = aSession.beginTransaction();
		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testSetShares");
		assertNotNull( anAlbum);
		assertEquals( 2, anAlbum.getShares().size());
		assertEquals( 2, anAlbum.getAllSharees().size());

		someSharees.remove( aSharee0);
		anAlbum.setShares( someSharees, aSharer);
		assertEquals( 1, anAlbum.getShares().size());
		assertEquals( 1, anAlbum.getAllSharees().size());
		assertTrue( anAlbum.getAllSharees().contains( aSharee1));
		aTransaction.commit();
		anObjectStore.closeThreadSession();

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testSetShares");
		assertEquals( 1, anAlbum.getShares().size());
		assertEquals( 1, anAlbum.getAllSharees().size());
		assertTrue( anAlbum.getAllSharees().contains( aSharee1));

		aSession = anObjectStore.getThreadSession();

		// make sure that PXShare instance os removed from the store, not
		// just removed from the relationship
		Criteria aCriteria = aSession.createCriteria( PXShare.class);
		List someShares = aCriteria.list();

		assertNotNull( someShares);
		assertEquals( 1, someShares.size());

		anObjectStore.closeThreadSession();
	}

	public void testSetSharesByName() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXPerson aSharer = new PXPerson( "testSetSharesByName.sharer", null);
		PXPerson anOther = new PXPerson( "testSetSharesByName.anOther", null);
		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testSetSharesByName");
		anAlbum.setName( "testSetSharesByName");

		aSession.save( anAlbum);
		aSession.save( aSharer);
		aSession.save( anOther);

		PXPerson aSharee0 = aSharer.addContact( "aSharee0@pixory.org", "aSharee0");
		PXPerson aSharee1 = aSharer.addContact( "aSharee1@pixory.org", "aSharee1");

		aTransaction.commit();
		aTransaction = aSession.beginTransaction();
		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testSetSharesByName");
		assertNotNull( anAlbum);

		aSharer = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testSetSharesByName.sharer");
		assertNotNull( aSharer);

		Set someNames = new HashSet();

		someNames.add( "aSharee0");
		someNames.add( "aSharee1");
		someNames.add( "anOther");

		anAlbum.setSharesFromContactNames( someNames, aSharer);
		aTransaction.commit();
		
		anObjectStore.closeThreadSession();

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testSetSharesByName");
		assertNotNull( anAlbum);

		aSharee0 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"aSharee0");
		assertNotNull( aSharee0);

		aSharee1 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"aSharee1");
		assertNotNull( aSharee1);

		Set someSharees = anAlbum.getAllSharees();

		assertEquals( 2, someSharees.size());
		assertTrue( someSharees.contains( aSharee0));
		assertTrue( someSharees.contains( aSharee0));

		anObjectStore.closeThreadSession();
	}

	public void testEffectiveSharesWithContacts() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXPerson aSharer = new PXPerson( "testEffective.sharer", null);
		PXPerson anOther = new PXPerson( "testEffective.anOther", null);
		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		PXAlbumFace aPrivateAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		Set someSharees = new HashSet();
        assertTrue(someSharees.isEmpty());
		someSharees.add( anOther);

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testEffective.list");
		anAlbum.setName( "testEffective.list");
		anAlbum.setShares( someSharees, aSharer);
		anAlbum.setShareMethod( PXShareMethod.LIST);

		aPrivateAlbum.setPath( "testEffective.private");
		aPrivateAlbum.setName( "testEffective.private");
		aPrivateAlbum.setShares( someSharees, aSharer);
		aPrivateAlbum.setShareMethod( PXShareMethod.PRIVATE);

		aSession.save( anAlbum);
		aSession.save( aPrivateAlbum);
		aSession.save( aSharer);
		aSession.save( anOther);

		aSession.getTransaction().commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		
		List someShares =
					aSession.createQuery(
						"from share in class org.pixory.pxmodel.PXShare").list();
		assertNotNull(someShares);
		assertEquals(2, someShares.size());

		someShares = PXShare.getEffectiveSharesWithContacts();

		assertNotNull( someShares);
        assertEquals( 1, someShares.size());

		Iterator aShareIterator = someShares.iterator();
		while (aShareIterator.hasNext())
		{
			PXShare aShare = (PXShare) aShareIterator.next();
			assertEquals( anAlbum, aShare.getAlbum());
		}

		anObjectStore.closeThreadSession();
	}
}