// $Id: PXApplicationFtpUser.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004 Joe Panico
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

package org.pixory.pxapplication.net;

import java.io.File;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.mortbay.jetty.servlet.ServletHandler;
import org.mortbay.jetty.servlet.SessionManager;

import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXObjectUtility;

import org.pixory.pxftp.PXFtpUser;
import org.pixory.pxftp.PXVirtualDirectory;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationEngine;
import org.pixory.pxapplication.PXComposerVisit;

/**
 * password is the sessionId
 */
public class PXApplicationFtpUser extends Object implements PXFtpUser
{
	private static final Log LOG = LogFactory.getLog( PXApplicationFtpUser.class);

	private String _userName;
	private String _sessionId;
	private boolean _isLoggedIn;
	private PXVirtualDirectory _directory;

	PXApplicationFtpUser(String userName, String sessionId)
	{
		if ((userName != null) && (sessionId != null))
		{
			_userName = userName;
			_sessionId = sessionId;
		}
		else
		{
			String aMessage = "PXApplicationFtpUser does not accept null args";

			throw new IllegalArgumentException( aMessage);
		}
	}

	public boolean authenticate(String passwd)
	{
		boolean authenticate = false;

		LOG.info( "_sessionId: " + _sessionId + " passwd: " + passwd);

		if ((passwd != null) && (passwd.equals( _sessionId)))
		{
			authenticate = true;
			_isLoggedIn = true;
		}
		return authenticate;
	}

	public PXVirtualDirectory getDirectory()
	{
		PXComposerVisit aVisit = this.getVisit();
		File anImageRoot = PXApplication.getApplication().getConfiguration().getImageRoot().getFile();

		File aCurrentPath = aVisit.getCurrentPathUnderAlbums().getFile();
		String aPathDiff = PXFileUtility.getPathDifference(
			anImageRoot,
			aCurrentPath);
		if (_directory == null)
		{
			_directory = new PXApplicationVirtualDirectory();
			_directory.setRootDirectory( anImageRoot);
			_directory.setWritePermission( true);
		}

		LOG.debug( "aPathDiff: " + aPathDiff);
		if ((aPathDiff != null) && (aPathDiff.length() > 0))
		{
			_directory.changeDirectory( aPathDiff);
		}

		return _directory;
	}

	public String getUserName()
	{
		return _userName;
	}

	public boolean isLoggedIn()
	{
		return _isLoggedIn;
	}

	/**
	 * HEINOUS HAX!! This code is Jetty specific
	 */
	private PXComposerVisit getVisit()
	{
		PXComposerVisit getVisit = null;

		try
		{
			PXApplication theApplication = PXApplication.getApplication();
			ServletContext aServletContext = theApplication.getServletContext();
			ServletHandler aServletHandler = (ServletHandler) PXObjectUtility.invokeTargetMethod(
				"getServletHandler",
				null,
				aServletContext);
			SessionManager aSessionManager = aServletHandler.getSessionManager();
			HttpSession aSession = aSessionManager.getHttpSession( _sessionId);
			String anEngineAttributeName = (String) PXObjectUtility.getFieldValue(
				theApplication,
				"_attributeName");
			PXApplicationEngine theEngine = (PXApplicationEngine) aSession.getAttribute( anEngineAttributeName);

			LOG.debug( "aSession: " + aSession);
			LOG.debug( "anEngineAttributeName: " + anEngineAttributeName);

			getVisit = (PXComposerVisit) theEngine.getVisit();
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}

		return getVisit;
	}
}