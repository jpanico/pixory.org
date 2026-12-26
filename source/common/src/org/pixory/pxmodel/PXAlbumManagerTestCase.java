// $Id: PXAlbumManagerTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import java.io.File;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXAlbumManagerTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXAlbumManagerTestCase.class);

	public PXAlbumManagerTestCase(String name)
	{
		super( name);
	}

	public void testManager() throws Exception
	{
		File anAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent anAlbumContent = PXAlbumManager.getInstance().lockAlbumContentAtPath(
			anAlbumDirectory);

		assertNotNull( anAlbumContent);

		AlbumGrabberThread aTestThread = new AlbumGrabberThread();

		aTestThread.start();
		Thread.yield();
		Thread.sleep( 2000);

		assertTrue( aTestThread.isAlive());

		PXAlbumManager.getInstance().releaseAlbumContent( anAlbumContent);

		Thread.yield();
		Thread.sleep( 2000);
		assertTrue( !aTestThread.isAlive());
	}

	private class AlbumGrabberThread extends Thread
	{

		public void run()
		{
			File anAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
			PXAlbum anAlbum = PXAlbumManager.getInstance().lockAlbumContentAtPath(
				anAlbumDirectory);

			assertNotNull( anAlbum);
		}
	}
}