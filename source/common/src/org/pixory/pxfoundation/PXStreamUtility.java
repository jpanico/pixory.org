// $Id: PXStreamUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXStreamUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXStreamUtility.class);

	private static final int DEFAULT_BUFFER_SIZE = 1024;

	private PXStreamUtility()
	{
	}

	/**
	 * Copy chars from a <code>InputStream</code> to a
	 * <code>OutputStream</code>.
	 * 
	 * @param bufferSize
	 *           Size of internal buffer to use.
	 */
	public static void copy(
		InputStream input,
		OutputStream output,
		int bufferSize) throws IOException
	{
		byte[] aBuffer = new byte[bufferSize];
		int aBytesRead = -1;
		while ((aBytesRead = input.read( aBuffer)) != -1)
		{
			output.write( aBuffer, 0, aBytesRead);
		}
	}

	/**
	 * calles copy(InputStream, OutputStream, int) withg DEFAULT_BUFFER_SIZE
	 */
	public static void copy(InputStream input, OutputStream output)
		throws IOException
	{
		copy( input, output, DEFAULT_BUFFER_SIZE);
	}

	/**
	 * closes the inputStream after reading fully
	 */
	public static byte[] readFully(InputStream inputStream) throws IOException
	{
		byte[] readFully = null;

		if (inputStream != null)
		{
			BufferedInputStream anInputStream = getBufferedInputStream( inputStream);
			ByteArrayOutputStream anOutputStream = new ByteArrayOutputStream();

			copy( anInputStream, anOutputStream);

			inputStream.close();
			readFully = anOutputStream.toByteArray();
		}
		return readFully;
	}

	/**
	 * @param inputStream_ is **closed** as a result of this method
	 * @param encoding_ is a charset name from java.nio.charset.Charset
	 */
	public static String readFullyAsString(
		InputStream inputStream_,
		String encoding_)
	{
		String readFully = null;

		if ((inputStream_ != null) && (encoding_ != null))
		{
			InputStream bufferedInput = getBufferedInputStream( inputStream_);
			InputStreamReader inputReader = new InputStreamReader(bufferedInput);
			StringBuffer stringBuffer = new StringBuffer();
			char[] charBuffer = new char[DEFAULT_BUFFER_SIZE];
			
			try
			{
				int bytesRead = -1;
				while ((bytesRead = inputReader.read( charBuffer)) != -1)
				{
					stringBuffer.append(charBuffer, 0, bytesRead);
				}
			}
			catch (IOException e)
			{
				LOG.error(null,e);
			}
			finally
			{
				close(inputStream_);
			}
			
			if(stringBuffer.length() > 0)
			{
				readFully = stringBuffer.toString();
			}
		}
		return readFully;
	}
	
	/**
	 * closes the inputStream after reading fully
	 */
	public static void copyStreamToFile(InputStream inputStream, File outputFile)
		throws IOException
	{
		if ((inputStream != null) && (outputFile != null))
		{
			OutputStream anOutputStream = new FileOutputStream( outputFile);
			InputStream anInputStream = getBufferedInputStream( inputStream);

			anOutputStream = getBufferedOutputStream( anOutputStream);

			copy( anInputStream, anOutputStream);

			anInputStream.close();
			anOutputStream.close();
		}
	}

	public static BufferedInputStream getBufferedInputStream(
		InputStream inputStream)
	{
		BufferedInputStream aBufferedInputStream = null;

		if (inputStream instanceof java.io.BufferedInputStream)
		{
			aBufferedInputStream = (BufferedInputStream) inputStream;
		}
		else
		{
			aBufferedInputStream = new BufferedInputStream( inputStream);
		}
		return aBufferedInputStream;
	}

	public static BufferedOutputStream getBufferedOutputStream(
		OutputStream outputStream)
	{
		BufferedOutputStream aBufferedOutStream = null;
		if (outputStream instanceof java.io.BufferedOutputStream)
		{
			aBufferedOutStream = (BufferedOutputStream) outputStream;
		}
		else
		{
			aBufferedOutStream = new BufferedOutputStream( outputStream);
		}
		return aBufferedOutStream;
	}

	/**
	 * No exception <code>InputStream</code> close method.
	 */
	public static void close(InputStream inputStream)
	{
		if (inputStream != null)
		{
			try
			{
				inputStream.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
	}

	/**
	 * No exception <code>OutputStream</code> close method.
	 */
	public static void close(OutputStream outputStream)
	{
		if (outputStream != null)
		{
			try
			{
				outputStream.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
	}

	/**
	 * No exception <code>java.io.Reader</code> close method.
	 */
	public static void close(Reader reader)
	{
		if (reader != null)
		{
			try
			{
				reader.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
	}

	/**
	 * No exception <code>java.io.Writer</code> close method.
	 */
	public static void close(Writer writer)
	{
		if (writer != null)
		{
			try
			{
				writer.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
	}
}