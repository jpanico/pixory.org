// $Id: PXFtpConnection.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 * 
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in the
 * LICENSE file.
 */

// originally from circa 2001 version of ranab.server.ftp;
package org.pixory.pxftp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.net.InetAddress;
import java.net.Socket;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;
import org.pixory.pxfoundation.PXStreamUtility;
import org.pixory.pxfoundation.PXUUIDHexGenerator;

public class PXFtpConnection extends Object implements Runnable
{
	private static final Log LOG = LogFactory.getLog( PXFtpConnection.class);

	private Socket _controlSocket;
	private PXFtpDataConnection _dataConnection;
	private PXFtpStatus _status;
	private PXFtpConnectionDelegate _delegate;
	private PXFtpUser _user;
	private String _sessionId;
	private boolean _shouldStop;

	public PXFtpConnection(Socket controlSocket)
	{
		_controlSocket = controlSocket;
	}

	public String getSessionId()
	{
		if (_sessionId == null)
		{
			_sessionId = PXUUIDHexGenerator.getDefaultGenerator().generate();
		}
		return _sessionId;
	}

	public Socket getControlSocket()
	{
		return _controlSocket;
	}

	public PXFtpStatus getStatus() throws IOException
	{
		if (_status == null)
		{
			_status = new PXFtpStatus();
		}
		return _status;
	}

	public PXFtpDataConnection getDataConnection()
	{
		if (_dataConnection == null)
		{
			_dataConnection = new PXFtpDataConnection();
		}
		return _dataConnection;
	}

	public PXFtpConnectionDelegate getDelegate()
	{
		if (_delegate == null)
		{
			_delegate = new PXDefaultFtpConnectionDelegate();
		}
		return _delegate;
	}

	public void setDelegate(PXFtpConnectionDelegate delegate)
	{
		_delegate = delegate;
	}

	/**
	 * this method and validatePassword work together. They are both 'latch'
	 * methods. Once invoked, the user ivar has been set
	 */
	public boolean validateUsername(String userName)
	{
		boolean validateUsername = false;

		if (userName != null)
		{
			PXFtpConnectionDelegate aDelegate = this.getDelegate();

			if ((_user = aDelegate.getUser( userName, _controlSocket)) != null)
			{
				validateUsername = true;
			}
		}
		return validateUsername;
	}

	public boolean validatePassword(String password)
	{
		boolean validatePassword = false;

		if ((password != null) && (_user != null))
		{
			validatePassword = _user.authenticate( password);
		}
		return validatePassword;
	}

	public PXFtpUser getUser()
	{
		return _user;
	}

	public boolean isLoggedIn()
	{
		boolean isLoggedIn = false;

		if ((_user != null) && (_user.isLoggedIn()))
		{
			isLoggedIn = true;
		}
		return isLoggedIn;
	}

	public void run()
	{
		InetAddress aClientAddress = _controlSocket.getInetAddress();
		String aMessage = "Handling new request from "
			+ aClientAddress.getHostAddress();
		LOG.info( aMessage);

		BufferedReader aControlReader = null;
		PXFtpWriter aControlWriter = null;

		try
		{
			PXFtpStatus aStatus = this.getStatus();
			PXFtpCommandHandler aCommandHandler = new PXFtpCommandHandler( this);
			PXFtpConnectionDelegate aDelegate = this.getDelegate();

			aControlReader = new BufferedReader( new InputStreamReader(
				_controlSocket.getInputStream()));
			aControlWriter = new PXFtpWriter( _controlSocket);

			// permission check
			if (aDelegate.acceptConnection( _controlSocket))
			{
				aControlWriter.write( this.getStatus().getResponse( 220, null, null));

				do
				{
					String aCommandLine = aControlReader.readLine();

					// test aCommandLine line
					if (aCommandLine == null)
					{
						break;
					}

					if (aCommandLine.equals( ""))
					{
						continue;
					}

					PXFtpRequest aRequest = new PXFtpRequest( aCommandLine);

					service( aRequest, aControlWriter, aCommandHandler, aStatus);
				}
				while (!_shouldStop);
			}
			else
			{
				aControlWriter.write( aStatus.getResponse( 530, null, null));
			}
		}
		catch (Exception anException)
		{
			// can get IO exception on Socket read for legitimate reasons, so not
			// an exception
			LOG.info( anException);
		}
		finally
		{
			PXStreamUtility.close( aControlReader);
			PXStreamUtility.close( aControlWriter);

			PXFtpConnectionManager theManager = PXFtpConnectionManager.getInstance();

			theManager.closeConnection( this.getSessionId());
		}
	}

	/**
	 * Execute the ftp command.
	 */
	private static void service(
		PXFtpRequest request,
		PXFtpWriter controlWriter,
		PXFtpCommandHandler commandHandler,
		PXFtpStatus status) throws IOException
	{

		try
		{
			String aMethodName = "do" + request.getCommand();

			PXObjectUtility.invokeTargetMethod( aMethodName, new Object[] {
				request,
				controlWriter }, commandHandler);
		}
		catch (NoSuchMethodException ex)
		{
			controlWriter.write( status.getResponse( 502, request, null));
		}
		catch (InvocationTargetException anException)
		{
			controlWriter.write( status.getResponse( 500, request, null));

			Throwable aTargetException = anException.getTargetException();
			if (aTargetException instanceof java.io.IOException)
			{
				throw (IOException) aTargetException;
			}
			else
			{
				LOG.warn( null, anException);
			}
		}
		catch (Exception anException)
		{
			controlWriter.write( status.getResponse( 500, request, null));

			if (anException instanceof java.io.IOException)
			{
				throw (IOException) anException;
			}
			else
			{
				LOG.warn( null, anException);
			}
		}
	}

	/**
	 * User logout and stop this thread.
	 */
	public void stop()
	{
		_shouldStop = true;
		if (_dataConnection != null)
		{
			_dataConnection.dispose();
			_dataConnection = null;
		}
		if (_controlSocket != null)
		{
			try
			{
				_controlSocket.close();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
			_controlSocket = null;
		}

		// logout the user
	}

}

