//$Id: PXFtpConnectionManager.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

// originally from circa 2001 version of  ranab.server.ftp;
package org.pixory.pxftp;

import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * these are one-shots. After disposed, they are used up and don't do anything
 */
public class PXFtpConnectionManager extends Object
{
	private static final Log LOG = LogFactory.getLog( PXFtpConnectionManager.class);

	private static PXFtpConnectionManager _instance;

	private List _connections = new ArrayList();
	private boolean _isDisposed;

	public static synchronized PXFtpConnectionManager getInstance()
	{
		if (_instance == null)
		{
			_instance = new PXFtpConnectionManager();
		}
		return _instance;
	}

	public PXFtpConnection createConnection(Socket controlSocket)
	{
		PXFtpConnection createConnection = null;

		if ((!_isDisposed) && (controlSocket != null))
		{
			createConnection = new PXFtpConnection( controlSocket);

			synchronized (_connections)
			{
				_connections.add( createConnection);
			}
		}
		return createConnection;
	}

	/**
	 * Get connection object
	 */
	private PXFtpConnection getConnection(String sessionId)
	{
		PXFtpConnection getConnection = null;

		if ((!_isDisposed) && (sessionId != null))
		{
			synchronized (_connections)
			{
				for (Iterator aConnIterator = _connections.iterator(); aConnIterator.hasNext();)
				{
					PXFtpConnection aConnection = (PXFtpConnection) aConnIterator.next();
					if (aConnection != null)
					{
						if (sessionId.equals( aConnection.getSessionId()))
						{
							getConnection = aConnection;
							break;
						}
					}
				}
			}
		}
		return getConnection;
	}

	/**
	 * Close ftp connection for this session id.
	 */
	public void closeConnection(String sessionId)
	{
		if ((!_isDisposed) && (sessionId != null))
		{
			PXFtpConnection aConnection = null;
			synchronized (_connections)
			{
				aConnection = getConnection( sessionId);
				if (aConnection != null)
				{
					_connections.remove( aConnection);
				}
			}

			// close connection
			if (aConnection != null)
			{
				// close socket
				aConnection.stop();
			}
		}
	}

	private void closeAllConnections()
	{
		synchronized (_connections)
		{
			for (Iterator aConnIterator = _connections.iterator(); aConnIterator.hasNext();)
			{
				PXFtpConnection aConnection = (PXFtpConnection) aConnIterator.next();
				if (aConnection != null)
				{
					aConnection.stop();
				}
			}
		}
	}

	/**
	 * Dispose connection service. If logs out all the connected users and stops
	 * the cleaner thread.
	 */
	public void dispose()
	{
		_isDisposed = true;
		closeAllConnections();
		_connections = null;

	}

}