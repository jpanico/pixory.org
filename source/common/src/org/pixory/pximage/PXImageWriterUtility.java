// $Id: PXImageWriterUtility.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXFileUtility;

public class PXImageWriterUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageWriterUtility.class);

	private PXImageWriterUtility()
	{
	}

	/**
	 * this method does what ImageIO.write(...) is supposed to do, but this
	 * method actually almost always works N.B. will create the directory for
	 * output file if it doesn't exist
	 */
	public static boolean write(
		RenderedImage image,
		String formatName,
		File outputFile) throws IOException
	{
		boolean write = false;

		if ((image != null) && (formatName != null) && (outputFile != null))
		{
			if (PXFileUtility.ensureParentDirectory( outputFile))
			{
				Iterator aWriterIterator = ImageIO.getImageWritersByFormatName( formatName);

				if ((aWriterIterator != null) && (aWriterIterator.hasNext()))
				{
					ImageWriter aWriter = null;
					ImageOutputStream anOutStream = null;

					LOG.debug( "outputFile: " + outputFile);

					try
					{
						aWriter = (ImageWriter) aWriterIterator.next();
						anOutStream = ImageIO.createImageOutputStream( outputFile);

						LOG.debug( "anOutStream: " + anOutStream);

						aWriter.setOutput( anOutStream);
						aWriter.write( image);

						write = true;
					}
					catch (Exception anException)
					{
						LOG.warn( null, anException);
					}
					finally
					{
						if (anOutStream != null)
						{
							anOutStream.close();
						}
						if (aWriter != null)
						{
							aWriter.dispose();
						}
					}
				}
			}
			else
			{
				String aMessage = "Couldn't ensure parent directory of path: "
					+ outputFile;

				LOG.warn( aMessage);
			}
		}
		return write;
	}
}