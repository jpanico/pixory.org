// $Id: IndividualListEditor.java,v 1.3 2004/12/24 03:50:46 jpanico Exp $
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

import java.util.Set;

import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

import org.pixory.pxmodel.PXGroup;
import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXNavigationNode;
import org.pixory.pxapplication.PXNavigationTree;
import org.pixory.pxapplication.PXNavigator;

public class IndividualListEditor extends ApplicationComposerFormPage implements
	PageRenderListener
{	
	private static final Log LOG = LogFactory.getLog( IndividualListEditor.class);

	private static final String NEW_KEY = "new-label";

	private Set _rows;
	private PXIdentity _row;
	
   
	public void pageBeginRender(PageEvent event)
	{
	}

	/**
	 * a PageRenderListener method
	 * 
	 * this happens after a rewind
	 */
	public void pageEndRender(PageEvent event)
	{
		LOG.debug("pageEndRender");
		
		_rows = null;
	}
	
	public Set getRows()
	{
		if (_rows == null)
		{
			LOG.info("generating rows");
			
			PXPerson aUser = this.getUser();

			if (aUser != null)
			{
				_rows = aUser.getPersonContacts();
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

	public String getContactDescription()
	{
		String getContactDescription = null;
		
		if( _row != null)
		{
			if( _row instanceof PXPerson)
			{
				getContactDescription = ((PXPerson)_row).getPrimaryAddressString();
			}
			else if( _row instanceof PXGroup)
			{
				getContactDescription = Integer.toString( ((PXGroup)_row).getMemberCount() );
			}
		}
		return getContactDescription;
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

	public void detach()
	{
		_rows = null;
		_row = null;

		super.detach();
	}
}