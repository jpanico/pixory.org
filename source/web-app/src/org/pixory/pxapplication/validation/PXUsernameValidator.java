// $Id: PXUsernameValidator.java,v 1.1 2004/11/23 04:10:18 jpanico Exp $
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

package org.pixory.pxapplication.validation;

import java.util.regex.Pattern;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.form.IFormComponent;
import org.apache.tapestry.valid.StringValidator;
import org.apache.tapestry.valid.ValidatorException;

public class PXUsernameValidator extends StringValidator
{
	private static final Log LOG = LogFactory.getLog( PXUsernameValidator.class);

	public static final Pattern USERNAME_PATTERN = Pattern.compile( "\\w*");

	public PXUsernameValidator()
	{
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
			String aFieldDisplayName = "username";
			if (field != null)
			{
				aFieldDisplayName = field.getDisplayName();
			}

			this.validateUsername( aFieldDisplayName, input);
			toObject = input;
		}
		return toObject;
	}

	public void validateUsername(String displayName, String username)
		throws ValidatorException
	{
		if (!USERNAME_PATTERN.matcher( username).matches())
		{
			String anErrorMessage = "invalid " + displayName + " : "
				+ "username must contain only alphanumeric chars or '_'";

			throw new ValidatorException( anErrorMessage);
		}
	}
}