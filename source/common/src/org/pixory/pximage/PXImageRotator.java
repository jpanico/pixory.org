// $Id: PXImageRotator.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;

public class PXImageRotator extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageRotator.class);

	public static final PXImageRotator.RotateType ROTATE_0 = new PXImageRotator.RotateType(
		"0");
	public static final PXImageRotator.RotateType ROTATE_90 = new PXImageRotator.RotateType(
		"90");
	public static final PXImageRotator.RotateType ROTATE_180 = new PXImageRotator.RotateType(
		"180");
	public static final PXImageRotator.RotateType ROTATE_270 = new PXImageRotator.RotateType(
		"270");

	public static final PXImageRotator.RotateType[] ROTATE_TYPES = {
		ROTATE_0,
		ROTATE_90,
		ROTATE_180,
		ROTATE_270 };

	private static final long BUFFER_ACQUISITION_TIMEOUT = 60000;

	/** the singleton */
	private static PXImageRotator _instance = new PXImageRotator();

	private PXImageRotator()
	{
	}

	/** @return the singleton */
	public static PXImageRotator getInstance()
	{
		return _instance;
	}

	/**
	 * N.B. the source image might be too large to read in fully with the
	 * supplied read buffer. If so, it will be quietly decimated with a
	 * subsampling ReadParam
	 */
	private static BufferedImage readImage(
		File imageFile,
		PXBufferedImageSet readBufferSet) throws PXImageException
	{
		BufferedImage readImage = null;
		ImageReader anImageReader = null;

		try
		{
			anImageReader = PXImageReaderUtility.getImageReader( imageFile);

			LOG.debug( "anImageReader: " + anImageReader);
			if (anImageReader != null)
			{
				ImageTypeSpecifier aTypeSpecifier = (ImageTypeSpecifier) anImageReader.getImageTypes(
					0).next();
				LOG.debug( "aTypeSpecifier: " + aTypeSpecifier);

				BufferedImage aReadBuffer = readBufferSet.imageForTypeSpecifier( aTypeSpecifier);

				if (aReadBuffer != null)
				{
					int aSourceWidth = anImageReader.getWidth( 0);
					int aSourceHeight = anImageReader.getHeight( 0);
					int aSourceSize = Math.max( aSourceWidth, aSourceHeight);
					int aBufferSize = PXBufferedImageUtility.getMaxDimension( aReadBuffer);

					ImageReadParam aReadParam = getReadParam(
						aSourceSize,
						aBufferSize);

					Rectangle aReadRegion = PXImageReaderUtility.getDestinationRegion(
						aReadParam,
						aSourceWidth,
						aSourceHeight,
						null);

					aReadParam.setDestination( aReadBuffer);

					anImageReader.read( 0, aReadParam);

					readImage = aReadBuffer.getSubimage(
						0,
						0,
						aReadRegion.width,
						aReadRegion.height);
				}
				else
				{
					String aMessage = "could not acquire readBuffer for typeSpecifier: "
						+ aTypeSpecifier + " from bufferSet: " + readBufferSet;
					LOG.warn( aMessage);
				}
			}
			else
			{
				String aMessage = "could not get ImageReader for file: "
					+ imageFile;
				LOG.warn( aMessage);
			}
		}
		catch (Exception e)
		{
			LOG.warn( null, e);

			if (!(e instanceof PXImageException))
			{
				e = new PXImageException( e);
			}
			throw (PXImageException) e;
		}
		finally
		{
			// now cleanup all resources used
			if (anImageReader != null)
			{
				ImageInputStream anInputStream = (ImageInputStream) anImageReader.getInput();
				if (anInputStream != null)
				{
					try
					{
						anInputStream.close();
					}
					catch (Exception anException)
					{
						// oh well
						LOG.warn( null, anException);
					}
				}
				else
				{
					LOG.warn( "ImageInputStream from reader was null");
				}

				anImageReader.dispose();
			}
		}
		return readImage;
	}

	private static ImageReadParam getReadParam(int sourceSize, int bufferSize)
	{
		ImageReadParam getReadParam = new ImageReadParam();

		if (sourceSize > bufferSize)
		{
			int aSubsamplingPeriod = sourceSize / bufferSize;

			if ((sourceSize % bufferSize) != 0)
			{
				aSubsamplingPeriod++;
			}

			getReadParam.setSourceSubsampling(
				aSubsamplingPeriod,
				aSubsamplingPeriod,
				0,
				0);
		}
		return getReadParam;
	}

	public synchronized File rotateImage(
		File sourceImageFile,
		File destinationImageFile,
		RotateType rotateType) throws PXImageException
	{
		File rotateImage = null;

		if ((sourceImageFile == null) || (destinationImageFile == null)
			|| (rotateType == null))
		{
			String aMessage = "PXImageRotator.rotateImage() does not accept null args";

			throw new IllegalArgumentException( aMessage);
		}

		if (rotateType == ROTATE_0)
		{
			return sourceImageFile;
		}

		PXImageBufferPool aBufferPool = PXImageBufferPool.getInstance();
		PXBufferedImageSet[] someBuffers = null;

		try
		{
			// acquire all the buffers we are going to need
			int aRequiredBufferCount = 2;

			someBuffers = aBufferPool.getBuffers(
				aRequiredBufferCount,
				BUFFER_ACQUISITION_TIMEOUT);

			if (someBuffers != null)
			{
				BufferedImage aSourceImage = readImage(
					sourceImageFile,
					someBuffers[0]);

				if (aSourceImage != null)
				{
					int aSourceWidth = aSourceImage.getWidth();
					int aSourceHeight = aSourceImage.getHeight();
					ImageTypeSpecifier aTypeSpecifier = new ImageTypeSpecifier(
						aSourceImage);
					BufferedImage aRotatedImage = someBuffers[1].imageForTypeSpecifier( aTypeSpecifier);

					if (rotateType == ROTATE_90)
					{
						aRotatedImage = this.rotate90( aSourceImage, aRotatedImage);
					}
					else if (rotateType == ROTATE_180)
					{
						aRotatedImage = this.rotate180( aSourceImage, aRotatedImage);
					}
					else if (rotateType == ROTATE_270)
					{
						aRotatedImage = this.rotate270( aSourceImage, aRotatedImage);
					}

					String anImageFormat = PXFileUtility.getExtension( destinationImageFile);

					PXImageWriterUtility.write(
						aRotatedImage,
						anImageFormat,
						destinationImageFile);

					rotateImage = destinationImageFile;
				}
			}
			else
			{
				String aMessage = "Could not acquire required buffer number: "
					+ aRequiredBufferCount + " withint timeout period: "
					+ BUFFER_ACQUISITION_TIMEOUT;
				LOG.warn( aMessage);
			}

		}
		catch (Exception e)
		{
			LOG.warn( null, e);

			if (!(e instanceof PXImageException))
			{
				e = new PXImageException( e);
			}
			throw (PXImageException) e;
		}
		finally
		{
			if (someBuffers != null)
			{
				aBufferPool.returnBuffers( someBuffers);
			}
		}

		return rotateImage;
	}

	/**
	 * N.B. this assumes that destinationBuffer is as large or larger than
	 * required to act as receiver for transformation. This method returns
	 * subimage or destinationBuffer arg
	 */
	private BufferedImage rotate90(
		BufferedImage sourceImage,
		BufferedImage destinationBuffer) throws IOException
	{
		BufferedImage rotate90 = null;
		int aSourceWidth = sourceImage.getWidth();
		int aSourceHeight = sourceImage.getHeight();

		rotate90 = destinationBuffer.getSubimage(
			0,
			0,
			aSourceHeight,
			aSourceWidth);

		Raster anInputRaster = sourceImage.getRaster();
		WritableRaster anOutputRaster = rotate90.getRaster();
		Object aTransferElement = PXBufferedImageUtility.createTransferElement( anInputRaster);

		for (int x = 0; x < aSourceWidth; x++)
		{
			for (int y = 0; y < aSourceHeight; y++)
			{
				Object aPixel = anInputRaster.getDataElements(
					x,
					y,
					aTransferElement);

				anOutputRaster.setDataElements( aSourceHeight - y - 1, x, aPixel);
			}
		}

		return rotate90;
	}

	/**
	 * N.B. this assumes that destinationBuffer is as large or larger than
	 * required to act as receiver for transformation. This method returns
	 * subimage or destinationBuffer arg
	 */
	private BufferedImage rotate180(
		BufferedImage sourceImage,
		BufferedImage destinationBuffer) throws IOException
	{
		BufferedImage rotate180 = null;
		int aSourceWidth = sourceImage.getWidth();
		int aSourceHeight = sourceImage.getHeight();

		rotate180 = destinationBuffer.getSubimage(
			0,
			0,
			aSourceWidth,
			aSourceHeight);

		Raster anInputRaster = sourceImage.getRaster();
		WritableRaster anOutputRaster = rotate180.getRaster();
		Object aTransferElement = PXBufferedImageUtility.createTransferElement( anInputRaster);

		for (int x = 0; x < aSourceWidth; x++)
		{
			for (int y = 0; y < aSourceHeight; y++)
			{
				Object aPixel = anInputRaster.getDataElements(
					x,
					y,
					aTransferElement);

				anOutputRaster.setDataElements( aSourceWidth - x - 1, aSourceHeight
					- y - 1, aPixel);
			}
		}

		return rotate180;
	}

	/**
	 * N.B. this assumes that destinationBuffer is as large or larger than
	 * required to act as receiver for transformation. This method returns
	 * subimage or destinationBuffer arg
	 */
	private BufferedImage rotate270(
		BufferedImage sourceImage,
		BufferedImage destinationBuffer) throws IOException
	{
		BufferedImage rotate270 = null;
		int aSourceWidth = sourceImage.getWidth();
		int aSourceHeight = sourceImage.getHeight();

		rotate270 = destinationBuffer.getSubimage(
			0,
			0,
			aSourceHeight,
			aSourceWidth);

		Raster anInputRaster = sourceImage.getRaster();
		WritableRaster anOutputRaster = rotate270.getRaster();
		Object aTransferElement = PXBufferedImageUtility.createTransferElement( anInputRaster);

		for (int x = 0; x < aSourceWidth; x++)
		{
			for (int y = 0; y < aSourceHeight; y++)
			{
				Object aPixel = anInputRaster.getDataElements(
					x,
					y,
					aTransferElement);

				anOutputRaster.setDataElements( y, aSourceWidth - x - 1, aPixel);
			}
		}

		return rotate270;
	}

	public static class RotateType extends Object
	{
		private static final Log LOG = LogFactory.getLog( RotateType.class);

		private String _toString;

		public static RotateType fromString(String typeString)
		{
			RotateType fromString = null;

			if (typeString != null)
			{
				for (int i = 0; i < ROTATE_TYPES.length; i++)
				{
					if (typeString.equals( ROTATE_TYPES[i].toString()))
					{
						fromString = ROTATE_TYPES[i];
						break;
					}
				}
			}
			return fromString;
		}

		private RotateType(String toString)
		{
			_toString = toString;
		}

		public String toString()
		{
			return _toString;
		}
	}
}