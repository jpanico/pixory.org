// $Id: SendCredentials.java,v 1.2 2005/01/18 22:34:42 jpanico Exp $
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
package org.pixory.pxapplication.pages;

import javax.mail.MessagingException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;
import org.apache.tapestry.valid.ValidationDelegate;

import org.pixory.pxnet.PXMessagingExceptionUtility;

import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.net.PXApplicationMailer;

public class SendCredentials extends ApplicationPage implements
	ApplicationFormPage, PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( SendCredentials.class);

	private static final String MAIL_MESSAGE_MIME_TYPE = "text/plain";
	private static final String MAIL_MESSAGE_SUBJECT_KEY = "mail-message-subject";
	private static final String MAIL_MESSAGE_TEMPLATE_KEY = "mail-message-template";
	private static final String DISABLED_MESSAGE_KEY = "disabled-message";
	private static final String CREDENTIALS_SENT_MESSAGE_KEY = "credentials-sent-message";
	private static final String CREDENTIALS_NOT_SENT_MESSAGE_KEY = "credentials-not-sent-message";
	private static final String NOT_ENTITLED_MESSAGE_KEY = "not-entitled-message";

	private ApplicationFormPage _formPageMixin = new ApplicationFormPageMixin(
		this);

	private String _emailAddress;

	public void pageBeginRender(PageEvent event_)
	{
		if (this.getIsDisabled())
		{
			String message = this.getMessage( DISABLED_MESSAGE_KEY);
			
			this.setDisplayMessage(message);
		}
	}

	public boolean getIsDisabled()
	{
		return !PXApplicationMailer.getInstance().isEnabled();
	}

	public ValidationDelegate getValidationDelegate()
	{
		return _formPageMixin.getValidationDelegate();
	}

	public String validateFormValues(IRequestCycle cycle)
	{
		return _formPageMixin.validateFormValues( cycle);
	}

	public String getEmailAddress()
	{
		return _emailAddress;
	}

	public void setEmailAddress(String emailAddress)
	{
		_emailAddress = emailAddress;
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
				String emailAddress = this.getEmailAddress();
				PXUserAccount viewerAccount = PXUserAccount.ensureViewerAccount( emailAddress);
				PXUserAccount adminAccount = PXUserAccount.getAdminAccount();

				if ((viewerAccount != null) && (adminAccount != null))
				{
					String[] substitutions = new String[3];

					substitutions[0] = adminAccount.getPerson().getPrimaryAddressString();
					substitutions[1] = viewerAccount.getUsername();
					substitutions[2] = viewerAccount.getClearPassword();

					String messageText = this.format(
						MAIL_MESSAGE_TEMPLATE_KEY,
						substitutions);

					if (messageText != null)
					{
						PXApplicationMailer mailer = PXApplicationMailer.getInstance();
						String toAddressString = emailAddress;
						String senderAddress = adminAccount.getPerson().getPrimaryAddressString();
						String subject = this.getMessage( MAIL_MESSAGE_SUBJECT_KEY);

						boolean aSent = mailer.send(
							toAddressString,
							senderAddress,
							subject,
							messageText);

						if (aSent)
						{
							String message = this.format(
								CREDENTIALS_SENT_MESSAGE_KEY,
								toAddressString);
							this.addSuccessMessage( message);
						}
						else
						{
							String message = this.format(
								CREDENTIALS_NOT_SENT_MESSAGE_KEY,
								toAddressString);
							this.addErrorMessage( message);
						}
					}
				}
				else
				{
					errorMessage = this.format(
						NOT_ENTITLED_MESSAGE_KEY,
						emailAddress);
				}
			}
			catch (Exception e)
			{
				if (e instanceof MessagingException)
				{
					errorMessage = PXMessagingExceptionUtility.getUserMessage( (MessagingException) e);
				}
				else
				{
					errorMessage = e.toString();
				}
			}
		}

		if (errorMessage != null)
		{
			this.addErrorMessage( errorMessage);
		}
	}

	public void detach()
	{
		_emailAddress = null;

		_formPageMixin.detach();
		super.detach();
	}
}