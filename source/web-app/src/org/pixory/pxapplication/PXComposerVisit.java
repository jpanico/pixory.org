// $Id: PXComposerVisit.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxapplication;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXStringUtility;
import org.pixory.pxfoundation.SZNotification;

import org.pixory.pxmodel.PXConfigurationAttribute;
import org.pixory.pxmodel.PXFileFilters;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.pages.composer.AdvancedConfiguration;
import org.pixory.pxapplication.pages.composer.BasicConfiguration;

public class PXComposerVisit extends PXApplicationVisit implements
	SZNotification.Observer
{
	private static final Log LOG = LogFactory.getLog( PXComposerVisit.class);

	private static final String IGNORE_DIRS_SEPARATOR = ",";

	/**
	 * Map of currently logged in, active sessions/users, where key is
	 * (String)userName and value is (String)sessionId. This Map is
	 * *synchronized*
	 */
	private static Map _authenticatedSessionMap;

	private PXNavigator _navigator;
	private int _lightboxSelectionIndex;

	private String[] _ignoreDirectoryNames;

	public PXComposerVisit()
	{
		this( null, null);
	}

	public PXComposerVisit(
		PXUserAccount userAccount,
		PXApplicationVisit originalVisit_)
	{
		super( userAccount, originalVisit_);

		LOG.info( "creating visit");

		SZNotification.Center.defaultCenter().addObserver(
			this,
			BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME,
			null);

		SZNotification.Center.defaultCenter().addObserver(
			this,
			AdvancedConfiguration.DID_CHANGE_NOTIFICATION_NAME,
			null);

		this.configurationChanged();
	}

	public static String getAuthenticatedSessionId(String username)
	{
		String getAuthenticatedSessionId = null;

		if (username != null)
		{
			Map aSessionMap = getAuthenticatedSessionMap();

			getAuthenticatedSessionId = (String) aSessionMap.get( username);
		}
		return getAuthenticatedSessionId;
	}

	public static void setAuthenticatedSessionId(
		String username,
		String sessionId)
	{
		if ((username != null) && (sessionId != null))
		{
			Map aSessionMap = getAuthenticatedSessionMap();

			aSessionMap.put( username, sessionId);
			LOG.info( "set username: " + username + " sessionId: " + sessionId);
		}
		else
		{
			String aMessage = "setAuthenticatedUsername() does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public static void removeAuthenticatedSessionId(String username)
	{
		if (username != null)
		{
			Map aSessionMap = getAuthenticatedSessionMap();

			aSessionMap.remove( username);
		}
	}

	private static Map getAuthenticatedSessionMap()
	{
		if (_authenticatedSessionMap == null)
		{
			_authenticatedSessionMap = Collections.synchronizedMap( new HashMap());
		}
		return _authenticatedSessionMap;
	}

	public int getLightboxSelectionIndex()
	{
		return _lightboxSelectionIndex;
	}

	public void setLightboxSelectionIndex(int lightboxSelectionIndex)
	{
		_lightboxSelectionIndex = lightboxSelectionIndex;
	}

	private String[] getIgnoreDirectoryNames()
	{
		if (_ignoreDirectoryNames == null)
		{
			PXUserAccount anAccount = this.getUserAccount();

			LOG.debug( "getting ignore dir names for account: " + anAccount);

			if (anAccount != null)
			{
				String anIgnoreString = (String) anAccount.getConfiguration( PXConfigurationAttribute.IGNORE_DIRECTORIES);

				LOG.debug( "anIgnoreString: " + anIgnoreString);

				if (anIgnoreString != null)
				{
					_ignoreDirectoryNames = PXStringUtility.tokens(
						anIgnoreString,
						IGNORE_DIRS_SEPARATOR);

					if (_ignoreDirectoryNames != null)
					{
						for (int i = 0; i < _ignoreDirectoryNames.length; i++)
						{
							_ignoreDirectoryNames[i] = _ignoreDirectoryNames[i].trim();
						}
					}
				}
			}
			if (_ignoreDirectoryNames == null)
			{
				_ignoreDirectoryNames = new String[0];
			}

		}
		if (_ignoreDirectoryNames.length > 0)
		{
			return _ignoreDirectoryNames;
		}
		else
		{
			return null;
		}
	}

	public PXNavigator getNavigator()
	{
		if (_navigator == null)
		{
			_navigator = new PXNavigator();
		}
		return _navigator;
	}

	/**
	 * a convenience method that extracts the targetPath from the Navigator and
	 * tries to interpret it as an album file path
	 */
	public PXFilePath getCurrentPathUnderAlbums()
	{
		PXFilePath getCurrent = null;
		PXNavigator aNavigator = this.getNavigator();
		List someTargetPathElements = aNavigator.getCurrentTargetPathElements();

		if (someTargetPathElements != null)
		{
			getCurrent = PXNavigator.getFilePathForTargetPath( someTargetPathElements);
		}
		return getCurrent;
	}

	/**
	 * extend the super implementation
	 */
	public void cleanupVisit(PXApplicationEngine engine)
	{
		LOG.debug( "cleaning up...");

		SZNotification.Center.defaultCenter().removeObserver(
			this,
			BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME,
			null);

		SZNotification.Center.defaultCenter().removeObserver(
			this,
			AdvancedConfiguration.DID_CHANGE_NOTIFICATION_NAME,
			null);

		super.cleanupVisit( engine);
	}

	/**
	 * @see org.pixory.pxfoundation.SZNotification.Observer#notify(SZNotification)
	 */
	public void notify(SZNotification aNotification)
	{
		String aName = aNotification.name();

		if (aName.equals( BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME)
			|| aName.equals( AdvancedConfiguration.DID_CHANGE_NOTIFICATION_NAME))
		{
			this.configurationChanged();
		}
	}

	/*
	 * handle any configuration changes that could affect Visit level cached or
	 * configured values.
	 */
	private void configurationChanged()
	{
		// these configuration values are cached here and have to
		// be decached since they may have changed.

		_ignoreDirectoryNames = null;

		String[] anIgnoreDirNames = this.getIgnoreDirectoryNames();

		LOG.debug( "anIgnoreDirNames: " + anIgnoreDirNames);

		PXFileFilters.setIgnoreDirNames( anIgnoreDirNames);

	}

}