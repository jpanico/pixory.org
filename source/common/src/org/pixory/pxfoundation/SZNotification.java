// $Id: SZNotification.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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
//	===========================================================================
//
//	Title: SZNotification.java
//	Description: [ Description ]
//	Author: Rapha&#8216;l Szwarc &lt;zoe_info@mac.com&gt;
//	Creation Date: Mon Sep 17 2001
//	Legal: Copyright (C) 2001-2002 Rapha&#8216;l Szwarc
//	
//	This file contains Original Code and/or Modifications of Original Code
//	as defined in and that are subject to the Rapha&#8216;l Szwarc Public Source
//	License Version 1.0 (the 'License'). You may not use this file except in
//	compliance with the License.
//
//	Please obtain a copy of the License at &lt;zoe_info@mac.com&gt; and read it
//	before using this file.
//	
//	The Original Code and all software distributed under the License are
//	distributed on an 'AS IS' basis, WITHOUT WARRANTY OF ANY KIND, EITHER
//	EXPRESS OR IMPLIED, AND Rapha&#8216;l Szwarc HEREBY DISCLAIMS ALL SUCH
// WARRANTIES,
//	INCLUDING WITHOUT LIMITATION, ANY WARRANTIES OF MERCHANTABILITY, FITNESS
//	FOR A PARTICULAR PURPOSE, QUIET ENJOYMENT OR NON-INFRINGEMENT.
//	
//	Please see the License for the specific language governing rights and
//	limitations under the License.
//
//	---------------------------------------------------------------------------
//

// 13/7.02 -- added synchronous flag and ditched WeakHashmap-- jpanico

package org.pixory.pxfoundation;



import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.lang.ref.Reference;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;



public final class SZNotification extends Object implements Externalizable, Comparable
{
	 private static final Log LOG = LogFactory.getLog( SZNotification.class);


//	===========================================================================
//	Constant(s)
//	---------------------------------------------------------------------------

//	===========================================================================
//	Class variable(s)
//	---------------------------------------------------------------------------

//	===========================================================================
//	Instance variable(s)
//	---------------------------------------------------------------------------

	private String	_name = null;
	private Object	_object = null;
	private Map	_userInfo = null;

//	===========================================================================
//	Constructor method(s)
//	---------------------------------------------------------------------------

	protected SZNotification()
	{
		super();
	}
	
	public SZNotification(String aName, Object anObject, Map anUserInfo)
	{
		this();
		
		if ( aName != null )
		{
			this.setName( aName );
			this.setObject( anObject );
			this.setUserInfo( anUserInfo );
		}
		else
		{
			throw new IllegalArgumentException( "SZNotification: null name." );
		}
	}

//	===========================================================================
//	Class method(s)
//	---------------------------------------------------------------------------

//	===========================================================================
//	Instance method(s)
//	---------------------------------------------------------------------------

	public String name()
	{
		return _name;
	}
	
	private void setName(String aValue)
	{
		_name = aValue;
	}

	public Object object()
	{
		return _object;
	}
	
	private void setObject(Object aValue)
	{
		_object = aValue;
	}

	public Map userInfo()
	{
		return _userInfo;
	}
	
	private void setUserInfo(Map aValue)
	{
		_userInfo = aValue;
	}

	public int hashCode()
	{
		return this.name().hashCode();
	}
	
	public boolean equals(Object anObject)
	{
		if ( this == anObject )
		{
			return true;
		}
		
		if ( ( anObject instanceof SZNotification ) == true )
		{
			SZNotification	anotherNotification = (SZNotification) anObject;
		
			if ( this.name().equals( anotherNotification.name() ) == true )
			{
				Object	aNotificationObject = this.object();
				Object	anotherNotificationObject = anotherNotification.object();
				Map	anUserInfo = this.userInfo();
				Map	anotherUserInfo = anotherNotification.userInfo();
				
				if ( ( aNotificationObject != null ) &&
					( aNotificationObject.equals( anotherNotificationObject ) == false ) )
				{
					return false;
				}
			
				if ( ( anUserInfo != null ) &&
					( anUserInfo.equals( anotherUserInfo ) == false ) )
				{
					return false;
				}
			
				return true;
			}
		}
		
		return false;
	}
	
	public String toString()
	{
		return this.name();
	}

//	===========================================================================
//	Externalizable method(s)
//	---------------------------------------------------------------------------

	public void writeExternal(ObjectOutput anOutputStream) throws IOException
	{
		anOutputStream.writeObject( this.name() );
		anOutputStream.writeObject( this.object() );
		anOutputStream.writeObject( this.userInfo() );
	}

	public void readExternal(ObjectInput anInputStream) throws IOException, ClassNotFoundException
	{
		this.setName( (String) anInputStream.readObject() );
		this.setObject( anInputStream.readObject() );
		this.setUserInfo( (Map) anInputStream.readObject() );
	}

//	===========================================================================
//	Comparable method(s)
//	---------------------------------------------------------------------------

	public int compareTo(Object anObject)
	{
		if ( anObject != null )
		{
			if ( ( anObject instanceof SZNotification ) == true )
			{
				return this.name().compareTo( ( (SZNotification) anObject ).name() );
			}

			throw new IllegalArgumentException( "SZNotification.compareTo: '" + anObject.getClass().getName() + "' not instance of '" + SZNotification.class + "'." );
		}
		
		throw new IllegalArgumentException( "SZNotification.compareTo: null object." );
	}

//	===========================================================================
//	Observer method(s)
//	---------------------------------------------------------------------------

	public static interface Observer
	{
	
		void notify(SZNotification aNotification);
	
	}
	
//	===========================================================================
//	Center method(s)
//	---------------------------------------------------------------------------

	public static final class Center extends Object
	{
	 private static final Log LOG = LogFactory.getLog( Center.class);

	
		private static final Center	_defaultCenter = new Center();
		
		private final Map		_map = new HashMap();		
		
		public static Center defaultCenter()
		{
			return _defaultCenter;
		}
				
		private synchronized void registerObserverWithKey(Observer anObserver, Object aKey, String aName, Object anObject)
		{
			LOG.debug( "center: " + this + " anObserver: " + anObserver + " aKey: " + aKey + " aName: " + aName + " anObject: " + anObject);
			LOG.debug( "classloader: " + this.getClass().getClassLoader());

			if ( anObserver != null )
			{
				if ( aKey != null )
				{
					Collection	aCollection = (Collection) _map.get( aKey );
					
					if ( aCollection == null )
					{
						aCollection = new HashSet();
						
						_map.put( aKey, aCollection );
					}
					
					aCollection.add( new Entry( anObserver, aName, anObject ) );
					
					return;
				}
			}

			throw new IllegalArgumentException( "SZNotification.Center.registerObserverForNotificationName: null observer." );
		}
		
		public void addObserver(Observer anObserver, String aName, Object anObject)
		{
			if ( anObserver != null )
			{
				if ( aName != null )
				{
					this.registerObserverWithKey( anObserver, aName, aName, anObject );
				}
				
				if ( anObject != null )
				{
					this.registerObserverWithKey( anObserver, anObject, aName, anObject );
				}
				
				if ( ( aName == null ) && ( anObject == null ) )
				{
					this.registerObserverWithKey( anObserver, SZNull.nullValue(), aName, anObject );
				}
				
				return;
			}
			
			throw new IllegalArgumentException( "SZNotification.Center.addObserver: null observer." );
		}
		
		private synchronized void unregisterObserverWithKey(Observer anObserver, Object aKey, String aName, Object anObject)
		{
			if ( anObserver != null )
			{
				if ( aKey != null )
				{
					Collection	aCollection = (Collection) _map.get( aKey );
					
					if ( ( aCollection != null ) && ( aCollection.isEmpty() == false ) )
					{
						Entry		anObserverEntry = new Entry( anObserver, aName, anObject );
						Collection	someEntries = new ArrayList();
					
						for ( Iterator anIterator = aCollection.iterator(); anIterator.hasNext(); )
						{
							Entry	anEntry = (Entry) anIterator.next();
							
							if ( ( anEntry.isValid() == false ) || ( anObserverEntry.equals( anEntry ) == true ) )
							{
								someEntries.add( anEntry );
							}
						}

						if ( someEntries.isEmpty() == false )
						{
							aCollection.removeAll( someEntries );
						}
					}
					
					return;
				}
			}

			throw new IllegalArgumentException( "SZNotification.Center.registerObserverForNotificationName: null observer." );
		}
		
		public void removeObserver(Observer anObserver, String aName, Object anObject)
		{
			if ( anObserver != null )
			{
				if ( aName != null )
				{
					this.unregisterObserverWithKey( anObserver, aName, aName, anObject );
				}
				
				if ( anObject != null )
				{
					this.unregisterObserverWithKey( anObserver, anObject, aName, anObject );
				}
				
				if ( ( aName == null ) && ( anObject == null ) )
				{
					this.unregisterObserverWithKey( anObserver, SZNull.nullValue(), aName, anObject );
				}
				
				return;
			}
			
			throw new IllegalArgumentException( "SZNotification.Center.removeObserver: null observer." );
		}
		
		private synchronized Collection observersForKey(Object aKey, String aName, Object anObject)
		{
			LOG.debug( " aKey: " + aKey + " aName: " + aName + " anObject: " + anObject);

			if ( aKey != null )
			{
				Collection	aCollection = (Collection) _map.get( aKey );
				
				if ( aCollection != null )
				{
					Collection	someEntries = new ArrayList();
					Collection	someObservers = new ArrayList();

					for ( Iterator anIterator = aCollection.iterator(); anIterator.hasNext(); )
					{
						Entry	anEntry = (Entry) anIterator.next();
					
						if ( anEntry.isValid() == true )
						{
							Observer	anObserver = anEntry.accepts( aName, anObject );
							
							if ( anObserver != null )
							{
								someObservers.add( anObserver );
							}
						}
						else
						{
							someEntries.add( anEntry );
						}
					}

					if ( someEntries.isEmpty() == false )
					{
						aCollection.removeAll( someEntries );
					}
					
					if ( someObservers.isEmpty() == false )
					{
						return someObservers;
					}
				}
				
				return null;
			}
			
			throw new IllegalArgumentException( "SZNotification.Center.observersForKey: null observer." );
		}
		
		public void postNotification(SZNotification aNotification)
		{
			this.postNotification( aNotification, true);
		}
		
		public void postNotification(SZNotification aNotification, boolean synchronous)
		{
			if ( aNotification != null )
			{
				String		aName = aNotification.name();
				Object		anObject = aNotification.object();
				Collection	aCollection = new HashSet();
			
				if ( aName != null )
				{
					Collection	someObservers = this.observersForKey( aName, aName, anObject );
					
					if ( someObservers != null )
					{
						aCollection.addAll( someObservers );
					}
				}
				
				if ( anObject != null )
				{
					Collection	someObservers = this.observersForKey( anObject, aName, anObject );
					
					if ( someObservers != null )
					{
						aCollection.addAll( someObservers );
					}
				}
				
				{
					Collection	someObservers = this.observersForKey( SZNull.nullValue(), aName, anObject );
					
					if ( someObservers != null )
					{
						aCollection.addAll( someObservers );
					}
				}
				
				LOG.debug( "center: " + this + " all observers: " + aCollection);
				LOG.debug( "center: " + this + "observer count: " + aCollection.size());
				LOG.debug( "classloader: " + this.getClass().getClassLoader());
				
				if ( aCollection.isEmpty() == false )
				{
					Task	aTask = new Task( aCollection, aNotification );
					
					if( synchronous )
					{
						aTask.run();
					}
					else
					{
						Thread	aThread = new Thread( aTask, aTask.getClass().getName() );
						
						aThread.setDaemon( true );
						aThread.setPriority( Thread.MIN_PRIORITY );
						aThread.start();
					}
				}
				return;
			}
			
			throw new IllegalArgumentException( "SZNotification.Center.postNotification: null notification." );
		}
		
	}

//	===========================================================================
//	Entry method(s)
//	---------------------------------------------------------------------------

	private static final class Entry extends Object
	{
	 private static final Log LOG = LogFactory.getLog( Entry.class);

		private int		_hashCode = 0;
		private Reference	_observer = null;
		private String		_name = null;
		private Reference	_object = null;
	
		private Entry(Observer anObserver, String aName, Object anObject)
		{
			super();
			
			this.setObserver( anObserver );
			this.setName( aName );
			this.setObject( anObject );
		}
		
		private Observer observer()
		{
			if ( _observer != null )
			{
				return (Observer) _observer.get();
			}
			
			return null;
		}
		
		private void setObserver(Observer aValue)
		{
			if ( aValue != null )
			{
				_observer = new WeakReference( aValue );
				
				_hashCode = _observer.hashCode();
			}
		}
		
		private String name()
		{
			return _name;
		}
		
		private void setName(String aValue)
		{
			_name = aValue;
		}
		
		private Object object()
		{
			if ( _object != null )
			{
				return _object.get();
			}
			
			return null;
		}
		
		private void setObject(Object aValue)
		{
			if ( aValue != null )
			{
				_object = new WeakReference( aValue );
			}
		}
		
		public int hashCode()
		{
			return _hashCode;
		}
		
		public boolean equals(Object anObject)
		{
			if ( this == anObject )
			{
				return true;
			}
			
			if ( ( anObject instanceof Entry ) == true )
			{
				Observer	anObserver = this.observer();
				Entry		anotherEntry = (Entry) anObject;
				Observer	anotherObserver = anotherEntry.observer();
				
				 if ( (  anObserver != null ) && 
					( anObserver.equals( anotherObserver ) == true ) )
				 {
					String	aName = this.name();
					String	anotherName = anotherEntry.name();
					Object	anEntryObject = this.object();
					Object	anotherEntryObject = anotherEntry.object();
					
					if ( (  aName != null ) && 
						( aName.equals( anotherName ) == false ) )
					{
						return false;
					}
					
					if ( (  anEntryObject != null ) && 
						( anEntryObject.equals( anotherEntryObject ) == false ) )
					{
						return false;
					}
					
					return true;
				 }
			}
		
			return false;
		}
		
		private boolean isValid()
		{
			Observer	anObserver = this.observer();
			
			if ( anObserver != null )
			{
				return true;
			}
			
			return false;
		}
		
		private Observer accepts(String aName, Object anObject)
		{
			Observer	anObserver = this.observer();
			
			if ( anObserver != null )
			{
				String	anEntryName = this.name();
				Object	anEntryObject = this.object();
			
				if ( ( anEntryName == null ) && ( anEntryObject == null ) )
				{
					return anObserver;
				}
				else
				if ( ( anEntryName != null ) && ( anEntryObject != null ) )
				{
					if ( ( anEntryName.equals( aName ) == true ) &&
						( anEntryObject.equals( anObject ) == true ) )
					{
						return anObserver;
					}
				}
				else
				if ( anEntryName != null )
				{
					if ( anEntryName.equals( aName ) == true )
					{
						return anObserver;
					}
				}
				else
				if ( anEntryObject != null )
				{
					if ( anEntryObject.equals( anObject ) == true )
					{
						return anObserver;
					}
				}
			}
			
			return null;
		}
	}
	
//	===========================================================================
//	Task method(s)
//	---------------------------------------------------------------------------

	private static final class Task extends Object implements Runnable
	{
	 private static final Log LOG = LogFactory.getLog( Task.class);

		private Collection	_observers = null;
		private SZNotification	_notification = null;
	
		private Task(Collection someObservers, SZNotification aNotification)
		{
			super();
			
			this.setObservers( someObservers );
			this.setNotification( aNotification );
		}
	
		private Collection observers()
		{
			return _observers;
		}
		
		private void setObservers(Collection aValue)
		{
			_observers = aValue;
		}
		
		private SZNotification notification()
		{
			return _notification;
		}
		
		private void setNotification(SZNotification aValue)
		{
			_notification = aValue;
		}
		
		public void run()
		{
			SZNotification	aNotification = this.notification();
		
			for ( Iterator anIterator = this.observers().iterator(); anIterator.hasNext(); )
			{
				Observer	anObserver = (Observer) anIterator.next();
				
				anObserver.notify( aNotification );
			}
		}
		
	}
	
}
