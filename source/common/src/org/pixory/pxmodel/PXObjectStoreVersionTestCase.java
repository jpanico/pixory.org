// $Id: PXObjectStoreVersionTestCase.java,v 1.2 2004/11/16 15:29:38 jpanico Exp
// $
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

import java.util.List;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXObjectStoreVersionTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXObjectStoreVersionTestCase.class);

	public PXObjectStoreVersionTestCase(String name)
	{
		super( name);
	}

	protected void setUp() throws Exception
	{
		PXModelTestSuite.doSetUp();
	}

	protected void tearDown() throws Exception
	{
		try
		{
			PXModelTestSuite.doTearDown();
		}
		catch (Throwable t)
		{
			LOG.warn( t);
		}
	}

	public void testVersion0() throws Exception
	{
		PXObjectStoreVersion aVersion = PXObjectStoreVersion.getVersion( new Integer(
			0));
		List someClasses = aVersion.getAddedPersistentClasses();

		assertNotNull( someClasses);
		assertEquals( 1, someClasses.size());
		assertEquals( PXAlbumFace.class, someClasses.get( 0));
	}

	public void testNullDB() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.setupNullObjectStore();

		Integer aSchemaVersion = PXObjectStoreVersion.getDatabaseVersionNumber( anObjectStore);

		assertEquals( new Integer( -1), aSchemaVersion);

	}

	public void testStoreVersions() throws Exception
	{
		List allVersions = PXObjectStoreVersion.getAllVersions();

		assertNotNull( allVersions);
		assertEquals( 4, allVersions.size());

		PXObjectStoreVersion theZeroVersion = PXObjectStoreVersion.getVersion( new Integer(
			0));

		assertEquals( 0, theZeroVersion.getVersionNumber().intValue());

		List someVersions = PXObjectStoreVersion.getVersionsBetween( null, null);

		assertNotNull( someVersions);
		assertEquals( 4, someVersions.size());

		someVersions = PXObjectStoreVersion.getVersionsBetween(
			new Integer( 4),
			new Integer( 5));
		assertNull( someVersions);
	}

}