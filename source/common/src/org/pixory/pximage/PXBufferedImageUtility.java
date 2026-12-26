// $Id: PXBufferedImageUtility.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXBufferedImageUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXBufferedImageUtility.class);

	private PXBufferedImageUtility()
	{
	}

	/**
	 * The contract of this method is subtle for reasons of performance. The
	 * client passes in a BufferedImage that acts as the destination for the
	 * shrunk Image. This method returns a BufferedImage which is a *subimage*
	 * (or a view) of that parameter -- they share the same DataBuffer (storage)
	 */
	public static BufferedImage copyToSubimage(
		BufferedImage sourceImage,
		BufferedImage destinationImage)
	{
		BufferedImage copyToSubimage = null;

		if ((sourceImage != null) && (destinationImage != null))
		{
			LOG.debug( "sourceHeight: " + sourceImage.getHeight()
				+ " sourceWidth: " + sourceImage.getWidth());

			LOG.debug( "destinationHeight: " + destinationImage.getHeight()
				+ " destinationWidth: " + destinationImage.getWidth());

			copyToSubimage = destinationImage.getSubimage(
				0,
				0,
				sourceImage.getWidth(),
				sourceImage.getHeight());

			WritableRaster aCopyToRaster = copyToSubimage.getRaster();
			LOG.debug( "aCopyToRaster: " + aCopyToRaster);

			sourceImage.copyData( aCopyToRaster);
		}
		return copyToSubimage;
	}

	public static int getMaxDimension(BufferedImage image)
	{
		int getMaxDimension = -1;

		if (image != null)
		{
			int aWidth = image.getWidth();
			int aHeight = image.getHeight();

			getMaxDimension = Math.max( aWidth, aHeight);
		}
		return getMaxDimension;
	}

	/**
	 * allocates and returns a pixel element storage bin that is an array of type
	 * getTransferType() and length getNumDataElements()
	 */
	public static Object createTransferElement(Raster raster)
	{
		Object getTransferElement = null;

		if (raster != null)
		{
			int aTransferType = raster.getTransferType();
			int aTransferLength = raster.getNumDataElements();

			getTransferElement = getArrayOfDataType(
				aTransferType,
				aTransferLength);
		}
		return getTransferElement;
	}

	/**
	 * allocates an array of one of the primitive data types describe by the
	 * TYPE_ constants in DataBuffer
	 */
	private static Object getArrayOfDataType(int type, int length)
	{
		Object getArrayOfDataType = null;

		if (length > 0)
		{
			switch (type)
			{

				case DataBuffer.TYPE_BYTE:
				{
					getArrayOfDataType = new byte[length];
					break;
				}
				case DataBuffer.TYPE_SHORT:
				{
					getArrayOfDataType = new short[length];
					break;
				}
				case DataBuffer.TYPE_USHORT:
				{
					// i'm not sure what I'm supposed to do here, since java doesn't
					// have unsigned primitive types
					getArrayOfDataType = new short[length];
					LOG.warn( "somebody asked for TYPE_USHORT!@#");
					break;
				}
				case DataBuffer.TYPE_INT:
				{
					getArrayOfDataType = new int[length];
					break;
				}
				case DataBuffer.TYPE_FLOAT:
				{
					getArrayOfDataType = new float[length];
					break;
				}
				case DataBuffer.TYPE_DOUBLE:
				{
					getArrayOfDataType = new double[length];
					break;
				}
				case DataBuffer.TYPE_UNDEFINED:
				{
					LOG.warn( "somebody asked for TYPE_UNDEFINED!@#");
					break;
				}
			}
		}
		return getArrayOfDataType;
	}
}