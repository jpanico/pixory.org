// $Id: PXMimeBodyPartUtility.java,v 1.1 2004/11/23 03:47:11 jpanico Exp $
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
package org.pixory.pxnet;

import java.io.File;

import javax.activation.DataHandler;
import javax.activation.FileDataSource;
import javax.mail.internet.MimeBodyPart;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXMimeBodyPartUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXMimeBodyPartUtility.class);

	/**
	 * @param file
	 * @return a new MimeBodyPart that is formatted to contain the file param as
	 *         an attachment
	 */
	public static MimeBodyPart createFileAttachment(File file)
	{
		MimeBodyPart createFileAttachment = null;

		if (file != null)
		{
			try
			{
				FileDataSource aDataSource = new FileDataSource( file);

				createFileAttachment = new MimeBodyPart();
				createFileAttachment.setDataHandler( new DataHandler( aDataSource));
				createFileAttachment.setFileName( file.getName());
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return createFileAttachment;
	}
}