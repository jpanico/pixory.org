// $Id: PXMimeContentFile.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;

public class PXMimeContentFile extends Object implements PXMimeContent
{
	private static final Log LOG = LogFactory.getLog( PXMimeContentFile.class);

	/**
	 * maps file extensions to mime-types
	 */
	private static final Map MIME_TYPE_MAP = new HashMap();

	File _file;
	InputStream _inputStream;

	static
	{
		MIME_TYPE_MAP.put( "zip", "application/x-zip-compressed");
	}

	public PXMimeContentFile(File file)
	{
		if (file != null)
		{
			_file = file;
		}
		else
		{
			String aMessage = "PXMimeContentFile does not accept null args";

			throw new IllegalArgumentException( aMessage);
		}
	}

	public File getFile()
	{
		return _file;
	}

	public InputStream getInputStream()
	{

		// close the old one first
		if (_inputStream != null)
		{
			try
			{
				_inputStream.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
			finally
			{
				_inputStream = null;
			}
		}

		if (_file != null)
		{
			try
			{
				_inputStream = new FileInputStream( _file);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _inputStream;
	}

	public int getLength()
	{
		int getLength = -1;
		if (_file != null)
		{
			getLength = (int) _file.length();
		}
		return getLength;
	}

	public String getMimeType()
	{
		String getMimeType = null;

		if (_file != null)
		{
			String anExtension = PXFileUtility.getExtension( _file);
			if (anExtension != null)
			{
				getMimeType = (String) MIME_TYPE_MAP.get( anExtension);
				if (getMimeType == null)
				{
					LOG.warn( "no mime-type mapped for extension '" + anExtension
						+ "'");
				}
			}
			else
			{
				LOG.warn( "no extension for file '" + _file + "'");
			}
		}
		return getMimeType;
	}

	public String getContentDisposition()
	{
		String getContentDisposition = null;

		if (_file != null)
		{
			String aFileName = _file.getName();

			getContentDisposition = "attachment; filename=" + aFileName;
		}
		return getContentDisposition;
	}

	public void close()
	{
		if (_inputStream != null)
		{
			try
			{
				_inputStream.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
			finally
			{
				_inputStream = null;
			}
		}
	}
}