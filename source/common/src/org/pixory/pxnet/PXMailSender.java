// $Id: PXMailSender.java,v 1.2 2004/11/29 16:02:10 jpanico Exp $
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
package org.pixory.pxnet;

import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import javax.mail.Address;
import javax.mail.AuthenticationFailedException;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.ContentType;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXPropertiesUtility;

/**
 * Facade over JavaMail that simplifies setup and sending very simple messages.
 * Hardwired for SMTP. LOG is consulted before every send() to configure
 * debugging setting. The keys that must be present in the setup properties: are
 * the constants: MAIL_TRANSPORT_KEY, MAIL_HOST_KEY, MAIL_USER_KEY,
 * MAIL_FROM_KEY Optional keys: MAIL_AUTH_KEY
 */
public class PXMailSender extends Object
{
	private static final Log LOG = LogFactory.getLog( PXMailSender.class);

	/** configuration keys */
	public static final String MAIL_TRANSPORT_KEY = "mail.transport.protocol";
	public static final String MAIL_HOST_KEY = "mail.host";
	public static final String MAIL_USER_KEY = "mail.user";
	public static final String MAIL_FROM_KEY = "mail.from";
	public static final String MAIL_AUTH_KEY = "mail.smtp.auth";

	/** these keys are particular to this class-- not recognized by Session */
	public static final String MAIL_AUTH_USERNAME_KEY = "pxmail.smtp.auth.username";
	public static final String MAIL_AUTH_PASSWORD_KEY = "pxmail.smtp.auth.password";

	private static final String MAIL_TRANSPORT_VALUE = "smtp";

	private static Properties _configuration;
	private static Session _session;

	private PXMailSender()
	{
	}

	public static void setConfiguration(Properties configuration)
	{
		if (configuration != null)
		{
			_configuration = (Properties) configuration.clone();
			_configuration.setProperty( MAIL_TRANSPORT_KEY, MAIL_TRANSPORT_VALUE);
		}
		else
		{
			_configuration = null;
		}
		_session = null;
	}

	public static void clearConfiguration()
	{
		setConfiguration( null);
	}

	public static boolean isConfigured()
	{
		boolean isConfigured = false;
		if (_configuration != null)
		{
			isConfigured = true;
		}
		return isConfigured;
	}

	public static void send(
		String to,
		String from,
		String subject,
		List bodyParts,
		String multipartType) throws MessagingException
	{

		LOG.debug( "to: " + to + " from: " + from + " subject: " + subject
			+ " bodyParts: " + bodyParts + " multipartType: " + multipartType);

		MimeMessage aMessage = createMessage(
			to,
			from,
			subject,
			bodyParts,
			multipartType);

		LOG.debug( "aMessage: " + aMessage);

		if (aMessage != null)
		{
			send( aMessage);

			LOG.debug( "sent message");
		}
		else
		{
			LOG.warn( "could not create MimeMessage for: " + to + " " + from + " "
				+ subject + " " + bodyParts + " " + multipartType);
		}

	}

	public static void send(
		String to,
		String from,
		String subject,
		String messageText) throws MessagingException
	{

		LOG.debug( "to: " + to + " from: " + from + " subject: " + subject
			+ " messageText: " + messageText);

		MimeMessage aMessage = createMessage(
			to,
			from,
			subject,
			messageText,
			PXMIMEUtility.TEXT_MIME_TYPE);

		LOG.debug( "aMessage: " + aMessage);

		if (aMessage != null)
		{
			send( aMessage);
		}
		else
		{
			LOG.warn( "could not create MimeMessage for: " + to + " " + from + " "
				+ subject + " " + messageText + " ");
		}

	}

	public static void send(Message message) throws MessagingException
	{
		LOG.debug( "message: " + message);

		if (isConfigured())
		{
			LOG.debug( "isConfigured");

			Transport aTransport = getTransport();

			LOG.debug( "aTransport: " + aTransport);

			if ((message != null) && (aTransport != null))
			{
				try
				{
					LOG.debug( "connecting on transport");
					aTransport.connect();

					aTransport.sendMessage( message, message.getAllRecipients());
					LOG.debug( "sent");
				}
				finally
				{
					if (aTransport.isConnected())
					{
						try
						{
							aTransport.close();
						}
						catch (Exception e)
						{
							LOG.warn( null, e);
						}
					}
				}
			}
			else
			{
				LOG.warn( "no message or transport");
			}
		}
		else
		{
			throw new IllegalStateException( "PXMailSender is not configured");
		}
	}

	/**
	 * if the content is a List, it is assumed to contain MimeBodyParts and they
	 * will be embedded in a MimeMultipart of multi-part type specified by type
	 * param
	 */
	public static MimeMessage createMessage(
		String to,
		String from,
		String subject,
		Object content,
		String mimeType) throws MessagingException
	{
		MimeMessage createMessage = null;

		LOG.debug( "to: " + to + " from: " + from + " subject: " + subject
			+ " content: " + content + " mimeType: " + mimeType);

		Session aSession = getSession();

		LOG.debug( "aSession: " + aSession);

		if (aSession != null)
		{
			Address aFromAddress = new InternetAddress( from);

			LOG.debug( "aFromAddress: " + aFromAddress);

			createMessage = new MimeMessage( aSession);
			createMessage.setRecipients( Message.RecipientType.TO, to);
			createMessage.setFrom( aFromAddress);
			createMessage.setSubject( subject);

			if (content instanceof List)
			{
				ContentType aContentType = new ContentType( mimeType);

				LOG.debug( "aContentType: " + aContentType);

				LOG.debug( "getPrimaryType: " + aContentType.getPrimaryType());

				if (aContentType.getPrimaryType().equalsIgnoreCase( "multipart"))
				{
					try
					{
						MimeMultipart aMultipart = new MimeMultipart(
							aContentType.getSubType());

						LOG.debug( "aMultipart: " + aMultipart);

						Iterator aBodyPartIterator = ((List) content).iterator();

						while (aBodyPartIterator.hasNext())
						{
							MimeBodyPart aBodyPart = (MimeBodyPart) aBodyPartIterator.next();

							LOG.debug( "aBodyPart: " + aBodyPart);

							aMultipart.addBodyPart( aBodyPart);
						}

						createMessage.setContent( aMultipart);
					}
					catch (Exception anException)
					{
						LOG.warn( null, anException);
					}
				}
				else
				{
					LOG.warn( "mimeType must be "
						+ "'multipart' for 'List' type content");
				}
			}
			else
			{
				createMessage.setContent( content, mimeType);
			}
		}
		else
		{
			LOG.warn( "could not acquire Session");
		}
		return createMessage;
	}

	private static Transport getTransport() throws MessagingException
	{
		Transport getTransport = null;
		Session aSession = getSession();

		LOG.debug( "aSession: " + aSession);

		if (aSession != null)
		{
			getTransport = aSession.getTransport();
		}

		LOG.debug( "getTransport: " + getTransport);

		return getTransport;
	}

	private static Session getSession() throws AuthenticationFailedException
	{
		if (_session == null)
		{
			if (_configuration != null)
			{
				LOG.debug( "getting session for configuration: " + _configuration);

				Boolean anSmtpAuthenticate = PXPropertiesUtility.getBoolean(
					_configuration,
					MAIL_AUTH_KEY);
				if (anSmtpAuthenticate.booleanValue() == true)
				{
					String anSmtpUsername = _configuration.getProperty( MAIL_AUTH_USERNAME_KEY);
					String anSmtpPassword = _configuration.getProperty( MAIL_AUTH_PASSWORD_KEY);
					if ((anSmtpUsername != null) && (anSmtpPassword != null))
					{
						PXSimpleAuthenticator anAuthenticator = new PXSimpleAuthenticator(
							anSmtpUsername,
							anSmtpPassword);

						LOG.debug( "anAuthenticator: " + anAuthenticator);

						_session = Session.getInstance(
							_configuration,
							anAuthenticator);
					}
					else
					{
						String aMessage = "Missing username or password for smtp authentication";

						throw new AuthenticationFailedException( aMessage);
					}
				}
				else
				{
					_session = Session.getInstance( _configuration);
				}
			}
			else
			{
				LOG.warn( "no properties provided " + " for mail Session");
			}
		}

		if (_session != null)
		{
			if (LOG.isDebugEnabled())
			{
				_session.setDebug( true);
			}
			else
			{
				_session.setDebug( false);
			}
		}

		LOG.debug( "_session: " + _session);

		return _session;
	}
}