//$Id: PXStreamConnector.java,v 1.4 2004/11/17 21:52:24 jpanico Exp $

/*
 * Copyright (C) The Apache Software Foundation. All rights reserved.
 *
 * This software is published under the terms of the Apache Software License
 * version 1.1, a copy of which has been included with this distribution in
 * the LICENSE file.
 */

// originally from circa 2001 version of  ranab.server.ftp;
package org.pixory.pxftp;

import java.io.InputStream;
import java.io.OutputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStreamUtility;

/**
 * Connect one <code>java.io.InputStream</code> with a
 * <code>java.io.OutputStream</code>.
 * 
 * Features:
 * <ul>
 * <li>Buffered transfer or not (default unbuffered).</li>
 * <li>Threaded transfer or not (default false).</li>
 * <li>Set transfer rate limit (default no limit).</li>
 * <li>Stop transfer at any time.</li>
 * <li>Get current byte transferred.</li>
 * <li>Transfer notification</li>
 * </ul>
 * 
 * @author <a href="mailto:rana_b@yahoo.com">Rana Bhattacharyya </a>
 */
public class PXStreamConnector extends Object implements Runnable
{
	private static final Log LOG = LogFactory.getLog( PXStreamConnector.class);

	private InputStream mInStream;
	private OutputStream mOutStream;

	private boolean mbThreaded = false;
	private boolean mbBuffered = false;
	private boolean mbStopRequest = false;

	private int miTransferLimit = 0;
	private long mlTransferSize = 0;

	private Exception mExp = null;
	private Thread mConThread = null; // stream conneector thread

	/**
	 * Constructors
	 * 
	 * @param in
	 *           pipe input
	 * @param out
	 *           pipe output
	 */
	public PXStreamConnector(InputStream in, OutputStream out)
	{
		mInStream = in;
		mOutStream = out;
	}

	/**
	 * Set buffered transferred property.
	 */
	public void setIsBuffered(boolean buf)
	{
		mbBuffered = buf;
	}

	/**
	 * Get is buffered.
	 */
	public boolean getIsBuffered()
	{
		return mbBuffered;
	}

	/**
	 * Set threaded transfer property.
	 */
	public void setIsThreaded(boolean thr)
	{
		mbThreaded = thr;
	}

	/**
	 * Is the data transfer threaded?
	 */
	public boolean getIsThreaded()
	{
		return mbThreaded;
	}

	/**
	 * Get exception.
	 */
	public Exception getException()
	{
		return mExp;
	}

	/**
	 * Get transferred size in bytes.
	 */
	public long getTransferredSize()
	{
		return mlTransferSize;
	}

	/**
	 * Get transfer limit in bytes/second.
	 */
	public int getMaxTransferRate()
	{
		return miTransferLimit;
	}

	/**
	 * Set transfer limit - bytes/second.
	 */
	public void setMaxTransferRate(int limit)
	{
		miTransferLimit = limit;
	}

	/**
	 * Check exception status.
	 */
	public boolean hasException()
	{
		return mExp != null;
	}

	/**
	 * Stop data transfer.
	 */
	public synchronized void stopTransfer()
	{
		LOG.info( "stopping...");

		mbStopRequest = true;
		if (mConThread != null)
		{
			mConThread.interrupt();
		}
		PXStreamUtility.close( mInStream);
		PXStreamUtility.close( mOutStream);
		mConThread = null;
		mInStream = null;
		mOutStream = null;
	}

	/**
	 * Is stopped?
	 */
	public boolean isStopped()
	{
		return mbStopRequest;
	}

	/**
	 * Connect two streams.
	 */
	public void connect()
	{

		LOG.info( "connecting...");
		// error test
		if (mbStopRequest)
		{
			throw new IllegalStateException( "Data already transferred.");
		}
		if (mConThread != null)
		{
			throw new IllegalStateException( "Streams already connected.");
		}

		// now connect
		if (mbThreaded)
		{
			new Thread( this).start();
		}
		else
		{
			run();
		}
	}

	/**
	 * Transfer data from one stream to another.
	 */
	public void run()
	{
		LOG.info( "running...");

		long startTime = System.currentTimeMillis();
		mConThread = Thread.currentThread();
		InputStream in = mInStream;
		OutputStream out = mOutStream;
		byte[] buff = new byte[4096];

		if (mbBuffered)
		{
			in = PXStreamUtility.getBufferedInputStream( in);
			out = PXStreamUtility.getBufferedOutputStream( out);
		}

		try
		{
			while (!(mbStopRequest || mConThread.isInterrupted()))
			{

				// check transfer rate
				if (miTransferLimit > 0)
				{
					long interval = System.currentTimeMillis() - startTime;

					// prevent "divide by zero" exception
					if (interval == 0)
					{
						interval = 1;
					}

					int rate = (int) ((mlTransferSize * 1000) / interval);
					if (rate > miTransferLimit)
					{
						try
						{
							Thread.sleep( 100);
						}
						catch (InterruptedException ex)
						{
							break;
						}
						continue;
					}
				}

				// read data
				int count = in.read( buff);
				if (count == -1)
				{
					break;
				}

				// write data
				out.write( buff, 0, count);
				mlTransferSize += count;
			}
			out.flush();
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);

			mExp = anException;
		}
		finally
		{
			synchronized (this)
			{
				mbStopRequest = true;
				PXStreamUtility.close( in);
				PXStreamUtility.close( out);
				mConThread = null;
			}
		}
	}

	/**
	 * Last defense to stop thread.
	 */
	protected void finalize() throws Throwable
	{
		stopTransfer();
		super.finalize();
	}

}