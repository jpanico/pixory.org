// $Id: IndividualInfoEditor.java,v 1.1 2004/11/23 04:10:19 jpanico Exp $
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

import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXUserAccount;

public class IndividualInfoEditor extends ContactComposerPage
{
	private static final Log LOG = LogFactory.getLog( IndividualInfoEditor.class);

	private static final String SAVE_SUCCESS_MESSAGE_KEY = "save-success-message";
	private static final String MISSING_NAME_MESSAGE_KEY = "missing-name-message";

	private String _contactAddress;
	private PXUserAccount _account;
	private String _accountClearPassword;

	public String getContactAddress()
	{
		if (_contactAddress == null)
		{
			PXPerson contact = (PXPerson)this.getContact();

			if (contact != null)
			{
				_contactAddress = contact.getPrimaryAddressString();
			}
		}
		return _contactAddress;
	}

	public void setContactAddress(String contactAddress)
	{
		_contactAddress = contactAddress;
	}

	private PXUserAccount getAccount()
	{
		if (_account == null)
		{
			PXPerson aUser = this.getUser();

			if (aUser != null)
			{
				PXPerson aContact = aUser.getContactForPrimaryAddress( this.getContactAddress());

				if (aContact != null)
				{
					_account = aContact.getUserAccount();
				}
			}
		}
		return _account;
	}

	public String getAccountUsername()
	{
		String getAccountUsername = null;

		PXUserAccount anAccount = this.getAccount();
		if (anAccount != null)
		{
			getAccountUsername = anAccount.getUsername();
		}
		return getAccountUsername;
	}

	public String getAccountClearPassword()
	{
		if (_accountClearPassword == null)
		{
			PXUserAccount anAccount = this.getAccount();
			if (anAccount != null)
			{
				_accountClearPassword = anAccount.getClearPassword();
			}
		}
		return _accountClearPassword;
	}

	public void setAccountClearPassword(String clearPassword)
	{
		_accountClearPassword = clearPassword;
	}

	public String validateName(IRequestCycle cycle_)
	{
		String validateName = null;
		String updateName = StringUtils.trimToNull( this.getContactName());

		if (updateName == null)
		{
			validateName = this.getMessage( MISSING_NAME_MESSAGE_KEY);
		}
		return validateName;
	}

	public String validateFormValues(IRequestCycle cycle)
	{
		String validateFormValues = super.validateFormValues( cycle);

		if (validateFormValues == null)
		{
			validateFormValues = this.validateName( cycle);
		}
		return validateFormValues;
	}

	public boolean getHasAccount()
	{
		return (this.getAccount() != null);
	}

	public boolean getCanSetup()
	{
		boolean getCanSetup = false;

		if ((this.getContactAddress() != null) && (!this.getHasAccount()))
		{
			getCanSetup = true;
		}
		return getCanSetup;
	}

	/**
	 * setup account Link listener
	 */
	public void setupAccount(IRequestCycle cycle)
	{
		LOG.debug( "setting...");

		String anAddress = this.getContactAddress();

		if (anAddress != null)
		{
			PXUserAccount.ensureViewerAccount( anAddress);
		}
	}

	/**
	 * form listener
	 */
	public void submitForm(IRequestCycle cycle)
	{
		//LOG.debug( cycle);

		String anErrorMessage = this.validateFormValues( cycle);

		if (anErrorMessage == null)
		{
			try
			{
				PXPerson aUser = this.getUser();
				String anAddress = this.getContactAddress();
				String aName = this.getContactName();

				if ((aUser != null) && (anAddress != null))
				{
					LOG.debug( "address: '" + anAddress + "' name: '" + aName + "'");

					Session aSession = PXObjectStore.getInstance().getThreadSession();
					Transaction aTransaction = aSession.beginTransaction();

					aUser.addOrUpdateContact( anAddress, aName);

					PXUserAccount anAccount = this.getAccount();
					if (anAccount != null)
					{
						anAccount.storeClearPassword( this.getAccountClearPassword());
					}

					aTransaction.commit();

					String successMessage = this.getMessage( SAVE_SUCCESS_MESSAGE_KEY);

					this.addSuccessMessage( successMessage);

					// the targetPath might have changed as a result of the editing
					// operation, so set the new targetPath into navigator
//					PXNavigator aNavigator = this.getNavigator();
//					String aNodePath = aNavigator.getCurrentNavigationNodePath();
//					String aTargetPath = aNavigator.getCurrentTargetPath();
//
//					aTargetPath = PXPathUtility.pathByReplacingLastPathComponent(
//						aTargetPath,
//						aName,
//						PXNavigator.TARGET_PATH_DELIMETER);
//
//					aNavigator.selectNodeAtPath( aNodePath, aTargetPath, cycle);
				}
			}
			catch (Exception e)
			{
				anErrorMessage = e.toString();
			}
		}

		if (anErrorMessage != null)
		{
			this.addErrorMessage( anErrorMessage);
		}
	}

	public void detach()
	{
		_contactAddress = null;
		_account = null;
		_accountClearPassword = null;

		super.detach();
	}
}