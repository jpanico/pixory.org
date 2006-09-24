// $Id: PXConfigurationAttribute.java,v 1.4 2006/02/24 09:12:46 tsapul Exp $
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

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;


/**
 * each instance describes a per UserAccount possible configuration parameter
 */
public class PXConfigurationAttribute extends PXPersistentObject
{
    /**
     * @deprecated Please now use PXSettings.getImageRoot
     */
    public static final PXConfigurationAttribute IMAGE_ROOT = new PXConfigurationAttribute(
		"1",
		"imageRoot",
		PXAttributeType.STRING);
    /**
    * @deprecated Please now use PXSettings.getSmtpAuthenticate
    */
    public static final PXConfigurationAttribute SMTP_AUTHENTICATE = new PXConfigurationAttribute(
		"2",
		"smtpAuthenticate",
		PXAttributeType.BOOLEAN);
	/**
     * @deprecated Please now use PXSettings.getSmtpUser
    */
    public static final PXConfigurationAttribute SMTP_USERNAME = new PXConfigurationAttribute(
		"3",
		"smtpUsername",
		PXAttributeType.STRING);
    /**
     * @deprecated Please now use PXSettings.getSmtpPass
     */
	public static final PXConfigurationAttribute SMTP_PASSWORD = new PXConfigurationAttribute(
		"4",
		"smtpPassword",
		PXAttributeType.STRING);

    public static final PXConfigurationAttribute LIGHTBOX_IMAGE_QUALITY = new PXConfigurationAttribute(
		"5",
		"lightboxImageQuality",
		PXAttributeType.STRING);
    /**
     * @deprecated Please now use PXSettings.getIgnoreDirectories
     */
	public static final PXConfigurationAttribute IGNORE_DIRECTORIES = new PXConfigurationAttribute(
		"6",
		"ignoreDirectories",
		PXAttributeType.STRING);

	public static final PXConfigurationAttribute[] CONFIGURATION_ATTRIBUTES = {
		IMAGE_ROOT,
		SMTP_AUTHENTICATE,
		SMTP_USERNAME,
		SMTP_PASSWORD,
		LIGHTBOX_IMAGE_QUALITY,
		IGNORE_DIRECTORIES };

	private String _name; //persistent
	private PXAttributeType _attributeType; // persistent enum

	public PXConfigurationAttribute()
	{
		this( null);
	}

	public PXConfigurationAttribute(String id)
	{
		this( id, null, null);
	}

	public PXConfigurationAttribute(String id, String name, PXAttributeType type)
	{
		super( id);

		this.setName( name);
		this.setAttributeType( type);
	}

	public String getName()
	{
		return _name;
	}

	public void setName(String name)
	{
		_name = name;
	}

	public PXAttributeType getAttributeType()
	{
		return _attributeType;
	}

	public void setAttributeType(PXAttributeType attributeType)
	{
		_attributeType = attributeType;
	}
	
	/**
	 * Equals method compares not on object identity, but on equality of id
	 * However the current hashcode is not correct either, since each User can have it's 
	 * configuration attribute. So getName() isn't unique unfortunately.
	 * However I assume that a select is done beforehand on the user. And then it should be unique.
	 * 
	 */
	
	public boolean equals(Object other)
	{
	    if ( !(other instanceof PXConfigurationAttribute) ) return false;
	    PXConfigurationAttribute castOther = (PXConfigurationAttribute) other;
	        return new EqualsBuilder()
	            .append(this.getName(), castOther.getName())
	            .isEquals();
	    }

	    public int hashCode() {
	        return new HashCodeBuilder()
	            .append(getName())
	            .toHashCode();
	    }

}