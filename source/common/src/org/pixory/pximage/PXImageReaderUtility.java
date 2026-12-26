// $Id: PXImageReaderUtility.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pximage;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXImageReaderUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageReaderUtility.class);

	private static Method _computeRegionsMethod;

	private PXImageReaderUtility()
	{
	}

	public static ImageReader getImageReader(File imageFile) throws IOException
	{
		ImageReader getImageReader = null;
		if (imageFile != null)
		{
			ImageInputStream anInputStream = null;

			try
			{
				anInputStream = ImageIO.createImageInputStream( imageFile);
				if (anInputStream != null)
				{
					Iterator aReaderIterator = ImageIO.getImageReaders( anInputStream);
					if (aReaderIterator != null)
					{
						getImageReader = (ImageReader) aReaderIterator.next();
						if (getImageReader != null)
						{
							getImageReader.setInput( anInputStream);
						}
					}
				}
			}
			catch (Exception e)
			{
				if (anInputStream != null)
				{
					anInputStream.close();
				}
				LOG.warn( null, e);

			}
		}
		return getImageReader;
	}

	/**
	 * if readParam is null uses the default ReadParam to produce BufferedImage
	 * from file
	 */
	public static BufferedImage read(File imageFile)
	{
		BufferedImage read = null;

		if (imageFile != null)
		{
			ImageReader aReader = null;

			try
			{
				aReader = getImageReader( imageFile);

				if (aReader != null)
				{
					read = aReader.read( 0);
				}
				else
				{
					LOG.warn( "no reader found for file: " + imageFile);
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
			finally
			{
				ImageInputStream anInputStream = (ImageInputStream) aReader.getInput();
				if (anInputStream != null)
				{
					try
					{
						anInputStream.close();
					}
					catch (Exception anException)
					{
					}
				}
				aReader.dispose();
			}
		}
		else
		{
			String aMessage = "BufferedImage.read() does not accept null args";

			throw new IllegalArgumentException( aMessage);
		}
		return read;
	}

	/**
	 * The result comes from ImageReader.computeRegions(), but that method is not
	 * directly accessible
	 */
	public static Rectangle getDestinationRegion(
		ImageReadParam param,
		int srcWidth,
		int srcHeight,
		BufferedImage destinationImage)
	{
		Rectangle getDestinationRegion = null;
		Method aComputeRegionsMethod = getComputeRegionsMethod();

		if (aComputeRegionsMethod != null)
		{
			getDestinationRegion = new Rectangle();

			Object[] someArguments = {
				param,
				new Integer( srcWidth),
				new Integer( srcHeight),
				destinationImage,
				// this source rectangle is not needed
				new Rectangle(),
				getDestinationRegion };
			try
			{
				aComputeRegionsMethod.invoke( ImageReader.class, someArguments);

			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);

				getDestinationRegion = null;
			}
		}
		return getDestinationRegion;
	}

	private static Method getComputeRegionsMethod()
	{
		if (_computeRegionsMethod == null)
		{
			Class[] theMethodParameterTypes = {
				ImageReadParam.class,
				int.class,
				int.class,
				BufferedImage.class,
				Rectangle.class,
				Rectangle.class };
			try
			{
				_computeRegionsMethod = ImageReader.class.getDeclaredMethod(
					"computeRegions",
					theMethodParameterTypes);
				_computeRegionsMethod.setAccessible( true);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _computeRegionsMethod;
	}
}