// $Id: PXConfigurationAttributeTestCase.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import java.util.List;

import junit.framework.TestCase;
import net.sf.hibernate.Criteria;
import net.sf.hibernate.Session;
import net.sf.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 */
public class PXConfigurationAttributeTestCase extends TestCase
{
	private static final Log LOG = LogFactory.getLog( PXConfigurationAttributeTestCase.class);

	public PXConfigurationAttributeTestCase(String name)
	{
		super( name);
	}

	/**
	 * see that the PXObjectStoreVersion1 performed DML installation properly
	 */
	public void testVersion1Dml() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.createSession();
		Criteria aCriteria = aSession.createCriteria( PXConfigurationAttribute.class);

		// we should start out life with reference Entity ConfigurationAttribute
		// populated
		List someAttributes = aCriteria.list();

		assertNotNull( someAttributes);
		assertEquals( 6, someAttributes.size());

		aSession.close();
	}

	public void testAttributeUniqueing() throws Exception
	{
		PXObjectStore anObjectStore = PXModelTestSuite.getLatestObjectStore();
		Session aSession = anObjectStore.createSession();

		PXConfigurationValue aConfigValue = new PXConfigurationValue();

		aConfigValue.setAttribute( PXConfigurationAttribute.IMAGE_ROOT);
		aConfigValue.setStringValue( "f:\\images");

		Transaction aTransaction = aSession.beginTransaction();
		aSession.save( aConfigValue);
		//aSession.save(PXConfigurationAttribute.IMAGE_ROOT);

		aTransaction.commit();
		aSession.close();

		aSession = anObjectStore.createSession();
		Criteria aCriteria = aSession.createCriteria( PXConfigurationValue.class);

		List someObjects = aCriteria.list();

		assertNotNull( someObjects);
		assertEquals( 1, someObjects.size());
		aConfigValue = (PXConfigurationValue) someObjects.iterator().next();

		assertEquals(
			PXConfigurationAttribute.IMAGE_ROOT,
			aConfigValue.getAttribute());

		aSession.close();

		aSession = anObjectStore.createSession();

		aConfigValue.setAttribute( PXConfigurationAttribute.IMAGE_ROOT);
		aConfigValue.setStringValue( "f:\\newnewnew");

		aTransaction = aSession.beginTransaction();

		aSession.save( aConfigValue);
		aSession.saveOrUpdate( PXConfigurationAttribute.IMAGE_ROOT);

		aTransaction.commit();
		aSession.close();

		aSession = anObjectStore.createSession();
		aCriteria = aSession.createCriteria( PXConfigurationAttribute.class);

		someObjects = aCriteria.list();

		assertNotNull( someObjects);
		assertEquals( 6, someObjects.size());

		aSession.close();
	}

}