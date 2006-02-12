// $Id: PXUserAccountTestCase.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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
import java.util.Iterator;
import java.util.List;

import junit.framework.TestCase;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * tests and demonstrates the or-mapping techniques used for the PXUserAccount
 * entity and directly related entities
 */
public class PXUserAccountTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXUserAccountTestCase.class);

	public PXUserAccountTestCase(String name)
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

	/**
	 * on top of testing the UserAccount->ConfigurationValue relationship, this
	 * also tests the ThreadLocal design pattern for Session management
	 * 
	 * @throws Exception
	 */
	public void testConfigurationValues() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		// make sure we start with empty ConfigurationValueTable, so
		// we can check counts
		Transaction aTransaction = aSession.beginTransaction();
		String deleteQuery = "delete from org.pixory.pxmodel.PXConfigurationValue as configurationValue";
		aSession.createQuery(deleteQuery).executeUpdate();
		aTransaction.commit();

		PXUserAccount anAccount = new PXUserAccount( "march", "hare");
		String anImageRoot = "c:\\joe\\images";
		anAccount.setConfiguration(
			PXConfigurationAttribute.IMAGE_ROOT,
			anImageRoot);
		anAccount.setConfiguration(
			PXConfigurationAttribute.SMTP_AUTHENTICATE,
			Boolean.TRUE);

		aTransaction = aSession.beginTransaction();

		aSession.save( anAccount);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		Criteria aCriteria = aSession.createCriteria( PXUserAccount.class);
		aCriteria.add( Expression.eq( "username", "march"));

		List someAccounts = aCriteria.list();

		assertNotNull( someAccounts);
		assertEquals( 1, someAccounts.size());

		anAccount = (PXUserAccount) someAccounts.get( 0);

		assertEquals( "march", anAccount.getUsername());
		assertEquals(
			anImageRoot,
			anAccount.getConfiguration( PXConfigurationAttribute.IMAGE_ROOT));
		assertEquals(
			Boolean.TRUE,
			anAccount.getConfiguration( PXConfigurationAttribute.SMTP_AUTHENTICATE));
		assertNull( anAccount.getConfiguration( PXConfigurationAttribute.LIGHTBOX_IMAGE_QUALITY));

		// now let's try modifying and removing a value
		anImageRoot = "f:\\images";
		aTransaction = aSession.beginTransaction();
		anAccount.setConfiguration(
			PXConfigurationAttribute.SMTP_AUTHENTICATE,
			null);
		anAccount.setConfiguration(
			PXConfigurationAttribute.IMAGE_ROOT,
			anImageRoot);
		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXUserAccount.class);
		aCriteria.add( Expression.eq( "username", "march"));
		anAccount = (PXUserAccount) aCriteria.list().get( 0);

		assertNull( anAccount.getConfiguration( PXConfigurationAttribute.SMTP_AUTHENTICATE));
		assertEquals(
			anImageRoot,
			anAccount.getConfiguration( PXConfigurationAttribute.IMAGE_ROOT));

		// since we added 2 configurationValues and removed 1, there
		// should be 1 total left
		aCriteria = aSession.createCriteria( PXConfigurationValue.class);
		List someConfigurationValues = aCriteria.list();

		assertNotNull( someConfigurationValues);
		assertEquals( 1, someConfigurationValues.size());

		anObjectStore.closeThreadSession();
	}

	public void testFetchAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		// make sure we start with empty UserAccount table
		Transaction aTransaction = aSession.beginTransaction();
		String deleteQuery = "delete from org.pixory.pxmodel.PXUserAccount as userAccount";
		aSession.createQuery(deleteQuery).executeUpdate();
		aTransaction.commit();

		PXUserAccount anAccount = null;
		List someAccounts = new ArrayList();

		anAccount = new PXUserAccount( "jeremy", "irons");
		anAccount.setIsAdmin( Boolean.TRUE);
		someAccounts.add( anAccount);

		anAccount = new PXUserAccount( "billybob", "thornton");
		someAccounts.add( anAccount);

		anAccount = new PXUserAccount( "gene", "hackman");
		someAccounts.add( anAccount);

		aTransaction = aSession.beginTransaction();
		Iterator anAccountIterator = someAccounts.iterator();
		while (anAccountIterator.hasNext())
		{
			aSession.saveOrUpdate( anAccountIterator.next());
		}
		aTransaction.commit();

		anAccount = PXUserAccount.fetchAccount( "vinnie", "gallo", null);
		assertNull( anAccount);

		anAccount = PXUserAccount.fetchAccount( "jeremy", "irons", null);
		assertNotNull( anAccount);
		assertEquals( "jeremy", anAccount.getUsername());

		anAccount = PXUserAccount.fetchAccount( "jeremy", "snori", null);
		assertNull( anAccount);

		anAccount = PXUserAccount.fetchAccount( "jeremy", "irons", Boolean.FALSE);
		assertNull( anAccount);

		anAccount = PXUserAccount.fetchAccount( "jeremy", "irons", Boolean.TRUE);
		assertNotNull( anAccount);

		String anId = anAccount.getId();

		PXUserAccount anotherAccount = PXUserAccount.fetchAccount( anId);

		assertEquals( anAccount, anotherAccount);

		anObjectStore.closeThreadSession();
	}

	public void testAdminAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		// make sure we start with empty UserAccount table
		Transaction aTransaction = aSession.beginTransaction();
		
		String deleteQuery = "delete from org.pixory.pxmodel.PXUserAccount as userAccount";
		aSession.createQuery(deleteQuery).executeUpdate();
		aTransaction.commit();

		assertNotNull( PXUserAccount.getAdminAccount());
		assertEquals( Boolean.FALSE, PXUserAccount.existsConfiguredAdminAccount());

		PXUserAccount anAccount = new PXUserAccount( "liv", "tyler");

		aTransaction = aSession.beginTransaction();
		aSession.saveOrUpdate( anAccount);
		aTransaction.commit();

		assertNotNull( PXUserAccount.getAdminAccount());
		assertEquals( Boolean.FALSE, PXUserAccount.existsConfiguredAdminAccount());

		anAccount = new PXUserAccount( "lily", "flower");
		anAccount.setIsAdmin( Boolean.TRUE);

		aTransaction = aSession.beginTransaction();
		aSession.saveOrUpdate( anAccount);
		aTransaction.commit();

		anAccount = PXUserAccount.getAdminAccount();
		assertNotNull( anAccount);
		assertEquals( Boolean.FALSE, PXUserAccount.existsConfiguredAdminAccount());

		anAccount.setConfiguration(
			PXConfigurationAttribute.IMAGE_ROOT,
			"f:\\images");

		aSession.flush();

		PXObjectStore.getInstance().closeThreadSession();

		aSession = PXObjectStore.getInstance().getThreadSession();

		assertNotNull( PXUserAccount.getAdminAccount());
		assertEquals( Boolean.TRUE, PXUserAccount.existsConfiguredAdminAccount());

		PXUserAccount.unconfigureAdminAccount();
		assertEquals( Boolean.FALSE, PXUserAccount.existsConfiguredAdminAccount());

		// make sure we start with empty UserAccount table
		aTransaction = aSession.beginTransaction();
		
		aSession.createQuery(deleteQuery).executeUpdate();
		aTransaction.commit();

		anAccount = PXUserAccount.getAdminAccount();
		assertNotNull( anAccount);
		assertEquals( Boolean.TRUE, anAccount.getIsAdmin());
		assertNull( anAccount.getUsername());
		PXPerson aPerson = anAccount.getPerson();
		assertNotNull( aPerson);
		assertNotNull( aPerson.getPrimaryEmailAddress());
		assertNull( aPerson.getPrimaryAddressString());

		// this test recreates the action of filling out BasicConfiguration
		// information for the first time
		aPerson.setName( "mr admin");
		aPerson.setPrimaryAddressString( "admin@admin.org");
		anAccount.setUsername( "myadmin");
		anAccount.setPassword( "myadmin");
		anAccount.setConfiguration(
			PXConfigurationAttribute.IMAGE_ROOT,
			"f:\\images");

		PXUserAccount.saveAccount( anAccount);
		assertEquals( Boolean.TRUE, PXUserAccount.existsConfiguredAdminAccount());

		anObjectStore.closeThreadSession();

		anAccount = PXUserAccount.getAdminAccount();
		assertNotNull( anAccount);
		assertEquals( "myadmin", anAccount.getUsername());

		aPerson = anAccount.getPerson();
		assertNotNull( aPerson);
		assertEquals( "mr admin", aPerson.getName());
		assertEquals( "admin@admin.org", aPerson.getPrimaryAddressString());

		anObjectStore.closeThreadSession();
	}

	public void testSaveAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		PXUserAccount anAccount = new PXUserAccount( "test", "saveAccount");

		PXUserAccount.saveAccount( anAccount);

		Session aSession = anObjectStore.getThreadSession();
		Criteria aCriteria = aSession.createCriteria( PXUserAccount.class);

		aCriteria.add( Expression.eq( "username", "test"));

		List someAccounts = aCriteria.list();
		assertNotNull( someAccounts);
		assertEquals( 1, someAccounts.size());

		anObjectStore.closeThreadSession();
	}

	public void testPasswordCypher() throws Exception
	{
		PXUserAccount anAccount = new PXUserAccount();
		String aClearPassword = "rosebud";

		anAccount.setPasswordFromClear( aClearPassword);
		assertTrue( !aClearPassword.equals( anAccount.getPassword()));
	}

	public void testViewerAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		PXUserAccount anAdminAccount = PXModelTestSuite.createAccount(
			"testViewerAccount.admin",
			Boolean.TRUE);
		PXUserAccount aViewerAccount = PXModelTestSuite.createAccount(
			"testViewerAccount.viewer",
			Boolean.FALSE);
		PXUserAccount anOtherAccount = PXModelTestSuite.createAccount(
			"testViewerAccount.other",
			Boolean.FALSE);

		aSession.save( anAdminAccount);
		aSession.save( aViewerAccount);
		aSession.save( anOtherAccount);

		PXPerson anAdmin = anAdminAccount.getPerson();

		anAdmin.addContact( aViewerAccount.getPerson());

		aSession.flush();

		anObjectStore.closeThreadSession();

		anAdmin = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"testViewerAccount.admin");

		assertNotNull( anAdmin);
		assertTrue( anAdmin.isAdmin());

		aViewerAccount = PXUserAccount.getViewerAccount( "testViewerAccount.viewer");

		assertNotNull( aViewerAccount);

		aViewerAccount = PXUserAccount.getViewerAccount( "testViewerAccount.other");

		assertNull( aViewerAccount);

		anObjectStore.closeThreadSession();
	}

	public void testCreateViewerAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		String aViewerEmail = "testCreateViewerAccount.viewer";

		assertNull( PXUserAccount.createViewerAccount( aViewerEmail));

		Session aSession = anObjectStore.getThreadSession();
		Transaction aTransaction = aSession.beginTransaction();

		PXUserAccount anAdminAccount = PXModelTestSuite.createAccount(
			"testCreateViewerAccount.admin",
			Boolean.TRUE);
		PXPerson anAdmin = anAdminAccount.getPerson();
		PXPerson aViewer = anAdmin.addContact( aViewerEmail, aViewerEmail);
		String anOtherEmail = "testCreateViewerAccount.other";
		PXPerson anOther = new PXPerson( anOtherEmail, new PXEmailAddress(
			anOtherEmail));

		aSession.save( anAdminAccount);
		aSession.save( anOther);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		PXUserAccount aViewerAccount = PXUserAccount.createViewerAccount( aViewerEmail);

		assertNotNull( aViewerAccount);

		assertEquals( aViewer, aViewerAccount.getPerson());
		String aPassword = aViewerAccount.getClearPassword();

		assertNotNull( aPassword);
		assertEquals( 6, aPassword.length());

		anOther = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			anOtherEmail);

		assertNotNull( anOther);

		PXUserAccount anOtherAccount = PXUserAccount.createViewerAccount( anOtherEmail);
		// no account is created because the other person is not in the admin
		// contact list

		assertNull( anOtherAccount);

		anObjectStore.closeThreadSession();

		aViewerAccount = (PXUserAccount) PXModelTestSuite.getObjectForKeyValue(
			PXUserAccount.class,
			"username",
			aViewerEmail);

		assertNotNull( aViewerAccount);

		aViewer = aViewerAccount.getPerson();

		assertNotNull( aViewer);

		assertEquals( aViewerEmail, aViewer.getPrimaryAddressString());

		anObjectStore.closeThreadSession();
	}

	public void testEnsureViewerAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		String aViewerEmail = "testEnsureViewerAccount.viewer";

		assertNull( PXUserAccount.ensureViewerAccount( aViewerEmail));

		Session aSession = anObjectStore.getThreadSession();
		Transaction aTransaction = aSession.beginTransaction();

		PXUserAccount anAdminAccount = PXModelTestSuite.createAccount(
			"testEnsureViewerAccount.admin",
			Boolean.TRUE);
		PXPerson anAdmin = anAdminAccount.getPerson();
		PXPerson aViewer = anAdmin.addContact( aViewerEmail, aViewerEmail);

		aSession.save( anAdminAccount);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		PXUserAccount aViewerAccount = (PXUserAccount) PXModelTestSuite.getObjectForKeyValue(
			PXUserAccount.class,
			"username",
			aViewerEmail);

		assertNull( aViewerAccount);

		aViewerAccount = PXUserAccount.ensureViewerAccount( aViewerEmail);

		assertNotNull( aViewerAccount);

		anObjectStore.closeThreadSession();

		PXUserAccount aFetchViewerAccount = PXUserAccount.ensureViewerAccount( aViewerEmail);

		assertNotNull( aFetchViewerAccount);
		assertEquals( aViewerAccount, aFetchViewerAccount);

		anObjectStore.closeThreadSession();
	}

}