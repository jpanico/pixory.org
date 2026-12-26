// $Id: PXConfigurationValue.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
package org.pixory.pxmodel;

import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 *  
 */
public class PXConfigurationValue extends PXPersistentObject
{
	private static final Log LOG = LogFactory.getLog( PXConfigurationValue.class);

	private String _stringValue; //persistent
	private Integer _integerValue; //persistent
	private Float _floatValue; //persistent
	private Boolean _boolValue; //persistent
	private Date _dateValue; //persistent
	private PXConfigurationAttribute _attribute;

	public PXConfigurationValue()
	{
		this( null, null);
	}

	public PXConfigurationValue(PXConfigurationAttribute attribute, Object value)
	{
		super( null);

		this.setValue( attribute, value);
	}

	//	====================================================
	//	Instance method(s) Persistent bean properties
	//	----------------------------------------------------

	public String getStringValue()
	{
		return _stringValue;
	}

	public void setStringValue(String stringValue)
	{
		_stringValue = stringValue;
	}

	public Integer getIntegerValue()
	{
		return _integerValue;
	}

	public void setIntegerValue(Integer integerValue)
	{
		_integerValue = integerValue;
	}

	public Float getFloatValue()
	{
		return _floatValue;
	}

	public void setFloatValue(Float floatValue)
	{
		_floatValue = floatValue;
	}

	public Boolean getBoolValue()
	{
		return _boolValue;
	}

	public void setBoolValue(Boolean boolValue)
	{
		_boolValue = boolValue;
	}

	public Date getDateValue()
	{
		return _dateValue;
	}

	public void setDateValue(Date dateValue)
	{
		_dateValue = dateValue;
	}

	public PXConfigurationAttribute getAttribute()
	{
		return _attribute;
	}

	public void setAttribute(PXConfigurationAttribute attribute)
	{
		_attribute = attribute;
	}

	/**
	 * performs type checking on the value against the attributeType of attribute
	 */
	public void setValue(PXConfigurationAttribute attribute, Object value)
	{
		if (attribute != null)
		{
			PXAttributeType aType = attribute.getAttributeType();
			if (aType != null)
			{
				if (aType.acceptsObject( value))
				{
					if (aType == PXAttributeType.STRING)
					{
						this.setStringValue( (String) value);
					}
					else if (aType == PXAttributeType.BOOLEAN)
					{
						this.setBoolValue( (Boolean) value);
					}
					else if (aType == PXAttributeType.INT)
					{
						this.setIntegerValue( (Integer) value);
					}
					else if (aType == PXAttributeType.DATE)
					{
						this.setDateValue( (Date) value);
					}
					else if (aType == PXAttributeType.FLOAT)
					{
						this.setFloatValue( (Float) value);
					}

					this.setAttribute( attribute);
				}
				else
				{
					String aMessage = "can't setValue()-- value is wrong type";
					LOG.warn( aMessage);
				}
			}
			else
			{
				String aMessage = "can't setValue()-- no attributeType";
				LOG.warn( aMessage);
			}
		}
	}

	/**
	 * if something goes wrong here, we don't throw, but log
	 */
	public Object getValue()
	{
		Object getValue = null;

		PXConfigurationAttribute anAttribute = this.getAttribute();
		if (anAttribute != null)
		{
			PXAttributeType aType = anAttribute.getAttributeType();
			if (aType != null)
			{
				if (aType == PXAttributeType.STRING)
				{
					getValue = this.getStringValue();
				}
				else if (aType == PXAttributeType.BOOLEAN)
				{
					getValue = this.getBoolValue();
				}
				else if (aType == PXAttributeType.INT)
				{
					getValue = this.getIntegerValue();
				}
				else if (aType == PXAttributeType.DATE)
				{
					getValue = this.getDateValue();
				}
				else if (aType == PXAttributeType.FLOAT)
				{
					getValue = this.getFloatValue();
				}
			}
			else
			{
				String aMessage = "can't getValue()-- no attributeType";
				LOG.warn( aMessage);
			}
		}
		else
		{
			String aMessage = "can't getValue()-- no attribute set";
			LOG.warn( aMessage);
		}
		return getValue;
	}
}