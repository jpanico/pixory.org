// $Id: PXMultipleSelectionModel.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXMultipleSelectionModel extends Object implements Serializable
{
	private static final Log LOG = LogFactory.getLog( PXMultipleSelectionModel.class);

	private ArrayList _choices;

	public PXMultipleSelectionModel()
	{
	}

	public void addChoice(String name, boolean isSelected)
	{
		if (name != null)
		{
			if (_choices == null)
			{
				_choices = new ArrayList();
			}

			_choices.add( new Entry( name, isSelected));
		}
	}

	/**
	 * @return List of PXModelEntry's
	 */
	public List getChoices()
	{
		return _choices;
	}

	public Entry get(int index)
	{
		Entry get = null;

		if ((_choices != null) && (index >= 0) && (index < _choices.size()))
		{
			get = (Entry) _choices.get( index);
		}
		return get;
	}

	public int size()
	{
		int size = 0;

		if (_choices != null)
		{
			size = _choices.size();
		}
		return size;
	}

	public static class Entry extends Object implements Serializable
	{
		private static final Log LOG = LogFactory.getLog( Entry.class);

		private String _name;
		private boolean _isSelected;

		public Entry(String name, boolean isSelected)
		{
			_name = name;
			_isSelected = isSelected;
		}

		public String getName()
		{
			return _name;
		}

		public boolean getIsSelected()
		{
			return _isSelected;
		}
	}
}