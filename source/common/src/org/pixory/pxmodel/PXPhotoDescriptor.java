package org.pixory.pxmodel;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXPhotoDescriptor extends PhotoDescriptor
{
	private static final Log LOG = LogFactory.getLog( PXPhotoDescriptor.class);

	public PXPhotoDescriptor()
	{
		super();

		LOG.info( "descriptor");
	}

}