// $Id: PXImageComponent.java,v 1.4 2004/11/17 21:52:23 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004 Joe Panico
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
package org.pixory.pxtapestry;

import java.net.URI;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.AbstractComponent;
import org.apache.tapestry.IMarkupWriter;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pximage.PXImage;
import org.pixory.pximage.PXImageException;

public class PXImageComponent extends AbstractComponent
{
	private static final Log LOG = LogFactory.getLog( PXImageComponent.class);

	private static final String MISSING_IMAGE_PATH = "/org/pixory/pxtapestry/warn.icon.32.png";

	private PXImage _image;
	private int _border;
	private URI _baseUri;

	public PXImage getImage()
	{
		return _image;
	}

	public void setImage(PXImage image)
	{
		_image = image;
	}

	public int getBorder()
	{
		return _border;
	}

	public void setBorder(int border)
	{
		_border = border;
	}

	public URI getBaseUri()
	{
		return _baseUri;
	}

	public void setBaseUri(URI baseUri)
	{
		_baseUri = baseUri;
	}

	public void renderComponent(IMarkupWriter writer, IRequestCycle cycle)
	{

		// Doesn't contain a body so no need to do anything on rewind
		if (!cycle.isRewinding())
		{
			PXImageService theService = (PXImageService) cycle.getEngine().getService(
				PXImageService.SERVICE_NAME);
			PXImage anImage = this.getImage();

			if (anImage == null)
			{
				LOG.warn( "No image provided-- using MISSING_IMAGE icon");
				anImage = this.getMissingImage();
			}

			String anImageURL = null;
			int aWidth = 0;
			int aHeight = 0;
			int aBorder = this.getBorder();

			try
			{
				anImageURL = theService.buildURL( cycle, anImage, this.getBaseUri());
				aWidth = anImage.getWidth();
				aHeight = anImage.getHeight();

			}
			catch (PXImageException anException)
			{
				LOG.warn( null, anException);

				anImageURL = "";
				aWidth = 0;
				aHeight = 0;
				aBorder = 1;
			}

			writer.beginEmpty( "img");

			//			PXLog.log(this, "renderComponent", "anImageURL: " + anImageURL,
			// PXLog.DEBUG);

			writer.attribute( "src", anImageURL);

			writer.attribute( "border", aBorder);

			if (aWidth > 0)
			{
				writer.attribute( "width", aWidth);
			}

			if (aHeight > 0)
			{
				writer.attribute( "height", aHeight);
			}

			this.renderInformalParameters( writer, cycle);

			writer.closeTag();
		}

	}

	private PXImage getMissingImage()
	{
		return new PXPrivateAssetImage( MISSING_IMAGE_PATH);
	}
}