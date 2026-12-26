// $Id: PXIdentityTestCase.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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

import java.util.Set;

import org.hibernate.Session;
import org.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXTestCase;
import org.pixory.pxfoundation.PXUUIDHexGenerator;

/**
 */
public class PXIdentityTestCase extends PXTestCase
{
	private static final Log LOG = LogFactory.getLog( PXIdentityTestCase.class);

	public PXIdentityTestCase()
	{
	}

	protected void setUp() throws Exception
	{
		PXModelTestSuite.doTearDown();
		PXModelTestSuite.doSetUp();

		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		Transaction aTransaction = aSession.beginTransaction();

		PXGroup aGroup0 = new PXGroup( "group0");
		PXGroup aGroup1 = new PXGroup( "group1");
		PXGroup aGroup2 = new PXGroup( "group2");
		PXGroup aGroup3 = new PXGroup( "group3");
		PXGroup aGroup4 = new PXGroup( "group4");
		PXPerson aMemberPerson = new PXPerson( "person", new PXEmailAddress(
			"person@group.com"));

		PXAlbumFace anAlbum0 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		anAlbum0.setPath( "album0");
		anAlbum0.setName( "album0");

		PXAlbumFace anAlbum1 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		anAlbum1.setPath( "album1");
		anAlbum1.setName( "album1");

		PXAlbumFace anAlbum2 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		anAlbum2.setPath( "album2");
		anAlbum2.setName( "album2");

		PXAlbumFace anAlbum3 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		anAlbum3.setPath( "album3");
		anAlbum3.setName( "album3");

		PXAlbumFace anAlbum4 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		anAlbum4.setPath( "album4");
		anAlbum4.setName( "album4");

		aSession.save( aGroup0);
		aSession.save( aGroup1);
		aSession.save( aGroup2);
		aSession.save( aGroup3);
		aSession.save( aGroup4);
		aSession.save( aMemberPerson);
		aSession.save( anAlbum0);
		aSession.save( anAlbum1);
		aSession.save( anAlbum2);
		aSession.save( anAlbum3);
		aSession.save( anAlbum4);

		aGroup0.addMember( aGroup1);
		aGroup0.addMember( aGroup2);
		aGroup2.addMember( aGroup3);
		aGroup3.addMember( aGroup0);
		aGroup3.addMember( aMemberPerson);
		aGroup4.addMember( aMemberPerson);

		anAlbum0.addShare( aMemberPerson, aMemberPerson);
		anAlbum0.addShare( aGroup0, aMemberPerson);
		anAlbum0.addShare( aGroup2, aMemberPerson);

		anAlbum1.addShare( aMemberPerson, aMemberPerson);

		anAlbum2.addShare( aGroup0, aMemberPerson);

		anAlbum3.addShare( aGroup4, aMemberPerson);

		anAlbum4.addShare( aGroup1, aMemberPerson);

		aTransaction.commit();
		anObjectStore.closeThreadSession();
	}

	protected void tearDown() throws Exception
	{
		PXModelTestSuite.doTearDown();
	}

	public void runTests() throws Exception
	{
		this.testAllGroups();
		this.testDirectShares();
		this.testGroupShares();
		this.testToSharedAlbums();
		this.testEquals();
	}

	/**
	 * set up a nested group structure to check if graph traversal works properly
	 */
	public void testAllGroups() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		PXGroup aGroup0 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group0");
		PXGroup aGroup2 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group2");
		PXGroup aGroup3 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group3");
		PXGroup aGroup4 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group4");

		assertNotNull( aGroup3);

		Set someGroups = aGroup3.getAllGroups();
		assertNotNull( someGroups);
		assertEquals( 2, someGroups.size());
		assertTrue( someGroups.contains( aGroup2));
		assertTrue( someGroups.contains( aGroup0));

		PXPerson aMemberPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"person");

		assertNotNull( aMemberPerson);
		someGroups = aMemberPerson.getAllGroups();
		assertNotNull( someGroups);
		assertEquals( 4, someGroups.size());
		assertTrue( someGroups.contains( aGroup2));
		assertTrue( someGroups.contains( aGroup0));
		assertTrue( someGroups.contains( aGroup3));
		assertTrue( someGroups.contains( aGroup4));

		aGroup4 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group4");
		assertNotNull( aGroup4);
		someGroups = aGroup4.getAllGroups();
		assertNull( someGroups);

		anObjectStore.closeThreadSession();

	}

	public void testDirectShares() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		PXPerson aMemberPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"person");
		PXAlbumFace anAlbum0 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"path",
			"album0");
		PXAlbumFace anAlbum1 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"album1");

		assertNotNull( aMemberPerson);
		assertNotNull( anAlbum0);
		assertNotNull( anAlbum1);

		Set someDirectAlbums = aMemberPerson.getDirectToSharedAlbums();

		assertNotNull( someDirectAlbums);
		assertEquals( 2, someDirectAlbums.size());
		assertTrue( someDirectAlbums.contains( anAlbum0));
		assertTrue( someDirectAlbums.contains( anAlbum1));

		PXGroup aGroup1 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group1");
		assertNotNull( aGroup1);

		someDirectAlbums = aGroup1.getDirectToSharedAlbums();

		assertNotNull( someDirectAlbums);
		assertEquals( 1, someDirectAlbums.size());

		PXGroup aGroup3 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group3");
		assertNotNull( aGroup3);

		someDirectAlbums = aGroup3.getDirectToSharedAlbums();

		assertNull( someDirectAlbums);

		anObjectStore.closeThreadSession();
	}

	public void testGroupShares() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		PXPerson aMemberPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"person");
		PXAlbumFace anAlbum0 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"path",
			"album0");
		PXAlbumFace anAlbum2 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"album2");
		PXAlbumFace anAlbum3 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"album3");

		assertNotNull( aMemberPerson);
		assertNotNull( anAlbum0);
		assertNotNull( anAlbum2);

		Set someAlbums = aMemberPerson.getGroupToSharedAlbums();

		assertNotNull( someAlbums);
		assertEquals( 3, someAlbums.size());
		assertTrue( someAlbums.contains( anAlbum0));
		assertTrue( someAlbums.contains( anAlbum2));
		assertTrue( someAlbums.contains( anAlbum3));

		PXGroup aGroup1 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group1");
		assertNotNull( aGroup1);

		someAlbums = aGroup1.getGroupToSharedAlbums();

		assertNotNull( someAlbums);
		assertEquals( 2, someAlbums.size());
		assertTrue( someAlbums.contains( anAlbum0));
		assertTrue( someAlbums.contains( anAlbum2));

		PXGroup aGroup4 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group4");
		assertNotNull( aGroup4);

		someAlbums = aGroup4.getGroupToSharedAlbums();
		assertNull( someAlbums);

		anObjectStore.closeThreadSession();
	}

	public void testToSharedAlbums() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		PXPerson aMemberPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"person");
		PXAlbumFace anAlbum0 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"path",
			"album0");
		PXAlbumFace anAlbum1 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"path",
			"album1");
		PXAlbumFace anAlbum2 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"album2");
		PXAlbumFace anAlbum3 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"album3");
		PXAlbumFace anAlbum4 = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"album4");

		assertNotNull( aMemberPerson);
		assertNotNull( anAlbum0);
		assertNotNull( anAlbum1);
		assertNotNull( anAlbum2);
		assertNotNull( anAlbum3);
		assertNotNull( anAlbum4);

		Set someAlbums = aMemberPerson.getToSharedAlbums();

		assertNotNull( someAlbums);
		assertEquals( 4, someAlbums.size());
		assertTrue( someAlbums.contains( anAlbum0));
		assertTrue( someAlbums.contains( anAlbum1));
		assertTrue( someAlbums.contains( anAlbum2));
		assertTrue( someAlbums.contains( anAlbum3));

		PXGroup aGroup1 = (PXGroup) PXModelTestSuite.getObjectForKeyValue(
			PXGroup.class,
			"name",
			"group1");
		assertNotNull( aGroup1);

		someAlbums = aGroup1.getToSharedAlbums();

		assertNotNull( someAlbums);
		assertEquals( 3, someAlbums.size());
		assertTrue( someAlbums.contains( anAlbum0));
		assertTrue( someAlbums.contains( anAlbum2));
		assertTrue( someAlbums.contains( anAlbum4));

		anObjectStore.closeThreadSession();
	}
	
	public void testEquals() throws Exception
	{
		PXPerson person = new PXPerson("Ronald", new PXEmailAddress("ronald@pulleman.com"));
		person.setIsDeleted(Boolean.TRUE);
		
		PXGroup group = new PXGroup("Ronald");
		group.setIsDeleted(Boolean.TRUE);
		
		assertEquals(false, person.equals(group));
		
		assertEquals(false, group.equals(person));
	}
}