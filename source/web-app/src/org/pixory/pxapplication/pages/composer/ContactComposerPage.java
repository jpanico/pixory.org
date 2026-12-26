// $Id: ContactComposerPage.java,v 1.2 2005/01/18 22:34:38 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.event.PageEvent;
import org.apache.tapestry.event.PageRenderListener;

import org.pixory.pxmodel.PXIdentity;
import org.pixory.pxmodel.PXPerson;

import org.pixory.pxapplication.PXNavigator;
import org.pixory.pxapplication.PXSubject;

public abstract class ContactComposerPage extends ApplicationComposerFormPage
	implements PageRenderListener
{
	private static final Log LOG = LogFactory.getLog( ContactComposerPage.class);

	private PXIdentity _contact;
	private String _contactName;

	public void pageBeginRender(PageEvent event_)
	{
		_contactName = null;
		_contact = null;
	}

	public void setContactName(String contactName_)
	{
		_contactName = contactName_;
	}
	
	public String getContactName()
	{
		if (_contactName == null)
		{
			PXIdentity contact = this.getContact();
			if( contact != null)
			{
				_contactName = contact.getName();
			}
		}
		return _contactName;
	}

	protected PXIdentity getContact()
	{
		if (_contact == null)
		{
			PXPerson user = this.getUser();
			PXNavigator navigator = this.getNavigator();
			IRequestCycle cycle = this.getRequestCycle();
			String contactName = navigator.getLastPathElementForCurrentSubject( cycle);

			if ((user != null) && (contactName != null))
			{
				PXSubject currentSubject = navigator.getCurrentSubject();

				if (currentSubject instanceof PXSubject.IndividualContactSubject)
				{
					_contact = user.getPersonContactForName( contactName);
				}
				else if (currentSubject instanceof PXSubject.GroupContactSubject)
				{
					_contact = user.getGroupContactForName( contactName);
				}
			}
		}
		return _contact;
	}


	public void detach()
	{
		_contactName = null;
		_contact = null;

		super.detach();
	}
}