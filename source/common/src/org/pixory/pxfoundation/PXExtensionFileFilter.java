// $Id: PXExtensionFileFilter.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.io.File;
import java.io.FileFilter;

/**
 * A FileFilter that filters on the basis of filename extension, or the part
 * after the "."
 */
public final class PXExtensionFileFilter implements FileFilter
{
	private String _extension;

	public PXExtensionFileFilter(String extension)
	{
		_extension = extension;
	}

	public String getExtension()
	{
		return _extension;
	}

	public boolean accept(File file)
	{
		boolean accept = false;

		if ((file != null) && (file.isFile()))
		{
			if (_extension != null)
			{
				String anExtension = PXFileUtility.getExtension( file);
				if ((anExtension != null)
					&& (anExtension.equalsIgnoreCase( _extension)))
				{
					accept = true;
				}
			}
		}
		return accept;
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXExtensionFileFilter)
		{
			PXExtensionFileFilter aFilter = (PXExtensionFileFilter) object;
			String anExtension = aFilter.getExtension();

			equals = (_extension == null ? anExtension == null
				: _extension.equals( anExtension));
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		hashCode = 37 * hashCode
			+ (_extension == null ? 0 : _extension.hashCode());

		return hashCode;
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer( "PXExtensionFileFilter@");
		aBuffer.append( Integer.toHexString( hashCode()));

		aBuffer.append( "[extension=");
		aBuffer.append( _extension);

		aBuffer.append( ']');

		return aBuffer.toString();
	}
}