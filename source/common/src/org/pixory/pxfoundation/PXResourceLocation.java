// $Id: PXResourceLocation.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.net.URL;
import java.util.Locale;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXResourceLocation extends Object
{
	private static final Log LOG = LogFactory.getLog( PXResourceLocation.class);

	private String _name;
	private Locale _locale;
	private ClassLoader _classLoader;
	private URL _url;
	
	public PXResourceLocation()
	{
	}

	public PXResourceLocation(
		String name_,
		Locale locale_,
		ClassLoader classLoader_)
	{
		_name = name_;
		_locale = locale_;
		_classLoader = classLoader_;
	}
	
	public ClassLoader getClassLoader()
	{
		return _classLoader;
	}
	public void setClassLoader(ClassLoader classLoader_)
	{
		_classLoader = classLoader_;
	}
	public Locale getLocale()
	{
		return _locale;
	}
	public void setLocale(Locale locale_)
	{
		_locale = locale_;
	}
	public String getName()
	{
		return _name;
	}
	public void setName(String name_)
	{
		_name = name_;
	}
	public URL getUrl()
	{
		return _url;
	}
	public void setUrl(URL url_)
	{
		_url = url_;
	}
	
	/**
	 * convenience method to return the path() from URL
	 */
	public String getPath()
	{
		String getPath = null;
		
		if( _url != null)
		{
			getPath = _url.getPath();
		}
		return getPath;
	}
	
	public boolean equals(Object target_)
	{
		boolean equals = false;

		if (target_ instanceof PXResourceLocation)
		{
			PXResourceLocation targetLocation = (PXResourceLocation) target_;
			EqualsBuilder builder = new EqualsBuilder();

			builder.append( _name, targetLocation._name);
			builder.append( _locale, targetLocation._locale);
			builder.append( _classLoader, targetLocation._classLoader);

			equals = builder.isEquals();
		}
		return equals;
	}
	
	public int hashCode()
	{
		HashCodeBuilder builder = new HashCodeBuilder( 21, 41);

		builder.append( _name);
		builder.append( _locale);
		builder.append( _classLoader);

		return builder.toHashCode();
	}

	public String toString()
	{
		ToStringBuilder builder = new ToStringBuilder( this);

		builder.append( "name", _name);
		builder.append( "locale", _locale);
		builder.append( "classLoader", _classLoader);

		return builder.toString();
	}
}

