//$Id: PXApplicationVirtualDirectory.java,v 1.2 2004/11/16 15:29:39 jpanico Exp
//$
//
//Pixory - the personal image server
//Copyright 2004-2005 Joe Panico
//
//This program is free software; you can redistribute it and/or modify
//it under the terms of the GNU General Public License, version 2, as
//published by the Free Software Foundation.
//
//This program is distributed in the hope that it will be useful, but
//WITHOUT ANY WARRANTY; without even the implied warranty of
//MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
//General Public License for more details.
//
//You should have received a copy of the GNU General Public License
//along with this program; if not, write to the Free Software
//Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxapplication.net;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.mail.MessagingException;
import javax.mail.internet.MimeBodyPart;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.valid.ValidatorException;

import org.pixory.pxfoundation.PXStringBundle;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXGroup;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.pages.viewer.InvitationContent;

public class PXInvitationSender extends Object
{
	private static final Log LOG = LogFactory.getLog( PXInvitationSender.class);
	
	private static final String INVITATION_MIME_TYPE = "multipart/alternative";
	private static final String ADDRESS_NOT_VALID_MESSAGE_KEY = "address-not-valid-message";
	private static final String NOT_SHARED_WITH_MESSAGE_KEY = "not-shared-with-message";

	private PXAlbumContent _album;
	private Locale _locale;
	private PXPerson _sender;
	private String _userMessage;
	private String _fromAddress;
	private String _subject;
	
	public PXInvitationSender(PXAlbumContent album_, Locale locale_)
	{
		Validate.notNull(album_);
		Validate.notNull(locale_);
		
		_album = album_;
		_locale = locale_;
	}
		
	public String getFromAddress()
	{
		return _fromAddress;
	}
	public void setFromAddress(String fromAddress_)
	{
		_fromAddress = fromAddress_;
	}
	
	public PXPerson getSender()
	{
		return _sender;
	}
	
	public void setSender(PXPerson sender_)
	{
		_sender = sender_;
	}
	
	public String getSubject()
	{
		return _subject;
	}
	
	public void setSubject(String subject_)
	{
		_subject = subject_;
	}
	
	public String getUserMessage()
	{
		return _userMessage;
	}
	
	public void setUserMessage(String userMessage_)
	{
		_userMessage = userMessage_;
	}
	
	/**
	 * Validation of the recipients is done up-front-- before any attempt to send
	 * email is made. So either all of the Strings in recipients_ resolve to
	 * something recognizable, or an exception is thrown. If no exception was
	 * thrown, the send succeeded.
	 * 
	 * @param recipientStrings__
	 *           a List of Strings. Each String is first checked to see if it
	 *           matches the name of a contact in the sender's contact list.
	 *           Groups are dereferenced into consituent PXPersons. If it does
	 *           match, the corresponding PXPerson(s) are considered the recipient,
	 *           and the email address of those PXPersons are used as the 'to'
	 *           address. If no contact is found, the String is validated as an
	 *           email address string.
	 * 
	 * @throws MessagingException
	 *            if something went wrong with javamail
	 * @throws ValidatorException
	 *            if one of the recipients is not resolvable as an email address
	 */
	public void sendInvitations(List recipientStrings_, IRequestCycle cycle_)
		throws MessagingException, ValidatorException
	{
		Validate.notNull(recipientStrings_);
		Validate.notNull(cycle_);

		LOG.debug("recipientStrings_: " + recipientStrings_);
		
		if ((recipientStrings_ != null) && (recipientStrings_.size() > 0))
		{
			Set recipients = this.getRecipients( recipientStrings_);

			LOG.debug("recipients: " +  recipients);
			
			if (recipients != null)
			{
				this.validateEmailAddresses( recipients);
				this.ensureRecipientsForAlbum(recipients);
				
				if( _album.getShareMethod().equals(PXAlbumContent.LIST_SHARE_METHOD))
				{
					ensureUserAccounts(recipients);
				}
				
				InvitationContent invitationContent = new InvitationContent(
					_album,
					_locale,
					cycle_);

				invitationContent.setSender( _sender);
				invitationContent.setUserMessage( _userMessage);

				List failureMessages = new ArrayList();
				Iterator recipientIterator = recipients.iterator();
				while (recipientIterator.hasNext())
				{
					Object recipient = recipientIterator.next();
					PXPerson recipientContact = (recipient instanceof PXPerson) ? (PXPerson) recipient
						: null;
					String htmlContent = invitationContent.generateHtmlContent( recipientContact);
					String textContent = invitationContent.generateTextContent( recipientContact);
					String recipientAddress = (recipientContact != null) ? recipientContact.getPrimaryAddressString()
						: (String) recipient;
					
					LOG.debug("recipient: " + recipient);
					LOG.debug("recipientContact: " + recipientContact);
					LOG.debug("recipientAddress: " + recipientAddress);
					
					try
					{
						sendInvitation( recipientAddress, htmlContent, textContent);
					}
					catch (MessagingException e)
					{
						LOG.warn(null, e);
						failureMessages.add( e.getMessage());
					}
				}
				
				if (failureMessages.size() > 0)
				{
					throw new MessagingException( failureMessages.toString());
				}
			}
		}
	}
	

	/**
	 * Turns a mixed List of contact name and email address Strings into mixed
	 * Set of PXPerson (contacts) and email addresses. Contact names are
	 * turned into contacts by looking them up in the sender's contact list. During
	 * this process, PXGroups are dereferenced into constituent PXPersons.
	 */
	private Set getRecipients(List recipientsStrings_) throws ValidatorException
	{
		Set getRecipients = null;
		
		if ( (recipientsStrings_ != null) && (recipientsStrings_.size() >0))
		{
			getRecipients = new HashSet();
			
			Iterator stringIterator = recipientsStrings_.iterator();
			while(stringIterator.hasNext())
			{
				String recipientString = (String)stringIterator.next();
				recipientString = StringUtils.trimToNull( recipientString);
				
				LOG.debug("recipientString: " + recipientString);
				
				if( recipientString != null)
				{
					PXIdentity contact = _sender.getContactForName(recipientString);
					LOG.debug("contact: " + contact);
					
					if( contact != null)
					{
						if( contact instanceof PXPerson)
						{
							getRecipients.add( contact);
						}
						else if(contact instanceof PXGroup)
						{
							PXGroup recipientGroup = (PXGroup)contact;
							Set allMembers = recipientGroup.getAllPersonMembers();
							
							if( allMembers != null)
							{
								getRecipients.addAll(allMembers);
							}
						}
					}
					else
					{
						getRecipients.add( recipientString);
					}
				}
			}
		}

		return getRecipients;
	}

	/**
	 * @param recipients_
	 *           is a mixed Set of PXPerson or String (email address). If it's a
	 *           PXPerson, the primaryEmailAddress is validated, otherwise the
	 *           String is validated directly as an email address.
	 */
	private void validateEmailAddresses(Set recipients_)
		throws ValidatorException
	{
		Iterator recipientIterator = recipients_.iterator();
		while(recipientIterator.hasNext())
		{
			Object recipient = recipientIterator.next();
			String emailAddress = null;
			
			if( recipient instanceof PXPerson)
			{
				emailAddress = ((PXPerson)recipient).getPrimaryAddressString();
			}
			else
			{
				emailAddress = (String)recipient;
			}
			
			this.validateEmailAddress(emailAddress);
		}
	}

	/**
	 * ensures that all of the recipients_ are appropriate for album_. 
	 * Right now, applies to LIST_SHARE_METHOD only
	 * 
	 * 1) naked email addresses cause ValidatorException, because they are not a listed
	 * 		contact
	 * 2) Contacts which are not in the "share with" list for this album_ are silently added
	 * 		to the "share with" list
	 * 
	 */
	private void ensureRecipientsForAlbum(Set recipients_)
		throws ValidatorException
	{
		if (recipients_ != null)
		{
			if (StringUtils.equalsIgnoreCase(
				PXAlbumContent.LIST_SHARE_METHOD,
				_album.getShareMethod()))
			{
				PXAlbumFace album = this.getAlbumFace();
				Set sharees = album.getAllSharees();
				Set toAddRecipients = new HashSet();
				
				Iterator recipientIterator = recipients_.iterator();
				while (recipientIterator.hasNext())
				{
					Object recipient = recipientIterator.next();

					if (recipient instanceof PXPerson)
					{
						if ((sharees == null) || (!sharees.contains( recipient)))
						{
							toAddRecipients.add( recipient);
						}
					}
					else
					{
						// cannot use raw email addresses on "share with listed
						// contact" albums
						String message = this.format(
							NOT_SHARED_WITH_MESSAGE_KEY,
							(String) recipient);
						throw new ValidatorException( message);
					}

				}

				if( ! toAddRecipients.isEmpty())
				{
					album.addShares(toAddRecipients, _sender);
				}
			}
		}
	}
	
	private PXAlbumFace getAlbumFace()
	{
		PXAlbumFace getAlbumFace = null;

		if (_album != null)
		{
			String absolutePath = _album.getAlbumPath().getAbsolutePath();

			getAlbumFace = PXAlbumFace.getFaceForPath( absolutePath);

			LOG.debug( "fetched PXAlbumFace: " + getAlbumFace);
		}

		return getAlbumFace;
	}
	
	/**
	 * ensures that each recipient that is type PXPerson has a PXUserAccount
	 */
	private static void ensureUserAccounts(Set recipients_)
	{
		Iterator recipientIterator = recipients_.iterator();
		while(recipientIterator.hasNext())
		{
			Object recipient = recipientIterator.next();
			String emailAddress = null;
			
			if( recipient instanceof PXPerson)
			{
				PXPerson contact = (PXPerson)recipient;
				PXUserAccount.ensureViewerAccount(contact.getPrimaryAddressString());
			}
		}		
	}
	
	private void validateEmailAddress(String emailAddress_)
		throws ValidatorException
	{
		int atIndex = emailAddress_.indexOf( '@');

		if ((atIndex == -1) || (atIndex == 0)
			|| (atIndex == emailAddress_.length() - 1))
		{
			String message = this.format(ADDRESS_NOT_VALID_MESSAGE_KEY, emailAddress_);
			throw new ValidatorException( message);
		}

	}
	
	private void sendInvitation(
		String recipientAddress_,
		String htmlContent_,
		String textContent_) throws MessagingException
	{
		LOG.debug("recipientAddress_: " + recipientAddress_);
		
		MimeBodyPart htmlBodyPart = new MimeBodyPart();
		MimeBodyPart textBodyPart = new MimeBodyPart();
		
		textBodyPart.setContent(textContent_, "text/plain");
		htmlBodyPart.setContent(htmlContent_, "text/html");

		List bodyParts = new ArrayList();
		
		// somehow the ordering of the body parts seems to have an effect on the
		// display by some MUAs (e.g. Open Web Mail)
		bodyParts.add(textBodyPart);
		bodyParts.add(htmlBodyPart);
		
		PXApplicationMailer mailer = PXApplicationMailer.getInstance();
		
		boolean sent = mailer.send(
			recipientAddress_,
			this.getFromAddress(),
			this.getSubject(),
			bodyParts,
			INVITATION_MIME_TYPE);
		
		if( ! sent)
		{
			String message = "could not send invitation to: " + recipientAddress_;
			LOG.warn(message);
			
			throw new MessagingException(message);
		}
	}
	
	private String getString(String key_)
	{
		String getString = null;

		if (key_ != null)
		{
			PXStringBundle strings = PXStringBundle.getBundle( this, _locale);
			if (strings != null)
			{
				getString = strings.getString( key_);
			}
		}
		return getString;
	}
	
	private String format(String key_, String value0_)
	{
		String format = null;
		
		if(( key_ != null) && (value0_ != null) )
		{
			String template = this.getString(key_);
			if( template != null)
			{
				format = StringUtils.replace(template, "{0}", value0_);
			}
		}
		return format;
	}
}