// $Id: InvitationContent.java,v 1.1 2004/11/23 04:10:17 jpanico Exp $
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

package org.pixory.pxapplication.pages.viewer;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IEngine;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXInvalidTemplateException;
import org.pixory.pxfoundation.PXResourceLocation;
import org.pixory.pxfoundation.PXResourceLocator;
import org.pixory.pxfoundation.PXStreamUtility;
import org.pixory.pxfoundation.PXTemplate;

import org.pixory.pxtapestry.PXImageService;
import org.pixory.pxtapestry.PXRequestCycleUtility;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConfiguration;
import org.pixory.pxapplication.PXApplicationConstants;
import org.pixory.pxapplication.components.PXAlbumPageService;

/**
 * This class generates the text or html content for email based album
 * invitations. It's not formally a Tapestry page, but I think of it as a pseudo page.
 * It is part of the Viewer UI
 */
public class InvitationContent extends Object
{
	private static final String SENDER_NAME_TEMPLATE_KEY = "sender.name";
	private static final String ALBUM_NAME_TEMPLATE_KEY = "album.name";
	private static final String ALBUM_URL_TEMPLATE_KEY = "album.url";
	private static final String COVER_IMAGE_URL_TEMPLATE_KEY = "cover.image.url";
	private static final String USER_MESSAGE_TEMPLATE_KEY = "user.message";
	private static final String DISPLAY_CREDENTIALS_TEMPLATE_KEY = "display.credentials";
	private static final String RECIPIENT_USERNAME_TEMPLATE_KEY = "recipient.username";
	private static final String RECIPIENT_PASSWORD_TEMPLATE_KEY = "recipient.password";
	
	private static final String TEXT_TEMPLATE_SUFFIX = ".txt";
	private static final String HTML_TEMPLATE_SUFFIX = ".html";
	private static final String TEMPLATE_ENCODING = "UTF-8";
	
	private static Map _templateCache = new HashMap();
	
	private static final Log LOG = LogFactory.getLog( InvitationContent.class);

	private PXAlbumContent _album;
	private Locale _locale;
	private PXPerson _sender;
	private String _userMessage;
	private IRequestCycle _cycle;
	
	private String _albumUrl;
	private String _coverImageUrl;
	
	public InvitationContent(
		PXAlbumContent album_,
		Locale locale_,
		IRequestCycle cycle_)
	{
		Validate.notNull(album_);
		Validate.notNull(locale_);
		Validate.notNull(locale_);
		
		_album = album_;
		_locale = locale_;
		_cycle = cycle_;
	}

	public PXPerson getSender()
	{
		return _sender;
	}

	public void setSender(PXPerson sender_)
	{
		_sender = sender_;
	}

	public String getUserMessage()
	{
		return _userMessage;
	}

	public void setUserMessage(String userMessage_)
	{
		_userMessage = userMessage_;
	}

	public String generateTextContent(PXPerson recipient_)
	{
		return this.generateContent(recipient_, TEXT_TEMPLATE_SUFFIX);
	}

	public String generateHtmlContent(PXPerson recipient_)
	{
		return this.generateContent(recipient_, HTML_TEMPLATE_SUFFIX);
	}
	
	private String generateContent(PXPerson recipient_, String templateSuffix_)
	{
		String generateContent = null;
		
		if( templateSuffix_ != null)
		{
			String template = getTemplate(_locale, templateSuffix_);
			Map substitutionMap = this.createTemplateSubstitutionMap(recipient_);
			
			LOG.debug("template: " + template);
			LOG.debug("substitutionMap: " + substitutionMap);
			
			if( (template != null) && (substitutionMap != null))
			{
				try
				{
					generateContent = PXTemplate.substituteInTemplate(template, substitutionMap);
				}
				catch (PXInvalidTemplateException e)
				{
					LOG.warn( null, e);
				}
			}
			
			LOG.debug("generateContent: " + generateContent);
		}
		return generateContent;
	}
	
	private Map createTemplateSubstitutionMap(PXPerson recipient_)
	{
		Map createMap = new HashMap();

		if (_sender != null)
		{
			createMap.put( SENDER_NAME_TEMPLATE_KEY, _sender.getName());
		}

		createMap.put( ALBUM_NAME_TEMPLATE_KEY, _album.getDisplayName());
		createMap.put( ALBUM_URL_TEMPLATE_KEY, this.getAlbumUrl());
		createMap.put( COVER_IMAGE_URL_TEMPLATE_KEY, this.getCoverImageUrl());
		createMap.put( USER_MESSAGE_TEMPLATE_KEY, this.getUserMessage());

		Boolean displayCredentials = this.getDisplayCredentials( recipient_);

		createMap.put( DISPLAY_CREDENTIALS_TEMPLATE_KEY, displayCredentials);

		if (displayCredentials.booleanValue())
		{
			PXUserAccount recipientAccount = recipient_.getUserAccount();

			LOG.debug("recipientAccount: " +  recipientAccount);
			
			if (recipientAccount != null)
			{
				createMap.put(
					RECIPIENT_USERNAME_TEMPLATE_KEY,
					recipientAccount.getUsername());
				createMap.put(
					RECIPIENT_PASSWORD_TEMPLATE_KEY,
					recipientAccount.getClearPassword());
			}
		}

		return createMap;
	}
	
	private String getAlbumUrl()
	{
		if (_albumUrl == null)
		{
			if ((_album != null) && (_cycle != null))
			{
				_albumUrl = PXAlbumPageService.constructUrl(
					_cycle,
					null,
					AlbumIndex.PAGE_NAME,
					null,
					_album.getId(),
					null,
					true);
			}
		}
		return _albumUrl;
	}
	
	private String getCoverImageUrl()
	{
		if ((_coverImageUrl == null) && (_cycle != null))
		{
			PXImage coverImage = this.getCoverImage();

			if (coverImage != null)
			{
				try
				{
					IEngine engine = _cycle.getEngine();
					PXImageService imageService = (PXImageService) engine.getService( PXImageService.SERVICE_NAME);
					URI wanBaseUri = this.getWanBaseUri();

					_coverImageUrl = imageService.buildURL(
						_cycle,
						coverImage,
						wanBaseUri);
				}
				catch (Exception e)
				{
					LOG.warn( null, e);
				}
			}
		}
		return _coverImageUrl;
	}
	
	private Boolean getDisplayCredentials(PXPerson recipient_)
	{
		Boolean getDisplay = Boolean.FALSE;
		
		if( (recipient_ != null) && (_album != null) )
		{
			if( _album.getShareMethod().equals(PXAlbumContent.LIST_SHARE_METHOD) )
			{
				if( recipient_.getUserAccount() != null)
				{
					getDisplay = Boolean.TRUE;
				}
			}
		}
		return getDisplay;
	}
	
	private static synchronized String getTemplate(Locale locale_, String templateSuffix_)
	{
		Object getTemplate = null;
		
		LOG.debug("locale_: " + locale_ + " templateSuffix_: " + templateSuffix_);
		
		if( (locale_ != null) && (templateSuffix_ != null))
		{
			String cacheKey = locale_.toString() + templateSuffix_;
			
			getTemplate = _templateCache.get(cacheKey);
			LOG.debug("from cache: " + getTemplate);
			
			if( getTemplate == null)
			{
				getTemplate = loadTemplate( locale_, templateSuffix_);
				if( getTemplate == null)
				{
					getTemplate = ObjectUtils.NULL;
				}
				_templateCache.put( cacheKey, getTemplate);
			}
			
			if( getTemplate == ObjectUtils.NULL)
			{
				getTemplate = null;
			}
		}
		LOG.debug("getTemplate: " + getTemplate);
		
		return (String)getTemplate;
	}
	
	private static String loadTemplate(Locale locale_, String templateSuffix_)
	{
		String loadTemplate = null;
		String baseName = InvitationContent.class.getName();

		baseName = baseName.replace( '.', '/');

		String templateName = baseName + templateSuffix_;
		LOG.debug( "templateName: " + templateName);
		ClassLoader classLoader = InvitationContent.class.getClassLoader();
		PXResourceLocation templateLocation = PXResourceLocator.locateFirst(
			templateName,
			locale_,
			classLoader);
		LOG.debug( "templateLocation: " + templateLocation);

		if (templateLocation != null)
		{
			URL templateUrl = templateLocation.getUrl();

			try
			{
				InputStream templateStream = templateUrl.openStream();

				loadTemplate = PXStreamUtility.readFullyAsString(
					templateStream,
					TEMPLATE_ENCODING);
			}
			catch (Exception e)
			{
				LOG.warn(null,e);
			}
		}

		return loadTemplate;
	}
	
	public URI getWanBaseUri()
	{
		URI getWanBaseUri = null;

		if (_cycle != null)
		{
			PXApplicationConfiguration applicationConfiguration = PXApplication.getApplication().getConfiguration();
			String host = applicationConfiguration.getWanHostname();

			if (host == null)
			{
				host = PXRequestCycleUtility.getServerHost( _cycle);
			}

			Integer portValue = applicationConfiguration.getWanPort();
			int port = -1;

			if (portValue != null)
			{
				port = portValue.intValue();
			}

			if (port == -1)
			{
				port = PXRequestCycleUtility.getServerPort( _cycle);
			}

			String scheme = PXRequestCycleUtility.getScheme( _cycle);

			try
			{
				getWanBaseUri = new URI( scheme, null, host, port, null, null, null);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return getWanBaseUri;
	}

	public int getPageImageSize()
	{
		return PXApplicationConstants.ALBUM_INVITATION_IMAGE_SIZE;
	}

	public PXImage getCoverImage()
	{
		PXImage getCoverImage = null;

		if (_album != null)
		{
			try
			{
				getCoverImage = _album.getCoverThumbnail( this.getPageImageSize());
			}
			catch (Exception e)
			{
				LOG.warn(null, e);
			}
		}
		return getCoverImage;
	}

}