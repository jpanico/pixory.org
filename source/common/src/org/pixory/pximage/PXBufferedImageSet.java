// $Id: PXBufferedImageSet.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import javax.imageio.ImageTypeSpecifier;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFixedDepthList;

/**
 * holds a set of BufferedImages that can span the range of BufferedImage types.
 * Ensures that only 1 instance exists for each type. Further, some of the
 * BufferedImages can be grouped into 'Families' where all family members share
 * the same DataBuffer. So to maintain an uniform interface for how Set
 * interacts with BufferedImages and Families, all BufferedImages are wrapped in
 * a Family, even if the family has only 1 member
 */
public final class PXBufferedImageSet extends Object
{
	private static final Log LOG = LogFactory.getLog( PXBufferedImageSet.class);

	/**
	 * represents a LRU cache of most recently accessed families, so that only
	 * the frequently used ones stick around
	 */
	private PXFixedDepthList _families;
	private int _imageSize;


	public PXBufferedImageSet(int maxFamilies, int imageSize)
	{
		if ((maxFamilies <= 0) || (imageSize <= 0))
		{
			String aMessage = "maxFamilies, imageSize must be > 0";

			throw new IllegalArgumentException( aMessage);
		}

		_families = new PXFixedDepthList( maxFamilies);
		_imageSize = imageSize;
	}


	public BufferedImage imageForTypeSpecifier(
		ImageTypeSpecifier imageTypeSpecifier)
	{
		BufferedImage imageForType = null;

		if (imageTypeSpecifier != null)
		{
			PXBufferedImageFamily aMatchingFamily = null;
			int aBufferedImageType = imageTypeSpecifier.getBufferedImageType();
			for (int i = 0; i < _families.size(); i++)
			{
				PXBufferedImageFamily aFamily = (PXBufferedImageFamily) _families.get( i);

				if (aFamily.containsImageType( aBufferedImageType))
				{
					aMatchingFamily = aFamily;
					_families.moveFirst( i);
					break;
				}
			}

			if (aMatchingFamily == null)
			{
				aMatchingFamily = PXBufferedImageFamily.createFamilyForType(
					aBufferedImageType,
					_imageSize);

				if (aMatchingFamily != null)
				{
					_families.addFirst( aMatchingFamily);
				}
			}

			if (aMatchingFamily != null)
			{
				imageForType = aMatchingFamily.imageForType( imageTypeSpecifier);
			}
			else
			{
				LOG.warn( "can't handle imageTypeSpecifier: " + imageTypeSpecifier);
			}
		}
		return imageForType;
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
		StringBuffer toStringBuffer = new StringBuffer( "PXBufferedImageSet@");

		toStringBuffer.append( "[");
		toStringBuffer.append( "families=");
		toStringBuffer.append( _families);
		toStringBuffer.append( ", imageSize=");
		toStringBuffer.append( _imageSize);
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

}