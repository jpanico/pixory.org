// $Id: AlbumInvitor.java,v 1.3 2005/01/18 22:34:29 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxapplication.pages.composer;

import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import javax.mail.MessagingException;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

import org.pixory.pxfoundation.PXStringUtility;

import org.pixory.pxnet.PXMessagingExceptionUtility;

import org.pixory.pxtapestry.PXMultipleSelectionModel;
import org.pixory.pxtapestry.PXMultipleSelectionSource;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.net.PXApplicationMailer;
import org.pixory.pxapplication.net.PXInvitationSender;

public class AlbumInvitor extends EditorComposerPage implements
	PXMultipleSelectionSource, PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( AlbumInvitor.class);

	/**
	 * name of the javascript function, that is a method on the global (window)
	 * object for this page, that is called by the contact selector page in
	 * response to contact selection completion
	 */
	private static final String SELECTION_CALLBACK_NAME = "selectContacts";
	private static final String RECIPIENTS_SEPARATOR = ",";

	private static final String NOT_CONFIGURED_MESSAGE_KEY = "not-configured-message";
	private static final String PRIVATE_MESSAGE_KEY = "private-message";
	private static final String SENT_MESSAGE_KEY = "sent-message";
	private static final String DEFAULT_SUBJECT_KEY = "default-subject";

	private String _recipientsString;
	private String _senderMessage;
	private String _fromAddressString;
	private String _subjectString;

	public void pageBeginRender(PageEvent event_)
	{
		if (this.getMailerIsNotConfigured())
		{
			String message = this.getMessage( NOT_CONFIGURED_MESSAGE_KEY);

			this.addErrorMessage( message);
		}
		else if(this.getIsPrivate())
		{
			String message = this.getMessage( PRIVATE_MESSAGE_KEY);

			this.addErrorMessage( message);
		}
	}
	
	public String getRecipientsString()
	{
		return _recipientsString;
	}

	public void setRecipientsString(String recipientsString)
	{
		_recipientsString = recipientsString;
	}

	public String getContactSelectorUrl()
	{
		IRequestCycle aCycle = this.getRequestCycle();

		return ContactSelector.getUrlForPage( this.getPageName(), aCycle);
	}

	/**
	 * in the PXMultipleSelectionSource Interface
	 */
	public PXMultipleSelectionModel getSelectionModel()
	{
		PXMultipleSelectionModel getSelectionModel = null;
		PXPerson aUser = this.getUser();

		if (aUser != null)
		{
			List someContacts = aUser.getAlphabetizedContacts();

			if ((someContacts != null) && (someContacts.size() > 0))
			{
				getSelectionModel = new PXMultipleSelectionModel();

				Iterator aContactIterator = someContacts.iterator();
				while (aContactIterator.hasNext())
				{
					PXIdentity aContact = (PXIdentity) aContactIterator.next();

					getSelectionModel.addChoice( aContact.getName(), false);
				}
			}
		}
		return getSelectionModel;
	}

	/**
	 * in the PXMultipleSelectionSource Interface
	 */
	public String getCallbackFunctionName()
	{
		return SELECTION_CALLBACK_NAME;
	}

	public String getFromAddressString()
	{
		if (_fromAddressString == null)
		{
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();
			if (aVisit != null)
			{
				_fromAddressString = aVisit.getUserEmailAddress();
			}
		}
		return _fromAddressString;
	}

	public void setFromAddressString(String fromAddressString)
	{
		_fromAddressString = fromAddressString;
	}

	public String getSenderMessage()
	{
		return _senderMessage;
	}

	public void setSenderMessage(String senderMessage)
	{
		_senderMessage = senderMessage;
	}

	public boolean getIsDisabled()
	{
		return ( this.getMailerIsNotConfigured() || this.getIsPrivate() );
	}

	public boolean getMailerIsNotConfigured()
	{
		return !PXApplicationMailer.getInstance().isEnabled();
	}

	public boolean getIsPrivate()
	{
		boolean getIsPrivate = false;
		PXAlbumContent album = this.getAlbumContent();

		if (album != null)
		{
			if (StringUtils.equalsIgnoreCase(
				album.getShareMethod(),
				PXAlbumContent.PRIVATE_SHARE_METHOD))
			{
				getIsPrivate = true;
			}
		}
		return getIsPrivate;
	}

	public String getSubjectString()
	{
		if (_subjectString == null)
		{
			_subjectString = this.getMessage( DEFAULT_SUBJECT_KEY);
		}
		return _subjectString;
	}

	public void setSubjectString(String subjectString)
	{
		_subjectString = subjectString;
	}

	/**
	 * listener method
	 */
	public void submitForm(IRequestCycle cycle_)
	{
		String errorMessage = this.validateFormValues( cycle_);

		if (errorMessage == null)
		{
			try
			{
				PXAlbumContent album = this.getAlbumContent();
				Locale locale = this.getLocale();
				PXInvitationSender invitationSender = new PXInvitationSender(
					album,
					locale);
				
				invitationSender.setSender(this.getUser());
				invitationSender.setSubject(this.getSubjectString());
				invitationSender.setFromAddress(this.getFromAddressString());
				invitationSender.setUserMessage(this.getSenderMessage());
				
				List recipientsList = PXStringUtility.tokenList(
					this.getRecipientsString(),
					RECIPIENTS_SEPARATOR);

				invitationSender.sendInvitations( recipientsList, cycle_);

				String successMessage = this.format(
					SENT_MESSAGE_KEY,
					this.getRecipientsString());

				this.addSuccessMessage( successMessage);
				this.clearForm();
			}
			catch (Exception e)
			{
				if (e instanceof MessagingException)
				{
					errorMessage = PXMessagingExceptionUtility.getUserMessage( (MessagingException) e);
				}
				else
				{
					errorMessage = e.getMessage();
				}
			}
		}

		if (errorMessage != null)
		{
			this.addErrorMessage( errorMessage);
		}
	}

	public void clearForm()
	{
		_recipientsString = null;
		_senderMessage = null;
		_subjectString = null;
	}

	public void detach()
	{
		_fromAddressString = null;

		super.detach();
	}
}