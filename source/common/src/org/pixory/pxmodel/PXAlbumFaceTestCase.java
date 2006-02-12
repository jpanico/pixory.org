// $Id: PXAlbumFaceTestCase.java,v 1.4 2006/01/24 15:19:27 tsapul Exp $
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

import java.io.File;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXDateUtility;
import org.pixory.pxfoundation.PXTestCase;
import org.pixory.pxfoundation.PXUUIDHexGenerator;

/**
 * tests and demonstrates the or-mapping techniques used for the PXAlbumFace
 * using the latest SchemaVersion
 */
public class PXAlbumFaceTestCase extends PXTestCase
{
	private static final Log LOG= LogFactory.getLog( PXAlbumFaceTestCase.class);

	public PXAlbumFaceTestCase()
	{
	}
	
	public PXAlbumFaceTestCase(String name)
	{ 
		
	}

	protected void setUp() throws Exception
	{
		PXModelTestSuite.doSetUp();
	}

	protected void tearDown() throws Exception
	{
		PXModelTestSuite.doTearDown();
	}

	public void runTests() throws Exception
	{
		this.testUpdateFace();
		this.testGetFace();
		this.testRemoveFace();
		this.testModifyFace();
		this.testAccessible();
		this.testTimestamps();
		this.testRemoveFacesBefore();
	}

	public void testUpdateFace() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		// first, lets clean out the table
		Transaction aTransaction = aSession.beginTransaction();
		String hqlDelete = "delete org.pixory.pxmodel.PXAlbumFace album";
		aSession.createQuery(hqlDelete).executeUpdate();
		aTransaction.commit();

		String hqlList = "from org.pixory.pxmodel.PXAlbumFace album";
		List someAlbums = aSession.createQuery(hqlList).list();
		assertEquals( 0, someAlbums.size());

		File aTestAlbumPath = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent anAlbumContent = PXAlbumContent.albumAtPath( aTestAlbumPath);

		assertNotNull( anAlbumContent);

		PXAlbumFace.updateFaceForAlbum( anAlbumContent);

		someAlbums = aSession.createQuery(hqlList).list();
		assertEquals( 1, someAlbums.size());

		PXAlbumFace aFace = (PXAlbumFace) someAlbums.get( 0);

		assertEquals( aFace.getAlbumPath(), aTestAlbumPath);

		anObjectStore.closeThreadSession();
	}

	/**
	 * relies on db rows inserted in previous test
	 */
	public void testGetFace() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		File aTestAlbumPath = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumFace aFace = PXAlbumFace.getFaceForPath( aTestAlbumPath.getAbsolutePath());

		assertNotNull( aFace);
		assertEquals( aFace.getAlbumPath(), aTestAlbumPath);

		anObjectStore.closeThreadSession();
	}

	/**
	 * relies on db rows inserted in previous test
	 */
	public void testRemoveFace() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		File aTestAlbumPath = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumFace aFace = PXAlbumFace.getFaceForPath( aTestAlbumPath.getAbsolutePath());

		assertNotNull( aFace);

		PXAlbumFace.removeFaceFromStore( aFace);

		aFace = PXAlbumFace.getFaceForPath( aTestAlbumPath.getAbsolutePath());
		assertNull( aFace);

		Session aSession = anObjectStore.getThreadSession();

		String hqlList = "from org.pixory.pxmodel.PXAlbumFace album";
		List someAlbums = aSession.createQuery(hqlList).list();
		assertEquals( 0, someAlbums.size());

		anObjectStore.closeThreadSession();
	}

	public void testModifyFace() throws Exception
	{

		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.createSession();

		// first, lets clean out the table
		Transaction aTransaction = aSession.beginTransaction();
		String hqlDelete = "delete org.pixory.pxmodel.PXAlbumFace";
		aSession.createQuery(hqlDelete).executeUpdate();
		aTransaction.commit();

		String hqlList = "from org.pixory.pxmodel.PXAlbumFace album";
		List someAlbums = aSession.createQuery(hqlList).list();
		assertEquals( 0, someAlbums.size());

		aTransaction = aSession.beginTransaction();
		PXAlbumFace anAlbumFace = new PXAlbumFace();
		PXUUIDHexGenerator anIdGenerator = PXUUIDHexGenerator.getDefaultGenerator();

		// first insert a couple of rows
		anAlbumFace.setId( anIdGenerator.generate());
		anAlbumFace.setPath( "/aa/bb/cc");
		anAlbumFace.setName( "my album");
		anAlbumFace.setStartDate( new Date());
		anAlbumFace.setEndDate( new Date());

		aSession.save( anAlbumFace);
		
		PXAlbumFace anAlbumFace2 = new PXAlbumFace();
		anAlbumFace2.setId( anIdGenerator.generate());
		anAlbumFace2.setPath( "/bb/cc/dd");
		anAlbumFace2.setName( "my album");
		anAlbumFace2.setStartDate( new Date());
		anAlbumFace2.setEndDate( new Date());
		anAlbumFace2.setIsPublic( Boolean.TRUE);

		aSession.save( anAlbumFace2);
		aTransaction.commit(); 

		// now see if we can fetch them properly
    	String hqlPublicList = "from org.pixory.pxmodel.PXAlbumFace album where album.isPublic = :ispublic";
		
		someAlbums = aSession.createQuery(hqlPublicList).setBoolean("ispublic", true).list();
		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		anAlbumFace = (PXAlbumFace) someAlbums.get( 0);
		assertEquals( "my album", anAlbumFace.getName());

		// now update that one row
		aTransaction = aSession.beginTransaction();

		anAlbumFace.setIsPublic( Boolean.FALSE);
		aTransaction.commit();

		anObjectStore.closeThreadSession();
		aSession = anObjectStore.createSession();

		
		someAlbums = aSession.createQuery(hqlPublicList).setBoolean("ispublic", false).list();

		assertNotNull( someAlbums);
		assertEquals( 2, someAlbums.size());

		anObjectStore.closeThreadSession();

	}

	public void testAccessible() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		Transaction aTransaction = aSession.beginTransaction();

		PXUserAccount anAdminAccount = PXModelTestSuite.createAccount(
			"testAccessible.admin",
			Boolean.TRUE);

		PXUserAccount aViewerAccount0 = PXModelTestSuite.createAccount(
			"testAccessible.viewer0",
			Boolean.FALSE);
		PXUserAccount aViewerAccount1 = PXModelTestSuite.createAccount(
			"testAccessible.viewer1",
			Boolean.FALSE);

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testAccessible");
		anAlbum.setName( "testAccessible");

		aSession.save( anAdminAccount);
		aSession.save( aViewerAccount0);
		aSession.save( aViewerAccount1);
		aSession.save( anAlbum);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		PXPerson anAdmin = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAccessible.admin");
		PXPerson aViewer0 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAccessible.viewer0");
		PXPerson aViewer1 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAccessible.viewer1");

		assertNotNull( anAdmin);
		assertEquals( "testAccessible.admin", anAdmin.getName());

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testAccessible");
		assertNotNull( anAlbum);

		// the default ShareMethod is URL, so everyone should access
		assertTrue( anAlbum.isAccessibleTo( anAdmin));
		assertTrue( anAlbum.isAccessibleTo( aViewer0));
		assertTrue( anAlbum.isAccessibleTo( aViewer1));
		assertTrue( anAlbum.isAccessibleTo( null));

		anAlbum.setShareMethod( PXShareMethod.PUBLIC);
		assertTrue( anAlbum.isAccessibleTo( anAdmin));
		assertTrue( anAlbum.isAccessibleTo( aViewer0));
		assertTrue( anAlbum.isAccessibleTo( aViewer1));
		assertTrue( anAlbum.isAccessibleTo( null));

		anAlbum.setShareMethod( PXShareMethod.PRIVATE);
		assertTrue( anAlbum.isAccessibleTo( anAdmin));
		assertTrue( !anAlbum.isAccessibleTo( aViewer0));
		assertTrue( !anAlbum.isAccessibleTo( aViewer1));
		assertTrue( !anAlbum.isAccessibleTo( null));

		anAlbum.setShareMethod( PXShareMethod.LIST);
		assertTrue( anAlbum.isAccessibleTo( anAdmin));
		assertTrue( !anAlbum.isAccessibleTo( aViewer0));
		assertTrue( !anAlbum.isAccessibleTo( aViewer1));
		assertTrue( !anAlbum.isAccessibleTo( null));

		aTransaction = aSession.beginTransaction();

		anAlbum.addShare( aViewerAccount0.getPerson(), anAdmin);

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testAccessible");
		assertNotNull( anAlbum);

		anAdmin = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAccessible.admin");
		aViewer0 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAccessible.viewer0");
		aViewer1 = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testAccessible.viewer1");

		assertTrue( anAlbum.isAccessibleTo( anAdmin));
		assertTrue( anAlbum.isAccessibleTo( aViewer0));
		assertTrue( !anAlbum.isAccessibleTo( aViewer1));
		assertTrue( !anAlbum.isAccessibleTo( null));

		anObjectStore.closeThreadSession();

	}

	public void testTimestamps() throws Exception
	{
		PXObjectStore aStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = aStore.getThreadSession();
		Transaction aTransaction = aSession.beginTransaction();

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testTimestamps");
		anAlbum.setName( "testTimestamps");

		aSession.save( anAlbum);

		aTransaction.commit();
		aStore.closeThreadSession();

		aSession = aStore.getThreadSession();
		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testTimestamps");

		assertNotNull( anAlbum);
		assertEquals( "testTimestamps", anAlbum.getName());
		assertNotNull( anAlbum.getCreationDate());
		assertNotNull( anAlbum.getLastUpdateDate());
		assertEquals( anAlbum.getCreationDate(), anAlbum.getLastUpdateDate());

		Date aCreateDate = anAlbum.getCreationDate();
		 // have to do a sleep otherwise, with these fast computers the time stays the same.
		Thread.sleep(1000);
		
		aTransaction = aSession.beginTransaction();

		anAlbum.setName( "testTimestamps.update");

		aTransaction.commit();

		aStore.closeThreadSession();

		aSession = aStore.getThreadSession();
		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testTimestamps");

		assertNull( anAlbum);

		anAlbum = (PXAlbumFace) PXModelTestSuite.getObjectForKeyValue(
			PXAlbumFace.class,
			"name",
			"testTimestamps.update");

		assertNotNull( anAlbum);
		assertEquals( "testTimestamps.update", anAlbum.getName());

		assertEquals( aCreateDate, anAlbum.getCreationDate());
		assertTrue(!aCreateDate.equals( anAlbum.getLastUpdateDate()));
		assertTrue( PXDateUtility.equalsWithinMinute(
			anAlbum.getCreationDate(),
			anAlbum.getLastUpdateDate()));

		aStore.closeThreadSession();
	}

	public void testRemoveFacesBefore() throws Exception
	{
		PXObjectStore aStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = aStore.getThreadSession();
		Transaction aTransaction = aSession.beginTransaction();

		// first, lets clean out the table
		String hqlDelete = "delete from org.pixory.pxmodel.PXAlbumFace album";
		aSession.createQuery(hqlDelete).executeUpdate();
		aTransaction.commit();

		aTransaction = aSession.beginTransaction();

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testRemoveFacesBefore.before.0");
		anAlbum.setName( "testRemoveFacesBefore.before.0");

		aSession.save( anAlbum);

		anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testRemoveFacesBefore.before.1");
		anAlbum.setName( "testRemoveFacesBefore.before.1");

		aSession.save( anAlbum);

		aTransaction.commit();
		
		Thread.sleep(100);  
		Date aCutoffDate = new Date();
		

		aTransaction = aSession.beginTransaction();

		anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testRemoveFacesBefore.after.0");
		anAlbum.setName( "testRemoveFacesBefore.after.0");

		aSession.save( anAlbum);


		anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testRemoveFacesBefore.after.1");
		anAlbum.setName( "testRemoveFacesBefore.after.1");

		aSession.save( anAlbum);

		aTransaction.commit();

		Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);
		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 4, someAlbums.size());

		aStore.closeThreadSession();

		PXAlbumFace.removeFacesUpdatedBefore( aCutoffDate);

		aSession = aStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXAlbumFace.class);
		someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 2, someAlbums.size());

		Iterator anAlbumIterator = someAlbums.iterator();
		while (anAlbumIterator.hasNext())
		{
			PXAlbumFace aFace = (PXAlbumFace) anAlbumIterator.next();
			String anAlbumName = aFace.getName();

			assertTrue( anAlbumName.startsWith( "testRemoveFacesBefore.after"));

		}

		aStore.closeThreadSession();
	}
}