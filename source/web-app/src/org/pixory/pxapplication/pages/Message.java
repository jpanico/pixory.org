// $Id: Message.java,v 1.1 2004/11/23 04:10:36 jpanico Exp $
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
import org.apache.tapestry.components.Block;

import org.pixory.pxapplication.PXApplicationVisit;

/**
 * A page dedicated to display a single, fairly simple, message to the user. The
 * allowed messages are all predefined as Block components-- one block is
 * selected
 * 
 * Access is configured so that this page is always accessible to anyone
 * (wide-open)
 */

public class Message extends ApplicationPage
{
	private static final Log LOG = LogFactory.getLog( Message.class);

	public static final String WAN_LOGIN_DISSALOWED_MESSAGE = "wanLoginBlock";
	public static final String PAGE_ACCESS_DENIED_MESSAGE = "pageAccessDeniedBlock";
	public static final String ALBUM_ACCESS_DENIED_MESSAGE = "albumAccessDeniedBlock";
	public static final String ALBUM_LOGIN_REQUIRED_MESSAGE = "albumLoginRequiredBlock";
	public static final String VIEWER_EXCEPTION_MESSAGE = "viewerExceptionBlock";
	public static final String COMPOSER_EXCEPTION_MESSAGE = "composerExceptionBlock";
	public static final String WAN_INITIALIZATION_DISSALOWED_MESSAGE = "wanInitializationBlock";

	private String _messageSelector;

	private String _addressString;

	/**
	 * knockout (override) the super to allow unrestricted access
	 */
	public void validate(IRequestCycle cycle)
	{
		super.superValidate( cycle);
	}

	public String getMessageSelector()
	{
		return _messageSelector;
	}

	public void setMessageSelector(String messageSelector)
	{
		_messageSelector = messageSelector;
	}

	public Block getMessageBlock()
	{
		Block getMessageBlock = null;

		if (_messageSelector != null)
		{
			getMessageBlock = (Block) this.getNestedComponent( _messageSelector);
		}
		return getMessageBlock;
	}

	public String getMailtoUrl()
	{
		String getMailtoUrl = null;
		String anAddressString = this.getAddressString();

		if (anAddressString != null)
		{
			getMailtoUrl = "mailto:" + anAddressString;
		}

		return getMailtoUrl;
	}

	public String getAddressString()
	{
		if (_addressString == null)
		{
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

			if (aVisit != null)
			{
				_addressString = aVisit.getUserEmailAddress();
			}
		}
		return _addressString;
	}

	public void detach()
	{
		_messageSelector = null;
		_addressString = null;

		super.detach();
	}

}