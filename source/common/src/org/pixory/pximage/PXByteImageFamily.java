// $Id: PXByteImageFamily.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.awt.image.SampleModel;
import java.awt.image.WritableRaster;

import javax.imageio.ImageTypeSpecifier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;

public class PXByteImageFamily extends PXBufferedImageFamily
{
	private static final Log LOG = LogFactory.getLog( PXByteImageFamily.class);

	public static final int[] FAMILY_IMAGE_TYPES = { 5, 10, 12, 13 };
	private static final int BASAL_IMAGE_TYPE = BufferedImage.TYPE_3BYTE_BGR;

	/** the array indexes are the BufferedImage types */
	private BufferedImage[] _imageTypeMap = new BufferedImage[15];
	/** the DataBuffer that all Images in the family share */
	private DataBuffer _dataBuffer;

	public PXByteImageFamily(int imageSize)
	{
		super( imageSize);
	}

	public static int[] getFamilyImageTypes()
	{
		return FAMILY_IMAGE_TYPES;
	}

	public boolean containsImageType(int imageType)
	{
		boolean containsImageType = false;

		for (int i = 0; i < FAMILY_IMAGE_TYPES.length; i++)
		{
			if (FAMILY_IMAGE_TYPES[i] == imageType)
			{
				containsImageType = true;
				break;
			}
		}
		return containsImageType;
	}

	public int[] getImageTypes()
	{
		return FAMILY_IMAGE_TYPES;
	}

	public BufferedImage imageForType(ImageTypeSpecifier imageTypeSpecifier)
	{
		BufferedImage imageForType = null;
		int anImageType = imageTypeSpecifier.getBufferedImageType();

		if (this.containsImageType( anImageType))
		{
			imageForType = _imageTypeMap[anImageType];
			if (imageForType == null)
			{
				imageForType = this.createImageForType( imageTypeSpecifier);
				_imageTypeMap[anImageType] = imageForType;
			}
			else
			{
				try
				{
					ColorModel aColorModel = imageTypeSpecifier.getColorModel();

					PXObjectUtility.setFieldValue(
						imageForType,
						"colorModel",
						aColorModel);
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}
		}
		else
		{
			throw new IllegalArgumentException(
				"family does not contain imageType: " + anImageType);
		}
		return imageForType;
	}

	public BufferedImage createImageForType(ImageTypeSpecifier imageTypeSpecifier)
	{
		BufferedImage createImageForType = null;

		if (imageTypeSpecifier != null)
		{
			SampleModel aSampleModel = imageTypeSpecifier.getSampleModel();
			ColorModel aColorModel = imageTypeSpecifier.getColorModel();
			DataBuffer aDataBuffer = this.getDataBuffer();

			if (aDataBuffer != null)
			{
				// the raster will take it's height from the supplied SampleModel,
				// so you need
				// that to be properly sized
				int aSize = this.getImageSize();

				aSampleModel = aSampleModel.createCompatibleSampleModel(
					aSize,
					aSize);

				Point anOrigin = new Point( 0, 0);
				WritableRaster aRaster = Raster.createWritableRaster(
					aSampleModel,
					aDataBuffer,
					anOrigin);

				LOG.debug( "sampleSize: " + aSampleModel.getSampleSize( 0));
				LOG.debug( "sm.transferType: " + aSampleModel.getTransferType());
				LOG.debug( "cm.transferType: " + aColorModel.getTransferType());
				LOG.debug( "numBands: " + aRaster.getNumBands());

				// this clause is for diagnostics only
				if (aColorModel instanceof IndexColorModel)
				{
					IndexColorModel anIndexColorModel = (IndexColorModel) aColorModel;
					int aMapSize = anIndexColorModel.getMapSize();

					LOG.debug( "mapSize: " + aMapSize);
				}

				if (aRaster != null)
				{
					LOG.debug( "aColorModel: " + aColorModel);
					createImageForType = new BufferedImage(
						aColorModel,
						aRaster,
						false,
						null);
				}
			}
		}
		return createImageForType;
	}

	public synchronized String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
		toStringBuffer.append( "[");
		toStringBuffer.append( "imageTypes=");
		toStringBuffer.append( this.getImageTypes());
		toStringBuffer.append( ", imageSize=");
		toStringBuffer.append( this.getImageSize());
		toStringBuffer.append( ", dataBuffer=");
		toStringBuffer.append( _dataBuffer);
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	/** the DataBuffer that all Images in the family share */
	private DataBuffer getDataBuffer()
	{

		if (_dataBuffer == null)
		{
			BufferedImage aBasalImage = getBasalImage();
			if (aBasalImage != null)
			{
				Raster aRaster = aBasalImage.getRaster();

				_dataBuffer = aRaster.getDataBuffer();
			}
			else
			{
				LOG.warn( "could not find basalImage");
			}
		}
		return _dataBuffer;
	}

	/**
	 * the image with the most comprehensive DataBuffer, the one upon which all
	 * other images can be built
	 */
	private BufferedImage getBasalImage()
	{
		if (_imageTypeMap[BASAL_IMAGE_TYPE] == null)
		{
			int aSize = this.getImageSize();

			_imageTypeMap[BASAL_IMAGE_TYPE] = new BufferedImage(
				aSize,
				aSize,
				BASAL_IMAGE_TYPE);
		}
		return _imageTypeMap[BASAL_IMAGE_TYPE];
	}
}