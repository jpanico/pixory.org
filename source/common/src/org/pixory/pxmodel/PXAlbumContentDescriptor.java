package org.pixory.pxmodel;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXAlbumContentDescriptor extends PhotoAlbumDescriptor
{
	private static final Log LOG = LogFactory.getLog( PXAlbumContentDescriptor.class);

	public PXAlbumContentDescriptor()
	{
		super();

		LOG.debug( "descriptor");
	}

}