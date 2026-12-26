// $Id: PXGenericImageFamily.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import org.pixory.pxfoundation.PXObjectUtility;

/**
 * these guys aren't really guaranteed to work. It's mostly a guess that they
 * might :)
 */
public class PXGenericImageFamily extends PXBufferedImageFamily
{
	private static final Log LOG = LogFactory.getLog( PXGenericImageFamily.class);

	private int[] _familyImageTypes;
	private BufferedImage _image;

	public PXGenericImageFamily(int imageType, int imageSize)
	{
		super( imageSize);

		if (imageType < 0)
		{
			throw new IllegalArgumentException( "");
		}

		_familyImageTypes = new int[] { imageType };
	}

	public boolean containsImageType(int imageType)
	{
		boolean containsImageType = false;

		if (_familyImageTypes[0] == imageType)
		{
			containsImageType = true;
		}
		return containsImageType;
	}

	public int[] getImageTypes()
	{
		return _familyImageTypes;
	}

	public BufferedImage imageForType(ImageTypeSpecifier imageTypeSpecifier)
	{
		BufferedImage imageForType = null;
		int aBufferedImageType = imageTypeSpecifier.getBufferedImageType();

		if (this.containsImageType( aBufferedImageType))
		{
			if (_image == null)
			{
				int anImageSize = this.getImageSize();
				_image = new BufferedImage(
					anImageSize,
					anImageSize,
					aBufferedImageType);
			}

			imageForType = _image;
		}
		else
		{
			throw new IllegalArgumentException( "");
		}
		return imageForType;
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
		toStringBuffer.append( ", image=");
		toStringBuffer.append( _image);
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}
}