// $Id: PXFileOutputStream.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
import java.io.FileNotFoundException;
import java.io.FileOutputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * for some strange reason the FileOutputStream does not allow you to retrieve
 * the underlying File from the stream (if a file was used in construction),
 * only the FD. So here we rectify that
 */
public final class PXFileOutputStream extends FileOutputStream
{
	private static final Log LOG = LogFactory.getLog( PXFileOutputStream.class);

	private File _file;

	public PXFileOutputStream(File file) throws FileNotFoundException
	{
		super( file);

		_file = file;
	}

	public PXFileOutputStream(File file, boolean append)
		throws FileNotFoundException
	{
		super( file, append);

		_file = file;
	}

	public File getFile()
	{
		return _file;
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXFileOutputStream)
		{
			PXFileOutputStream aStream = (PXFileOutputStream) object;
			File aFile = aStream.getFile();

			equals = (_file == null ? aFile == null : _file.equals( aFile));
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		hashCode = 37 * hashCode + (_file == null ? 0 : _file.hashCode());

		return hashCode;
	}

	public String toString()
	{
		StringBuffer aBuffer = new StringBuffer( "PXFileOutputStream@");
		aBuffer.append( Integer.toHexString( hashCode()));

		aBuffer.append( "[file=");
		aBuffer.append( _file);

		aBuffer.append( ']');

		return aBuffer.toString();
	}
}