// $Id: PXExternalPageUtility.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.Tapestry;
import org.apache.tapestry.engine.ExternalService;
import org.apache.tapestry.engine.ILink;

public class PXExternalPageUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXExternalPageUtility.class);

	private PXExternalPageUtility()
	{
	}

	public static String getUrlForExternalPage(
		String pageName_,
		Object[] externalParameters_,
		IRequestCycle cycle_)
	{
		String getUrl = null;

		if ((pageName_ != null) && (cycle_ != null))
		{
			// one for the page name
			int aServiceParameterCount = 1;

			if (externalParameters_ != null)
			{
				aServiceParameterCount += externalParameters_.length;
			}

			Object[] someServiceParameters = new Object[aServiceParameterCount];

			someServiceParameters[0] = pageName_;

			if (externalParameters_ != null)
			{
				for (int i = 0; i < externalParameters_.length; i++)
				{
					someServiceParameters[i + 1] = externalParameters_[i];
				}
			}

			ExternalService theService = (ExternalService) cycle_.getEngine().getService(
				Tapestry.EXTERNAL_SERVICE);

			ILink aLink = theService.getLink( cycle_, null, someServiceParameters);

			if (aLink != null)
			{
				getUrl = aLink.getAbsoluteURL();
			}
		}
		return getUrl;
	}
}