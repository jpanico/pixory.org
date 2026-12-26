// $Id: PXEnumeratedSelectionModel.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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
package org.pixory.pxtapestry;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.form.IPropertySelectionModel;

/**
 * the model is represented by a simple enumeration, where each element in the
 * enumeration has a 'label' and an 'option'. The label will be used for the
 * form 'value' as well
 */
public class PXEnumeratedSelectionModel extends Object implements
	IPropertySelectionModel
{
	private static final Log LOG = LogFactory.getLog( PXEnumeratedSelectionModel.class);

	String[] _labels;
	Object[] _options;

	public PXEnumeratedSelectionModel(String[] labels, Object[] options)
	{
		if ((labels != null) && (options != null))
		{
			this.init( labels, options);
		}
		else
		{
			String aMessage = "PXEnumeratedSelectionModel does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	/**
	 * the label is derived by calling toString() on the option
	 */
	public PXEnumeratedSelectionModel(Object[] options)
	{
		if (options != null)
		{
			String[] someLabels = new String[options.length];

			for (int i = 0; i < someLabels.length; i++)
			{
				someLabels[i] = options[i].toString();
			}

			this.init( someLabels, options);
		}
		else
		{
			String aMessage = "PXEnumeratedSelectionModel does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	private void init(String[] labels, Object[] options)
	{
		if (labels.length == options.length)
		{
			_labels = labels;
			_options = options;
		}
		else
		{
			String aMessage = "there must be an equal number of 'labels' and 'options'";
			throw new IllegalArgumentException( aMessage);
		}
	}

	/**
	 * Returns the label for an option. It is the responsibility of the adaptor
	 * to make this value localized.
	 */
	public String getLabel(int index)
	{
		return _labels[index];
	}

	/**
	 * Returns one possible option.
	 */
	public Object getOption(int index)
	{
		return _options[index];
	}

	/**
	 * Returns the number of possible options.
	 */
	public int getOptionCount()
	{
		return _options.length;
	}

	/**
	 * Returns a String used to represent the option in the HTML (as the value of
	 * an &lt;option&gt; or &lt;input type=radio&gt;.
	 */
	public String getValue(int index)
	{
		return _labels[index];
	}

	/**
	 * Returns the option corresponding to a value. This is used when
	 * interpreting submitted form parameters.
	 */
	public Object translateValue(String value)
	{
		Object translateValue = null;

		if (value != null)
		{
			for (int i = 0; i < _labels.length; i++)
			{
				if (_labels[i].equals( value))
				{
					translateValue = _options[i];
					break;
				}
			}
		}
		return translateValue;
	}

}