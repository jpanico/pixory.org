// $Id: PXRational.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.math.BigDecimal;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXRational extends Object
{
	private static final Log LOG = LogFactory.getLog( PXRational.class);

	private static final String NOT_A_NUMBER_STRING = "NaN";

	private int _numerator;
	private int _denominator;
	private int _scale;
	// derived values
	private BigDecimal _bigDecimalValue;
	private String _toString;

	public PXRational(int numerator, int denominator, int scale)
	{
		_numerator = numerator;
		_denominator = denominator;
		_scale = scale;
	}

	public BigDecimal bigDecimalValue()
	{
		if (_bigDecimalValue == null)
		{
			try
			{
				BigDecimal aNumerator = BigDecimal.valueOf( _numerator);
				BigDecimal aDenominator = BigDecimal.valueOf( _denominator);
				int aScale = _scale;

				if ((_numerator % _denominator) == 0)
				{
					aScale = 0;
				}

				_bigDecimalValue = aNumerator.divide(
					aDenominator,
					aScale,
					BigDecimal.ROUND_DOWN);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}

		}
		return _bigDecimalValue;
	}

	public int getNumerator()
	{
		return _numerator;
	}

	public int getDenominator()
	{
		return _denominator;
	}

	public int getScale()
	{
		return _scale;
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXRational)
		{
			PXRational aRational = (PXRational) object;

			if (_numerator == aRational.getNumerator()
				&& _denominator == aRational.getDenominator()
				&& _scale == aRational.getScale())
			{
				equals = true;
			}
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		hashCode = 37 * hashCode + _numerator;
		hashCode = 37 * hashCode + _denominator;
		hashCode = 37 * hashCode + _scale;

		return hashCode;
	}

	public String toString()
	{
		if (_toString == null)
		{
			if (_numerator > _denominator)
			{
				if ((_numerator % _denominator) == 0)
				{
					_toString = Integer.toString( _numerator / _denominator);
				}
				else
				{
					BigDecimal aBigDecimal = this.bigDecimalValue();
					if (aBigDecimal != null)
					{
						_toString = aBigDecimal.toString();
					}
					else
					{
						_toString = NOT_A_NUMBER_STRING;
					}
				}
			}
			else
			{
				_toString = _numerator + "/" + _denominator;
			}
		}
		return _toString;
	}

}