// $Id: PXInvitation.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 */
public class PXInvitation extends PXPersistentObject
{
	private static final Log LOG = LogFactory.getLog( PXInvitation.class);

	private Date _invitationDate;
	private String _text;
	private PXAlbumFace _album;
	private PXPerson _sender;
	/**
	 * Set holds PXInvitationRecipients
	 */
	private Set _invitationRecipients;

	public PXInvitation()
	{
		super( null);
	}

	public PXInvitation(PXAlbumFace album, PXPerson sender, Set recipients)
	{
		super( null);

		this.setAlbum( album);
		this.setSender( sender);
		this.setInvitationRecipients( recipients);
		this.setInvitationDate( new Date());
	}

	/**
	 * assumes that album is already known the the PXObjectStore.sessionThread
	 * 
	 * @param recipients;
	 *           a List of Strings, which are intepreted as either contacts in
	 *           the senders contact list, or as email addresses
	 */
	public static PXInvitation recordInvitation(
		PXPerson sender,
		PXAlbumFace album,
		String text,
		List recipients)
	{
		PXInvitation recordInvitation = null;

		if ((album != null) && (recipients != null) && (recipients.size() > 0))
		{
			Transaction aTransaction = null;

			try
			{
				Session aSession = PXObjectStore.getInstance().getThreadSession();

				aTransaction = aSession.beginTransaction();

				PXInvitation anInvitation = new PXInvitation( album, sender, null);

				anInvitation.setInvitationDate( new Date());
				anInvitation.setText( text);

				Iterator aRecipientIterator = recipients.iterator();
				while (aRecipientIterator.hasNext())
				{
					String aRecipient = (String) aRecipientIterator.next();
					PXIdentity aContact = sender.getContactForName( aRecipient);

					if (aContact != null)
					{
						anInvitation.addRecipient( aContact);
					}
					else
					{
						anInvitation.addRecipient( aRecipient);
					}
				}

				aSession.save( anInvitation);
				aTransaction.commit();

				recordInvitation = anInvitation;
			}
			catch (Exception anException)
			{
				if (aTransaction != null)
				{
					try
					{
						aTransaction.rollback();
					}
					catch (Exception eS)
					{ /* just eat it */
					}
				}
				LOG.warn( null, anException);
			}

		}
		return recordInvitation;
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

	public PXAlbumFace getAlbum()
	{
		return _album;
	}

	public void setAlbum(PXAlbumFace album)
	{
		_album = album;
	}

	public PXPerson getSender()
	{
		return _sender;
	}

	public void setSender(PXPerson sender)
	{
		_sender = sender;
	}

	public Set getInvitationRecipients()
	{
		return _invitationRecipients;
	}

	void setInvitationRecipients(Set invitationRecipients)
	{
		_invitationRecipients = invitationRecipients;
	}

	public String getText()
	{
		return _text;
	}

	public void setText(String text)
	{
		_text = text;
	}

	//	====================================================
	//	end Persistent bean properties
	//	----------------------------------------------------

	public void addInvitationRecipient(PXInvitationRecipient invitationRecipient)
	{
		if (invitationRecipient != null)
		{
			if (_invitationRecipients == null)
			{
				_invitationRecipients = new HashSet();
			}
			_invitationRecipients.add( invitationRecipient);

		}
	}

	/**
	 * 
	 * @param recipient
	 *           is either a String (email address) or a PXIdentity
	 */
	public void addRecipient(String recipient)
	{
		if (recipient != null)
		{
			PXInvitationRecipient anInvitationRecipient = new PXInvitationRecipient(
				this,
				recipient,
				this.getInvitationDate());

			this.addInvitationRecipient( anInvitationRecipient);
		}
	}

	public void addRecipient(PXIdentity recipient)
	{
		if (recipient != null)
		{
			PXInvitationRecipient anInvitationRecipient = new PXInvitationRecipient(
				this,
				recipient,
				this.getInvitationDate());

			this.addInvitationRecipient( anInvitationRecipient);
		}
	}
}