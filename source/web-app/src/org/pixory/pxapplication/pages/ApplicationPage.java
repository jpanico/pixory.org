// $Id: ApplicationPage.java,v 1.7 2004/11/18 02:58:31 jpanico Exp $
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

package org.pixory.pxapplication.pages;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.IResourceResolver;
import org.apache.tapestry.PageRedirectException;
import org.apache.tapestry.asset.PrivateAsset;
import org.apache.tapestry.request.RequestContext;
import org.apache.tapestry.resource.ClasspathResourceLocation;

import org.pixory.pxtapestry.PXBasePage;
import org.pixory.pxtapestry.PXRequestContextUtility;
import org.pixory.pxtapestry.PXShowMessage;

import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConfiguration;
import org.pixory.pxapplication.PXApplicationEngine;
import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

/**
 * The base class for all pages in the application
 */
public abstract class ApplicationPage extends PXBasePage
{
	private static final Log LOG = LogFactory.getLog( ApplicationPage.class);

	private static final String STYLE_SHEET_PATH = "/org/pixory/pxapplication/PXApplication.css";

	private static IAsset _stylesheet;
	/**
	 * to feed the PXShowMessage Component
	 */
	private StringBuffer _displayMessage;
	private PXShowMessage.MessageType _displayMessageType;

	static
	{
		try
		{
			IResourceResolver aResolver = PXApplication.getInstance().getResourceResolver();

			ClasspathResourceLocation aResourceLocation = new ClasspathResourceLocation(
				aResolver,
				STYLE_SHEET_PATH);

			_stylesheet = new PrivateAsset( aResourceLocation, null);
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	public IAsset getStylesheet()
	{
		return _stylesheet;
	}

	/**
	 * The Visit requesting access to this page must have a UserAccount Type
	 * listed in the return accessTypes, otherwise access is denied. A null or
	 * empty array return indicates that any request succeeds, even if the
	 * Visitor is not logged in
	 */
	public PXUserAccount.Type[] getAccessTypes()
	{
		return null;
	}

	/**
	 * check that the application is configured, if not, send to BasicConfig
	 * check that the visitor has the requisite AccessType for the requested page
	 */
	public void validate(IRequestCycle cycle)
	{
		super.validate( cycle);

		// no application page is accessible if app isn't configured
		if (!PXApplicationConfiguration.getInstance().isConfigured())
		{
			PXApplicationEngine anEngine = (PXApplicationEngine) cycle.getEngine();

			// dummy login just to get us through the setup process
			anEngine.login( null, null, cycle);

			PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();
			PXNavigator aNavigator = aVisit.getNavigator();

			aNavigator.redirectToNodeAtPath(
				PXNavigationTree.CONFIG_ROOT_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.BASIC_NODE_NAME,
				PXNavigationTree.BASIC_PATH_ROOT_LABEL_KEY,
				"The application is not configured",
				cycle);

		}

		PXUserAccount.Type[] someRequiredTypes = this.getAccessTypes();

		// if there are no required types, then access is automatic
		if ((someRequiredTypes != null) && (someRequiredTypes.length > 0))
		{
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

			PXUserAccount.Type aVisitorType = null;

			if (aVisit != null)
			{
				aVisitorType = aVisit.getUserAccountType();
			}

			if (aVisitorType != null)
			{
				if (!ArrayUtils.contains( someRequiredTypes, aVisitorType))
				{
					String aRedirectPageName = "Message";
					Message aRedirectPage = (Message) cycle.getPage( aRedirectPageName);

					aRedirectPage.setMessageSelector( Message.PAGE_ACCESS_DENIED_MESSAGE);

					throw new PageRedirectException(
						null,
						this,
						null,
						aRedirectPageName);
				}
			}
			// the user is not logged in, so try to send to login page,
			// unless login is disabled, in which case they pass
			else
			{
				RequestContext aRequestContext = cycle.getRequestContext();

				if (PXApplicationConfiguration.getInstance().isLoginDisabled()
					&& (PXRequestContextUtility.isRequestFromLan( aRequestContext)))
				{
					PXApplicationEngine anEngine = (PXApplicationEngine) cycle.getEngine();

					// should trigger an automagic Composer login
					anEngine.login( null, null, cycle);
					// this page may have already cached an initial Visit object
					// which needs to be decached after our login has established
					// the real login
					this.clearVisit();
				}
				else
				{
					Login loginPage = (Login) cycle.getPage( "Login");

					throw new PageRedirectException( loginPage);
				}
			}
		}
	}

	/**
	 * a few subclasses might need to "knock-out" (bypass) the validate()
	 * implementation in this class
	 */
	protected void superValidate(IRequestCycle cycle)
	{
		super.validate( cycle);
	}

	public String getDisplayMessage()
	{
		String getDisplayMessage = null;

		if (_displayMessage != null)
		{
			getDisplayMessage = _displayMessage.toString();
		}
		return getDisplayMessage;
	}

	public void setDisplayMessage(String displayMessage)
	{
		_displayMessage = new StringBuffer( displayMessage);
	}

	public void mergeDisplayMessage(String displayMessage)
	{
		if (displayMessage != null)
		{
			if (_displayMessage == null)
			{
				_displayMessage = new StringBuffer();
			}
			_displayMessage.append( displayMessage + "\n");
		}
	}

	public PXShowMessage.MessageType getDisplayMessageType()
	{
		return _displayMessageType;
	}

	public void mergeDisplayMessageType(
		PXShowMessage.MessageType displayMessageType)
	{
		if (displayMessageType != null)
		{
			if (displayMessageType.compareTo( _displayMessageType) > 0)
			{
				_displayMessageType = displayMessageType;
			}
		}
	}

	/**
	 * this trumps any existing values
	 */
	public void setDisplayMessageType(
		PXShowMessage.MessageType displayMessageType)
	{
		_displayMessageType = displayMessageType;
	}

	public void addErrorMessage(String message)
	{
		this.mergeDisplayMessage( message);
		this.mergeDisplayMessageType( PXShowMessage.ERROR);
	}

	public void addWarnMessage(String message)
	{
		this.mergeDisplayMessage( message);
		this.mergeDisplayMessageType( PXShowMessage.WARN);
	}

	public void addSuccessMessage(String message)
	{
		this.mergeDisplayMessage( message);
		this.mergeDisplayMessageType( PXShowMessage.SUCCESS);
	}

	public void detach()
	{
		_displayMessage = null;
		_displayMessageType = null;

		super.detach();
	}
}