// $Id: Footer.java,v 1.1 2004/11/23 04:10:34 jpanico Exp $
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

package org.pixory.pxapplication.components;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxtapestry.PXRequestCycleUtility;

import org.pixory.pxapplication.PXApplicationConstants;

public class Footer extends BaseComponent
{
	private static final Log LOG = LogFactory.getLog( Footer.class);

	private static final String ABOUT_PAGE_NAME = "AboutPanel";

	public String getAboutUrl()
	{
		IRequestCycle aRequestCycle = this.getPage().getRequestCycle();
		return PXRequestCycleUtility.getPageUrl( aRequestCycle, ABOUT_PAGE_NAME);
	}

	public String getWebsiteUrl()
	{
		return PXApplicationConstants.getDistributionUrl();
	}

	public String getVersionString()
	{
		return PXApplicationConstants.getDistributionVersionString();
	}

}