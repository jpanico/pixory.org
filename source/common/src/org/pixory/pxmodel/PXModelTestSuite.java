// $Id: PXModelTestSuite.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import java.io.File;
import java.util.Iterator;
import java.util.List;

import junit.framework.Test;
import net.sf.hibernate.Criteria;
import net.sf.hibernate.Session;
import net.sf.hibernate.expression.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXLogConfiguration;
import org.pixory.pxfoundation.PXTestSuite;

public class PXModelTestSuite extends PXTestSuite
{
	private static final Log LOG = LogFactory.getLog( PXModelTestSuite.class);

	public static final String TEST_ALBUM_NAME = "test.album";
	public static final String TEST_DATA_DIR_NAME = "test.data";
	public static final String RANDOM_FILE_DIR_NAME = "random.files";

	private static final String NULL_DB_DIR_NAME = "testdb.null";
	private static final String NULL_DB_NAME = "test";

	private static final String TEST_DB_DIR_PREFIX = "testdb.";
	private static final String TEST_DB_NAME = "test";

	private static final String VERSIONED_DBS_DIR_NAME = "versioned.dbs";

	private static File _testDataDirectory;
	private static File _randomFileDirectory;
	private static File _testAlbumDirectory;
	private static File _nullDBDirectory;
	private static File _versionedDbsDirectory;
	private static PXObjectStore _nullObjectStore;
	private static PXObjectStore _latestObjectStore;

	public PXModelTestSuite(String name)
	{
		super( name);
	}

	public static Test suite()
	{
		PXLogConfiguration.configure();
		
		PXModelTestSuite suite = new PXModelTestSuite( "pxmodel");

		suite.addTestSuite( PXAlbumArchiveTestCase.class);
		suite.addTestSuite( PXAlbumContentTestCase.class);
		suite.addTestSuite( PXAlbumManagerTestCase.class);
		suite.addTestSuite( PXObjectStoreVersionTestCase.class);
		suite.addTestSuite( PXObjectStoreTestCase.class);
		suite.addTest( new PXAlbumFaceTestCase());
		suite.addTest( new PXPersonTestCase());
		suite.addTestSuite( PXUserAccountTestCase.class);
		suite.addTestSuite( PXConfigurationAttributeTestCase.class);
		suite.addTest( new PXGroupTestCase());
		suite.addTest( new PXInvitationTestCase());
		suite.addTestSuite( PXShareMethodTestCase.class);
		suite.addTestSuite( PXShareTestCase.class);
		suite.addTestSuite( PXSessionUtilityTestCase.class);
		suite.addTest( new PXIdentityTestCase());

		//		suite.addTestSuite(PXHsqlDbTestCase.class );

		return suite;
	}

	protected void setUp() throws Exception
	{
		doSetUp();
	}

	protected void tearDown() throws Exception
	{
		doTearDown();
	}

	static void doSetUp() throws Exception
	{
		PXFileFilters.setIgnoreDirNames( new String[] { "CVS" });
	}

	static void doTearDown() throws Exception
	{
		LOG.info( "tearing down...");

		teardownLatestObjectStore();
		teardownNullObjectStore();

		Thread.sleep( 1000);
		deleteTestDBs();
	}

	static PXObjectStore getLatestObjectStore() throws Exception
	{
		if (_latestObjectStore == null)
		{
			_latestObjectStore = PXObjectStore.getInstance();
			String aDatasetId = getDBDatasetIdentifierForVersion( PXObjectStoreVersion.getLatestVersionNumber());

			_latestObjectStore.setup( aDatasetId);
		}
		return _latestObjectStore;
	}

	static void teardownLatestObjectStore() throws Exception
	{
		if (_latestObjectStore != null)
		{
			_latestObjectStore.teardown();
			_latestObjectStore = null;
		}
	}

	static void deleteTestDBs()
	{
		getNullDBDirectory().delete();

		List someVersions = PXObjectStoreVersion.getAllVersions();
		if (someVersions != null)
		{
			Iterator aVersionIterator = someVersions.iterator();
			while (aVersionIterator.hasNext())
			{
				PXObjectStoreVersion aVersion = (PXObjectStoreVersion) aVersionIterator.next();
				Integer aVersionNumber = aVersion.getVersionNumber();
				File aDBDir = getDBDirectoryForVersion( aVersionNumber);
				if (aDBDir.isDirectory())
				{
					boolean aDeleted = PXFileUtility.delete( aDBDir);
					if (aDeleted)
					{
						LOG.debug( "deleted: " + aDBDir);
					}
					else
					{
						LOG.warn( "could not delete: " + aDBDir);
					}
				}
			}
		}

	}

	static PXObjectStore setupNullObjectStore() throws Exception
	{
		if (_nullObjectStore == null)
		{
			// make sure the null-db starts out empty
			File aNullDBFile = PXModelTestSuite.getNullDBDirectory();
			PXFileUtility.deleteMatching( aNullDBFile, "test.*");

			PXObjectStoreVersion aModel = PXObjectStoreVersion.getNullInstance();
			String aDBDatasetIdentifier = getNullDBDatasetIdentifier();

			_nullObjectStore = new PXObjectStore( aModel);

			_nullObjectStore.setup( aDBDatasetIdentifier);
		}
		return _nullObjectStore;
	}

	static void teardownNullObjectStore() throws Exception
	{
		if (_nullObjectStore != null)
		{
			_nullObjectStore.teardown();

			_nullObjectStore = null;

			File aNullDBFile = getNullDBDirectory();
			PXFileUtility.delete( aNullDBFile);
		}
	}

	static File getNullDBDirectory()
	{
		if (_nullDBDirectory == null)
		{
			File aTestDataDir = PXModelTestSuite.getTestDataDirectory();

			_nullDBDirectory = new File( aTestDataDir, NULL_DB_DIR_NAME);
		}
		return _nullDBDirectory;
	}

	/**
	 * a directory that holds previously recorded "test" databases, each one
	 * corresponding to a particular PXObjectStoreVersion
	 */
	static File getVersionedDbsDirectory()
	{
		if (_versionedDbsDirectory == null)
		{
			File aDataDir = PXModelTestSuite.getTestDataDirectory();

			_versionedDbsDirectory = new File( aDataDir, VERSIONED_DBS_DIR_NAME);
		}
		return _versionedDbsDirectory;
	}

	/**
	 * a directory that holds a previously recorded "test" database to the
	 * PXObjectStoreVersion specified with versionNumber param
	 */
	static File getVersionedDbDirectory(Integer version)
	{
		File getVersioned = null;

		if (version != null)
		{
			File aParentDir = getVersionedDbsDirectory();
			if (aParentDir != null)
			{
				String aDBDirectoryName = TEST_DB_DIR_PREFIX + version;

				getVersioned = new File( aParentDir, aDBDirectoryName);
			}
		}
		return getVersioned;
	}

	/**
	 * copies the previously recorded db to the file location indicated by
	 * getDBDirectoryForVersion. Then it creates a currentVersion of
	 * PXObjectStore and sets it up with the copied db. This forces an upgrade of
	 * the db from versionNumber to current
	 */
	static PXObjectStore upgradeVersionedObjectStore(Integer version)
		throws Exception
	{
		PXObjectStore upgradeVersioned = null;

		if (version != null)
		{
			File aSourceDbDirectory = getVersionedDbDirectory( version);
			File aDestinationDbDirectory = getDBDirectoryForVersion( version);

			if ((aSourceDbDirectory != null) && (aDestinationDbDirectory != null))
			{
				PXFileUtility.copyFilesFromDirectory(
					aSourceDbDirectory,
					aDestinationDbDirectory,
					null);

				upgradeVersioned = PXObjectStore.getInstance();
				upgradeVersioned.setup( getDBDatasetIdentifierForVersion( version));
			}
		}
		return upgradeVersioned;
	}

	/**
	 * also creates the directory if it doesn't already exist
	 * 
	 * @param version
	 * @return
	 */
	static File getDBDirectoryForVersion(Integer version)
	{
		File getDBDirectoryForVersion = null;
		if (version != null)
		{
			File aTestDataDir = PXModelTestSuite.getTestDataDirectory();
			String aDBDirectoryName = TEST_DB_DIR_PREFIX + version;

			getDBDirectoryForVersion = new File( aTestDataDir, aDBDirectoryName);

			if (!getDBDirectoryForVersion.exists())
			{
				getDBDirectoryForVersion.mkdirs();
			}
		}
		return getDBDirectoryForVersion;
	}

	static String getNullDBDatasetIdentifier()
	{
		String getNullDBDatasetIdentifier = null;
		File aNullDBDirectory = getNullDBDirectory();

		if (aNullDBDirectory != null)
		{
			getNullDBDatasetIdentifier = aNullDBDirectory.getAbsolutePath() + "/"
				+ NULL_DB_NAME;

		}
		return getNullDBDatasetIdentifier;
	}

	static String getDBDatasetIdentifierForVersion(Integer version)
	{
		String getDBDatasetIdentifierForVersion = null;
		File aDBDirectory = getDBDirectoryForVersion( version);

		if ((version != null) && (aDBDirectory != null))
		{
			getDBDatasetIdentifierForVersion = aDBDirectory.getAbsolutePath()
				+ "/" + TEST_DB_NAME;

		}
		return getDBDatasetIdentifierForVersion;
	}

	static File getTestDataDirectory()
	{
		if (_testDataDirectory == null)
		{
			File aCurrentDir = PXFileUtility.getCurrentDirectory();

			_testDataDirectory = new File( aCurrentDir, TEST_DATA_DIR_NAME);
		}
		return _testDataDirectory;
	}

	static File getRandomFileDirectory()
	{
		if (_randomFileDirectory == null)
		{
			File aTestDataDir = getTestDataDirectory();

			_randomFileDirectory = new File( aTestDataDir, RANDOM_FILE_DIR_NAME);
		}
		return _randomFileDirectory;
	}

	static File getTestAlbumDirectory()
	{
		if (_testAlbumDirectory == null)
		{
			File aTestDataDirectory = getTestDataDirectory();

			_testAlbumDirectory = new File( aTestDataDirectory, TEST_ALBUM_NAME);
		}
		return _testAlbumDirectory;
	}

	/**
	 * creates linked Account->Person->EmailAddress all at once
	 */
	static PXUserAccount createAccount(String name, Boolean isAdmin)
		throws Exception
	{
		PXUserAccount createAdminAccount = new PXUserAccount();
		PXEmailAddress anAddress = new PXEmailAddress();
		PXPerson aPerson = new PXPerson( null, anAddress);

		aPerson.setUserAccont( createAdminAccount);
		createAdminAccount.setIsAdmin( isAdmin);

		createAdminAccount.setUsername( name);
		createAdminAccount.setPasswordFromClear( name);
		aPerson.setName( name);
		anAddress.setAddress( name);

		return createAdminAccount;
	}

	/**
	 * uses getLatestObjectStore()
	 * 
	 * @return matching person from the current threadSession
	 */
	static PXPersistentObject getObjectForKeyValue(
		Class clazz,
		String key,
		Object value) throws Exception
	{
		PXPersistentObject getObject = null;

		if ((clazz != null) && (key != null) && (value != null))
		{
			PXObjectStore anObjectStore = getLatestObjectStore();

			Session aSession = anObjectStore.getThreadSession();
			Criteria aCriteria = aSession.createCriteria( clazz);

			aCriteria.add( Expression.eq( key, value));

			List someObjects = aCriteria.list();

			if ((someObjects != null) && (someObjects.size() == 1))
			{
				getObject = (PXPersistentObject) someObjects.get( 0);
			}
		}
		return getObject;
	}
}