// $Id: PXApplicationVisit.java,v 1.1 2004/11/23 04:10:37 jpanico Exp $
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

package org.pixory.pxapplication;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.sf.hibernate.Session;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.callback.ICallback;

import org.pixory.pxfoundation.SZKeyValue;

import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXAlbumManager;
import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXSessionUtility;
import org.pixory.pxmodel.PXUserAccount;

public class PXApplicationVisit extends Object implements Serializable
{
	private static final Log LOG = LogFactory.getLog( PXApplicationVisit.class);

	private String _userAccountId;
	private String _lastPageRendered;
	private ICallback _callback;
	/**
	 * Set of album ids that appear on the home page for this visitor. This List
	 * gets calculated lazily only once per Session and is then static over the
	 * life of the Sesssion
	 */
	private Set _homeAlbumIds;

	private transient PXUserAccount _userAccount;
	/**
	 * hydrated from the _homeAlbumIds
	 */
	private transient List _homeAlbums;

	public PXApplicationVisit()
	{
		this( null, null);
	}

	/**
	 * this is the designated constructor
	 * 
	 * This visit may be replacing an already existing Visit, as more information
	 * about the type of visit becomes known. originalVisit_ gives this visit a
	 * chance to take whatever state it needs.
	 */
	public PXApplicationVisit(
		PXUserAccount userAccount_,
		PXApplicationVisit originalVisit_)
	{
		LOG.debug( "userAccount_: " + userAccount_ + " originalVisit_: "
			+ originalVisit_);

		this.setUserAccount( userAccount_);

		if (originalVisit_ != null)
		{
			this.setCallback( originalVisit_.getCallback());
		}
	}

	public PXUserAccount getUserAccount()
	{
		if (_userAccount == null)
		{
			if (_userAccountId != null)
			{
				_userAccount = PXUserAccount.fetchAccount( _userAccountId);
			}
		}
		return _userAccount;
	}

	public PXUserAccount.Type getUserAccountType()
	{
		PXUserAccount.Type getUserAccountType = null;
		PXUserAccount anAccount = this.getUserAccount();

		if (anAccount != null)
		{
			getUserAccountType = anAccount.getType();
		}
		return getUserAccountType;
	}

	public void setUserAccount(PXUserAccount account)
	{
		_userAccount = account;

		if (_userAccount != null)
		{
			_userAccountId = _userAccount.getId();
		}
	}

	/**
	 * if a callback was associated with this visit, guaranteed to be cleared on
	 * return of this call.
	 * 
	 * @return callback, if there was one, null otherwise
	 */
	public ICallback consumeCallback()
	{
		ICallback consumeCallback = _callback;

		_callback = null;

		return consumeCallback;
	}

	public ICallback getCallback()
	{
		return _callback;
	}

	public void setCallback(ICallback callback_)
	{
		_callback = callback_;
	}

	public PXPerson getUser()
	{
		PXPerson getUser = null;
		PXUserAccount anAccount = this.getUserAccount();

		if (anAccount != null)
		{
			getUser = anAccount.getPerson();
		}
		return getUser;
	}

	public String getUsername()
	{
		String getUsername = null;
		PXUserAccount anAccount = this.getUserAccount();

		if (anAccount != null)
		{
			getUsername = anAccount.getUsername();
		}
		return getUsername;
	}

	public String getUserEmailAddress()
	{
		String getUserEmailAddress = null;
		PXUserAccount anAccount = this.getUserAccount();

		if (anAccount != null)
		{
			PXPerson aPerson = anAccount.getPerson();
			if (aPerson != null)
			{
				getUserEmailAddress = aPerson.getPrimaryAddressString();
			}
		}
		return getUserEmailAddress;
	}

	public boolean getVisitorIsLoggedIn()
	{
		boolean getVisitorIsLoggedIn = false;

		if (_userAccountId != null)
		{
			getVisitorIsLoggedIn = true;
		}
		return getVisitorIsLoggedIn;
	}

	public String getLastPageRendered()
	{
		return _lastPageRendered;
	}

	public void setLastPageRendered(String lastPageRendered)
	{
		_lastPageRendered = lastPageRendered;
	}

	public List getHomeAlbums()
	{
		if (_homeAlbums == null)
		{
			if (_homeAlbumIds == null)
			{
				_homeAlbums = this.calculateHomeAlbums();

				if (_homeAlbums != null)
				{
					List someIds = (List) SZKeyValue.valueForKey( _homeAlbums, "id");
					if (someIds != null)
					{
						_homeAlbumIds = new HashSet( someIds);
					}
				}
			}
			else
			{
				try
				{
					Session aSession = PXObjectStore.getInstance().getThreadSession();

					_homeAlbums = PXSessionUtility.getObjectsForIds(
						aSession,
						PXAlbumFace.class,
						_homeAlbumIds);
				}
				catch (Exception e)
				{
					LOG.warn( null, e);
				}
			}
		}
		return _homeAlbums;
	}

	private List calculateHomeAlbums()
	{
		List calculateHomeAlbums = null;
		PXPerson aUser = this.getUser();

		if (aUser != null)
		{
			if (aUser.isAdmin())
			{
				calculateHomeAlbums = PXAlbumManager.getInstance().getAllAlbums();
			}
			else
			{
				Set someHomeAlbums = aUser.getVisibleAlbums();
				if (someHomeAlbums != null)
				{
					calculateHomeAlbums = new ArrayList( someHomeAlbums);
				}
			}
		}
		else
		{
			calculateHomeAlbums = PXAlbumManager.getInstance().getPublicAlbums();
		}
		return calculateHomeAlbums;
	}

	/**
	 * we need a fresh object graph per-request because of our Hibernate
	 * Session-per-Thread paradigm
	 */
	protected void cleanupAfterRequest(IRequestCycle cycle)
	{
		_userAccount = null;
	}

	/**
	 * called by PXApplicationEngine.valueUnbound
	 */
	public void cleanupVisit(PXApplicationEngine engine)
	{
		LOG.debug( "done cleanup");
	}

}