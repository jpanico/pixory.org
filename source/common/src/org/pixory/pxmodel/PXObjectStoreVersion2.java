// $Id: PXObjectStoreVersion2.java,v 1.2 2005/02/05 02:29:39 jpanico Exp $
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

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 */
public class PXObjectStoreVersion2 extends PXObjectStoreVersion
{
	private static final Log LOG = LogFactory.getLog( PXObjectStoreVersion2.class);

	private static PXObjectStoreVersion2 _instance = new PXObjectStoreVersion2();

	private List _addedPersistentClasses = Arrays.asList( new Object[] {
		PXInvitation.class,
		PXInvitationRecipient.class,
		PXShare.class,
		PXShareMethod.class });

	private PXObjectStoreVersion2()
	{
	}

	public static PXObjectStoreVersion2 getInstance()
	{
		return _instance;
	}

	List getAddedPersistentClasses()
	{
		return _addedPersistentClasses;
	}

	protected void applyDML(PXObjectStore objectStore)
	{

		try
		{
			this.ensureShareMethods( objectStore);
			this.ensureAlbumShareMethods( objectStore);
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	private void ensureShareMethods(PXObjectStore objectStore)
		throws HibernateException, PXObjectStoreException
	{
		PXShareMethod[] theMethods = PXShareMethod.SHARE_METHODS;

		Session aSession = objectStore.createSession();
		Transaction aTransaction = aSession.beginTransaction();
		for (int i = 0; i < theMethods.length; i++)
		{
			aSession.save( theMethods[i]);
		}

		aTransaction.commit();
		aSession.close();
	}

	/**
	 * This version transitions from simple isPublic property to the shareMethod
	 * relationship. To ensure that all queries work against values currently in
	 * db, we need to populate shareMethod field in the db. Because of the
	 * implemention of getShareMethod, simply invoking the method and then
	 * resaving the AlbumFace should produce the correct value in the db.
	 */
	private void ensureAlbumShareMethods(PXObjectStore objectStore)
		throws HibernateException, PXObjectStoreException
	{
		Session aSession = objectStore.createSession();

		String findQuery = "from org.pixory.pxmodel.PXAlbumFace as album";
		List someAlbums = aSession.createQuery(findQuery).list();

		if ((someAlbums != null) && (someAlbums.size() > 0))
		{
			Transaction aTransaction = aSession.beginTransaction();
			Iterator anAlbumIterator = someAlbums.iterator();
			while (anAlbumIterator.hasNext())
			{
				PXAlbumFace anAlbum = (PXAlbumFace) anAlbumIterator.next();
				anAlbum.getShareMethod();
			}
			aTransaction.commit();
		}

		aSession.close();
	}
}