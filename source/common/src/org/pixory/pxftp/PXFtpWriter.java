//$Id: PXFtpWriter.java,v 1.3 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

// originally from circa 2001 version of  ranab.server.ftp;
package org.pixory.pxftp;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.Socket;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Writer object used by the server. It has the spying capability.
 * 
 * @author <a href="mailto:rana_b@yahoo.com">Rana Bhattacharyya </a>
 */
public class PXFtpWriter extends Writer
{
	private static final Log LOG = LogFactory.getLog( PXFtpWriter.class);

	private OutputStreamWriter mOriginalWriter;

	/**
	 * Constructor - set the actual writer object
	 */
	public PXFtpWriter(Socket soc) throws IOException
	{
		mOriginalWriter = new OutputStreamWriter( soc.getOutputStream());
	}

	/**
	 * Write a character array.
	 */
	public void write(char[] cbuf) throws IOException
	{
		String str = new String( cbuf);
		mOriginalWriter.write( cbuf);
		mOriginalWriter.flush();
	}

	/**
	 * Write a portion of character array
	 */
	public void write(char[] cbuf, int off, int len) throws IOException
	{
		String str = new String( cbuf, off, len);
		mOriginalWriter.write( cbuf, off, len);
		mOriginalWriter.flush();
	}

	/**
	 * Write a single character
	 */
	public void write(int c) throws IOException
	{
		String str = "" + (char) c;
		mOriginalWriter.write( c);
		mOriginalWriter.flush();
	}

	/**
	 * Write a string
	 */
	public void write(String str) throws IOException
	{
		mOriginalWriter.write( str);
		mOriginalWriter.flush();
	}

	/**
	 * Write a portion of the string.
	 */
	public void write(String str, int off, int len) throws IOException
	{
		String strpart = str.substring( off, len);
		mOriginalWriter.write( str, off, len);
		mOriginalWriter.flush();
	}

	/**
	 * Close writer.
	 */
	public void close() throws IOException
	{
		mOriginalWriter.close();
	}

	/**
	 * Flush the stream
	 */
	public void flush() throws IOException
	{
		mOriginalWriter.flush();
	}

}