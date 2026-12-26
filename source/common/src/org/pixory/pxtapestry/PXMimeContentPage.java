// $Id: PXMimeContentPage.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import java.io.BufferedInputStream;
import java.io.OutputStream;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.AbstractPage;
import org.apache.tapestry.IMarkupWriter;
import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.engine.NullWriter;
import org.apache.tapestry.request.RequestContext;

/**
 * This page does not render "Markup" in a strict sense, so MarkupWriter is
 * ignored
 */
public class PXMimeContentPage extends AbstractPage implements IPage
{
	private static final Log LOG = LogFactory.getLog( PXMimeContentPage.class);

	private static final String CONTENT_DISPOSITION_KEY = "Content-Disposition";

	IRequestCycle _requestCycle;
	PXMimeContent _mimeContent;

	public PXMimeContentPage(PXMimeContent mimeContent)
	{
		if (mimeContent != null)
		{
			_mimeContent = mimeContent;
		}
		else
		{
			String aMessage = "PXMimeContentPage does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	public PXMimeContent getMimeContent()
	{
		return _mimeContent;
	}

	public IMarkupWriter getResponseWriter(OutputStream out)
	{
		return NullWriter.getSharedInstance();
	}

	public void renderPage(IMarkupWriter writer, IRequestCycle cycle)
	{
		LOG.debug( "rendering...");

		try
		{
			RequestContext aRequestContext = cycle.getRequestContext();
			HttpServletResponse aResponse = aRequestContext.getResponse();
			PXMimeContent aMimeContent = this.getMimeContent();
			BufferedInputStream anInStream = new BufferedInputStream(
				aMimeContent.getInputStream());
			OutputStream anOutStream = aResponse.getOutputStream();

			aResponse.setContentType( aMimeContent.getMimeType());
			aResponse.setHeader(
				CONTENT_DISPOSITION_KEY,
				aMimeContent.getContentDisposition());
			aResponse.setContentLength( aMimeContent.getLength());

			int aByte = -1;
			while ((aByte = anInStream.read()) != -1)
			{
				anOutStream.write( aByte);
			}
			aResponse.flushBuffer();

			aMimeContent.close();
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

}