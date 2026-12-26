// $Id: PXPersonTestCase.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXTestCase;
import org.pixory.pxfoundation.SZQualifier;

/**
 * tests and demonstrates the or-mapping techniques used for the PXPerson entity
 * and directly related entities-- PXEmailAddress
 */
public class PXPersonTestCase extends PXTestCase
{
	private static final Log LOG = LogFactory.getLog( PXPersonTestCase.class);

	public PXPersonTestCase()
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
		this.testEmailAddresses();
		this.testPrimary();
		this.testContacts();
		this.testAlphabetizedContacts();
		this.testContactByType();
		this.testContactByAddress();
		this.testContactByName();
		this.testRemove();
		this.testDelete();
		this.testUserAccount();
		this.testIsAdmin();
	}

	public void testEmailAddresses() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.createSession();
		// see if Hibernate works on the persisting side
		// first we test emailAddresses relationship, which is one-to-many

		String anAddressString = "joe@hotmail.com";
		String anotherAddressString = "joe@yahoo.com";
		PXEmailAddress anAddress = new PXEmailAddress( anAddressString);
		PXEmailAddress anotherAddress = new PXEmailAddress( anotherAddressString);
		String aPersonName = "joe blow";
		PXPerson aJoe = new PXPerson( aPersonName, anAddress);

		aJoe.addEmailAddress( anotherAddress);

		// we're testing the cascade=all aspect of the mapping
		// note that we don't explicitly save any addresses
		Transaction aTransaction = aSession.beginTransaction();
		aSession.save( aJoe);
		//		aSession.save(anAddress); not needed because of cascade!
		//		aSession.save(anotherAddress); not needed because of cascade!
		aTransaction.commit();

		aSession.close();

		aSession = anObjectStore.createSession();
		Criteria aCriteria = aSession.createCriteria( PXPerson.class);

		List somePersons = aCriteria.list();

		assertNotNull( somePersons);
		assertEquals( 1, somePersons.size());

		PXPerson aPerson = (PXPerson) somePersons.get( 0);

		assertEquals( aPersonName, aPerson.getName());
		Set someAddresses = aPerson.getEmailAddresses();

		assertNotNull( someAddresses);
		assertEquals( 2, someAddresses.size());

		Set someAddressStrings = new HashSet();

		someAddressStrings.add( anAddressString);
		someAddressStrings.add( anotherAddressString);

		Iterator anAddressIterator = someAddresses.iterator();
		while (anAddressIterator.hasNext())
		{
			anAddress = (PXEmailAddress) anAddressIterator.next();

			assertTrue( someAddressStrings.contains( anAddress.getAddress()));

			assertTrue( anAddress.getPerson() == aPerson);
		}

		aSession.close();
	}

	public void testPrimary() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXEmailAddress anAddress = new PXEmailAddress( "dick@richard.com");
		PXPerson aDick = new PXPerson( "dick", anAddress);

		aSession.saveOrUpdate( aDick);
		aSession.flush();

		Criteria aCriteria = aSession.createCriteria( PXPerson.class);

		aCriteria.add( Expression.eq( "name", "dick"));

		List somePersons = aCriteria.list();

		assertNotNull( somePersons);
		assertEquals( 1, somePersons.size());

		aDick = (PXPerson) somePersons.get( 0);
		assertEquals( "dick@richard.com", aDick.getPrimaryAddressString());

		aDick.setPrimaryAddressString( "testing");

		aSession.flush();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		aCriteria = aSession.createCriteria( PXPerson.class);

		aCriteria.add( Expression.eq( "name", "dick"));

		somePersons = aCriteria.list();

		assertNotNull( somePersons);
		assertEquals( 1, somePersons.size());

		aDick = (PXPerson) somePersons.get( 0);
		assertEquals( "testing", aDick.getPrimaryAddressString());

		assertTrue( aDick.primaryAddressStringEquals( "testing"));
		assertTrue( !aDick.primaryAddressStringEquals( null));
		assertTrue( !aDick.primaryAddressStringEquals( ""));
		assertTrue( !aDick.primaryAddressStringEquals( "test"));
		assertTrue( aDick.primaryAddressStringEquals( "TESTING"));

		anObjectStore.closeThreadSession();
	}

	/*
	 * test the many-to-many contacts/contacts of relationship Also tested are
	 * circular references through the person->contact->group-> ->member->person
	 * chain.
	 */
	public void testContacts() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		// clean out any prior Identities
		String deleteQuery = "delete from org.pixory.pxmodel.PXIdentity";
		aSession.createQuery(deleteQuery).executeUpdate();

		PXPerson aJoe = (PXPerson) new PXPerson( "joe blow", null);

		PXPerson aReimer = new PXPerson( "reimer", new PXEmailAddress(
			"reimer@test.org"));
		PXGroup aGroup = new PXGroup( "testContacts");

		Transaction aTransaction = aSession.beginTransaction();

		// note that we have to save (register) these 'transient' objects
		// to make them known to new Session
		aSession.save( aJoe);

		aJoe.addContact( "thomas@test.org", "thomas");

		aSession.save( aReimer);
		aSession.save( aGroup);

		aJoe.addContact( aReimer);
		aJoe.addContact( aGroup);

		aGroup.addMember( aJoe);

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		String findQuery = "from org.pixory.pxmodel.PXPerson as person";
		List somePeople = aSession.createQuery(findQuery).list();

		SZQualifier aJoeQualifier = new SZQualifier.KeyValue(
			"name",
			SZQualifier.Equal,
			"joe blow");

		aJoe = (PXPerson) SZQualifier.filteredCollectionWithQualifier(
			somePeople,
			aJoeQualifier).iterator().next();

		assertNotNull( aJoe);

		Set someContacts = aJoe.getContacts();

		assertNotNull( someContacts);
		assertEquals( 3, someContacts.size());

		// test the back relationship
		PXIdentity aContact = (PXIdentity) someContacts.iterator().next();
		Set someContactsOf = aContact.getContactsOf();

		assertNotNull( someContactsOf);
		assertEquals( 1, someContactsOf.size());

		PXPerson aContactOf = (PXPerson) someContactsOf.iterator().next();

		assertTrue( aJoe == aContactOf);

		// test the addContact(String, String) convenience method
		SZQualifier aThomasQualifier = new SZQualifier.KeyValue(
			"name",
			SZQualifier.Equal,
			"thomas");

		PXPerson aThomas = (PXPerson) SZQualifier.filteredCollectionWithQualifier(
			someContacts,
			aThomasQualifier).iterator().next();

		assertEquals( "thomas", aThomas.getName());

		// test the circular reference through group membership
		SZQualifier aGroupQualifier = new SZQualifier.KeyValue(
			"name",
			SZQualifier.Equal,
			"testContacts");

		PXGroup aResolvedGroup = (PXGroup) SZQualifier.filteredCollectionWithQualifier(
			someContacts,
			aGroupQualifier).iterator().next();

		assertNotNull( aResolvedGroup);
		Set someMembers = aResolvedGroup.getMembers();

		assertNotNull( someMembers);
		assertEquals( 1, someMembers.size());

		PXPerson aMember = (PXPerson) someMembers.iterator().next();

		assertTrue( aMember == aJoe);

		anObjectStore.closeThreadSession();
	}

	public void testAlphabetizedContacts() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		
		String findQuery = "from org.pixory.pxmodel.PXPerson as person where person.name='joe blow'";
		List somePeople = aSession.createQuery(findQuery).list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		PXPerson aJoe = (PXPerson) somePeople.get( 0);
		List someContacts = aJoe.getAlphabetizedContacts();

		assertNotNull( someContacts);
		assertEquals( 3, someContacts.size());

		assertEquals( "reimer", ((PXIdentity) someContacts.get( 0)).getName());
		assertEquals(
			"testContacts",
			((PXIdentity) someContacts.get( 1)).getName());
		assertEquals( "thomas", ((PXIdentity) someContacts.get( 2)).getName());

		anObjectStore.closeThreadSession();
	}

	// uses values from the previous test
	public void testContactByType() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		
		String findQuery = "from org.pixory.pxmodel.PXPerson as person where person.name='joe blow'";
		List somePeople = aSession.createQuery(findQuery).list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		PXPerson aJoe = (PXPerson) somePeople.get( 0);
		Set somePersons = aJoe.getPersonContacts();

		assertNotNull( somePersons);
		assertEquals( 2, somePersons.size());

		Set someGroups = aJoe.getGroupContacts();

		assertNotNull( someGroups);
		assertEquals( 1, someGroups.size());

		anObjectStore.closeThreadSession();
	}

	// uses values from the previous test
	public void testContactByAddress() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		
		String findQuery = "from org.pixory.pxmodel.PXPerson as person where person.name='joe blow'";
		List somePeople = aSession.createQuery(findQuery).list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		PXPerson aJoe = (PXPerson) somePeople.get( 0);
		PXPerson aContact = aJoe.getContactForPrimaryAddress( "thomas@test.org");

		assertNotNull( aContact);
		assertEquals( "thomas", aContact.getName());

		aContact = aJoe.getContactForPrimaryAddress( "jimmy@hendrix.com");

		assertNull( aContact);

		Set someContacts = aJoe.getContacts();

		assertNotNull( someContacts);
		assertEquals( 3, someContacts.size());

		Transaction aTransaction = aSession.beginTransaction();

		aJoe.addOrUpdateContact( "thomas@test.org", "tom");
		aJoe.addOrUpdateContact( "new@new.net", "new");

		aTransaction.commit();

		someContacts = aJoe.getContacts();
		assertNotNull( someContacts);
		assertEquals( 4, someContacts.size());

		aContact = aJoe.getContactForPrimaryAddress( "thomas@test.org");
		assertEquals( "tom", aContact.getName());

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		somePeople = aSession.createQuery(findQuery).list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		aJoe = (PXPerson) somePeople.get( 0);
		aContact = aJoe.getContactForPrimaryAddress( "thomas@test.org");
		assertEquals( "tom", aContact.getName());

		anObjectStore.closeThreadSession();
	}

	// uses values from the previous test
	public void testContactByName() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		
		String findQuery = "from org.pixory.pxmodel.PXPerson as person where person.name='joe blow'";
		List somePeople = aSession.createQuery(findQuery).list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		PXPerson aJoe = (PXPerson) somePeople.get( 0);
		Set someContacts = aJoe.getContacts();

		assertNotNull( someContacts);
		assertEquals( 4, someContacts.size());

		assertNotNull( aJoe.getContactForName( "TOM"));
		assertNotNull( aJoe.getContactForName( "reimer"));
		assertNotNull( aJoe.getContactForName( "TestContacts"));

		assertNull( aJoe.getContactForName( "thomas"));

		anObjectStore.closeThreadSession();
	}

	// relies on data set up in previous test
	public void testRemove() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		String findQuery = "from org.pixory.pxmodel.PXPerson as person where person.name='joe blow'";
		List somePeople = aSession.createQuery(findQuery).list();
		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());
		PXPerson aJoe = (PXPerson) somePeople.get( 0);

		Set someContacts = aJoe.getContacts();
		assertNotNull( someContacts);
		assertEquals( 4, someContacts.size());

		PXIdentity aContact = aJoe.getContactForPrimaryAddress( "thomas@test.org");

		Transaction aTransaction = aSession.beginTransaction();

		aJoe.removeContact( aContact);
		aTransaction.commit();

		someContacts = aJoe.getContacts();
		assertEquals( 3, someContacts.size());

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		
		somePeople = aSession.createQuery(findQuery).list();
		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());
		aJoe = (PXPerson) somePeople.get( 0);

		someContacts = aJoe.getContacts();
		assertNotNull( someContacts);
		assertEquals( 3, someContacts.size());

		aContact = aJoe.getContactForPrimaryAddress( "thomas@test.org");
		assertNull( aContact);

		anObjectStore.closeThreadSession();

	}

	public void testDelete() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		PXPerson aPerson = new PXPerson( "test delete", null);
		PXPerson aContact = new PXPerson( "delete contact", null);

		Transaction aTransaction = aSession.beginTransaction();
		aSession.save( aPerson);
		aSession.save( aContact);
		aPerson.addContact( aContact);

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		String findQuery = "from org.pixory.pxmodel.PXPerson as person where person.name='test delete'";
		List somePeople = aSession.createQuery(findQuery).list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		aPerson = (PXPerson) somePeople.get( 0);

		aTransaction = aSession.beginTransaction();

		aSession.delete( aPerson);

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		aPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"test delete");

		assertNull( aPerson);

		aPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"delete contact");
		// he's gone because the PXPerson.contacts relationship is "cascade all".
		// However,
		// when we move to a multi-composer system, this will just not cut it!
		assertNull( aPerson);

		anObjectStore.closeThreadSession();
	}

	public void testUserAccount() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.createSession();
		Criteria aCriteria = aSession.createCriteria( PXPerson.class);
		// comes from previous test method
		aCriteria.add( Expression.eq( "name", "joe blow"));

		PXPerson aJoe = (PXPerson) aCriteria.list().get( 0);

		PXUserAccount anUserAccount = new PXUserAccount( "blue-pill", "red-pill");

		Transaction aTransaction = aSession.beginTransaction();
		anUserAccount.setIsAdmin( Boolean.TRUE);

		aJoe.setUserAccont( anUserAccount);
		//		// not necessary to save account because of cascade insert
		aTransaction.commit();
		aSession.close();
		anUserAccount = null;

		aSession = anObjectStore.createSession();
		// note that we cannot re-use Criteria across Sessions, because
		// they are tied to the Session from whence they are created
		aCriteria = aSession.createCriteria( PXPerson.class);
		aCriteria.add( Expression.eq( "name", "joe blow"));

		List somePeople = aCriteria.list();

		assertNotNull( somePeople);
		assertEquals( 1, somePeople.size());

		aJoe = (PXPerson) somePeople.iterator().next();

		anUserAccount = aJoe.getUserAccount();

		assertNotNull( anUserAccount);
		assertEquals( "blue-pill", anUserAccount.getUsername());
		assertEquals( aJoe, anUserAccount.getPerson());

		aSession.close();
	}

	/**
	 * uses setup from previous method
	 */
	public void testIsAdmin() throws Exception
	{
		PXPerson aPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"joe blow");

		assertNotNull( aPerson);
		assertTrue( aPerson.isAdmin());
		assertTrue( !aPerson.isContactOfAdmin());

		PXModelTestSuite.getLatestObjectStore().closeThreadSession();

		aPerson = (PXPerson) PXModelTestSuite.getObjectForKeyValue(
			PXPerson.class,
			"name",
			"reimer");

		assertNotNull( aPerson);
		assertTrue( !aPerson.isAdmin());
		assertTrue( aPerson.isContactOfAdmin());

		PXModelTestSuite.getLatestObjectStore().closeThreadSession();
	}
}