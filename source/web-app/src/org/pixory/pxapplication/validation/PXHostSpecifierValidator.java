// $Id: PXHostSpecifierValidator.java,v 1.1 2004/11/23 04:10:18 jpanico Exp $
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

import java.util.regex.Pattern;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.form.IFormComponent;
import org.apache.tapestry.valid.BaseValidator;
import org.apache.tapestry.valid.ValidatorException;

/**
 * validates user supplied configuration values for 'hosts"; will accept a
 * string formatted as an IP address (quad-dot-four) or a fully qualified
 * hostname (in practice is hard to rigorously validate this last one so we
 * don't even try hard)
 */
public class PXHostSpecifierValidator extends BaseValidator
{
	private static final Log LOG = LogFactory.getLog( PXHostSpecifierValidator.class);

	public static final Pattern IP_ADDRESS_PATTERN = Pattern.compile( "\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}");
	public static final Pattern HOST_NAME_PATTERN = Pattern.compile( "[\\w,-]+\\.[\\w,-]+[\\w,-,\\.]*");

	public PXHostSpecifierValidator()
	{
	}

	private PXHostSpecifierValidator(boolean required)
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
			if (IP_ADDRESS_PATTERN.matcher( input).matches()
				|| HOST_NAME_PATTERN.matcher( input).matches())
			{
				toObject = input;
			}
			else
			{
				String anErrorMessage = "invalid host-specifier in "
					+ field.getDisplayName();

				throw new ValidatorException( anErrorMessage);
			}
		}
		return toObject;
	}
}