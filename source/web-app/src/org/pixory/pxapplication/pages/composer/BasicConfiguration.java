// $Id: BasicConfiguration.java,v 1.6 2004/11/17 21:52:23 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.util.Iterator;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IBinding;
import org.apache.tapestry.IComponent;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.PageRedirectException;
import org.apache.tapestry.valid.IValidator;
import org.apache.tapestry.valid.ValidField;

import org.pixory.pxfoundation.SZNotification;

import org.pixory.pxtapestry.PXRequestContextUtility;

import org.pixory.pxmodel.PXConfigurationAttribute;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplication;
import org.pixory.pxapplication.PXApplicationConfiguration;
import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.pages.Message;

public class BasicConfiguration extends ApplicationComposerFormPage
{
	private static final Log LOG = LogFactory.getLog( BasicConfiguration.class);

	public static final String DID_CHANGE_NOTIFICATION_NAME = "configuration.basic.did.change";

	private static final String DUMMY_PASSWORD = "______";

	private static final String SAVE_SUCCESS_MESSAGE_KEY = "save-success-message";
	private static final String SMTP_AUTHENTICATION_REQUIRES_MESSAGE_KEY = "smtp-authentication-requires-message";

	private String _imageRoot;
	private String _userName;
	private String _password;
	private String _personName;
	private String _emailAddress;
	private String _smtpHost;
	private Boolean _smtpAuthenticate;
	private String _smtpUsername;
	private String _smtpPassword;
	private PXUserAccount _adminAccount;
	private PXApplicationConfiguration _applicationConfiguration;

	private static boolean fieldIsValid(ValidField field)
	{
		boolean fieldIsValid = false;

		if (field != null)
		{
			Object aValue = field.getValue();
			IBinding aValidatorBinding = field.getBinding( "validator");
			IValidator aValidator = (IValidator) aValidatorBinding.getObject();

			try
			{
				if (aValue != null)
				{
					aValue = aValue.toString();
				}

				aValidator.toObject( field, (String) aValue);
				fieldIsValid = true;
			}
			catch (Exception anException)
			{
				LOG.debug( anException.getMessage());
			}
		}
		return fieldIsValid;
	}

	/**
	 * this is a back-door way of getting at the validation state of the form
	 * values, without needing an actual form submission. Presentation decisions
	 * can be made on the basis of the validation state. N.B. this is *not*
	 * invoked in the flow of standard form processing-- that is handled through
	 * the standard ValidationDelegator mechanism
	 */
	public boolean formIsValid()
	{
		boolean formIsValid = true;
		Map aComponentMap = this.getComponents();

		if ((aComponentMap != null) && (aComponentMap.size() > 0))
		{
			Iterator aComponentIterator = aComponentMap.values().iterator();

			while (aComponentIterator.hasNext())
			{
				IComponent aComponent = (IComponent) aComponentIterator.next();

				if (aComponent instanceof ValidField)
				{
					if (!fieldIsValid( (ValidField) aComponent))
					{
						formIsValid = false;
						break;
					}
				}
			}
		}
		return formIsValid;
	}

	public boolean getMenusDisabled()
	{
		return !this.formIsValid();
	}

	public String validateFormValues(IRequestCycle cycle)
	{
		String validateFormValues = super.validateFormValues( cycle);

		if (validateFormValues == null)
		{
			if ((_smtpAuthenticate != null)
				&& (_smtpAuthenticate.booleanValue() == true))
			{
				if ((_smtpUsername == null) || (_smtpUsername.trim().length() == 0)
					|| (_smtpPassword == null)
					|| (_smtpPassword.trim().length() == 0))
				{
					validateFormValues = this.getMessage( SMTP_AUTHENTICATION_REQUIRES_MESSAGE_KEY);
				}
			}
		}

		return validateFormValues;
	}

	public PXUserAccount getAdminAccount()
	{
		if (_adminAccount == null)
		{
			_adminAccount = PXUserAccount.getAdminAccount();
		}
		return _adminAccount;
	}

	public PXApplicationConfiguration getApplicationConfiguration()
	{
		if (_applicationConfiguration == null)
		{
			_applicationConfiguration = PXApplication.getApplication().getConfiguration();
		}
		return _applicationConfiguration;
	}

	public String getImageRoot()
	{
		if (_imageRoot == null)
		{
			_imageRoot = (String) this.getAdminAccount().getConfiguration(
				PXConfigurationAttribute.IMAGE_ROOT);
		}
		return _imageRoot;
	}

	public void setImageRoot(String imageRoot)
	{
		_imageRoot = imageRoot;
	}

	public String getUsername()
	{
		if (_userName == null)
		{
			_userName = this.getAdminAccount().getUsername();
		}
		return _userName;
	}

	public void setUsername(String username)
	{
		_userName = username;
	}

	public String getPassword()
	{
		if (_password == null)
		{
			String aPassword = this.getAdminAccount().getPassword();
			if (aPassword != null)
			{
				_password = DUMMY_PASSWORD;
			}
		}
		return _password;
	}

	public void setPassword(String password)
	{
		_password = password;
	}

	public String getEmailAddress()
	{
		if (_emailAddress == null)
		{
			PXUserAccount anAdminAccount = this.getAdminAccount();

			if (anAdminAccount != null)
			{
				_emailAddress = anAdminAccount.getPerson().getPrimaryAddressString();
			}
		}
		return _emailAddress;
	}

	public void setEmailAddress(String emailAddress)
	{
		_emailAddress = emailAddress;
	}

	public String getPersonName()
	{
		if (_personName == null)
		{
			PXUserAccount anAdminAccount = this.getAdminAccount();

			if (anAdminAccount != null)
			{
				_personName = anAdminAccount.getPerson().getName();
			}
		}
		return _personName;
	}

	public void setPersonName(String personName)
	{
		_personName = personName;
	}

	public String getSmtpHost()
	{
		if (_smtpHost == null)
		{
			_smtpHost = this.getApplicationConfiguration().getSmtpHost();
		}
		return _smtpHost;
	}

	public void setSmtpHost(String smtpHost)
	{
		_smtpHost = smtpHost;
	}

	public Boolean getSmtpAuthenticate()
	{
		if (_smtpAuthenticate == null)
		{
			_smtpAuthenticate = this.getApplicationConfiguration().getSmtpAuth();
		}
		return _smtpAuthenticate;
	}

	public void setSmtpAuthenticate(Boolean smtpAuthenticate)
	{
		_smtpAuthenticate = smtpAuthenticate;
	}

	public String getSmtpUsername()
	{
		if (_smtpUsername == null)
		{
			_smtpUsername = this.getApplicationConfiguration().getSmtpAuthUsername();
		}
		return _smtpUsername;
	}

	public void setSmtpUsername(String smtpUsername)
	{
		_smtpUsername = smtpUsername;
	}

	public String getSmtpPassword()
	{
		if (_smtpPassword == null)
		{
			_smtpPassword = this.getApplicationConfiguration().getSmtpAuthPassword();
		}
		return _smtpPassword;
	}

	public void setSmtpPassword(String smtpPassword)
	{
		_smtpPassword = smtpPassword;
	}

	public void submitForm(IRequestCycle cycle)
	{
		String aValidationFailure = this.validateFormValues( cycle);

		if (aValidationFailure == null)
		{
			PXUserAccount anAccount = this.getAdminAccount();

			anAccount.setConfiguration(
				PXConfigurationAttribute.IMAGE_ROOT,
				this.getImageRoot());
			anAccount.setUsername( this.getUsername());

			String aPassword = this.getPassword();
			if ((aPassword != null) && (!aPassword.equals( DUMMY_PASSWORD)))
			{
				anAccount.setPasswordFromClear( aPassword);
			}
			PXPerson aPerson = anAccount.getPerson();
			if (aPerson != null)
			{
				aPerson.setName( this.getPersonName());
				aPerson.setPrimaryAddressString( this.getEmailAddress());
			}

			PXUserAccount.saveAccount( anAccount);

			PXApplicationConfiguration theApplicationConfiguration = this.getApplicationConfiguration();

			theApplicationConfiguration.setSmtpHost( _smtpHost);
			theApplicationConfiguration.setSmtpAuth( _smtpAuthenticate);
			theApplicationConfiguration.setSmtpAuthUsername( _smtpUsername);
			theApplicationConfiguration.setSmtpAuthPassword( _smtpPassword);

			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();
			aVisit.setUserAccount( anAccount);

			this.notifyChangeListeners();

			String successMessage = this.getMessage( SAVE_SUCCESS_MESSAGE_KEY);

			this.addSuccessMessage( successMessage);
			// HACK ALERT!! we may have just changed the imageRoot, in which
			// case the selectedPath might no longer be valid. So make sure
			// that the user goes back to the top of the NavigationTree
			PXNavigator aNavigator = this.getNavigator();

			aNavigator.clearSelectionUnderRoot(
				PXNavigationTree.PHOTOS_ROOT_NODE_NAME,
				cycle);
		}
		else
		{
			this.addErrorMessage( aValidationFailure);
		}
	}

	private void notifyChangeListeners()
	{
		SZNotification.Center aCenter = SZNotification.Center.defaultCenter();
		SZNotification aNotification = new SZNotification(
			DID_CHANGE_NOTIFICATION_NAME,
			null,
			null);

		aCenter.postNotification( aNotification);
	}

	/**
	 * if the application is already configured, then treat the access check for
	 * this page just like any other composer page. If not configured, then allow
	 * unauthenticated access from the lan.
	 */
	public void validate(IRequestCycle cycle)
	{
		if (this.getApplicationConfiguration().isConfigured())
		{
			super.validate( cycle);
		}
		else
		{
			super.superValidate( cycle);

			PXApplication theApplication = (PXApplication) PXApplication.getInstance();

			if (!PXRequestContextUtility.isRequestFromLan( cycle.getRequestContext())
				&& !theApplication.getConfiguration().isWanInitializationEnabled())
			{
				String aRedirectPageName = "Message";
				Message aRedirectPage = (Message) cycle.getPage( aRedirectPageName);

				aRedirectPage.setMessageSelector( Message.WAN_INITIALIZATION_DISSALOWED_MESSAGE);

				throw new PageRedirectException(
					null,
					this,
					null,
					aRedirectPageName);
			}
		}
	}

	public void detach()
	{
		_adminAccount = null;
		_applicationConfiguration = null;

		_imageRoot = null;
		_userName = null;
		_password = null;
		_emailAddress = null;
		_personName = null;

		_smtpHost = null;
		_smtpAuthenticate = null;
		_smtpUsername = null;
		_smtpPassword = null;

		super.detach();
	}
}