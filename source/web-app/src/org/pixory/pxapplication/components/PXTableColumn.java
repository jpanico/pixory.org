// $Id: PXTableColumn.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $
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

package org.pixory.pxapplication.components;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;
import org.apache.tapestry.IBinding;

public class PXTableColumn extends BaseComponent
{
	private static final Log LOG = LogFactory.getLog( PXTableColumn.class);

	private IBinding _nameBinding;

	private IBinding _sortKeyBinding;

	private IBinding _headerCssClassBinding;

	public IBinding getNameBinding()
	{
		return _nameBinding;
	}

	public void setNameBinding(IBinding nameBinding)
	{
		_nameBinding = nameBinding;
	}

	public IBinding getSortKeyBinding()
	{
		return _sortKeyBinding;
	}

	public void setSortKeyBinding(IBinding sortKeyBinding)
	{
		_sortKeyBinding = sortKeyBinding;
	}

	public IBinding getHeaderCssClassBinding()
	{
		return _headerCssClassBinding;
	}

	public void setHeaderCssClassBinding(IBinding headerCssClassBinding)
	{
		_headerCssClassBinding = headerCssClassBinding;
	}

	public String getName()
	{
		return _nameBinding.getString();
	}

	public String getSortKey()
	{
		String getSortKey = null;

		if (_sortKeyBinding != null)
		{
			getSortKey = _sortKeyBinding.getString();
		}
		return getSortKey;
	}

	public String getHeaderCssClass()
	{
		String getHeaderCssClass = null;

		if (_headerCssClassBinding != null)
		{
			getHeaderCssClass = _headerCssClassBinding.getString();
		}
		return getHeaderCssClass;
	}

	public boolean getSortable()
	{
		boolean getSortable = false;

		if (this.getSortKey() != null)
		{
			getSortable = true;
		}
		return getSortable;
	}

	public String toString()
	{
		return super.toString() + " [name = " + this.getName() + "]";
	}
}