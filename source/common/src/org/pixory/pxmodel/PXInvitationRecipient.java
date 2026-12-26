// $Id: PXInvitationRecipient.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * the recipient is *either* an identity *or* an address, never both
 */
public class PXInvitationRecipient extends PXPersistentObject
{
	private static final Log LOG = LogFactory.getLog( PXInvitationRecipient.class);

	private Date _invitationDate;
	private String _address;
	private PXIdentity _identity;
	private PXInvitation _invitation;

	public PXInvitationRecipient()
	{
		super( null);
	}

	public PXInvitationRecipient(
		PXInvitation invitation,
		String address,
		Date invitationDate)
	{
		super( null);

		_invitation = invitation;
		_address = address;
		_invitationDate = invitationDate;
	}

	public PXInvitationRecipient(
		PXInvitation invitation,
		PXIdentity identity,
		Date invitationDate)
	{
		super( null);

		_invitation = invitation;
		_identity = identity;
		_invitationDate = invitationDate;
	}

	//	====================================================
	//	 Persistent bean properties
	//	----------------------------------------------------

	public Date getInvitationDate()
	{
		return _invitationDate;
	}

	public void setInvitationDate(Date invitationDate)
	{
		_invitationDate = invitationDate;
	}

	public PXIdentity getIdentity()
	{
		return _identity;
	}

	public void setIdentity(PXIdentity identity)
	{
		_identity = identity;
	}

	public String getAddress()
	{
		return _address;
	}

	public void setAddress(String address)
	{
		_address = address;
	}

	public PXInvitation getInvitation()
	{
		return _invitation;
	}

	public void setInvitation(PXInvitation invitation)
	{
		_invitation = invitation;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	public PXAlbumFace getAlbum()
	{
		PXAlbumFace getAlbum = null;
		PXInvitation anInvitation = this.getInvitation();

		if (anInvitation != null)
		{
			getAlbum = anInvitation.getAlbum();
		}
		return getAlbum;
	}
}