// $Id: GroupInfoEditor.java,v 1.1 2004/11/23 04:10:20 jpanico Exp $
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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;

import org.pixory.pxfoundation.PXStringUtility;

import org.pixory.pxtapestry.PXMultipleSelectionModel;
import org.pixory.pxtapestry.PXMultipleSelectionSource;

import org.pixory.pxmodel.PXGroup;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXNavigator;

public class GroupInfoEditor extends ContactComposerPage implements
	PXMultipleSelectionSource
{
	private static final Log LOG = LogFactory.getLog( GroupInfoEditor.class);

	/**
	 * name of the javascript function, that is a method on the global (window)
	 * object for this page, that is called by the contact selector page in
	 * response to contact selection completion
	 */
	private static final String SELECTION_CALLBACK_NAME = "selectContacts";
	/**
	 * contact (member) names passed from the ContactSelector in the hidden form
	 * value 'contactsString' are separated by this
	 */
	private static final String CONTACTS_STRING_SEPARATOR = ",";
	private static final String EVENODD_BEAN_NAME = "rowClass";
	private static final String PERSON_ICON_ASSET_NAME = "personIcon";
	private static final String GROUP_ICON_ASSET_NAME = "groupIcon";

	private static final String MISSING_NAME_MESSAGE_KEY = "missing-name-message";
	private static final String SAVE_SUCCESS_MESSAGE_KEY = "save-success-message";

	private String _contactsString;
	private List _rows;
	private PXIdentity _row;

	protected void firePageBeginRender()
	{
		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();

		_contactsString = null;
		_rows = null;
		_row = null;

		super.firePageBeginRender();
	}

	public String getContactsString()
	{
		if (_contactsString == null)
		{
			PXGroup group = (PXGroup)this.getContact();
			if (group != null)
			{
				Set members = group.getMembers();
				if ((members != null) && (members.size() > 0))
				{
					StringBuffer buffer = new StringBuffer();

					Iterator memberIterator = members.iterator();
					while (memberIterator.hasNext())
					{
						PXIdentity member = (PXIdentity) memberIterator.next();
						String memberName = member.getName();

						if (memberName != null)
						{
							buffer.append( memberName);
						}

						if (memberIterator.hasNext())
						{
							buffer.append( CONTACTS_STRING_SEPARATOR);
						}
					}
					_contactsString = buffer.toString();
				}
			}
		}
		return _contactsString;
	}

	public void setContactsString(String contactsString)
	{
		_contactsString = contactsString;
	}

	public List getRows()
	{
		if (_rows == null)
		{
			PXGroup group = (PXGroup)this.getContact();

			if (group != null)
			{
				_rows = group.getAlphabetizedMembers();
			}
		}
		return _rows;
	}

	public PXIdentity getRow()
	{
		return _row;
	}

	public void setRow(PXIdentity row)
	{
		_row = row;
	}

	/**
	 * use a non-null default to prevent Image from blowing up
	 * 
	 * @return
	 */
	public IAsset getRowTypeIcon()
	{
		IAsset getRowTypeIcon = this.getAsset( PERSON_ICON_ASSET_NAME);
		PXIdentity aRow = this.getRow();

		if ((aRow != null) && (aRow instanceof PXGroup))
		{
			getRowTypeIcon = this.getAsset( GROUP_ICON_ASSET_NAME);
		}
		return getRowTypeIcon;
	}

	public String getContactSelectorUrl()
	{
		IRequestCycle aCycle = this.getRequestCycle();

		return ContactSelector.getUrlForPage( this.getPageName(), aCycle);
	}

	/**
	 * 
	 * @return List of Strings that are parsed from the submitted hidden form
	 *         value 'contactsString'
	 */
	private List getMemberNames()
	{
		List getMemberNames = null;
		String aContactsString = this.getContactsString();

		if (aContactsString != null)
		{
			String[] someTokens = PXStringUtility.tokens(
				aContactsString,
				CONTACTS_STRING_SEPARATOR);

			if (someTokens != null)
			{
				getMemberNames = new ArrayList();
				for (int i = 0; i < someTokens.length; i++)
				{
					String aName = StringUtils.trimToNull( someTokens[i]);

					if (aName != null)
					{
						getMemberNames.add( aName);
					}
				}
			}
		}
		return getMemberNames;
	}

	/**
	 * in the PXMultipleSelectionSource Interface
	 */
	public PXMultipleSelectionModel getSelectionModel()
	{
		PXMultipleSelectionModel getSelectionModel = null;
		PXPerson user = this.getUser();

		if (user != null)
		{
			List contacts = user.getAlphabetizedContacts();

			if ((contacts != null) && (contacts.size() > 0))
			{
				getSelectionModel = new PXMultipleSelectionModel();

				PXGroup group = (PXGroup)this.getContact();
				Iterator contactIterator = contacts.iterator();
				while (contactIterator.hasNext())
				{
					PXIdentity contact = (PXIdentity) contactIterator.next();

					// group cannot be a member of itself
					if ((group == null) || (!contact.equals( group)))
					{
						boolean isSelected = false;

						if ((group != null) && (group.containsMember( contact)))
						{
							isSelected = true;
						}

						getSelectionModel.addChoice( contact.getName(), isSelected);
					}
				}
			}
		}
		return getSelectionModel;
	}

	/**
	 * in the PXMultipleSelectionSource Interface
	 */
	public String getCallbackFunctionName()
	{
		return SELECTION_CALLBACK_NAME;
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

	public void selectRow(IRequestCycle cycle_)
	{
		LOG.debug( "selecting _row: " + _row);

		if (_row != null)
		{
			PXNavigator navigator = this.getNavigator();
			
			navigator.selectSubject(_row, cycle_);
		}
	}

	/**
	 * form listener
	 */
	public void submitForm(IRequestCycle cycle)
	{
		String anErrorMessage = this.validateFormValues( cycle);

		if (anErrorMessage == null)
		{
			try
			{
				PXPerson user = this.getUser();
				PXGroup group = (PXGroup)this.getContact();

				LOG.debug( "contactsString: " + this.getContactsString());

				Session session = PXObjectStore.getInstance().getThreadSession();
				Transaction transaction = session.beginTransaction();

				if (group == null)
				{
					group = new PXGroup( null);
					user.addContact( group);
				}

				String name = this.getContactName();

				group.setName( name);
				group.setMembersFromNames( this.getMemberNames(), user);

				transaction.commit();

				String successMessage = this.getMessage( SAVE_SUCCESS_MESSAGE_KEY);

				this.addSuccessMessage( successMessage);
				_rows = null;

				// the targetPath might have changed as a result of the editing
				// operation, so set the new targetPath into navigator
//				PXNavigator aNavigator = this.getNavigator();
//				String aNodePath = aNavigator.getCurrentNavigationNodePath();
//				String aTargetPath = aNavigator.getCurrentTargetPath();
//
//				aTargetPath = PXPathUtility.pathByReplacingLastPathComponent(
//					aTargetPath,
//					aName,
//					PXNavigator.TARGET_PATH_DELIMETER);
//
//				aNavigator.selectNodeAtPath( aNodePath, aTargetPath, cycle);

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

	private void resetEvenOdd()
	{
		EvenOdd aBean = (EvenOdd) this.getBeans().getBean( EVENODD_BEAN_NAME);
		if (aBean != null)
		{
			aBean.setEven( true);
		}
	}

	public void detach()
	{
		_contactsString = null;
		_rows = null;
		_row = null;

		super.detach();
	}
}