// $Id: SZNotificationTestCase.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

import junit.framework.TestCase;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class SZNotificationTestCase extends TestCase implements
	SZNotification.Observer
{
	private static final Log LOG = LogFactory.getLog( SZNotificationTestCase.class);

	private String _notifiedName;

	public SZNotificationTestCase(String name)
	{
		super( name);
	}

	public void notify(SZNotification aNotification)
	{

		try
		{
			Thread.sleep( 250);
		}
		catch (Exception anException)
		{
			//eat it
		}

		if ((_notifiedName != null)
			&& (_notifiedName.equals( aNotification.name())))
		{
			_notifiedName = null;
		}
		else
		{
			_notifiedName = aNotification.name();
		}
	}

	public void testSynchronousNotification()
	{
		String aNotificationName = "MyNotification";
		SZNotification aNotification = new SZNotification(
			aNotificationName,
			null,
			null);

		SZNotification.Center.defaultCenter().addObserver(
			this,
			aNotificationName,
			null);

		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification( aNotification);

		assertEquals( aNotificationName, _notifiedName);

		SZNotification.Center.defaultCenter().removeObserver(
			this,
			aNotificationName,
			null);
		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification( aNotification);
		assertNull( _notifiedName);

		// should do nothing
		SZNotification.Center.defaultCenter().removeObserver(
			this,
			aNotificationName,
			null);
		SZNotification.Center.defaultCenter().addObserver( this, null, null);
		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification( aNotification);
		assertEquals( aNotificationName, _notifiedName);

		SZNotification.Center.defaultCenter().removeObserver(
			this,
			aNotificationName,
			null);
		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification( aNotification);
		assertEquals( aNotificationName, _notifiedName);

		SZNotification.Center.defaultCenter().removeObserver( this, null, null);
		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification( aNotification);
		assertNull( _notifiedName);

		SZNotification.Center.defaultCenter().addObserver(
			this,
			aNotificationName,
			null);
		aNotification = new SZNotification( "Random", this, null);
		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification( aNotification);
		assertNull( _notifiedName);
	}

	/**
	 * This guy relies on timing considerations. Strictly speaking, is not
	 * guaranteed to work, but would be a little surprising if it didn't
	 */
	public void testASynchronousNotification()
	{
		String aNotificationName = "MyNotification";
		SZNotification aNotification = new SZNotification(
			aNotificationName,
			null,
			null);

		SZNotification.Center.defaultCenter().addObserver(
			this,
			aNotificationName,
			null);

		_notifiedName = null;
		SZNotification.Center.defaultCenter().postNotification(
			aNotification,
			false);
		assertNull( _notifiedName);

		for (int i = 0; i < 5; i++)
		{
			try
			{
				Thread.sleep( 500);
				if (_notifiedName != null)
				{
					break;
				}
			}
			catch (InterruptedException anException)
			{
			}
		}

		assertEquals( aNotificationName, _notifiedName);
	}
}