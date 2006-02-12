// $Id: PXIdentity.java,v 1.3 2005/02/05 02:29:39 jpanico Exp $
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

import java.io.Serializable;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.SZKeyValue;

/**
 */
public abstract class PXIdentity extends PXPersistentObject implements Serializable
{
	private static final Log LOG = LogFactory.getLog( PXIdentity.class);

	public static final SZKeyValue.Comparator NAME_COMPARATOR = new SZKeyValue.Comparator(
		"name",
		false);

	private String _name; //persistent
	transient private Set _contactsOf;//persistent
	transient private Set _groups;//persistent
	transient private Set _invitationReceipts;//persistent
	transient private Set _toShares;//persistent

	transient private Set _toSharedAlbums; // derived

	public PXIdentity()
	{
		this( null);
	}

	public PXIdentity(String name)
	{
		super( null);
	}

	//	====================================================
	//	 Persistent bean properties
	//	----------------------------------------------------

	public String getName()
	{
		return _name;
	}

	public void setName(String name)
	{
		_name = name;
	}

	public Set getContactsOf()
	{
		return _contactsOf;
	}

	public void setContactsOf(Set contactsOf)
	{
		_contactsOf = contactsOf;
	}

	public Set getGroups()
	{
		return _groups;
	}

	public void setGroups(Set groups)
	{
		_groups = groups;
	}

	public Set getInvitationReceipts()
	{
		return _invitationReceipts;
	}

	public void setInvitationReceipts(Set invitationReceipts)
	{
		_invitationReceipts = invitationReceipts;
	}

	public Set getToShares()
	{
		return _toShares;
	}

	public void setToShares(Set toShares)
	{
		_toShares = toShares;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	/**
	 * @return Set of AlbumFaces that are public, or shared with this Identity
	 *         (from getToSharedAlbums) and accessible to this Identity;
	 *         Accessibility has to be checked because even if albums is shared
	 *         with Identity, the album ShareMode might not allow access right
	 *         now
	 */
	public Set getVisibleAlbums()
	{
		Set getVisibleAlbums = null;
		Set somePotentialAlbums = new HashSet();

		List somePublicAlbums = PXAlbumManager.getInstance().getPublicAlbums();
		if (somePublicAlbums != null)
		{
			somePotentialAlbums.addAll( somePublicAlbums);
		}

		Set someSharedAlbums = this.getToSharedAlbums();
		if (someSharedAlbums != null)
		{
			somePotentialAlbums.addAll( someSharedAlbums);
		}

		if (somePotentialAlbums.size() > 0)
		{
			Iterator anAlbumIterator = somePotentialAlbums.iterator();
			while (anAlbumIterator.hasNext())
			{
				PXAlbumFace anAlbum = (PXAlbumFace) anAlbumIterator.next();
				if (anAlbum.isAccessibleTo( this))
				{
					if (getVisibleAlbums == null)
					{
						getVisibleAlbums = new HashSet();
					}
					getVisibleAlbums.add( anAlbum);
				}
			}
		}

		return getVisibleAlbums;
	}

	/**
	 * @return Set of all albums shared with this identity, both directly shared
	 *         albums and those shared to this identity via group membership
	 */
	public Set getToSharedAlbums()
	{
		if (_toSharedAlbums == null)
		{
			Set someDirectAlbums = this.getDirectToSharedAlbums();
			Set someGroupAlbums = this.getGroupToSharedAlbums();

			if ((someDirectAlbums != null) && (someDirectAlbums.size() > 0))
			{
				_toSharedAlbums = new HashSet();
				_toSharedAlbums.addAll( someDirectAlbums);
			}

			if ((someGroupAlbums != null) && (someGroupAlbums.size() > 0))
			{
				if (_toSharedAlbums == null)
				{
					_toSharedAlbums = new HashSet();
				}

				_toSharedAlbums.addAll( someGroupAlbums);
			}
		}

		return _toSharedAlbums;
	}

	/**
	 * @return Set of all albums directly shared with this identity via toShares
	 *         property
	 */
	public Set getDirectToSharedAlbums()
	{
		Set getDirectToSharedAlbums = null;
		Set someShares = this.getToShares();

		if ((someShares != null) && (someShares.size() > 0))
		{
			getDirectToSharedAlbums = new HashSet( someShares.size());
			Iterator anIterator = someShares.iterator();
			while (anIterator.hasNext())
			{
				PXShare aShare = (PXShare) anIterator.next();
				PXAlbumFace anAlbum = aShare.getAlbum();
				if (anAlbum != null)
				{
					getDirectToSharedAlbums.add( anAlbum);
				}
			}
		}
		return getDirectToSharedAlbums;
	}

	/**
	 * @return Set of all albums indirectly shared with this identity via its
	 *         membership in Groups
	 */
	public Set getGroupToSharedAlbums()
	{
		Set getGroupToSharedAlbums = null;
		Set someGroups = this.getAllGroups();

		if ((someGroups != null) && (someGroups.size() > 0))
		{
			getGroupToSharedAlbums = new HashSet();
			Iterator aGroupIterator = someGroups.iterator();
			while (aGroupIterator.hasNext())
			{
				PXGroup aGroup = (PXGroup) aGroupIterator.next();
				Set someAlbums = aGroup.getDirectToSharedAlbums();
				if (someAlbums != null)
				{
					getGroupToSharedAlbums.addAll( someAlbums);
				}
			}
		}
		return getGroupToSharedAlbums;
	}

	/**
	 * @return Set of all Groups that receiver is member of, directly or
	 *         indirectly through higher order membership inclusions
	 */
	public Set getAllGroups()
	{
		Set getAllGroups = null;
		HashSet someGroups = new HashSet();

		if (this instanceof PXGroup)
		{
			someGroups.add( this);
		}

		getAllGroups( this, someGroups);

		if (this instanceof PXGroup)
		{
			someGroups.remove( this);
		}

		if (someGroups.size() > 0)
		{
			getAllGroups = someGroups;
		}

		return getAllGroups;
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer();

		aBuffer.append( super.toString());
		aBuffer.append( " name=" + this.getName());

		return aBuffer.toString();
	}

	/**
	 * @return Set of all PXGroups that are reachable from target via the
	 *         PXIdentity.groups property and are not already in the accumulator;
	 *         recurses
	 */
	private static void getAllGroups(PXIdentity target, HashSet accumulator)
	{
		if ((target != null) && (accumulator != null))
		{
			Set someGroups = target.getGroups();

			if (someGroups != null)
			{
				Iterator aGroupIterator = someGroups.iterator();
				while (aGroupIterator.hasNext())
				{
					PXGroup aGroup = (PXGroup) aGroupIterator.next();
					if (!accumulator.contains( aGroup))
					{
						accumulator.add( aGroup);
						getAllGroups( aGroup, accumulator);
					}
				}
			}
		}
	}
	
	public String getType()
	{
		return "PXIdentity";
	}
	/**
	 * Equals method compares not on object identity, but on equality of business keys.
	 * The business key is on Name and isDeleted. Theoretically an Identity 
	 * can exist with the same name and isdeleted. Since the Table per Class hierarchy
	 * is used here (for instance a Group and Person)
	 * This cannot be solved by taking the classname (getClass().getName() ) in the equation too, 
	 * since this can change when the bytecode manipulator kicks in.
	 * So added is a typefield to the different classes.
	 */
	
	public boolean equals(Object other)
	{
		 if ( !(other instanceof PXIdentity) ) return false;
		     PXIdentity casted = (PXIdentity)other;
		         return new EqualsBuilder()
	            .append(this.getName() + this.getIsDeleted() + this.getType() , 
	            		 casted.getName() + casted.getIsDeleted() + casted.getType())
	            .isEquals();
	    }

	    public int hashCode() {
	        return new HashCodeBuilder()
	            .append(this.getName() + this.getIsDeleted() + this.getType())
	            .toHashCode();
	    }
}