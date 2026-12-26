// $Id: PXPagingControl.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IAsset;

public abstract class PXPagingControl extends BaseComponent
{
	private static final Log LOG = LogFactory.getLog( PXPagingControl.class);

	/**
	 * all these constants are *asset* names (handles)
	 */
	private static final String ACTIVE_FIRST_ICON_NAME = "firstIcon";
	private static final String INACTIVE_FIRST_ICON_NAME = "firstIcon_inactive";
	private static final String ACTIVE_PREVIOUS_ICON_NAME = "previousIcon";
	private static final String INACTIVE_PREVIOUS_ICON_NAME = "previousIcon_inactive";
	private static final String ACTIVE_NEXT_ICON_NAME = "nextIcon";
	private static final String INACTIVE_NEXT_ICON_NAME = "nextIcon_inactive";
	private static final String ACTIVE_LAST_ICON_NAME = "lastIcon";
	private static final String INACTIVE_LAST_ICON_NAME = "lastIcon_inactive";

	/**
	 * the implementation (including cleanup before return to page pool) of these
	 * properties are magically enhanced onto this class because of the
	 * declaration of the corresponding "in" parameters in the component
	 * specification
	 */
	public abstract String getFirstLinkUrl();

	public abstract String getPreviousLinkUrl();

	public abstract String getNextLinkUrl();

	public abstract String getLastLinkUrl();

	public boolean getFirstLinkDisabled()
	{
		return (this.getFirstLinkUrl() == null);
	}

	public boolean getPreviousLinkDisabled()
	{
		return (this.getPreviousLinkUrl() == null);
	}

	public boolean getNextLinkDisabled()
	{
		return (this.getNextLinkUrl() == null);
	}

	public boolean getLastLinkDisabled()
	{
		return (this.getLastLinkUrl() == null);
	}

	public IAsset getFirstIcon()
	{
		String anIconName = ACTIVE_FIRST_ICON_NAME;

		if (this.getFirstLinkDisabled())
		{
			anIconName = INACTIVE_FIRST_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public IAsset getPreviousIcon()
	{
		String anIconName = ACTIVE_PREVIOUS_ICON_NAME;

		if (this.getPreviousLinkDisabled())
		{
			anIconName = INACTIVE_PREVIOUS_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public IAsset getNextIcon()
	{
		String anIconName = ACTIVE_NEXT_ICON_NAME;

		if (this.getNextLinkDisabled())
		{
			anIconName = INACTIVE_NEXT_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

	public IAsset getLastIcon()
	{
		String anIconName = ACTIVE_LAST_ICON_NAME;

		if (this.getLastLinkDisabled())
		{
			anIconName = INACTIVE_LAST_ICON_NAME;
		}
		return this.getAsset( anIconName);
	}

}