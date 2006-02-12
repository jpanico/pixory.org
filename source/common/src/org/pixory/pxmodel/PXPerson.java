// $Id: PXPerson.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.hibernate.Session;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.SZQualifier;

/**
 */
public class PXPerson extends PXIdentity
{
	private static final Log LOG = LogFactory.getLog( PXPerson.class);

	private Set _emailAddresses;
	private Set _contacts;
	private Set _userAccounts;

	public PXPerson()
	{
		this( null, null);
	}

	public PXPerson(String name, PXEmailAddress address)
	{
		super( null);

		this.setName( name);

		if (address != null)
		{
			address.setIsPrimary( Boolean.TRUE);
			this.addEmailAddress( address);
		}
	}

	//	====================================================
	//	Instance method(s) Persistent bean properties
	//	----------------------------------------------------

	public Set getEmailAddresses()
	{
		return _emailAddresses;
	}

	/**
	 * not meant for use outside Hibernate
	 */
	void setEmailAddresses(Set emailAddresses)
	{
		_emailAddresses = emailAddresses;
	}

	public Set getContacts()
	{
		return _contacts;
	}

	void setContacts(Set contacts)
	{
		_contacts = contacts;
	}

	Set getUserAccounts()
	{
		return _userAccounts;
	}

	void setUserAccounts(Set userAccounts)
	{
		_userAccounts = userAccounts;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	//	====================================================
	//	custom logic
	//	----------------------------------------------------
	/**
	 * all contacts, sorted on PXIdentity.name
	 */
	public List getAlphabetizedContacts()
	{
		List getAlphabetizedContacts = null;
		Set someContacts = this.getContacts();

		if (someContacts != null)
		{
			getAlphabetizedContacts = new ArrayList( someContacts);
			Collections.sort( getAlphabetizedContacts, PXIdentity.NAME_COMPARATOR);
		}
		return getAlphabetizedContacts;
	}

	/**
	 * @return all contacts that are type PXPerson
	 */
	public Set getPersonContacts()
	{
		Set getPersonContacts = null;
		Set someContacts = this.getContacts();

		if (someContacts != null)
		{
			getPersonContacts = new HashSet( someContacts.size());

			Iterator aContactIterator = someContacts.iterator();
			while (aContactIterator.hasNext())
			{
				PXIdentity aContact = (PXIdentity) aContactIterator.next();
				if (aContact instanceof PXPerson)
				{
					getPersonContacts.add( aContact);
				}
			}
		}
		return getPersonContacts;
	}

	public Set getGroupContacts()
	{
		Set getGroupContacts = null;
		Set someContacts = this.getContacts();

		if (someContacts != null)
		{
			getGroupContacts = new HashSet( someContacts.size());

			Iterator aContactIterator = someContacts.iterator();
			while (aContactIterator.hasNext())
			{
				PXIdentity aContact = (PXIdentity) aContactIterator.next();
				if (aContact instanceof PXGroup)
				{
					getGroupContacts.add( aContact);
				}
			}
		}
		return getGroupContacts;
	}

	/**
	 * this treats both ends of the bidirectional relationship
	 */
	public void addEmailAddress(PXEmailAddress emailAddress)
	{
		if (emailAddress != null)
		{
			if (_emailAddresses == null)
			{
				_emailAddresses = new HashSet();
			}
			_emailAddresses.add( emailAddress);
			emailAddress.setPerson( this);
		}
	}

	public PXEmailAddress getPrimaryEmailAddress()
	{
		PXEmailAddress getPrimaryEmailAddress = null;
		Set someEmailAddresses = this.getEmailAddresses();

		if (someEmailAddresses != null)
		{
			Collection someAddresses = SZQualifier.filteredCollectionWithQualifier(
				someEmailAddresses,
				PXEmailAddress.PRIMARY_QUALIFIER);

			if ((someAddresses != null) && (someAddresses.size() > 0))
			{
				if (someAddresses.size() == 1)
				{
					getPrimaryEmailAddress = (PXEmailAddress) someAddresses.iterator().next();
				}
				else
				{
					String aMessage = "more than 1 primary email address!";
					LOG.warn( aMessage);
				}
			}
		}
		return getPrimaryEmailAddress;
	}

	public String getPrimaryAddressString()
	{
		String getPrimaryAddressString = null;
		PXEmailAddress anAddress = this.getPrimaryEmailAddress();

		if (anAddress != null)
		{
			getPrimaryAddressString = anAddress.getAddress();
		}
		return getPrimaryAddressString;
	}

	public void setPrimaryAddressString(String address)
	{
		if (address != null)
		{
			PXEmailAddress aPrimaryAddress = this.getPrimaryEmailAddress();
			if (aPrimaryAddress != null)
			{
				aPrimaryAddress.setAddress( address);
			}
			else
			{
				aPrimaryAddress = new PXEmailAddress( address);
				aPrimaryAddress.setIsPrimary( Boolean.TRUE);
				this.addEmailAddress( aPrimaryAddress);
			}
		}
		else
		{
			PXEmailAddress aPrimaryAddress = this.getPrimaryEmailAddress();
			if (aPrimaryAddress != null)
			{
				Set someEmailAddresses = this.getEmailAddresses();
				someEmailAddresses.remove( aPrimaryAddress);
			}
		}
	}

	public boolean primaryAddressStringEquals(String address)
	{
		boolean stringEquals = false;
		String aPrimaryAddressString = this.getPrimaryAddressString();

		if (aPrimaryAddressString != null)
		{
			if ((address != null)
				&& (address.equalsIgnoreCase( aPrimaryAddressString)))
			{
				stringEquals = true;
			}
		}
		else
		{
			if (address == null)
			{
				stringEquals = true;
			}
		}
		return stringEquals;
	}

	/**
	 * convenience method that checks that associated PXUserAccount
	 * 
	 * @return true only if receiver has associated PXUserAccount for which
	 *         getIsAdmin returns Boolean.TRUE
	 */
	public boolean isAdmin()
	{
		boolean isAdmin = false;
		PXUserAccount anAccount = this.getUserAccount();

		if (anAccount != null)
		{
			Boolean anIsAdmin = anAccount.getIsAdmin();
			if (anIsAdmin != null)
			{
				isAdmin = anIsAdmin.booleanValue();
			}
		}
		return isAdmin;
	}

	/**
	 * is the receiver inthe contacts list of the "admin" user?
	 */
	public boolean isContactOfAdmin()
	{
		boolean isContactOfAdmin = false;
		Set someContactsOf = this.getContactsOf();

		if (someContactsOf != null)
		{
			Iterator anIterator = someContactsOf.iterator();
			while (anIterator.hasNext())
			{
				PXPerson aContactOf = (PXPerson) anIterator.next();
				if (aContactOf.isAdmin())
				{
					isContactOfAdmin = true;
					break;
				}
			}
		}
		return isContactOfAdmin;
	}

	/**
	 * if there is more than one match, returns one at random
	 * 
	 * @return the matching contact, if it is a PXPerson, null otherwise N.B.
	 *         will not match nulls
	 */
	public PXPerson getContactForPrimaryAddress(String address)
	{
		PXPerson getContact = null;

		if (address != null)
		{
			Set someContacts = this.getContacts();
			if ((someContacts != null) && (someContacts.size() > 0))
			{
				Iterator aContactIterator = someContacts.iterator();
				while (aContactIterator.hasNext())
				{
					PXIdentity aContact = (PXIdentity) aContactIterator.next();
					if (aContact instanceof PXPerson)
					{
						PXPerson aPerson = (PXPerson) aContact;
						if (aPerson.primaryAddressStringEquals( address))
						{
							getContact = aPerson;
							break;
						}
					}
				}
			}
		}
		return getContact;
	}

	/**
	 * if there is more than one match, returns one at random
	 * 
	 * @return the matching contact, of any type, null otherwise N.B. ignores
	 *         case; will not match nulls
	 */
	public PXIdentity getContactForName(String name)
	{
		PXIdentity getContact = null;

		if (name != null)
		{
			Set someContacts = this.getContacts();
			if ((someContacts != null) && (someContacts.size() > 0))
			{
				Iterator aContactIterator = someContacts.iterator();
				while (aContactIterator.hasNext())
				{
					PXIdentity aContact = (PXIdentity) aContactIterator.next();
					String aContactName = aContact.getName();

					if ((aContactName != null)
						&& (aContactName.equalsIgnoreCase( name)))
					{
						getContact = aContact;
						break;
					}
				}
			}
		}
		return getContact;
	}

	public PXGroup getGroupContactForName(String name)
	{
		PXGroup getGroupContact = null;

		if (name != null)
		{
			PXIdentity aContact = this.getContactForName( name);

			if ((aContact != null) && (aContact instanceof PXGroup))
			{
				getGroupContact = (PXGroup) aContact;
			}
		}
		return getGroupContact;
	}

	public PXPerson getPersonContactForName(String name)
	{
		PXPerson getPersonContact = null;

		if (name != null)
		{
			PXIdentity aContact = this.getContactForName( name);

			if ((aContact != null) && (aContact instanceof PXPerson))
			{
				getPersonContact = (PXPerson) aContact;
			}
		}
		return getPersonContact;
	}

	public PXGroup getGroupContactForId(String id)
	{
		PXGroup getGroupContact = null;

		if (id != null)
		{
			Set someContacts = this.getContacts();
			if ((someContacts != null) && (someContacts.size() > 0))
			{
				Iterator aContactIterator = someContacts.iterator();
				while (aContactIterator.hasNext())
				{
					PXIdentity aContact = (PXIdentity) aContactIterator.next();

					if (aContact instanceof PXGroup)
					{
						PXGroup aGroup = (PXGroup) aContact;
						String aGroupId = aGroup.getId();

						if (aGroupId.equalsIgnoreCase( id))
						{
							getGroupContact = aGroup;
							break;
						}
					}
				}
			}
		}
		return getGroupContact;
	}

	public void addContact(PXIdentity contact)
	{
		if (contact != null)
		{
			if (_contacts == null)
			{
				_contacts = new HashSet();
			}
			_contacts.add( contact);
		}
	}

	/**
	 * removes contact from the collection and deletes it in the thread Session.
	 * 
	 * @param contact
	 */
	public void removeContact(PXIdentity contact)
	{
		if ((contact != null) && (_contacts != null))
		{
			try
			{
				_contacts.remove( contact);

				Session aSession = PXObjectStore.getInstance().getThreadSession();
				aSession.delete( contact);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
	}

	/**
	 * @param contact
	 *           is removed from the receivers 'contact' Set. This group is also
	 *           manually removed from either end of any relationships it
	 *           participates in. We need this method because a bug in HSQLDB v
	 *           1.7.1 prevents us from using foreign key constraints on our
	 *           many-2-many join tables that underpin contacts and group
	 *           membership. Normally, we could have used those fk constraints to
	 *           impose ON DELETE CASCADE.
	 */
	public void eraseContact(PXIdentity contact)
	{
		if (contact != null)
		{
			if (contact instanceof PXGroup)
			{
				((PXGroup) contact).removeAllMembers();
			}

			Set someGroups = this.getGroupContacts();
			if ((someGroups != null) && (someGroups.size() > 0))
			{
				Iterator aGroupIterator = someGroups.iterator();
				while (aGroupIterator.hasNext())
				{
					PXGroup aGroup = (PXGroup) aGroupIterator.next();
					aGroup.removeMember( contact);
				}
			}

			this.removeContact( contact);
		}
	}

	/**
	 * if contact with primaryAddress already exists, will update the name,
	 * otherwise adds new contact
	 */
	public void addOrUpdateContact(String primaryAddress, String name)
	{
		if (primaryAddress != null)
		{
			PXPerson aContact = this.getContactForPrimaryAddress( primaryAddress);
			if (aContact != null)
			{
				aContact.setName( name);
			}
			else
			{
				this.addContact( primaryAddress, name);
			}
		}
		else
		{
			String aMessage = "addOrUpdateContact does not accept null arguments";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public PXPerson addContact(String primaryAddress, String name)
	{
		PXPerson addContact = null;

		if (primaryAddress != null)
		{
			try
			{
				PXEmailAddress anAddress = new PXEmailAddress( primaryAddress);
				PXPerson aContact = new PXPerson( name, anAddress);

				Session aSession = PXObjectStore.getInstance().getThreadSession();

				// N.B. we don't have to explicitly save the address because of the
				// cascade from the person
				aSession.save( aContact);

				this.addContact( aContact);

				addContact = aContact;
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		else
		{
			String aMessage = "addContact does not accept null arguments";
			throw new IllegalArgumentException( aMessage);
		}
		return addContact;
	}

	public PXUserAccount getUserAccount()
	{
		PXUserAccount getUserAccount = null;

		if ((_userAccounts != null) && (_userAccounts.size() > 0))
		{
			getUserAccount = (PXUserAccount) _userAccounts.iterator().next();
		}
		return getUserAccount;
	}

	public boolean hasUserAccount()
	{
		boolean hasUserAccount = false;
		PXUserAccount anUserAccount = this.getUserAccount();

		if (anUserAccount != null)
		{
			hasUserAccount = true;
		}
		return hasUserAccount;
	}

	/**
	 * sets the relationship bi-directionally
	 */
	public void setUserAccont(PXUserAccount userAccount)
	{
		if (userAccount != null)
		{
			if (_userAccounts == null)
			{
				_userAccounts = new HashSet();
			}
			_userAccounts.add( userAccount);

			userAccount.setPerson( this);
		}
		else
		{
			if (_userAccounts != null)
			{
				_userAccounts.clear();
			}
		}
	}
	
	public String getType()
	{
		return "PXPerson";
	}
}