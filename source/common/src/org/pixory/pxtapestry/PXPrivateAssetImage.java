package org.pixory.pxtapestry;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.util.Date;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IResourceResolver;

import org.pixory.pxfoundation.PXPathUtility;

import org.pixory.pxnet.PXMIMEUtility;

import org.pixory.pximage.PXImage;
import org.pixory.pximage.PXImageException;

/**
 * a PXImage that is looked-up as a Tapestry private asset.
 */
public class PXPrivateAssetImage extends Object implements PXImage
{
	private static final Log LOG = LogFactory.getLog( PXPrivateAssetImage.class);

	private static final String NO_MIME_TYPE = "NoMimeType";

	private String _path;
	private String _mimeType;
	private URL _url;
	private URLConnection _connection;

	public PXPrivateAssetImage(String path)
	{
		_path = path;
	}

	public String getPath() throws PXImageException
	{
		return _path;
	}

	/**
	 * @return a fresh inputStream on each invocation
	 */
	public InputStream getInputStream() throws PXImageException
	{
		InputStream getInputStream = null;

		try
		{
			URLConnection aConnection = this.getConnection();

			if (aConnection != null)
			{
				getInputStream = aConnection.getInputStream();
			}
		}
		catch (IOException e)
		{
			throw new PXImageException( e);
		}

		return getInputStream;
	}

	public long getLength() throws PXImageException
	{
		long getLength = NOT_AVAILABLE;

		try
		{
			URLConnection aConnection = this.getConnection();
			if (aConnection != null)
			{
				getLength = aConnection.getContentLength();
			}
		}
		catch (IOException e)
		{
			throw new PXImageException( e);
		}
		return getLength;
	}

	public String getMIMEType() throws PXImageException
	{
		if (_mimeType == null)
		{
			String aFormat = PXPathUtility.filePathExtension( _path);

			_mimeType = PXMIMEUtility.getMIMETypeForFormat( aFormat);
			if (_mimeType == null)
			{
				_mimeType = NO_MIME_TYPE;
			}
		}

		if (_mimeType == NO_MIME_TYPE)
		{
			_mimeType = null;
		}

		return _mimeType;
	}

	public int getWidth() throws PXImageException
	{
		return NOT_AVAILABLE;
	}

	public int getHeight() throws PXImageException
	{
		return NOT_AVAILABLE;
	}

	/**
	 * @return always null
	 */
	public Date getLastModified() throws PXImageException
	{
		return null;
	}

	public void close()
	{
		_connection = null;
	}

	private URL getUrl()
	{
		if (_url == null)
		{
			if (_path != null)
			{
				IResourceResolver aResolver = PXApplicationServlet.getInstance().getResourceResolver();

				_url = aResolver.getResource( _path);

				if (_url == null)
				{
					String aMessage = "Could not resolve resource path: " + _path;
					LOG.warn( aMessage);
				}
			}
		}
		return _url;
	}

	private URLConnection getConnection() throws IOException
	{
		if (_connection == null)
		{
			URL anUrl = this.getUrl();
			if (anUrl != null)
			{
				_connection = anUrl.openConnection();
				if (_connection != null)
				{
					_connection.connect();
				}
			}
		}
		return _connection;
	}
}