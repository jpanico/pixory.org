//$Id: PXFtpCommandHandler.java,v 1.5 2004/11/18 21:42:33 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

// originally from circa 2001 version of  ranab.server.ftp;
package org.pixory.pxftp;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.io.Writer;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.StringTokenizer;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStreamUtility;

/**
 * This class handles each ftp connection. Here all the ftp command methods take
 * two arguments - a ftp request and a writer object. This is the main backbone
 * of the ftp server. <br>
 * The ftp command method signature is:
 * <code>public void doXYZ(FtpRequest request, FtpWriter out) throws IOException</code>.
 * <br>
 * Here <code>XYZ</code> is the capitalized ftp command.
 * 
 * @author <a href="mailto:rana_b@yahoo.com">Rana Bhattacharyya </a>
 */
public class PXFtpCommandHandler extends Object
{
	private static final Log LOG = LogFactory.getLog( PXFtpCommandHandler.class);

	// as SimpleDateFormat is not thread-safe we have to use ThreadLocal
	private final static ThreadLocal DATE_FMT = new ThreadLocal()
	{
		protected Object initialValue()
		{
			return new SimpleDateFormat( "yyyyMMddHHmmss.SSS");
		}
	};

	private PXFtpConnection _connection;

	// command state specific temporary variables
	private boolean mbReset = false;
	private long mlSkipLen = 0;

	private boolean mbRenFr = false;
	private String mstRenFr = null;

	private boolean mbUser = false;
	private boolean mbPass = false;

	public PXFtpCommandHandler(PXFtpConnection connection)
	{
		if (connection != null)
		{
			_connection = connection;
		}
		else
		{
			String aMessage = "PXFtpCommandHandler() does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}
	}

	/**
	 * Reset temporary state variables.
	 */
	private void resetState()
	{
		mbRenFr = false;
		mstRenFr = null;

		mbReset = false;
		mlSkipLen = 0;

		mbUser = false;
		mbPass = false;
	}

	////////////////////////////////////////////////////////////
	///////////////// all the FTP handlers /////////////////
	////////////////////////////////////////////////////////////
	/**
	 * <code>ABOR &lt;CRLF&gt;</code><br>
	 * 
	 * This command tells the server to abort the previous FTP service command
	 * and any associated transfer of data. No action is to be taken if the
	 * previous command has been completed (including data transfer). The control
	 * connection is not to be closed by the server, but the data connection must
	 * be closed. Current implementation does not do anything. As here data
	 * transfers are not multi-threaded.
	 */
	public void doABOR(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "doABOR");

		// reset state variables
		resetState();

		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXFtpStatus aStatus = _connection.getStatus();

		// and abort any data connection
		aDataConnection.closeDataSocket();

		out.write( aStatus.getResponse( 226, request, null));
	}

	/**
	 * <code>APPE &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the server-DTP to accept the data transferred via the
	 * data connection and to store the data in a file at the server site. If the
	 * file specified in the pathname exists at the server site, then the data
	 * shall be appended to that file; otherwise the file specified in the
	 * pathname shall be created at the server site.
	 */
	public void doAPPE(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		InputStream is = null;
		OutputStream os = null;
		String[] args = null;

		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXFtpStatus aStatus = _connection.getStatus();

		try
		{

			// reset state variables
			resetState();

			// argument check
			if (!request.hasArgument())
			{
				out.write( aStatus.getResponse( 501, request, null));
				return;
			}

			// get filenames
			String fileName = request.getArgument();
			PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

			fileName = aDirectory.getAbsoluteName( fileName);

			LOG.info( "fileName: " + fileName);

			String physicalName = aDirectory.getPhysicalName( fileName);
			File requestedFile = new File( physicalName);

			LOG.info( "requestedFile: " + requestedFile);
			args = new String[] { fileName };

			// check file existance
			if (!(requestedFile.exists() && requestedFile.isFile()))
			{
				LOG.warn( "no file");

				out.write( aStatus.getResponse( 550, request, args));
				return;
			}

			// check permission
			if (!aDirectory.hasWritePermission( physicalName, true))
			{
				LOG.warn( "no permission");
				out.write( aStatus.getResponse( 450, request, args));
				return;
			}

			// now transfer file data
			out.write( aStatus.getResponse( 150, request, args));

			Socket aDataSocket = aDataConnection.getDataSocket();
			if (aStatus == null)
			{
				LOG.warn( "no status");
				out.write( aStatus.getResponse( 550, request, args));
				return;
			}

			// go to the end of the file
			is = aDataSocket.getInputStream();
			RandomAccessFile raf = new RandomAccessFile( requestedFile, "rw");
			raf.seek( raf.length());
			os = new FileOutputStream( raf.getFD());

			// receive data from client
			PXStreamConnector msc = new PXStreamConnector( is, os);
			//msc.setMaxTransferRate( mUser.getMaxUploadRate());
			LOG.info( "transferring...");
			msc.connect();

			if (msc.hasException())
			{
				LOG.warn( msc.getException());
				out.write( aStatus.getResponse( 451, request, args));
			}
			else
			{
				LOG.info( "transferred: " + msc.getTransferredSize());
			}

			out.write( aStatus.getResponse( 226, request, args));
		}
		catch (IOException ex)
		{
			out.write( aStatus.getResponse( 425, request, args));
		}
		finally
		{
			PXStreamUtility.close( is);
			PXStreamUtility.close( os);
			aDataConnection.closeDataSocket();
		}
	}

	/**
	 * <code>CDUP &lt;CRLF&gt;</code><br>
	 * 
	 * This command is a special case of CWD, and is included to simplify the
	 * implementation of programs for transferring directory trees between
	 * operating systems having different syntaxes for naming the parent
	 * directory. The reply codes shall be identical to the reply codes of CWD.
	 */
	public void doCDUP(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "doCDUP");

		// reset state variables
		resetState();

		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();
		PXFtpStatus aStatus = _connection.getStatus();

		// change directory
		if (aDirectory.changeDirectory( ".."))
		{
			String args[] = { aDirectory.getCurrentDirectory() };
			out.write( aStatus.getResponse( 200, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 431, request, null));
		}
	}

	/**
	 * <code>CWD  &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command allows the user to work with a different directory for file
	 * storage or retrieval without altering his login or accounting information.
	 * Transfer parameters are similarly unchanged. The argument is a pathname
	 * specifying a directory.
	 */
	public void doCWD(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());
		// reset state variables
		resetState();

		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();
		PXFtpStatus aStatus = _connection.getStatus();

		// get new directory name
		String dirName = "/";
		if (request.hasArgument())
		{
			dirName = request.getArgument();
		}

		// change directory
		if (aDirectory.changeDirectory( dirName))
		{
			String args[] = { aDirectory.getCurrentDirectory() };
			out.write( aStatus.getResponse( 200, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 431, request, null));
		}
	}

	/**
	 * <code>DELE &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the file specified in the pathname to be deleted at
	 * the server site.
	 */
	public void doDELE(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		// reset state variables
		resetState();

		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();
		PXFtpStatus aStatus = _connection.getStatus();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		String fileName = request.getArgument();

		fileName = aDirectory.getAbsoluteName( fileName);

		String physicalName = aDirectory.getPhysicalName( fileName);
		File requestedFile = new File( physicalName);
		String[] args = { fileName };

		// check permission
		if (!aDirectory.hasWritePermission( physicalName, true))
		{
			out.write( aStatus.getResponse( 450, request, args));
			return;
		}

		// now delete
		if (requestedFile.delete())
		{
			out.write( aStatus.getResponse( 250, request, args));
			LOG.info( "deleted '" + requestedFile);
		}
		else
		{
			out.write( aStatus.getResponse( 450, request, args));
		}
	}

	/**
	 * <code>HELP [&lt;SP&gt; <string>] &lt;CRLF&gt;</code><br>
	 * 
	 * This command shall cause the server to send helpful information regarding
	 * its implementation status over the control connection to the user. The
	 * command may take an argument (e.g., any command name) and return more
	 * specific information as a response.
	 */
	public void doHELP(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();

		// print global help
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 214, null, null));
			return;
		}

		// print command specific help
		String ftpCmd = request.getArgument().toUpperCase();
		String args[] = null;
		PXFtpRequest tempRequest = new PXFtpRequest( ftpCmd);
		out.write( aStatus.getResponse( 214, tempRequest, args));
		return;
	}

	/**
	 * <code>LIST [&lt;SP&gt; &lt;pathname&gt;] &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes a list to be sent from the server to the passive DTP.
	 * If the pathname specifies a directory or other group of files, the server
	 * should transfer a list of files in the specified directory. If the
	 * pathname specifies a file then the server should send current information
	 * on the file. A null argument implies the user's current working or default
	 * directory. The data transfer is over the data connection
	 */
	public void doLIST(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		PXFtpStatus aStatus = _connection.getStatus();
		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		Writer os = null;
		try
		{
			// reset state variables
			resetState();

			// get data connection
			out.write( aStatus.getResponse( 150, request, null));
			Socket aDataSocket = aDataConnection.getDataSocket();

			if (aDataSocket == null)
			{
				out.write( aStatus.getResponse( 550, request, null));
				return;
			}

			// transfer listing data
			os = new OutputStreamWriter( aDataSocket.getOutputStream());
			if (!aDirectory.printList( request.getArgument(), os))
			{
				out.write( aStatus.getResponse( 501, request, null));
			}
			else
			{
				out.write( aStatus.getResponse( 226, request, null));
			}
		}
		catch (IOException ex)
		{
			out.write( aStatus.getResponse( 425, request, null));
		}
		finally
		{
			PXStreamUtility.close( os);
			aDataConnection.closeDataSocket();
		}
	}

	/**
	 * <code>MDTM &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * Returns the date and time of when a file was modified.
	 */
	public void doMDTM(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		// reset state
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// get filenames
		String fileName = request.getArgument();

		fileName = aDirectory.getAbsoluteName( fileName);

		String physicalName = aDirectory.getPhysicalName( fileName);
		File reqFile = new File( physicalName);

		// now print date
		if (reqFile.exists())
		{
			SimpleDateFormat fmt = (SimpleDateFormat) DATE_FMT.get();
			String args[] = { fmt.format( new Date( reqFile.lastModified())) };

			out.write( aStatus.getResponse( 213, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 550, request, null));
		}
	}

	/**
	 * <code>MKD  &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the directory specified in the pathname to be created
	 * as a directory (if the pathname is absolute) or as a subdirectory of the
	 * current working directory (if the pathname is relative).
	 */
	public void doMKD(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());
		// reset state
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// get filename
		String fileName = request.getArgument();

		fileName = aDirectory.getAbsoluteName( fileName);

		String physicalName = aDirectory.getPhysicalName( fileName);
		String args[] = { fileName };

		// check permission
		if (!aDirectory.hasCreatePermission( physicalName, true))
		{
			out.write( aStatus.getResponse( 450, request, args));
			return;
		}

		// now create directory
		if (new File( physicalName).mkdirs())
		{
			out.write( aStatus.getResponse( 250, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 450, request, args));
		}
	}

	/**
	 * <code>MODE &lt;SP&gt; <mode-code> &lt;CRLF&gt;</code><br>
	 * 
	 * The argument is a single Telnet character code specifying the data
	 * transfer modes described in the Section on Transmission Modes.
	 */
	public void doMODE(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		// reset state
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		String aMode = request.getArgument();

		// set it
		if ((aMode != null) && (aMode.trim().equals( "S")))
		{
			out.write( aStatus.getResponse( 200, request, null));
		}
		else
		{
			out.write( aStatus.getResponse( 504, request, null));
		}
	}

	/**
	 * <code>NLST [&lt;SP&gt; &lt;pathname&gt;] &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes a directory listing to be sent from server to user
	 * site. The pathname should specify a directory or other system-specific
	 * file group descriptor; a null argument implies the current directory. The
	 * server will return a stream of names of files and no other information.
	 */
	public void doNLST(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		PXFtpStatus aStatus = _connection.getStatus();
		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		Writer os = null;
		try
		{

			// reset state
			resetState();

			// get data connection
			out.write( aStatus.getResponse( 150, request, null));
			Socket dataSoc = aDataConnection.getDataSocket();
			if (dataSoc == null)
			{
				out.write( aStatus.getResponse( 550, request, null));
				return;
			}

			// print listing data
			os = new OutputStreamWriter( dataSoc.getOutputStream());
			if (!aDirectory.printNList( request.getArgument(), os))
			{
				out.write( aStatus.getResponse( 501, request, null));
			}
			else
			{
				out.write( aStatus.getResponse( 226, request, null));
			}
		}
		catch (IOException ex)
		{
			out.write( aStatus.getResponse( 425, request, null));
		}
		finally
		{
			PXStreamUtility.close( os);
			aDataConnection.closeDataSocket();
		}
	}

	/**
	 * <code>NOOP &lt;CRLF&gt;</code><br>
	 * 
	 * This command does not affect any parameters or previously entered
	 * commands. It specifies no action other than that the server send an OK
	 * reply.
	 */
	public void doNOOP(PXFtpRequest request, PXFtpWriter out) throws IOException
	{
		LOG.info( "doNOOP");

		PXFtpStatus aStatus = _connection.getStatus();

		resetState();

		out.write( aStatus.getResponse( 200, request, null));
	}

	/**
	 * <code>PASS &lt;SP&gt; <password> &lt;CRLF&gt;</code><br>
	 * 
	 * The argument field is a Telnet string specifying the user's password. This
	 * command must be immediately preceded by the user name command.
	 */
	public void doPASS(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "doPASS");

		PXFtpStatus aStatus = _connection.getStatus();

		// set state variables
		if (!mbUser)
		{
			out.write( aStatus.getResponse( 500, request, null));
			resetState();
			return;
		}
		resetState();
		mbPass = true;

		PXFtpUser aUser = _connection.getUser();
		String args[] = { aUser.getUserName() };

		if (_connection.validatePassword( request.getArgument()))
		{
			out.write( aStatus.getResponse( 230, request, args));
		}
		// on login failure - close connection
		else
		{
			out.write( aStatus.getResponse( 530, request, args));

			PXFtpConnectionManager.getInstance().closeConnection(
				_connection.getSessionId());

		}
	}

	/**
	 * <code>PASV &lt;CRLF&gt;</code><br>
	 * 
	 * This command requests the server-DTP to "listen" on a data port (which is
	 * not its default data port) and to wait for a connection rather than
	 * initiate one upon receipt of a transfer command. The response to this
	 * command includes the host and port address this server is listening on.
	 */
	public void doPASV(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		// reset state
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();
		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// set data connection
		if (!aDataConnection.setPasvCommand())
		{
			out.write( aStatus.getResponse( 550, request, null));
			return;
		}

		// get connection info
		InetAddress servAddr = aDataConnection.getInetAddress();
		if (servAddr == null)
		{
			servAddr = InetAddress.getLocalHost();
		}

		int servPort = aDataConnection.getPort();

		// send connection info to client
		String addrStr = servAddr.getHostAddress().replace( '.', ',') + ','
			+ (servPort >> 8) + ',' + (servPort & 0xFF);
		String[] args = { addrStr };
		out.write( aStatus.getResponse( 227, request, args));
	}

	/**
	 * <code>PORT &lt;SP&gt; <host-port> &lt;CRLF&gt;</code><br>
	 * 
	 * The argument is a HOST-PORT specification for the data port to be used in
	 * data connection. There are defaults for both the user and server data
	 * ports, and under normal circumstances this command and its reply are not
	 * needed. If this command is used, the argument is the concatenation of a
	 * 32-bit internet host address and a 16-bit TCP port address. This address
	 * information is broken into 8-bit fields and the value of each field is
	 * transmitted as a decimal number (in character string representation). The
	 * fields are separated by commas. A port command would be:
	 * 
	 * PORT h1,h2,h3,h4,p1,p2
	 * 
	 * where h1 is the high order 8 bits of the internet host address.
	 */
	public void doPORT(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		// reset state variables
		resetState();

		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXFtpStatus aStatus = _connection.getStatus();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		StringTokenizer st = new StringTokenizer( request.getArgument(), ",");
		if (st.countTokens() != 6)
		{
			out.write( aStatus.getResponse( 510, request, null));
			return;
		}

		// get data server
		String dataSrvName = st.nextToken() + '.' + st.nextToken() + '.'
			+ st.nextToken() + '.' + st.nextToken();
		InetAddress clientAddr = null;
		try
		{
			clientAddr = InetAddress.getByName( dataSrvName);
		}
		catch (UnknownHostException ex)
		{
			out.write( aStatus.getResponse( 553, request, null));
			return;
		}

		// get data server port
		int clientPort = 0;
		try
		{
			int hi = Integer.parseInt( st.nextToken());
			int lo = Integer.parseInt( st.nextToken());
			clientPort = (hi << 8) | lo;
		}
		catch (NumberFormatException ex)
		{
			out.write( aStatus.getResponse( 552, request, null));
			return;
		}

		aDataConnection.setPortCommand( clientAddr, clientPort);
		out.write( aStatus.getResponse( 200, request, null));
	}

	/**
	 * <code>PWD  &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the name of the current working directory to be
	 * returned in the reply.
	 */
	public void doPWD(PXFtpRequest request, PXFtpWriter out) throws IOException
	{
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		String args[] = { aDirectory.getCurrentDirectory() };
		out.write( aStatus.getResponse( 257, request, args));
	}

	/**
	 * <code>QUIT &lt;CRLF&gt;</code><br>
	 * 
	 * This command terminates a USER and if file transfer is not in progress,
	 * the server closes the control connection.
	 */
	public void doQUIT(PXFtpRequest request, PXFtpWriter out) throws IOException
	{
		LOG.info( "doQUIT");

		resetState();

		PXFtpStatus aStatus = _connection.getStatus();

		out.write( aStatus.getResponse( 221, request, null));

		PXFtpConnectionManager.getInstance().closeConnection(
			_connection.getSessionId());
	}

	/**
	 * <code>REST &lt;SP&gt; <marker> &lt;CRLF&gt;</code><br>
	 * 
	 * The argument field represents the server marker at which file transfer is
	 * to be restarted. This command does not cause file transfer but skips over
	 * the file to the specified data checkpoint. This command shall be
	 * immediately followed by the appropriate FTP service command which shall
	 * cause file transfer to resume.
	 */
	public void doREST(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		PXFtpStatus aStatus = _connection.getStatus();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		resetState();
		mlSkipLen = 0;
		String skipNum = request.getArgument();
		try
		{
			mlSkipLen = Long.parseLong( skipNum);
		}
		catch (NumberFormatException ex)
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}
		if (mlSkipLen < 0)
		{
			mlSkipLen = 0;
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}
		mbReset = true;
		out.write( aStatus.getResponse( 350, request, null));
	}

	/**
	 * <code>RETR &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the server-DTP to transfer a copy of the file,
	 * specified in the pathname, to the server- or user-DTP at the other end of
	 * the data connection. The status and contents of the file at the server
	 * site shall be unaffected.
	 */
	public void doRETR(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		InputStream is = null;
		OutputStream os = null;
		PXFtpStatus aStatus = _connection.getStatus();
		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		try
		{
			// set state variables
			long skipLen = (mbReset) ? mlSkipLen : 0;
			resetState();

			// argument check
			if (!request.hasArgument())
			{
				out.write( aStatus.getResponse( 501, request, null));
				return;
			}

			// get filename
			String fileName = request.getArgument();

			fileName = aDirectory.getAbsoluteName( fileName);

			String physicalName = aDirectory.getPhysicalName( fileName);
			File requestedFile = new File( physicalName);
			String[] args = { fileName };

			// check file existance
			if (!(requestedFile.exists() && requestedFile.isFile()))
			{
				out.write( aStatus.getResponse( 550, request, args));
				return;
			}

			// check permission
			if (!aDirectory.hasReadPermission( physicalName, true))
			{
				out.write( aStatus.getResponse( 550, request, args));
				return;
			}

			// now transfer file data
			out.write( aStatus.getResponse( 150, request, null));
			Socket dataSoc = aDataConnection.getDataSocket();
			if (dataSoc == null)
			{
				out.write( aStatus.getResponse( 550, request, args));
				return;
			}

			os = dataSoc.getOutputStream();

			// move to the appropriate offset
			RandomAccessFile raf = new RandomAccessFile( requestedFile, "r");
			raf.seek( skipLen);
			is = new FileInputStream( raf.getFD());

			// send file data to client
			PXStreamConnector msc = new PXStreamConnector( is, os);

			// msc.setMaxTransferRate(mUser.getMaxDownloadRate());
			//msc.setObserver(this);
			msc.connect();

			if (msc.hasException())
			{
				out.write( aStatus.getResponse( 451, request, args));
				return;
			}
			else
			{
				LOG.info( "transferred: " + msc.getTransferredSize());
			}

			out.write( aStatus.getResponse( 226, request, null));
		}
		catch (IOException ex)
		{
			out.write( aStatus.getResponse( 425, request, null));
		}
		finally
		{
			PXStreamUtility.close( is);
			PXStreamUtility.close( os);
			aDataConnection.closeDataSocket();
		}
	}

	/**
	 * <code>RMD  &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the directory specified in the pathname to be removed
	 * as a directory (if the pathname is absolute) or as a subdirectory of the
	 * current working directory (if the pathname is relative).
	 */
	public void doRMD(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// reset state variables
		resetState();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// get file names
		String fileName = request.getArgument();

		fileName = aDirectory.getAbsoluteName( fileName);

		String physicalName = aDirectory.getPhysicalName( fileName);
		File requestedFile = new File( physicalName);

		String args[] = { fileName };

		// check permission
		if (!aDirectory.hasWritePermission( physicalName, true))
		{
			out.write( aStatus.getResponse( 450, request, args));
			return;
		}

		// now delete
		if (requestedFile.delete())
		{
			out.write( aStatus.getResponse( 250, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 450, request, args));
		}
	}

	/**
	 * <code>RNFR &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command specifies the old pathname of the file which is to be
	 * renamed. This command must be immediately followed by a "rename to"
	 * command specifying the new file pathname.
	 */
	public void doRNFR(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// reset state variable
		resetState();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// set state variable
		mbRenFr = true;

		// get filename
		String fileName = request.getArgument();

		fileName = aDirectory.getAbsoluteName( fileName);
		mstRenFr = aDirectory.getPhysicalName( fileName);
		String args[] = { fileName };

		out.write( aStatus.getResponse( 350, request, args));
	}

	/**
	 * <code>RNTO &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command specifies the new pathname of the file specified in the
	 * immediately preceding "rename from" command. Together the two commands
	 * cause a file to be renamed.
	 */
	public void doRNTO(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// argument check
		if (!request.hasArgument())
		{
			resetState();
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// set state variables
		if ((!mbRenFr) || (mstRenFr == null))
		{
			resetState();
			out.write( aStatus.getResponse( 100, request, null));
			return;
		}

		// get filenames
		String fromFileStr = aDirectory.getVirtualName( mstRenFr);
		String toFileStr = request.getArgument();

		toFileStr = aDirectory.getAbsoluteName( toFileStr);

		String physicalToFileStr = aDirectory.getPhysicalName( toFileStr);
		File fromFile = new File( mstRenFr);
		File toFile = new File( physicalToFileStr);
		String args[] = { fromFileStr, toFileStr };

		resetState();

		// check permission
		if (!aDirectory.hasCreatePermission( physicalToFileStr, true))
		{
			out.write( aStatus.getResponse( 553, request, null));
			return;
		}

		// now rename
		if (fromFile.renameTo( toFile))
		{
			out.write( aStatus.getResponse( 250, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 553, request, args));
		}
	}

	/**
	 * <code>SITE &lt;SP&gt; <string> &lt;CRLF&gt;</code><br>
	 * 
	 * This command is used by the server to provide services specific to his
	 * system that are essential to file transfer but not sufficiently universal
	 * to be included as commands in the protocol.
	 */
	//     public void doSITE(PXFtpRequest request, PXFtpWriter out) throws
	// IOException {
	//         resetState();
	//         SiteCommandHandler siteCmd = new SiteCommandHandler( mConfig, mUser );
	//         out.write( siteCmd.getResponse(request) );
	//     }
	/**
	 * <code>SIZE &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * Returns the size of the file in bytes.
	 */
	public void doSIZE(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		PXFtpStatus aStatus = _connection.getStatus();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		// reset state variables
		resetState();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// get filenames
		String fileName = request.getArgument();

		fileName = aDirectory.getAbsoluteName( fileName);

		String physicalName = aDirectory.getPhysicalName( fileName);
		File reqFile = new File( physicalName);

		// print file size
		if (reqFile.exists())
		{
			String args[] = { String.valueOf( reqFile.length()) };
			out.write( aStatus.getResponse( 213, request, args));
		}
		else
		{
			out.write( aStatus.getResponse( 550, request, null));
		}
	}

	/**
	 * <code>STAT [&lt;SP&gt; &lt;pathname&gt;] &lt;CRLF&gt;</code><br>
	 * 
	 * This command shall cause a status response to be sent over the control
	 * connection in the form of a reply.
	 */
	public void doSTAT(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		PXFtpStatus aStatus = _connection.getStatus();

		// reset state variables
		resetState();

		// write the status info
		String args[] = {
			InetAddress.getLocalHost().getHostAddress(),
			_connection.getControlSocket().getInetAddress().getHostAddress(),
			_connection.getUser().getUserName() };
		out.write( aStatus.getResponse( 211, request, args));
	}

	/**
	 * <code>STOR &lt;SP&gt; &lt;pathname&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * This command causes the server-DTP to accept the data transferred via the
	 * data connection and to store the data as a file at the server site. If the
	 * file specified in the pathname exists at the server site, then its
	 * contents shall be replaced by the data being transferred. A new file is
	 * created at the server site if the file specified in the pathname does not
	 * already exist.
	 */
	public void doSTOR(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		InputStream is = null;
		OutputStream os = null;

		PXFtpStatus aStatus = _connection.getStatus();
		PXFtpDataConnection aDataConnection = _connection.getDataConnection();
		PXVirtualDirectory aDirectory = _connection.getUser().getDirectory();

		try
		{

			// set state variables
			long skipLen = (mbReset) ? mlSkipLen : 0;
			resetState();

			// argument check
			if (!request.hasArgument())
			{
				out.write( aStatus.getResponse( 501, request, null));
				return;
			}

			// get filenames
			String fileName = request.getArgument();

			fileName = aDirectory.getAbsoluteName( fileName);

			String physicalName = aDirectory.getPhysicalName( fileName);
			File requestedFile = new File( physicalName);

			// get permission
			if (!aDirectory.hasCreatePermission( physicalName, true))
			{
				out.write( aStatus.getResponse( 550, request, null));
				return;
			}

			// now transfer file data
			out.write( aStatus.getResponse( 150, request, null));

			// get data connection
			Socket dataSoc = aDataConnection.getDataSocket();
			if (dataSoc == null)
			{
				out.write( aStatus.getResponse( 550, request, null));
				return;
			}
			is = dataSoc.getInputStream();

			// go to the appropriate offset
			RandomAccessFile raf = new RandomAccessFile( requestedFile, "rw");
			raf.setLength( skipLen);
			raf.seek( skipLen);
			os = new FileOutputStream( raf.getFD());

			// get data from client
			PXStreamConnector msc = new PXStreamConnector( is, os);
			//msc.setMaxTransferRate(mUser.getMaxUploadRate());
			//msc.setObserver(this);
			msc.connect();

			if (msc.hasException())
			{
				out.write( aStatus.getResponse( 451, request, null));
				LOG.warn( msc.getException());
				return;
			}
			else
			{
				LOG.info( "transferred: " + msc.getTransferredSize());
			}

			out.write( aStatus.getResponse( 226, request, null));
		}
		catch (IOException ex)
		{
			out.write( aStatus.getResponse( 425, request, null));
		}
		finally
		{
			PXStreamUtility.close( is);
			PXStreamUtility.close( os);
			aDataConnection.closeDataSocket();
		}
	}

	/**
	 * <code>STOU &lt;CRLF&gt;</code><br>
	 * 
	 * This command behaves like STOR except that the resultant file is to be
	 * created in the current directory under a name unique to that directory.
	 * The 250 Transfer Started response must include the name generated.
	 */
	//     public void doSTOU(PXFtpRequest request, PXFtpWriter out) throws
	// IOException {
	//
	//         InputStream is = null;
	//         OutputStream os = null;
	//         try {
	//         
	//             // reset state variables
	//             resetState();
	//             
	//             // get filenames
	//             String fileName = mUser.getVirtualDirectory().getAbsoluteName("ftp.dat");
	//             String physicalName =
	// mUser.getVirtualDirectory().getPhysicalName(fileName);
	//             File requestedFile = new File(physicalName);
	//             requestedFile = IoUtils.getUniqueFile(requestedFile);
	//             fileName =
	// mUser.getVirtualDirectory().getVirtualName(requestedFile.getAbsolutePath());
	//             String args[] = {fileName};
	//             
	//             // check permission
	//             if(!mUser.getVirtualDirectory().hasCreatePermission(fileName, false)) {
	//                 out.write(mFtpStatus.getResponse(550, request, mUser, null));
	//                 return;
	//             }
	//             
	//             // now transfer file data
	//             out.write(mFtpStatus.getResponse(150, request, mUser, null));
	//             Socket dataSoc = mDataConnection.getDataSocket();
	//             if (dataSoc == null) {
	//                  out.write(mFtpStatus.getResponse(550, request, mUser, args));
	//                  return;
	//             }
	//             
	//             // receive data from client
	//             is = dataSoc.getInputStream();
	//             os = mUser.getOutputStream( new FileOutputStream(requestedFile) );
	//             
	//             StreamConnector msc = new StreamConnector(is, os);
	//             msc.setMaxTransferRate(mUser.getMaxUploadRate());
	//             msc.setObserver(this);
	//             msc.connect();
	//             if(msc.hasException()) {
	//                 out.write(mFtpStatus.getResponse(451, request, mUser, null));
	//                 return;
	//             }
	//             else {
	//                 mConfig.getStatistics().setUpload(requestedFile, mUser,
	// msc.getTransferredSize());
	//             }
	//             
	//             out.write(mFtpStatus.getResponse(226, request, mUser, null));
	//             mDataConnection.closeDataSocket();
	//             out.write(mFtpStatus.getResponse(250, request, mUser, args));
	//         }
	//         catch(IOException ex) {
	//             out.write(mFtpStatus.getResponse(425, request, mUser, null));
	//         }
	//         finally {
	//            IoUtils.close(is);
	//            IoUtils.close(os);
	//            mDataConnection.closeDataSocket();
	//         }
	//     }
	/**
	 * <code>STRU &lt;SP&gt; &lt;structure-code&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * The argument is a single Telnet character code specifying file structure.
	 */
	public void doSTRU(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "stru: " + request.getArgument());

		// reset state variables
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();
		String aStructure = null;

		if (request.hasArgument())
		{
			aStructure = request.getArgument();
		}

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// set it
		if ((aStructure != null) && (aStructure.trim().equals( "F")))
		{
			out.write( aStatus.getResponse( 200, request, null));
		}
		else
		{
			out.write( aStatus.getResponse( 504, request, null));
		}
	}

	/**
	 * <code>SYST &lt;CRLF&gt;</code><br>
	 * 
	 * This command is used to find out the type of operating system at the
	 * server.
	 */
	//     public void doSYST(PXFtpRequest request, PXFtpWriter out) throws
	// IOException {
	//         
	//         // reset state variables
	//         resetState();
	//         
	//         // and print server system info
	//         String args[] = {mConfig.getSystemName()};
	//         out.write(mFtpStatus.getResponse(215, request, mUser, args));
	//     }
	/**
	 * <code>TYPE &lt;SP&gt; &lt;type-code&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * HAX alert!!
	 */
	public void doTYPE(PXFtpRequest request, PXFtpWriter out) throws IOException
	{
		LOG.info( "type: " + request.getArgument());

		// reset state variables
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();
		String aType = null;

		if (request.hasArgument())
		{
			aType = request.getArgument();
			aType = StringUtils.trimToNull( aType);
		}

		if ((aType != null) && (aType.equals( "I") || aType.equals( "A")))
		{
			out.write( aStatus.getResponse( 200, request, null));
		}
		else
		{
			out.write( aStatus.getResponse( 504, request, null));
		}
	}

	/**
	 * <code>USER &lt;SP&gt; &lt;username&gt; &lt;CRLF&gt;</code><br>
	 * 
	 * The argument field is a Telnet string identifying the user. The user
	 * identification is that which is required by the server for access to its
	 * file system. This command will normally be the first command transmitted
	 * by the user after the control connections are made.
	 */
	public void doUSER(PXFtpRequest request, PXFtpWriter out) throws IOException
	{

		LOG.info( "arg: " + request.getArgument());

		// reset state variables
		resetState();

		PXFtpStatus aStatus = _connection.getStatus();

		// argument check
		if (!request.hasArgument())
		{
			out.write( aStatus.getResponse( 501, request, null));
			return;
		}

		// check user login status
		mbUser = true;
		if (_connection.isLoggedIn())
		{
			PXFtpUser aUser = _connection.getUser();
			if (aUser.getUserName().equals( request.getArgument()))
			{
				out.write( aStatus.getResponse( 230, request, null));
				return;
			}
			else
			{
				PXFtpConnectionManager.getInstance().closeConnection(
					_connection.getSessionId());
			}
		}

		// set user name and send appropriate message
		if (_connection.validateUsername( request.getArgument()))
		{
			out.write( aStatus.getResponse( 331, request, null));
		}
		else
		{
			out.write( aStatus.getResponse( 530, request, null));
		}
	}

}

