//$Id: PXFtpRequest.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

// originally from circa 2001 version of  ranab.server.ftp;
package org.pixory.pxftp;

/**
 * Ftp command request class. We can access command, line and argument using
 * <code>{CMD}, {ARG}</code> within ftp status file. This represents a single
 * Ftp request.
 * 
 * @author <a href="mailto:rana_b@yahoo.com">Rana Bhattacharyya </a>
 */
public class PXFtpRequest
{

	private String mstLine = null;
	private String mstCommand = null;
	private String mstArgument = null;

	/**
	 * Constructor.
	 * 
	 * @param commandLine
	 *           ftp input command line.
	 */
	public PXFtpRequest(String commandLine)
	{
		mstLine = commandLine.trim();
		parse();
	}

	/**
	 * Parse the ftp command line.
	 */
	private void parse()
	{
		int spInd = mstLine.indexOf( ' ');

		if (spInd != -1)
		{
			mstArgument = mstLine.substring( spInd + 1);
			mstCommand = mstLine.substring( 0, spInd).toUpperCase();
		}
		else
		{
			mstCommand = mstLine.toUpperCase();
		}

		if ((mstCommand.length() > 0) && (mstCommand.charAt( 0) == 'X'))
		{
			mstCommand = mstCommand.substring( 1);
		}
	}

	/**
	 * Get the ftp command.
	 */
	public String getCommand()
	{
		return mstCommand;
	}

	/**
	 * Get ftp input argument.
	 */
	public String getArgument()
	{
		return mstArgument;
	}

	/**
	 * Get the ftp request line.
	 */
	public String getCommandLine()
	{
		return mstLine;
	}

	/**
	 * Has argument.
	 */
	public boolean hasArgument()
	{
		return getArgument() != null;
	}

}