// $Id: AlbumSharingEditor.java,v 1.1 2004/11/23 04:10:34 jpanico Exp $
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
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IAsset;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;
import org.apache.tapestry.form.IPropertySelectionModel;

import org.pixory.pxfoundation.PXStringUtility;

import org.pixory.pxtapestry.PXMultipleSelectionModel;
import org.pixory.pxtapestry.PXMultipleSelectionSource;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXGroup;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.classes.ShareMethodSelectionModel;

public class AlbumSharingEditor extends EditorComposerPage implements
	PXMultipleSelectionSource
{
	private static final Log LOG = LogFactory.getLog( AlbumSharingEditor.class);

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

	/**
	 * submit method values can be found in AlbumSharingEditor.script
	 */
	private static final String SAVE_BUTTON_SUBMIT_METHOD = "saveButton";
	private static final String METHOD_SELECTION_SUBMIT_METHOD = "methodSelection";
	private static final String CONTACT_SELECTION_SUBMIT_METHOD = "contactSelection";

	private static final String PERSON_ICON_ASSET_NAME = "personIcon";
	private static final String GROUP_ICON_ASSET_NAME = "groupIcon";

	private static final String SUCCESS_MESSAGE_KEY = "save-success-message";

	private PXPerson _user;
	/**
	 * certain javascript handlers might set this hidden form-value to indicate
	 * which user action (html control) was responsible for the form submission
	 */
	private String _submitMethod;

	private List _rows;
	private PXIdentity _row;
	private PXAlbumFace _album;
	private String _contactsString;
	private IPropertySelectionModel _shareMethodModel;

	protected void firePageBeginRender()
	{
		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();

		super.firePageBeginRender();
	}

	public String getSubmitMethod()
	{
		return _submitMethod;
	}

	public void setSubmitMethod(String submitMethod)
	{
		_submitMethod = submitMethod;
	}

	public IPropertySelectionModel getShareMethodModel()
	{
		if (_shareMethodModel == null)
		{
			_shareMethodModel = ShareMethodSelectionModel.createModel( this.getLocale());
		}
		return _shareMethodModel;
	}

	public Boolean getShowShares()
	{
		Boolean getShowShares = Boolean.FALSE;
		PXAlbumContent anAlbum = this.getAlbumContent();

		if (anAlbum != null)
		{
			String aShareMethod = anAlbum.getShareMethod();
			if ((aShareMethod != null)
				&& (aShareMethod.equals( PXAlbumContent.LIST_SHARE_METHOD)))
			{
				getShowShares = Boolean.TRUE;
			}
		}
		return getShowShares;
	}

	public PXAlbumFace getAlbum()
	{
		if (_album == null)
		{
			PXAlbumContent anAlbumContent = this.getAlbumContent();
			if (anAlbumContent != null)
			{
				String anAbsolutePath = anAlbumContent.getAlbumPath().getAbsolutePath();

				_album = PXAlbumFace.getFaceForPath( anAbsolutePath);

				LOG.debug( "fetched PXAlbumFace: " + _album);
			}
		}
		return _album;
	}

	public List getRows()
	{
		if (_rows == null)
		{
			PXAlbumFace anAlbum = this.getAlbum();

			if (anAlbum != null)
			{
				_rows = new ArrayList();

				HashSet someSharees = anAlbum.getAllSharees();
				if (someSharees != null)
				{
					_rows.addAll( someSharees);
				}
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

	public void selectRow(IRequestCycle cycle)
	{
		LOG.debug( "selecting...");

		if (_row != null)
		{
			String aContactName = _row.getName();

			if (aContactName != null)
			{
				String aNavigationPath = null;
				String aTargetPath = null;

				if (_row instanceof PXPerson)
				{
					aNavigationPath = PXNavigationTree.CONTACTS_ROOT_NODE_NAME
						+ PXNavigationNode.PATH_SEPARATOR
						+ PXNavigationTree.INDIVIDUALS_NODE_NAME
						+ PXNavigationNode.PATH_SEPARATOR
						+ PXNavigationTree.SHARING_NODE_NAME;

					aTargetPath = PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY
						+ PXNavigator.TARGET_PATH_DELIMETER + aContactName;
				}
				else if (_row instanceof PXGroup)
				{
					aNavigationPath = PXNavigationTree.CONTACTS_ROOT_NODE_NAME
						+ PXNavigationNode.PATH_SEPARATOR
						+ PXNavigationTree.GROUPS_NODE_NAME
						+ PXNavigationNode.PATH_SEPARATOR
						+ PXNavigationTree.SHARING_NODE_NAME;

					aTargetPath = PXNavigationTree.GROUPS_PATH_ROOT_LABEL_KEY
						+ PXNavigator.TARGET_PATH_DELIMETER + aContactName;
				}

				PXNavigator aNavigator = this.getNavigator();

				aNavigator.selectNodeAtPath( aNavigationPath, aTargetPath, cycle);
			}
		}
	}

	public String getContactSelectorUrl()
	{
		IRequestCycle aCycle = this.getRequestCycle();

		return ContactSelector.getUrlForPage( this.getPageName(), aCycle);
	}

	public String getContactsString()
	{
		return _contactsString;
	}

	public void setContactsString(String contactsString)
	{
		_contactsString = contactsString;
	}

	/**
	 * 
	 * @return Set of Strings that are parsed from the submitted hidden form
	 *         value 'contactsString'
	 */
	private Set getShareeNames()
	{
		Set getShareeNames = null;
		String aContactsString = this.getContactsString();

		if (aContactsString != null)
		{
			String[] someTokens = PXStringUtility.tokens(
				aContactsString,
				CONTACTS_STRING_SEPARATOR);

			if (someTokens != null)
			{
				getShareeNames = new HashSet();
				for (int i = 0; i < someTokens.length; i++)
				{
					String aName = StringUtils.trimToNull( someTokens[i]);

					if (aName != null)
					{
						getShareeNames.add( aName);
					}
				}
			}
		}
		return getShareeNames;
	}

	/**
	 * in the PXMultipleSelectionSource Interface
	 */
	public PXMultipleSelectionModel getSelectionModel()
	{
		PXMultipleSelectionModel getSelectionModel = null;
		PXPerson aUser = this.getUser();

		if (aUser != null)
		{
			List someContacts = aUser.getAlphabetizedContacts();

			if ((someContacts != null) && (someContacts.size() > 0))
			{
				getSelectionModel = new PXMultipleSelectionModel();

				PXAlbumFace anAlbum = this.getAlbum();
				Set someExistingShares = null;

				if (anAlbum != null)
				{
					someExistingShares = anAlbum.getAllSharees();
				}

				Iterator aContactIterator = someContacts.iterator();
				while (aContactIterator.hasNext())
				{
					PXIdentity aContact = (PXIdentity) aContactIterator.next();
					boolean isSelected = false;

					if ((someExistingShares != null)
						&& (someExistingShares.contains( aContact)))
					{
						isSelected = true;
					}

					getSelectionModel.addChoice( aContact.getName(), isSelected);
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

	public void submitForm(IRequestCycle cycle)
	{
		String anErrorMessage = null;

		LOG.debug( "_contactsString: " + _contactsString);
		LOG.debug( "_submitMethod: " + _submitMethod);

		if (anErrorMessage == null)
		{
			try
			{
				PXAlbumContent anAlbumContent = this.getAlbumContent();

				if (anAlbumContent != null)
				{
					anAlbumContent.save();

					if ((_submitMethod != null)
						&& (_submitMethod.equals( CONTACT_SELECTION_SUBMIT_METHOD)))
					{
						PXAlbumFace anAlbum = this.getAlbum();
						PXPerson aSharer = this.getUser();

						if ((anAlbum != null) && (aSharer != null))
						{
							anAlbum.setSharesFromContactNames(
								this.getShareeNames(),
								aSharer);
							// decache rows
							_rows = null;
						}
					}

					// a little cheat :(
					if ((_submitMethod != null)
						&& (_submitMethod.equals( SAVE_BUTTON_SUBMIT_METHOD)))
					{
						String successMessage = this.getMessage( SAVE_SUCCESS_MESSAGE_KEY);
						
						this.addSuccessMessage( successMessage);
					}
				}
			}
			catch (Exception anException)
			{
				anErrorMessage = anException.toString();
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
		_user = null;
		_submitMethod = null;
		_album = null;
		_contactsString = null;
		_rows = null;
		_row = null;

		super.detach();
	}

}