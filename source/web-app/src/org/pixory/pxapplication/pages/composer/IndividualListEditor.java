// $Id: IndividualListEditor.java,v 1.1 2004/11/23 04:10:19 jpanico Exp $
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
import java.util.Collections;
import java.util.List;
import java.util.Set;

import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;

import org.pixory.pxfoundation.SZKeyValue;

import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

public class IndividualListEditor extends ApplicationComposerFormPage
{
	private static final Log LOG = LogFactory.getLog( IndividualListEditor.class);

	private static final String NEW_KEY = "new-label";
	private static final String EVENODD_BEAN_NAME = "rowClass";
	private static final SZKeyValue.Comparator ADDRESS_COMPARATOR = new SZKeyValue.Comparator(
		"primaryAddressString",
		false);

	private List _rows;
	private PXPerson _row;

	protected void firePageBeginRender()
	{
		// reset the evenOdd so that we are always starting at
		// same place
		this.resetEvenOdd();

		super.firePageBeginRender();
	}

	/**
	 * this happens after a rewind
	 */
	public void endPageRender()
	{
		_rows = null;

		super.endPageRender();
	}

	public List getRows()
	{
		if (_rows == null)
		{
			PXPerson aUser = this.getUser();

			if (aUser != null)
			{
				Set someRows = aUser.getPersonContacts();
				if (someRows != null)
				{
					_rows = new ArrayList( someRows);
					Collections.sort( _rows, ADDRESS_COMPARATOR);
				}
			}
		}
		return _rows;
	}

	public PXPerson getRow()
	{
		return _row;
	}

	public void setRow(PXPerson row)
	{
		_row = row;
	}

	/**
	 * a listener method
	 */
	public void newContact(IRequestCycle cycle_)
	{
		LOG.debug( "newContact...");

		String newString = this.getMessage(NEW_KEY);
		PXNavigator navigator = this.getNavigator();

		navigator.selectNodeAtPath(
			PXNavigationTree.CONTACTS_ROOT_NODE_NAME
				+ PXNavigationNode.PATH_SEPARATOR
				+ PXNavigationTree.INDIVIDUALS_NODE_NAME
				+ PXNavigationNode.PATH_SEPARATOR
				+ PXNavigationTree.INDIVIDUAL_INFO_NODE_NAME,
			PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY
				+ PXNavigator.TARGET_PATH_DELIMETER + "*" + newString + "*",
			cycle_);
	}

	/**
	 * a listener method
	 */
	public void selectRow(IRequestCycle cycle)
	{
		LOG.debug( "selecting...");

		if (_row != null)
		{
			String aContactName = _row.getName();

			if (aContactName != null)
			{
				PXNavigator aNavigator = this.getNavigator();

				aNavigator.selectNodeAtPath(
					PXNavigationTree.CONTACTS_ROOT_NODE_NAME
						+ PXNavigationNode.PATH_SEPARATOR
						+ PXNavigationTree.INDIVIDUALS_NODE_NAME
						+ PXNavigationNode.PATH_SEPARATOR
						+ PXNavigationTree.INDIVIDUAL_INFO_NODE_NAME,
					PXNavigationTree.INDIVIDUALS_PATH_ROOT_LABEL_KEY
						+ PXNavigator.TARGET_PATH_DELIMETER + aContactName,
					cycle);
			}
		}
	}

	/**
	 * a listener method
	 */
	public void deleteRow(IRequestCycle cycle)
	{
		LOG.debug( "deleting");

		try
		{
			PXPerson aUser = this.getUser();
			if ((aUser != null) && (_row != null))
			{
				Session aSession = PXObjectStore.getInstance().getThreadSession();
				Transaction aTransaction = aSession.beginTransaction();

				aUser.eraseContact( _row);
				aTransaction.commit();
			}
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	/**
	 * not used here because of multiple submit buttons
	 */
	public void submitForm(IRequestCycle cycle)
	{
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
		_rows = null;
		_row = null;

		super.detach();
	}
}