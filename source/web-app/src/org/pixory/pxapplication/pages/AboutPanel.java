// $Id: AboutPanel.java,v 1.1 2004/11/23 04:10:36 jpanico Exp $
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

package org.pixory.pxapplication.pages;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxapplication.PXApplicationConstants;

public class AboutPanel extends ApplicationPage
{
	private static final Log LOG = LogFactory.getLog( AboutPanel.class);

	/**
	 * knockout (override) the super to allow unrestricted access
	 */
	public void validate(IRequestCycle cycle)
	{
		super.superValidate( cycle);
	}

	public String getWebsiteUrl()
	{
		return PXApplicationConstants.getDistributionUrl();
	}

	public String getVersionString()
	{
		return PXApplicationConstants.getDistributionVersionString();
	}

	public String getDateString()
	{
		return PXApplicationConstants.getDistributionVersionDate();
	}

	public String getContactString()
	{
		return PXApplicationConstants.getDistributionContact();
	}

	public String getMailtoUrl()
	{
		String getMailtoUrl = null;
		String aContactString = this.getContactString();

		if (aContactString != null)
		{
			getMailtoUrl = "mailto:" + aContactString;
		}
		return getMailtoUrl;
	}
}