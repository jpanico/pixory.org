// $Id: PXGroupTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXArrayUtility;
import org.pixory.pxfoundation.PXTestCase;
import org.pixory.pxfoundation.SZQualifier;

/**
 */
public class PXGroupTestCase extends PXTestCase
{
	private static final Log LOG = LogFactory.getLog( PXGroupTestCase.class);

	public PXGroupTestCase()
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
		this.testMembers();
		this.testContains();
		this.testAllMembers();
		this.testAllPersonMembers();
		this.testAllPrimaryAddressStrings();
		this.testSetMembersFromNames();
		this.testEraseGroup();
		this.testAlphabetizedMembers();
	}

	/**
	 * here we test polymorphic fetching and resolution of polymorphic
	 * many-2-many 'members' relationship also uses nested hib Session
	 * 
	 * @throws Exception
	 */
	public void testMembers() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aMainSession = anObjectStore.createSession();
		Transaction aTransaction = null;

		// first clean out any existing identities
		aTransaction = aMainSession.beginTransaction();
		aMainSession.delete( "from identity in class org.pixory.pxmodel.PXIdentity");
		aTransaction.commit();

		Session aNestedSession = anObjectStore.createSession();
		aTransaction = aNestedSession.beginTransaction();

		PXGroup aSourceGroup = new PXGroup( "source");
		PXGroup aMemberGroup = new PXGroup( "member");
		PXPerson aMemberPerson = new PXPerson( "arnold", new PXEmailAddress(
			"arnold@group.com"));
		PXPerson aMemberGroupMember = new PXPerson( "lucy", new PXEmailAddress(
			"lucy@group.com"));

		aNestedSession.save( aSourceGroup);
		aNestedSession.save( aMemberGroup);
		aNestedSession.save( aMemberPerson);
		aNestedSession.save( aMemberGroupMember);

		aSourceGroup.addMember( aMemberGroup);
		aSourceGroup.addMember( aMemberPerson);
		aMemberGroup.addMember( aSourceGroup);
		aMemberGroup.addMember( aMemberGroupMember);

		aTransaction.commit();
		aNestedSession.close();

		List someIdentities = aMainSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXGroup aGroup = (PXGroup) someIdentities.get( 0);
		Set someMembers = aGroup.getMembers();

		assertNotNull( someMembers);
		assertEquals( 2, someMembers.size());

		SZQualifier aMemberQualifier = new SZQualifier.KeyValue(
			"name",
			SZQualifier.Equal,
			"arnold");

		aMemberPerson = (PXPerson) SZQualifier.filteredCollectionWithQualifier(
			someMembers,
			aMemberQualifier).iterator().next();

		assertNotNull( aMemberPerson);

		Set someGroups = aMemberPerson.getGroups();

		assertNotNull( someGroups);
		assertEquals( 1, someGroups.size());

		aTransaction = aMainSession.beginTransaction();

		aGroup.removeMember( aMemberPerson);
		aMainSession.delete( aMemberPerson);

		aTransaction.commit();
		aMainSession.close();

		aMainSession = anObjectStore.createSession();
		someIdentities = aMainSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		aGroup = (PXGroup) someIdentities.get( 0);
		someMembers = aGroup.getMembers();

		assertNotNull( someMembers);
		assertEquals( 1, someMembers.size());

		aTransaction = aMainSession.beginTransaction();
		aMemberPerson = new PXPerson( "arnold", new PXEmailAddress(
			"arnold@group.com"));

		aMainSession.save( aMemberPerson);
		aGroup.addMember( aMemberPerson);
		aTransaction.commit();

		aMainSession.close();

	}

	/**
	 * uses Identities created in testMembers
	 */
	public void testContains() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXGroup aGroup = (PXGroup) someIdentities.get( 0);

		someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='arnold'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXPerson aMember = (PXPerson) someIdentities.get( 0);

		assertTrue( aGroup.containsMember( aMember));

		anObjectStore.closeThreadSession();
	}

	/**
	 * uses Identities created in testMembers
	 */
	public void testAllMembers() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXGroup aGroup = (PXGroup) someIdentities.get( 0);
		Set someMembers = aGroup.getAllMembers();

		assertNotNull( someMembers);
		assertEquals( 3, someMembers.size());
		assertTrue( !someMembers.contains( aGroup));

		anObjectStore.closeThreadSession();
	}

	public void testAllPersonMembers() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXGroup aGroup = (PXGroup) someIdentities.get( 0);
		Set someMembers = aGroup.getAllPersonMembers();
		assertNotNull( someMembers);
		assertEquals( 2, someMembers.size());

		anObjectStore.closeThreadSession();
	}

	public void testAllPrimaryAddressStrings() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXGroup aGroup = (PXGroup) someIdentities.get( 0);
		Set someStrings = aGroup.getAllPrimaryAddressStrings();
		assertNotNull( someStrings);
		assertEquals( 2, someStrings.size());
		assertTrue( someStrings.contains( "lucy@group.com"));
		assertTrue( someStrings.contains( "arnold@group.com"));

		anObjectStore.closeThreadSession();
	}

	public void testSetMembersFromNames() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='arnold'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXPerson aSourcePerson = (PXPerson) someIdentities.get( 0);

		PXPerson aContact0 = new PXPerson( "contact0", null);
		PXPerson aContact1 = new PXPerson( "contact1", null);
		PXGroup aContact2 = new PXGroup( "contact2");
		PXGroup aContact3 = new PXGroup( "contact3");

		Transaction aTransaction = aSession.beginTransaction();
		aSession.save( aContact0);
		aSession.save( aContact1);
		aSession.save( aContact2);
		aSession.save( aContact3);

		aSourcePerson.addContact( aContact0);
		aSourcePerson.addContact( aContact1);
		aSourcePerson.addContact( aContact2);
		aSourcePerson.addContact( aContact3);

		String[] aNameArray = new String[] { "contact0", "contact1", "contact2" };
		List someNames = PXArrayUtility.arrayListFromArray(
			aNameArray,
			0,
			aNameArray.length);

		aContact3.setMembersFromNames( someNames, aSourcePerson);
		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='arnold'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		aSourcePerson = (PXPerson) someIdentities.get( 0);
		PXGroup aSourceGroup = (PXGroup) aSourcePerson.getContactForName( "contact3");

		assertNotNull( aSourceGroup);
		assertEquals( 3, aSourceGroup.getMemberCount());
		assertTrue( aSourceGroup.containsMember( aSourcePerson.getContactForName( "contact0")));
		assertTrue( aSourceGroup.containsMember( aSourcePerson.getContactForName( "contact1")));
		assertTrue( aSourceGroup.containsMember( aSourcePerson.getContactForName( "contact2")));

		anObjectStore.closeThreadSession();
	}

	public void testEraseGroup() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();

		PXPerson aPerson = new PXPerson( "eraseOwner", null);
		PXGroup anEraseTarget = new PXGroup( "forErase");

		PXPerson aContact = new PXPerson( "sally", null);
		PXPerson anEraseMemberPerson = new PXPerson( "inErase", null);
		PXGroup anEraseMemberGroup = new PXGroup( "inEraseGroup");

		PXGroup anEraseHolderGroup = new PXGroup( "eraseHolderGroup");

		Transaction aTransaction = aSession.beginTransaction();

		aSession.save( aPerson);
		aSession.save( anEraseTarget);
		aSession.save( aContact);
		aSession.save( anEraseMemberPerson);
		aSession.save( anEraseMemberGroup);
		aSession.save( anEraseHolderGroup);

		aPerson.addContact( anEraseTarget);
		aPerson.addContact( aContact);
		aPerson.addContact( anEraseMemberPerson);
		aPerson.addContact( anEraseMemberGroup);
		aPerson.addContact( anEraseHolderGroup);

		anEraseTarget.addMember( anEraseMemberPerson);
		anEraseTarget.addMember( anEraseMemberGroup);

		anEraseHolderGroup.addMember( anEraseTarget);
		anEraseHolderGroup.addMember( aContact);

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='eraseOwner'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		aPerson = (PXPerson) someIdentities.get( 0);

		anEraseTarget = (PXGroup) aPerson.getContactForName( "forErase");

		assertNotNull( anEraseTarget);

		aTransaction = aSession.beginTransaction();
		aPerson.eraseContact( anEraseTarget);

		// this contact is a member of a group, so we are testing proper
		// erase behaviour here
		aContact = (PXPerson) aPerson.getContactForName( "sally");
		aPerson.eraseContact( aContact);

		aTransaction.commit();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='eraseOwner'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		aPerson = (PXPerson) someIdentities.get( 0);
		anEraseHolderGroup = (PXGroup) aPerson.getContactForName( "eraseHolderGroup");
		Set someMembers = anEraseHolderGroup.getMembers();
		Iterator aMemberIterator = someMembers.iterator();
		while (aMemberIterator.hasNext())
		{
			PXIdentity aMember = (PXIdentity) aMemberIterator.next();
			String aName = aMember.getName();
		}

		anObjectStore.closeThreadSession();
	}

	/**
	 * uses Identities created in testMembers
	 */
	public void testAlphabetizedMembers() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.getThreadSession();
		List someIdentities = aSession.find( "from org.pixory.pxmodel.PXIdentity where name='source'");

		assertNotNull( someIdentities);
		assertEquals( 1, someIdentities.size());

		PXGroup aGroup = (PXGroup) someIdentities.get( 0);
		List someMembers = aGroup.getAlphabetizedMembers();

		assertNotNull( someMembers);
		assertEquals( 2, someMembers.size());

		PXIdentity aMember = null;

		aMember = (PXIdentity) someMembers.get( 0);
		assertEquals( "arnold", aMember.getName());
		aMember = (PXIdentity) someMembers.get( 1);
		assertEquals( "member", aMember.getName());

		anObjectStore.closeThreadSession();
	}
}