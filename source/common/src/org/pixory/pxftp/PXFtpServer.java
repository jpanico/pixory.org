// $Id: PXFtpServer.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 * 
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in the
 * LICENSE file.
 */

// originally from circa 2001 version of ranab.server.ftp;
package org.pixory.pxftp;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;

public class PXFtpServer extends Object implements Runnable
{
	private static final Log LOG = LogFactory.getLog( PXFtpServer.class);

	private static final String DEFAULT_SERVER_NAME = "PXFTP";
	private static final int DEFAULT_PORT = 21;
	private static final int LISTENING_QUEUE_DEPTH = 10;

	private String _serverName = DEFAULT_SERVER_NAME;
	private int _port = DEFAULT_PORT;
	private Thread _serverThread;
	private ServerSocket _serverSocket;
	private PXFtpConnectionDelegate _connectionDelegate;

	/**
	 * set port to <= 0 in order to get the default ftp port
	 */
	public PXFtpServer(
		String serverName,
		PXFtpConnectionDelegate connectionDelegate,
		int port)
	{
		if (serverName != null)
		{
			_serverName = serverName;
		}
		if (port > 0)
		{
			_port = port;
		}

		_connectionDelegate = connectionDelegate;
	}

	/**
	 * spins out a new thread to put the server in the main run() loop
	 */
	public synchronized void startServer() throws IOException
	{
		if (_serverThread == null)
		{
			String aThreadName = PXObjectUtility.getUnqualifiedClassName( this);

			_serverThread = new Thread( this, aThreadName);
			_serverThread.start();

			LOG.info( "started ftp server '" + _serverName + "'");
		}
	}

	/**
	 * Stop the server. Stop the listener thread.
	 */
	public synchronized void stopServer()
	{
		if (_serverThread != null)
		{
			_serverThread.interrupt();
			_serverThread = null;
		}

		if (_serverSocket != null)
		{
			try
			{
				_serverSocket.close();
			}
			catch (IOException ex)
			{
			}
			finally
			{
				_serverSocket = null;
			}
		}

		PXFtpConnectionManager.getInstance().dispose();
	}

	/**
	 * Get the server status.
	 */
	public boolean isStopped()
	{
		return (_serverThread == null);
	}

	public PXFtpConnectionDelegate getConnectionDelegate()
	{
		return _connectionDelegate;
	}

	public int getPort()
	{
		return _port;
	}

	/**
	 * start the ServerSocket listening
	 */
	public void run()
	{
		try
		{
			_serverSocket = new ServerSocket( _port, LISTENING_QUEUE_DEPTH);

			while (true)
			{
				try
				{
					Socket aControlSocket = _serverSocket.accept();

					this.service( aControlSocket);
				}
				catch (Exception anException)
				{
					// can happen at any time, so not a warn
					LOG.info( anException.getMessage());
				}
				finally
				{
					if (this.isStopped())
					{
						break;
					}
				}
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	/**
	 * services a connection
	 */
	private void service(Socket controlSocket)
	{
		PXFtpConnectionManager theConnectionManager = PXFtpConnectionManager.getInstance();
		PXFtpConnection aConnection = theConnectionManager.createConnection( controlSocket);
		PXFtpConnectionDelegate aConnectionDelegate = this.getConnectionDelegate();

		aConnection.setDelegate( aConnectionDelegate);

		Thread aConnectionThread = new Thread( aConnection);

		aConnectionThread.start();
	}

	/**
	 * for testing purposes
	 */
	public static void main(String[] args)
	{
		try
		{
			PXDefaultFtpConnectionDelegate aDelegate = new PXDefaultFtpConnectionDelegate();
			PXFtpServer aServer = new PXFtpServer( "TEST", null, 0);

			aServer.startServer();
		}
		catch (Throwable aThrowable)
		{
			LOG.warn( aThrowable);
		}
	}
}