// $Id: PXImageRootValidator.java,v 1.2 2004/12/20 16:38:11 jpanico Exp $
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

package org.pixory.pxapplication.validation;

import java.io.File;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.form.IFormComponent;
import org.apache.tapestry.valid.BaseValidator;
import org.apache.tapestry.valid.ValidatorException;

import org.pixory.pxmodel.PXFileFilters;

/**
 * validates user supplied configuration value for 'imageRoot'; I wanted to
 * subclass StringValidator, but the constructor is private
 */
public class PXImageRootValidator extends BaseValidator
{
	private static final Log LOG = LogFactory.getLog( PXImageRootValidator.class);

	public PXImageRootValidator()
	{
	}

	private PXImageRootValidator(boolean required)
	{
		super( required);
	}

	public String toString(IFormComponent field, Object value)
	{
		String toString = null;

		if (value != null)
		{
			toString = value.toString();
		}
		return toString;
	}

	public Object toObject(IFormComponent field, String input)
		throws ValidatorException
	{
		Object toObject = null;

		if (!checkRequired( field, input))
		{
			File aFile = new File( input);

			if (PXFileFilters.isDirectory( aFile))
			{
				toObject = input;
			}
			else
			{
				String errorMessage = "invalid image root; must be valid directory in "
					+ field.getDisplayName();

				throw new ValidatorException( errorMessage);
			}
		}
		return toObject;
	}
}