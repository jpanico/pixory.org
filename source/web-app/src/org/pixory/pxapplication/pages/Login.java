// $Id: Login.java,v 1.7 2004/11/17 21:52:23 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.callback.ICallback;
import org.apache.tapestry.valid.ValidationDelegate;

import org.pixory.pxfoundation.PXFilePath;

import org.pixory.pxtapestry.PXRequestCycleUtility;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationEngine;
import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

/**
 * N.B. try to avoid instantiating Visit object until after successful login
 */
public class Login extends ApplicationPage implements ApplicationFormPage
{
	private static final Log LOG = LogFactory.getLog( Login.class);

	private static final String SEND_CREDENTIALS_PAGE_NAME = "SendCredentials";
	private static final String VIEWER_START_PAGE = "Home";

	private ApplicationFormPage _formPageMixin = new ApplicationFormPageMixin(
		this);

	private String _username;
	private String _password;

	public ValidationDelegate getValidationDelegate()
	{
		return _formPageMixin.getValidationDelegate();
	}

	public String validateFormValues(IRequestCycle cycle)
	{
		String validateFormValues = _formPageMixin.validateFormValues( cycle);

		if (validateFormValues == null)
		{
			PXApplicationEngine anEngine = (PXApplicationEngine) cycle.getEngine();
			validateFormValues = anEngine.login( _username, _password, cycle);

			if (validateFormValues != null)
			{
				validateFormValues = this.getMessage( validateFormValues);
			}
		}

		return validateFormValues;
	}

	public String getUsername()
	{
		return _username;
	}

	public void setUsername(String username)
	{
		_username = username;
	}

	public String getPassword()
	{
		return _password;
	}

	public void setPassword(String password)
	{
		_password = password;
	}

	public void submitForm(IRequestCycle cycle_)
	{
		String validationFailure = this.validateFormValues( cycle_);

		if (validationFailure == null)
		{
			PXApplicationVisit visit = (PXApplicationVisit) cycle_.getEngine().getVisit();
			ICallback callback = visit.consumeCallback();

			LOG.debug( "callback: " + callback);

			if (callback != null)
			{
				callback.performCallback( cycle_);
			}
			else if (visit instanceof PXComposerVisit)
			{
				PXComposerVisit composerVisit = (PXComposerVisit) visit;
				String navigationStartPath = PXNavigationTree.PHOTOS_ROOT_NODE_NAME
					+ PXNavigationNode.PATH_SEPARATOR
					+ PXNavigationTree.BYALBUM_NODE_NAME;
				PXFilePath imageRootPath = PXApplication.getApplication().getConfiguration().getImageRoot();
				String targePath = PXNavigator.getTargetPathForFilePath( imageRootPath);
				PXNavigator navigator = composerVisit.getNavigator();

				navigator.selectNodeAtPath( navigationStartPath, targePath, cycle_);
			}
			else
			{
				ApplicationPage page = (ApplicationPage) cycle_.getPage( VIEWER_START_PAGE);

				cycle_.activate( page);
			}
		}
		else
		{
			this.addErrorMessage( validationFailure);
		}
	}

	public String getSendCredentialsUrl()
	{
		IRequestCycle aRequestCycle = this.getPage().getRequestCycle();
		return PXRequestCycleUtility.getPageUrl(
			aRequestCycle,
			SEND_CREDENTIALS_PAGE_NAME);
	}

	public void detach()
	{
		_username = null;
		_password = null;

		_formPageMixin.detach();
		super.detach();
	}
}