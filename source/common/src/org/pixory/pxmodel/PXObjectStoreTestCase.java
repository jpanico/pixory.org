// $Id: PXObjectStoreTestCase.java,v 1.5 2006/09/24 17:02:36 tsapul Exp $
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

import junit.framework.TestCase;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Expression;
import org.pixory.pxfoundation.PXUUIDHexGenerator;

import java.io.File;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * The idea here is to catch something in an ObjectStoreVersion upgrade that
 * would break backwards compatibility. Before each new ObjectStoreVersion is
 * deployed, take a snapshot of an existing in production DB and save it under
 * versioned.dbs in test.data. Then test to make sure that each old db version
 * can be upgraded to the most recent version while the old invariants still
 * hold.
 * 
 * every test method is responsible for cleaning up after itself-- help keep
 * pixory tidy!
 *  
 */
public class PXObjectStoreTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXObjectStoreTestCase.class);

	public PXObjectStoreTestCase(String name)
	{
		super( name);
	}

	protected void setUp() throws Exception
	{
		PXModelTestSuite.doSetUp();
	}

	protected void tearDown() throws Exception
	{
		PXModelTestSuite.doTearDown();
	}

	//	public void testHsql172bug() throws Exception
	//	{
	//		Integer aVersion = new Integer(0);
	//		PXObjectStoreVersion anObjectStoreVersion =
	//			PXObjectStoreVersion.getVersion(aVersion);
	//		String aDatasetIdentifier =
	//			PXModelTestSuite.getDBDatasetIdentifierForVersion(aVersion);
	//		PXObjectStore anObjectStore = new PXObjectStore(anObjectStoreVersion);
	//		// now setup the ObjectStore at destination, which should cause automagic
	//		// upgrade
	//		anObjectStore.setup(aDatasetIdentifier);
	//		
	//		Session aSession = anObjectStore.createSession();
	//		Connection aConnection = aSession.connection();
	//		DatabaseMetaData someMetadata = aConnection.getMetaData();
	//		String[] someTypes = { "TABLE" };
	//		ResultSet aResultSet = someMetadata.getTables(null, null, null,
	// someTypes);
	//		List someResults = PXSqlUtility.asDictionaries( aResultSet);
	//		
	//		aConnection.close();
	//	}

	public void testObjectStoreInitialization() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.setupNullObjectStore();

		File aNullDBFile = PXModelTestSuite.getNullDBDirectory();
		String[] someDataFiles = aNullDBFile.list();

		assertEquals( 3, someDataFiles.length);

		PXModelTestSuite.teardownNullObjectStore();

		someDataFiles = aNullDBFile.list();

		int aFileCount = 0;

		if (someDataFiles != null)
		{
			aFileCount = someDataFiles.length;
		}

		assertEquals( 0, aFileCount);
	}

	public void test0Upgrade() throws Exception
	{
		Integer aVersion = new Integer( 0);
		PXObjectStore aStore = PXModelTestSuite.upgradeVersionedObjectStore( aVersion);
		Integer aStoreVersion = PXObjectStoreVersion.getDatabaseVersionNumber( aStore);

		assertEquals( 4, aStoreVersion.intValue());

		Session aSession = aStore.getThreadSession();
		// first make sure we can read the Face that is already in the db
		Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		PXAlbumFace anAlbum = (PXAlbumFace) someAlbums.get( 0);

		assertEquals( "test.album", anAlbum.getName());

		PXAlbumFace aNewAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		aNewAlbum.setPath( "test0Upgrade");
		aNewAlbum.setName( "test0Upgrade");

		aSession.save( aNewAlbum);
		aSession.flush();

		aStore.closeThreadSession();

		aSession = aStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXAlbumFace.class);

		someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 2, someAlbums.size());

		aStore.closeThreadSession();
		aStore.teardown();
		PXModelTestSuite.deleteTestDBs();
	}

	public void test1Upgrade() throws Exception
	{
		Integer aVersion = new Integer( 1);
		PXObjectStore aStore = PXModelTestSuite.upgradeVersionedObjectStore( aVersion);

		Integer aStoreVersion = PXObjectStoreVersion.getDatabaseVersionNumber( aStore);

		assertEquals( 4, aStoreVersion.intValue());

		Session aSession = aStore.getThreadSession();
		// first make sure we can read the Face that is already in the db
		Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);
		// N.B. the upgrade to schema version 2 should populate the shareMethod
		// property from the isPublic property. Test to make sure this is true.
		aCriteria.add( Expression.eq( "shareMethod", PXShareMethod.PUBLIC));

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		PXAlbumFace anAlbum = (PXAlbumFace) someAlbums.get( 0);

		assertEquals( "test", anAlbum.getName());
		//make sure the default sharemethod is working
		assertEquals( PXShareMethod.PUBLIC, anAlbum.getShareMethod());
		// this upgrade involves adding a column to the PXAlbumFace table.
		// let's make sure the new column works
		anAlbum.setShareMethod( PXShareMethod.LIST);

		PXUserAccount anAdminAccount = PXUserAccount.getAdminAccount();

		assertNotNull( anAdminAccount);
		PXPerson anAdmin = anAdminAccount.getPerson();

		assertNotNull( anAdmin);
		assertEquals( "Rika & Joe", anAdmin.getName());

		Set someContacts = anAdmin.getContacts();

		assertNotNull( someContacts);
		
		PXPerson person;
		Iterator iter = someContacts.iterator();
		while (iter.hasNext()){
			person = (PXPerson)iter.next();
			LOG.debug(person.getName());
		}

        //	MUM and DAD are added twice in the contacts DB so one is not punt into the set
		assertEquals( 24, someContacts.size());  

		anAdmin.addContact( "test1Upgrade@pixory.org", "test1Upgrade");
		anAdminAccount.setConfiguration(
			PXConfigurationAttribute.SMTP_USERNAME,
			"test1Upgrade");

		aSession.flush();
		aStore.closeThreadSession();

		aSession = aStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXAlbumFace.class);

		aCriteria.add( Expression.eq( "isPublic", Boolean.TRUE));

		someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		anAlbum = (PXAlbumFace) someAlbums.get( 0);

		assertEquals( PXShareMethod.LIST, anAlbum.getShareMethod());

		anAdminAccount = PXUserAccount.getAdminAccount();

		assertNotNull( anAdminAccount);
		assertEquals(
			"test1Upgrade",
			anAdminAccount.getConfiguration( PXConfigurationAttribute.SMTP_USERNAME));

		anAdmin = anAdminAccount.getPerson();

		assertNotNull( anAdmin);

		someContacts = anAdmin.getContacts();

		assertNotNull( someContacts);
		 //	MUM and DAD are added twice in the contacts DB so one is not put into the set
		assertEquals( 25, someContacts.size());

		aStore.closeThreadSession();
		aStore.teardown();
		PXModelTestSuite.deleteTestDBs();
	}

	public void test2Upgrade() throws Exception
	{
		Integer aVersion = new Integer( 2);
		PXObjectStore aStore = PXModelTestSuite.upgradeVersionedObjectStore( aVersion);

		Integer aStoreVersion = PXObjectStoreVersion.getDatabaseVersionNumber( aStore);

		assertEquals( 4, aStoreVersion.intValue());

		Session aSession = aStore.getThreadSession();
		// first make sure we can read the Face that is already in the db
		Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);
		// N.B. the upgrade to schema version 2 should populate the shareMethod
		// property from the isPublic property. Test to make sure this is true.
		aCriteria.add( Expression.eq( "shareMethod", PXShareMethod.PUBLIC));

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		PXAlbumFace anAlbum = (PXAlbumFace) someAlbums.get( 0);

		assertEquals( "Lily's new toys", anAlbum.getName());
		//make sure the default sharemethod is working
		assertEquals( PXShareMethod.PUBLIC, anAlbum.getShareMethod());

		PXUserAccount anAdminAccount = PXUserAccount.getAdminAccount();

		assertNotNull( anAdminAccount);
		PXPerson anAdmin = anAdminAccount.getPerson();

		assertNotNull( anAdmin);
		assertEquals( "Joe & Rika", anAdmin.getName());

		Set someContacts = anAdmin.getContacts();

		assertNotNull( someContacts);
		//One item extra in database. However this one is being filtered since it has the same hashcode.
		assertEquals( 31, someContacts.size());

		aStore.closeThreadSession();

		PXAlbumFace aFace = PXAlbumFace.getFaceForPath( "/home/pixory/images/test");

		assertNotNull( aFace);
		assertEquals( "stock", aFace.getName());
		// because this row came from previous version, creationDate should be
		// unpopulated
		assertNull( aFace.getCreationDate());

		// the latest upgrade (3) adds lastUpdateDate and creationDate to
		// PXAlbumFace, so let's test those
		aSession = aStore.getThreadSession();

		Transaction aTransaction = aSession.beginTransaction();
		Date aDate = new Date();

		// let's make sure that we can at least manually manipulate this field
		aFace.setCreationDate( aDate);

		aTransaction.commit();
		aStore.closeThreadSession();

		aFace = PXAlbumFace.getFaceForPath( "/home/pixory/images/test");
		assertNotNull( aFace);

		assertEquals( aDate, aFace.getCreationDate());

		aStore.teardown();
		PXModelTestSuite.deleteTestDBs();
	}

    public void test3Upgrade() throws Exception{
        Integer aVersion = new Integer(3);
		PXObjectStore aStore = PXModelTestSuite.upgradeVersionedObjectStore( aVersion);

		Integer aStoreVersion = PXObjectStoreVersion.getDatabaseVersionNumber( aStore);

		assertEquals( 4, aStoreVersion.intValue());

		Session aSession = aStore.getThreadSession();

        // Just a quick check to see if we are testing against the correct db.
        Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());
        PXAlbumFace anAlbum = (PXAlbumFace) someAlbums.get( 0);

		assertEquals( "Wintersport Ortisei", anAlbum.getName());


        //ok this is the db I expected
        //And is the new table added?
        aCriteria = aSession.createCriteria(PXSettings.class);

        List settings = aCriteria.list();
        assertNotNull( settings);
		assertEquals( 1, settings.size());
        PXSettings pxSetting = (PXSettings)settings.get(0);
        // look if imagefolder property is transferred correctly and old one removed
        assertEquals("/Users/ronald/images",pxSetting.getImageDirectory());

        String findQuery = "from org.pixory.pxmodel.PXUserAccount as userAccount where userAccount.isAdmin = TRUE";
	    List someUsers = aSession.createQuery(findQuery).list();

	    if ((someUsers != null) && (someUsers.size() > 0))
        {
          PXUserAccount adminUser = (PXUserAccount)someUsers.get(0);
          String imageFolder = (String)adminUser.getConfiguration(PXConfigurationAttribute.IMAGE_ROOT);
          String ignoreDirs = (String)adminUser.getConfiguration(PXConfigurationAttribute.IGNORE_DIRECTORIES);
          assertEquals("", imageFolder);
          assertEquals("", ignoreDirs);  
        }

        /*
        the next tests are dependent on the data in the Preferences. This is a test on a local system
         Ronald's MacBook. I don't want to add it manually, test it and then remove it. Perhaps I will later.
        assertEquals(Boolean.TRUE,pxSetting.getAllowComposerWanlogin());

        assertEquals(Boolean.FALSE, pxSetting.getAuthenticate());

        assertEquals(Boolean.TRUE, pxSetting.getEnableBackthumb());

        assertEquals(new Integer(6666), pxSetting.getFtpPort());

        assertEquals(Boolean.TRUE, pxSetting.getInstalled());

        assertEquals(Boolean.TRUE, pxSetting.getMaskWanPort());

        assertEquals(new Integer(5555), pxSetting.getServletPort());

        assertEquals("smtphost.nl" ,pxSetting.getSmtphost());

        assertEquals("pass", pxSetting.getSmtppass());

        assertEquals("user", pxSetting.getSmtpuser());

        assertEquals("wop.nl",pxSetting.getWanHostname());
*/

        aStore.closeThreadSession();

		aStore.teardown();
		PXModelTestSuite.deleteTestDBs();

    }

    public void testShutdownScriptStore4() throws Exception{
        PXObjectStore aStore = PXModelTestSuite.getLatestObjectStore();


        //execute the new database shutdown procedure (OLD one is just SHUTDOWN)


		aStore.teardown();

        File aTestDataDir = PXModelTestSuite.getTestDataDirectory();
        File latestDBDir = new File(aTestDataDir, "testdb." + PXObjectStoreVersion.getLatestVersionNumber());

        String[] someDataFiles = latestDBDir.list();

        //there should be 2 files. .properties and .script in Store4 instead of the extra .data
        assertEquals( 2, someDataFiles.length);
        PXModelTestSuite.deleteTestDBs();
    }

}