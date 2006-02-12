// $Id: PXGroup.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 */
public class PXGroup extends PXIdentity
{
	private static final Log LOG = LogFactory.getLog( PXGroup.class);

	private Set _members;

	public PXGroup()
	{
		this( null);
	}

	public PXGroup(String name)
	{
		super( null);

		this.setName( name);
	}

	//	====================================================
	//	Instance method(s) Persistent bean properties
	//	----------------------------------------------------

	public Set getMembers()
	{
		return _members;
	}

	/**
	 * not meant for use outside Hibernate
	 */
	void setMembers(Set members)
	{
		_members = members;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	//	====================================================
	//	custom logic
	//	----------------------------------------------------
	/**
	 * @return the Set of all members, both immediate and deep; the returned Set
	 *         never includes the receiver
	 */
	public Set getAllMembers()
	{
		Set getAllMembers = new HashSet();

		getAllMembers.add( this);
		this.addAllMembersToSet( getAllMembers);
		getAllMembers.remove( this);

		if (getAllMembers.isEmpty())
		{
			getAllMembers = null;
		}
		return getAllMembers;
	}

	/**
	 * recurses, adding all members to the parameter Set that aren't already in
	 * it
	 * 
	 * @param members
	 */
	private void addAllMembersToSet(Set members)
	{
		if (members != null)
		{
			Set someMembers = this.getMembers();

			if ((someMembers != null) && (!someMembers.isEmpty()))
			{
				Iterator anIterator = someMembers.iterator();
				while (anIterator.hasNext())
				{
					PXIdentity anIdentity = (PXIdentity) anIterator.next();
					if (members.add( anIdentity))
					{
						if (anIdentity instanceof PXGroup)
						{
							((PXGroup) anIdentity).addAllMembersToSet( members);
						}
					}
				}
			}
		}
	}

	/**
	 * @return true if the identity is contained in the immediate member Set
	 */
	public boolean containsMember(PXIdentity identity)
	{
		boolean containsMember = false;
		Set someMembers = this.getMembers();

		if ((identity != null) && (someMembers != null))
		{
			containsMember = someMembers.contains( identity);
		}
		return containsMember;
	}

	/**
	 * @return the elements of the 'members' Set that are type PXGroup
	 */
	public Set getGroupMembers()
	{
		Set getGroupMembers = null;
		Set someMembers = this.getMembers();

		if (someMembers != null)
		{
			Iterator anIterator = someMembers.iterator();
			while (anIterator.hasNext())
			{
				PXIdentity aMember = (PXIdentity) anIterator.next();

				if (aMember instanceof PXGroup)
				{
					if (getGroupMembers == null)
					{
						getGroupMembers = new HashSet();
					}
					getGroupMembers.add( aMember);
				}
			}
		}
		return getGroupMembers;
	}

	/**
	 * 
	 * @return all of the members of "getAllMembers" that are type PXPerson
	 */
	public Set getAllPersonMembers()
	{
		Set getAllPersonMembers = null;
		Set someMembers = this.getAllMembers();

		if ((someMembers != null) && (someMembers.size() > 0))
		{
			getAllPersonMembers = new HashSet( someMembers.size());

			Iterator aMemberIterator = someMembers.iterator();
			while (aMemberIterator.hasNext())
			{
				PXIdentity aMember = (PXIdentity) aMemberIterator.next();
				if (aMember instanceof PXPerson)
				{
					getAllPersonMembers.add( aMember);
				}
			}
		}
		return getAllPersonMembers;
	}

	/**
	 * @return Set of primaryAddressString from each member of Set returned by
	 *         getAllPersonMembers; in other words, all primaryAddresses, as
	 *         Strings, for all members, shallow and deep, of this group
	 */
	public Set getAllPrimaryAddressStrings()
	{
		Set getAllPrimaryAddressStrings = null;
		Set someMembers = this.getAllPersonMembers();

		if ((someMembers != null) && (someMembers.size() > 0))
		{
			getAllPrimaryAddressStrings = new HashSet( someMembers.size());
			Iterator aMemberIterator = someMembers.iterator();
			while (aMemberIterator.hasNext())
			{
				PXPerson aMember = (PXPerson) aMemberIterator.next();
				String anAddressString = aMember.getPrimaryAddressString();

				if (anAddressString != null)
				{
					getAllPrimaryAddressStrings.add( anAddressString);
				}
			}
		}
		return getAllPrimaryAddressStrings;
	}

	public List getAlphabetizedMembers()
	{
		List getAlphabetizedMembers = null;
		Set someMembers = this.getMembers();

		if (someMembers != null)
		{
			getAlphabetizedMembers = new ArrayList( someMembers);
			Collections.sort( getAlphabetizedMembers, PXIdentity.NAME_COMPARATOR);
		}
		return getAlphabetizedMembers;
	}

	public int getMemberCount()
	{
		int getMemberCount = 0;
		Set someMembers = this.getMembers();

		if (someMembers != null)
		{
			getMemberCount = someMembers.size();
		}
		return getMemberCount;
	}

	public void addMember(PXIdentity member)
	{
		if (member != null)
		{
			if (_members == null)
			{
				_members = new HashSet();
			}
			_members.add( member);
		}
	}

	/**
	 * Removes all the old members, and then adds new members based on names
	 * found in the contactSource. Names that cannot be found in the
	 * contactSource are ignored
	 * 
	 * @param names:
	 *           List of String names which correspond to contact (PXIdentity)
	 *           names in the owning (ContactOf) Person
	 */
	public void setMembersFromNames(List names, PXPerson contactSource)
	{
		this.removeAllMembers();

		if ((names != null) && (contactSource != null))
		{
			Iterator aNameIterator = names.iterator();
			while (aNameIterator.hasNext())
			{
				String aName = (String) aNameIterator.next();
				PXIdentity anIdentity = contactSource.getContactForName( aName);
				if (anIdentity != null)
				{
					this.addMember( anIdentity);
				}
			}
		}
	}

	/**
	 * removes member from the members Set. If member is not really a member of
	 * 'members', it's a noop
	 * 
	 * @param member
	 */
	public void removeMember(PXIdentity member)
	{
		if ((member != null) && (_members != null))
		{
			_members.remove( member);
		}
	}

	public void removeAllMembers()
	{
		if (_members != null)
		{
			_members.clear();
		}
	}
	
	public String getType()
	{
		return "PXGroup";
	}
}