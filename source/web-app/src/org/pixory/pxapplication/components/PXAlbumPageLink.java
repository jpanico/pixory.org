//$Id: PXAlbumPageLink.java,v 1.1 2004/11/23 04:10:35 jpanico Exp $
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

package org.pixory.pxapplication.components;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.engine.ILink;
import org.apache.tapestry.link.AbstractLinkComponent;
import org.apache.tapestry.link.DefaultLinkRenderer;
import org.apache.tapestry.link.ILinkRenderer;

/**
 *  
 */

public abstract class PXAlbumPageLink extends AbstractLinkComponent
{
	private static final Log LOG = LogFactory.getLog( PXAlbumPageLink.class);

	/**
	 * must implement this; no super imp.
	 */
	public ILink getLink(IRequestCycle cycle_)
	{
		ILink getLink = null;
		PXAlbumPageService service = (PXAlbumPageService) cycle_.getEngine().getService(
			PXAlbumPageService.NAME);

		if (service != null)
		{
			getLink = service.getLink(
				cycle_,
				this,
				this.getTargetPage(),
				this.getListenerMethodName(),
				this.getAlbumId(),
				this.getAlbumPageNumber(),
				this.getForceWan());
		}
		return getLink;
	}

	//	private static Object[] constructServiceParameters(Object parameterValue_)
	//	{
	//		Object[] constructServiceParameters = null;
	//
	//		if (parameterValue_ != null)
	//		{
	//			if (parameterValue_ instanceof Object[])
	//			{
	//				constructServiceParameters = (Object[]) parameterValue_;
	//			}
	//			else if (parameterValue_ instanceof List)
	//			{
	//				constructServiceParameters = ((List) parameterValue_).toArray();
	//			}
	//			else
	//			{
	//				constructServiceParameters = new Object[] { parameterValue_ };
	//			}
	//		}
	//		return constructServiceParameters;
	//	}

	public abstract String getTargetPage();

	//	public abstract Object getParameters();

	public abstract String getListenerMethodName();

	public abstract String getAlbumId();

	public abstract Integer getAlbumPageNumber();

	public abstract boolean getForceWan();

	/**
	 * no component parameter is hooked up to this bean property
	 */
	public ILinkRenderer getRenderer()
	{
		return DefaultLinkRenderer.SHARED_INSTANCE;
	}

	/**
	 * no component parameter is hooked up to this bean property, so this is
	 * ignored
	 */
	public void setRenderer(ILinkRenderer renderer_)
	{
	}

}