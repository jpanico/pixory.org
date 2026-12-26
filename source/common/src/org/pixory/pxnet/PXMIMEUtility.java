// $Id: PXMIMEUtility.java,v 1.1 2004/11/23 03:47:11 jpanico Exp $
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

import java.util.HashMap;
import java.util.Map;

import javax.mail.internet.ContentType;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXMIMEUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXMIMEUtility.class);

	public static final String TEXT_MIME_TYPE = "text/plain";
	public static final String HTML_MIME_TYPE = "text/html";

	private static Map _mimeTypeMap;

	private PXMIMEUtility()
	{
	}

	/** @return null if the thing can't be parsed for whatever reason */
	public static String getSubType(String mimeType)
	{
		String getSubType = null;

		if (mimeType != null)
		{
			try
			{
				ContentType aContentType = new ContentType( mimeType);

				getSubType = aContentType.getSubType();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return getSubType;
	}

	public static String getMIMETypeForFormat(String format)
	{
		String getMIMEType = null;

		if (format != null)
		{
			Map aMimeTypeMap = getMIMETypeMap();
			if (aMimeTypeMap != null)
			{
				String aLowerFormat = format.toLowerCase();

				getMIMEType = (String) aMimeTypeMap.get( aLowerFormat);
			}
		}
		return getMIMEType;
	}

	private static Map getMIMETypeMap()
	{
		if (_mimeTypeMap == null)
		{
			_mimeTypeMap = new HashMap();

			_mimeTypeMap.put( "jpg", "image/jpeg");
			_mimeTypeMap.put( "jpeg", "image/jpeg");
			_mimeTypeMap.put( "gif", "image/gif");
			_mimeTypeMap.put( "png", "image/png");
		}
		return _mimeTypeMap;
	}
}