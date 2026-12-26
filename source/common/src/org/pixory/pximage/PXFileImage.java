// $Id: PXFileImage.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pximage;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;

import org.pixory.pxnet.PXMIMEUtility;

/**
 * Path represents an abosolute native file path to an *existing* image living
 * on the filesystem Clients must take particular care to close an instance when
 * it is no longer needed. This will ensure that any resources (such as file
 * descriptors) associated with answering questions about image details (such as
 * imageHeight) will be freed
 */
public class PXFileImage extends Object implements PXImage
{
	private static final Log LOG = LogFactory.getLog( PXFileImage.class);

	private String _path;
	private ImageReader _imageReader;
	private String _mimeType;
	private int _height = NOT_AVAILABLE;
	private int _width = NOT_AVAILABLE;
	private long _length = NOT_AVAILABLE;

	protected File _file;

	public PXFileImage(String path)
	{
		_path = path;
	}

	public PXFileImage(File file)
	{
		_file = file;
	}

	public String getPath()
	{
		if (_path == null)
		{
			if (_file != null)
			{
				_path = _file.getAbsolutePath();
			}
		}
		return _path;
	}

	public File getFile() throws IOException
	{
		if (_file == null)
		{
			String aPath = this.getPath();

			if (aPath != null)
			{
				_file = new File( aPath);
				if (!(_file.exists() && _file.canRead()))
				{
					LOG.warn( "Can not read file at path'" + aPath);
					_file = null;
				}
			}
		}
		return _file;
	}

	public Date getFileDate() throws IOException
	{
		Date getFileDate = null;
		File aFile = this.getFile();

		if (aFile != null)
		{
			getFileDate = new Date( aFile.lastModified());
		}
		return getFileDate;
	}

	public Date getLastModified() throws PXImageException
	{
		Date getLastModified = null;

		try
		{
			File file = this.getFile();

			if (file != null)
			{
				getLastModified = new Date( file.lastModified());
			}
		}
		catch (Exception e_)
		{
			throw new PXImageException( e_);
		}

		return getLastModified;
	}

	/** always returns a <em>new</em> InputStream */
	public InputStream getInputStream() throws PXImageException
	{
		InputStream getInputStream = null;

		try
		{
			File aFile = this.getFile();

			if (aFile != null)
			{
				getInputStream = new FileInputStream( aFile);
			}
		}
		catch (Exception anException)
		{
			throw new PXImageException( anException);
		}
		return getInputStream;
	}

	/** @return NOT_AVAILABLE if can't determine */
	public long getLength() throws PXImageException
	{
		if (_length == NOT_AVAILABLE)
		{
			try
			{
				ImageReader anImageReader = this.getImageReader();

				if (anImageReader != null)
				{
					ImageInputStream anImageInputStream = (ImageInputStream) anImageReader.getInput();
					if (anImageInputStream != null)
					{
						_length = anImageInputStream.length();
					}
				}
			}
			catch (Exception anException)
			{
				throw new PXImageException( anException);
			}
		}
		return _length;
	}

	public int getWidth() throws PXImageException
	{
		if (_width == NOT_AVAILABLE)
		{
			try
			{
				ImageReader anImageReader = this.getImageReader();

				if (anImageReader != null)
				{
					_width = anImageReader.getWidth( 0);
				}
			}
			catch (Exception anException)
			{
				throw new PXImageException( anException);
			}
		}
		return _width;
	}

	public int getHeight() throws PXImageException
	{
		if (_height == NOT_AVAILABLE)
		{
			try
			{
				ImageReader anImageReader = this.getImageReader();

				if (anImageReader != null)
				{
					_height = anImageReader.getHeight( 0);
				}
			}
			catch (Exception anException)
			{
				throw new PXImageException( anException);
			}
		}
		return _height;
	}

	public String getMIMEType() throws PXImageException
	{
		if (_mimeType == null)
		{
			try
			{
				ImageReader anImageReader = this.getImageReader();

				if (anImageReader != null)
				{
					String aFormatName = anImageReader.getFormatName();
					if (aFormatName != null)
					{
						_mimeType = PXMIMEUtility.getMIMETypeForFormat( aFormatName);
					}
				}
			}
			catch (Exception anException)
			{
				throw new PXImageException( anException);
			}
		}
		return _mimeType;
	}

	/**
	 * this frees any resources (such as file descriptors) associated with asking
	 * for details of a PXFileImage, such as width and height. It is safe to call
	 * this method at anytime, including right after a previous close invocation
	 * without any intervening calls that would have 'unclosed' the receiver.
	 */
	public void close()
	{
		try
		{
			if (_imageReader != null)
			{
				ImageInputStream anImageInputStream = (ImageInputStream) _imageReader.getInput();
				if (anImageInputStream != null)
				{
					anImageInputStream.close();
				}

			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
		finally
		{
			if (_imageReader != null)
			{
				_imageReader.dispose();
			}
			_imageReader = null;
		}
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXFileImage)
		{
			PXFileImage anImage = (PXFileImage) object;
			String aPath = anImage.getPath();
			String thisPath = this.getPath();

			equals = (thisPath == null ? aPath == null : thisPath.equals( aPath));
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;
		String thisPath = this.getPath();

		hashCode = 37 * hashCode + (thisPath != null ? thisPath.hashCode() : 0);

		return hashCode;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));

		toStringBuffer.append( "[");
		toStringBuffer.append( this.getPath());
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	// There's something a little funny here; if pass an InputStream to
	// ImageIO.createImageInputStream the resulting ImageInputStream cannot
	// figure out the total size of the stream. So pass in File instead
	ImageReader getImageReader() throws IOException
	{
		if (_imageReader == null)
		{
			_imageReader = PXImageReaderUtility.getImageReader( this.getFile());
		}
		return _imageReader;
	}
}