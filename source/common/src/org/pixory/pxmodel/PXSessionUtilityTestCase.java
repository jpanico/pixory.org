// $Id: PXSessionUtilityTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import junit.framework.TestCase;
import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXUUIDHexGenerator;

public class PXSessionUtilityTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXSessionUtilityTestCase.class);

	public PXSessionUtilityTestCase(String name)
	{
		super( name);
	}

	public void testGetObjects() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();

		Session aSession = anObjectStore.getThreadSession();

		PXAlbumFace album0 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		album0.setPath( "album0");
		album0.setName( "album0");

		PXAlbumFace album1 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		album1.setPath( "album1");
		album1.setName( "album1");

		PXAlbumFace album2 = new PXAlbumFace(
			PXUUIDHexGenerator.getDefaultGenerator().generate());
		album2.setPath( "album2");
		album2.setName( "album2");

		Transaction aTransaction = aSession.beginTransaction();

		aSession.save( album0);
		aSession.save( album1);
		aSession.save( album2);

		aTransaction.commit();

		anObjectStore.closeThreadSession();

		Set someIds = new HashSet();

		someIds.add( album0.getId());
		someIds.add( album1.getId());

		aSession = anObjectStore.getThreadSession();

		Collection someAlbums = PXSessionUtility.getObjectsForIds(
			aSession,
			PXAlbumFace.class,
			someIds);

		assertNotNull( someAlbums);
		assertEquals( 2, someAlbums.size());
		assertTrue( someAlbums.contains( album0));
		assertTrue( someAlbums.contains( album1));
		assertTrue( !someAlbums.contains( album2));

		anObjectStore.closeThreadSession();
	}

}