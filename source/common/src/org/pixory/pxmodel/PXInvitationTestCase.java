// $Id: PXInvitationTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
import java.util.Set;

import net.sf.hibernate.Criteria;
import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;
import net.sf.hibernate.expression.Expression;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXTestCase;
import org.pixory.pxfoundation.PXUUIDHexGenerator;

/**
 */
public class PXInvitationTestCase extends PXTestCase
{
	private static final Log LOG = LogFactory.getLog( PXInvitationTestCase.class);

	public PXInvitationTestCase()
	{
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

	public void runTests() throws Exception
	{
		this.testCreate();
		this.testRecipients();
		this.testFromAlbum();
		this.testRecord();
	}

	public PXObjectStore getObjectStore() throws Exception
	{
		return PXModelTestSuite.getLatestObjectStore();
	}

	public void testCreate() throws Exception
	{
		PXObjectStore anObjectStore = this.getObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXInvitation anInvite = new PXInvitation();
		PXPerson aSender = new PXPerson( "testCreate", null);

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		Transaction aTransaction = aSession.beginTransaction();

		anAlbum.setPath( "testCreate");
		anAlbum.setName( "testCreate");
		aSession.save( anInvite);
		aSession.save( aSender);
		aSession.save( anAlbum);

		anInvite.setText( "testCreate");
		anInvite.setSender( aSender);
		anInvite.setAlbum( anAlbum);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();
		Criteria aCriteria = aSession.createCriteria( PXInvitation.class);

		List someInvites = aCriteria.list();

		assertNotNull( someInvites);
		assertEquals( 1, someInvites.size());

		anInvite = (PXInvitation) someInvites.get( 0);
		assertEquals( "testCreate", anInvite.getText());

		aSender = anInvite.getSender();
		assertNotNull( aSender);
		assertEquals( "testCreate", aSender.getName());

		anAlbum = (PXAlbumFace) anInvite.getAlbum();
		assertNotNull( anAlbum);
		assertEquals( "testCreate", anAlbum.getPath());

		anObjectStore.closeThreadSession();
	}

	public void testRecipients() throws Exception
	{

		PXObjectStore anObjectStore = this.getObjectStore();

		Session aSession = anObjectStore.getThreadSession();
		PXPerson aSender = new PXPerson( "testRecipients.sender", null);
		//		PXPerson aRecipient0 = new PXPerson("recipient0", null);
		PXGroup aRecipient1 = new PXGroup( "recipient1");

		PXAlbumFace anAlbum = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());

		anAlbum.setPath( "testRecipients");
		anAlbum.setName( "testRecipients");
		aSession.save( aSender);
		aSession.save( anAlbum);

		PXPerson aRecipient0 = aSender.addContact( "recipient0", "recipient0");
		aSender.addContact( "contact0", "contact0");

		//		aSession.save(aRecipient0);
		aSession.save( aRecipient1);

		PXInvitation anInvitation = new PXInvitation( anAlbum, aSender, null);

		anInvitation.setText( "testRecipients");
		anInvitation.addRecipient( aRecipient0);
		anInvitation.addRecipient( aRecipient1);
		anInvitation.addRecipient( "recipient2");
		anInvitation.addRecipient( "recipient3");

		aSession.save( anInvitation);

		aSession.flush();
		anObjectStore.closeThreadSession();

		aSession = anObjectStore.getThreadSession();

		Criteria aCriteria = aSession.createCriteria( PXInvitation.class);
		aCriteria.add( Expression.eq( "text", "testRecipients"));

		List someInvitations = aCriteria.list();

		assertNotNull( someInvitations);
		assertEquals( 1, someInvitations.size());

		anInvitation = (PXInvitation) someInvitations.get( 0);
		assertEquals( "testRecipients", anInvitation.getText());

		Set someRecipients = anInvitation.getInvitationRecipients();

		assertNotNull( someRecipients);
		assertEquals( 4, someRecipients.size());

		assertTrue( recipientsContainIdentity( someRecipients, aRecipient0));
		assertTrue( recipientsContainIdentity( someRecipients, aRecipient1));

		assertTrue( recipientsContainAddress( someRecipients, "recipient2"));
		assertTrue( recipientsContainAddress( someRecipients, "recipient3"));

		anObjectStore.closeThreadSession();
	}

	/**
	 * relies on testRecipients method for setup
	 */
	public void testFromAlbum() throws Exception
	{

		PXObjectStore anObjectStore = this.getObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		Criteria aCriteria = aSession.createCriteria( PXAlbumFace.class);
		aCriteria.add( Expression.eq( "path", "testRecipients"));

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		PXAlbumFace anAlbum = (PXAlbumFace) someAlbums.get( 0);

		Set someInvitations = anAlbum.getInvitations();

		assertNotNull( someInvitations);
		assertEquals( 1, someInvitations.size());

		PXInvitation anInvitation = (PXInvitation) someInvitations.iterator().next();

		assertEquals( "testRecipients", anInvitation.getText());
		Set someRecipients = anInvitation.getInvitationRecipients();

		assertNotNull( someRecipients);
		assertEquals( 4, someRecipients.size());

		anObjectStore.closeThreadSession();
	}

	/**
	 * relies on testRecipients method for setup
	 */
	public void testFromIdentity() throws Exception
	{
		PXObjectStore anObjectStore = this.getObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		Criteria aCriteria = aSession.createCriteria( PXPerson.class);
		aCriteria.add( Expression.eq( "name", "recipient0"));

		List somePersons = aCriteria.list();

		assertNotNull( somePersons);
		assertEquals( 1, somePersons.size());

		PXPerson aPerson = (PXPerson) somePersons.get( 0);
		assertEquals( "recipient0", aPerson.getName());

		Set someReceipts = aPerson.getInvitationReceipts();
		assertNotNull( someReceipts);
		assertEquals( 1, someReceipts.size());

		PXInvitationRecipient aReceipt = (PXInvitationRecipient) someReceipts.iterator().next();

		PXAlbumFace anAlbum = aReceipt.getAlbum();
		assertNotNull( anAlbum);
		assertEquals( "testRecipients", anAlbum.getName());

		anObjectStore.closeThreadSession();
	}

	/**
	 * relies on testRecipients method for setup
	 */
	public void testRecord() throws Exception
	{
		PXObjectStore anObjectStore = this.getObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		Criteria aCriteria = aSession.createCriteria( PXPerson.class);
		aCriteria.add( Expression.eq( "name", "testRecipients.sender"));

		List somePersons = aCriteria.list();

		assertNotNull( somePersons);
		assertEquals( 1, somePersons.size());

		PXPerson aSender = (PXPerson) somePersons.get( 0);

		aCriteria = aSession.createCriteria( PXAlbumFace.class);
		aCriteria.add( Expression.eq( "path", "testRecipients"));

		List someAlbums = aCriteria.list();

		assertNotNull( someAlbums);
		assertEquals( 1, someAlbums.size());

		PXAlbumFace anAlbum = (PXAlbumFace) someAlbums.get( 0);
		List someRecipientNames = new ArrayList();

		// the first 2 are contacts of sender
		someRecipientNames.add( "recipient0");
		someRecipientNames.add( "contact0");
		// the next 2 are addresses
		someRecipientNames.add( "recipient1@testRecord");
		someRecipientNames.add( "recipient2@testRecord");

		PXInvitation.recordInvitation(
			aSender,
			anAlbum,
			"testRecord",
			someRecipientNames);

		anObjectStore.closeThreadSession();
		aSession = anObjectStore.getThreadSession();

		aCriteria = aSession.createCriteria( PXInvitation.class);
		aCriteria.add( Expression.eq( "text", "testRecord"));

		List someInvites = aCriteria.list();
		assertNotNull( someInvites);
		assertEquals( 1, someInvites.size());

		PXInvitation anInvitation = (PXInvitation) someInvites.get( 0);
		assertEquals( aSender, anInvitation.getSender());
		assertEquals( anAlbum, anInvitation.getAlbum());

		Set someRecipients = anInvitation.getInvitationRecipients();

		assertNotNull( someRecipients);
		assertEquals( 4, someRecipients.size());

		assertTrue( recipientsContainAddress(
			someRecipients,
			"recipient1@testRecord"));
		assertTrue( recipientsContainAddress(
			someRecipients,
			"recipient2@testRecord"));

		assertTrue( recipientsContainIdentity(
			someRecipients,
			aSender.getContactForName( "recipient0")));
		assertTrue( recipientsContainIdentity(
			someRecipients,
			aSender.getContactForName( "contact0")));

		anObjectStore.closeThreadSession();
	}

	private static boolean recipientsContainIdentity(
		Set recipients,
		PXIdentity identity)
	{
		boolean contains = false;

		if ((recipients != null) && (identity != null))
		{
			Iterator anIterator = recipients.iterator();
			while (anIterator.hasNext())
			{
				PXInvitationRecipient aRecipient = (PXInvitationRecipient) anIterator.next();
				PXIdentity anIdentity = aRecipient.getIdentity();
				if (anIdentity != null)
				{
					if (anIdentity.equals( identity))
					{
						contains = true;
						break;
					}
				}
			}
		}
		return contains;
	}

	private static boolean recipientsContainAddress(
		Set recipients,
		String address)
	{
		boolean contains = false;

		if ((recipients != null) && (address != null))
		{
			Iterator anIterator = recipients.iterator();
			while (anIterator.hasNext())
			{
				PXInvitationRecipient aRecipient = (PXInvitationRecipient) anIterator.next();
				String anAddress = aRecipient.getAddress();

				if ((anAddress != null) && (anAddress.equals( address)))
				{
					contains = true;
					break;
				}
			}
		}
		return contains;
	}
}