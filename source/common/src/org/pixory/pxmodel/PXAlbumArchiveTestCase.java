// $Id: PXAlbumArchiveTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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
import java.util.Locale;
import java.util.Map;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXAlbumArchiveTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXAlbumArchiveTestCase.class);

	public PXAlbumArchiveTestCase(String name)
	{
		super( name);
	}

	public void testDescription() throws Exception
	{
		File testAlbumDirectory = PXModelTestSuite.getTestAlbumDirectory();
		PXAlbumContent albumContent = PXAlbumContent.albumAtPath( testAlbumDirectory);
		PXAlbumArchive archive = new PXAlbumArchive( albumContent);
		Map archiveDescription = archive.getDescriptionMap( Locale.getDefault());

		assertNotNull( archiveDescription);

		LOG.debug( "archiveDescription: " + archiveDescription);

		assertEquals( "3", archiveDescription.get( "# images"));
		assertEquals( "'test.album.zip'", archiveDescription.get( "archive name"));

		String localizedKey = archive.getLocalizedDescriptionKey(
			PXAlbumArchive.DESCRIPTION_ARCHIVE_NAME_KEY,
			Locale.getDefault());

		assertEquals( "archive name", localizedKey);
		assertEquals(
			"'test.album.zip'",
			archive.getDescriptionValue( PXAlbumArchive.DESCRIPTION_ARCHIVE_NAME_KEY));
	}

}