// $Id: PXPropertiesTable.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.BaseComponent;

public class PXPropertiesTable extends BaseComponent
{
	private static final Log LOG = LogFactory.getLog( PXPropertiesTable.class);

	private Map _properties;
	private String _key;

	public Map getProperties()
	{
		return _properties;
	}

	public void setProperties(Map properties)
	{
		_properties = properties;
	}

	public List getKeys()
	{
		List getKeys = null;
		if (_properties != null)
		{
			getKeys = new ArrayList( _properties.keySet());
		}
		return getKeys;
	}

	public String getKey()
	{
		return _key;
	}

	public void setKey(String key)
	{
		_key = key;
	}

	public String getValue()
	{
		String getValue = null;
		if (_properties != null)
		{
			getValue = (String) _properties.get( _key);
		}
		return getValue;
	}
}