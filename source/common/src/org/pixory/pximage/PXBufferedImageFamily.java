// $Id: PXBufferedImageFamily.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;

import javax.imageio.ImageTypeSpecifier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;

/**
 * the contract is that all subclasses must have a constructor that takes single
 * int argument, the size of buffer
 */
public abstract class PXBufferedImageFamily extends Object
{
	private static final Log LOG = LogFactory.getLog( PXBufferedImageFamily.class);

	private static final int MAX_IMAGE_TYPES = 16;
	private static final Class[] SUBCLASS_CONSTRUCTOR_PARAMETERS = { int.class };
	private static final String[] REGISTERED_FAMILY_NAMES = { "org.pixory.pximage.PXByteImageFamily" };
	private static final String FAMILY_TYPES_METHOD_NAME = "getFamilyImageTypes";

	/**
	 * maps imageTypes to families
	 */
	private static Class[] _imageTypeMap = new Class[MAX_IMAGE_TYPES];

	private int _imageSize;

	/**
	 * build the _imageTypeMap
	 */
	static
	{

		for (int i = 0; i < REGISTERED_FAMILY_NAMES.length; i++)
		{
			Class aFamilyClass = null;

			try
			{
				aFamilyClass = Class.forName( REGISTERED_FAMILY_NAMES[i]);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}

			if (aFamilyClass != null)
			{
				try
				{
					int[] someFamilyImageTypes = (int[]) PXObjectUtility.invokeTargetMethod(
						FAMILY_TYPES_METHOD_NAME,
						null,
						aFamilyClass);

					LOG.debug( "someFamilyImageTypes: " + someFamilyImageTypes);

					if ((someFamilyImageTypes != null)
						&& (someFamilyImageTypes.length > 0))
					{
						for (int j = 0; j < someFamilyImageTypes.length; j++)
						{
							_imageTypeMap[someFamilyImageTypes[j]] = aFamilyClass;
						}
					}
				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}

			}
			else
			{
				LOG.warn( "Could not find family named: "
					+ REGISTERED_FAMILY_NAMES[i]);
			}
		}

	}

	public static PXBufferedImageFamily createFamilyForType(
		int imageType,
		int bufferSize)
	{
		PXBufferedImageFamily createFamilyForType = null;

		if ((imageType >= 0) && (imageType < _imageTypeMap.length))
		{
			Class aFamilyClass = _imageTypeMap[imageType];

			if (aFamilyClass != null)
			{
				LOG.debug( "aFamilyClass: " + aFamilyClass);
				try
				{
					Constructor aConstructor = aFamilyClass.getDeclaredConstructor( SUBCLASS_CONSTRUCTOR_PARAMETERS);
					Object[] someParameters = { new Integer( bufferSize) };

					createFamilyForType = (PXBufferedImageFamily) aConstructor.newInstance( someParameters);

				}
				catch (Exception anException)
				{
					LOG.warn( null, anException);
				}
			}
			else
			{
				createFamilyForType = new PXGenericImageFamily(
					imageType,
					bufferSize);
			}

			LOG.info( "created family: " + createFamilyForType);
		}
		return createFamilyForType;
	}

	public abstract boolean containsImageType(int imageType);

	public abstract int[] getImageTypes();

	public abstract BufferedImage imageForType(
		ImageTypeSpecifier imageTypeSpecifier);

	protected PXBufferedImageFamily(int imageSize)
	{
		if (imageSize > 0)
		{
			_imageSize = imageSize;
		}
		else
		{
			throw new IllegalArgumentException( "");
		}
	}

	public int getImageSize()
	{
		return _imageSize;
	}

	public int getWidth()
	{
		return _imageSize;
	}

	public int getHeight()
	{
		return _imageSize;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
		toStringBuffer.append( "[");
		toStringBuffer.append( "imageTypes=");
		toStringBuffer.append( this.getImageTypes());
		toStringBuffer.append( ", imageSize=");
		toStringBuffer.append( this.getImageSize());
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}
}