// $Id: PXApplicationPortValidator.java,v 1.1 2004/11/23 04:10:18 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.form.IFormComponent;
import org.apache.tapestry.valid.NumberValidator;
import org.apache.tapestry.valid.ValidationConstraint;
import org.apache.tapestry.valid.ValidatorException;

/**
 * validates user supplied configuration value for 'application port' which is
 * the port that user http requests/responses travel over. Ports < 1024 are
 * historically reserved for specific tcp application protocols. Since 80 is
 * traditional web server (and this is a web server) the application port
 * constraint is: ==80 || > 1024
 */
public class PXApplicationPortValidator extends NumberValidator
{
	private static final Log LOG = LogFactory.getLog( PXApplicationPortValidator.class);

	public PXApplicationPortValidator()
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
			try
			{
				int aPort = Integer.parseInt( input);

				if ((aPort == 80) || (aPort > 1024))
				{
					toObject = new Integer( aPort);
				}
				else
				{
					String errorMessage = "port must be 80 or > 1024 in "
						+ field.getDisplayName();

					throw new ValidatorException( errorMessage);
				}
			}
			catch (NumberFormatException ex)
			{
				throw new ValidatorException(
					buildInvalidNumericFormatMessage( field),
					ValidationConstraint.NUMBER_FORMAT);
			}
		}
		return toObject;
	}

}