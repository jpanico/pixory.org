// $Id: PXApplication.java,v 1.2 2004/11/28 23:33:51 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004 Joe Panico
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

package org.pixory.pxapplication;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.multipart.DefaultMultipartDecoder;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.PXLogConfiguration;
import org.pixory.pxfoundation.SZNotification;

import org.pixory.pxnet.PXServletUtility;

import org.pixory.pxtapestry.PXApplicationServlet;
import org.pixory.pxtapestry.PXImageService;

import org.pixory.pxftp.PXFtpServer;

import org.pixory.pxmodel.PXAlbumManager;
import org.pixory.pxmodel.PXObjectStore;
import org.pixory.pxmodel.PXObjectStoreException;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.classes.PXApplicationThumbnailer;
import org.pixory.pxapplication.net.PXApplicationFtpConnectionDelegate;
import org.pixory.pxapplication.pages.composer.AdvancedConfiguration;
import org.pixory.pxapplication.pages.composer.BasicConfiguration;

public class PXApplication extends PXApplicationServlet implements
	SZNotification.Observer
{
	private static final Log LOG = LogFactory.getLog( PXApplication.class);

	private static final String BACKGROUND_THUMBNAILER_JOB_KEY = "backgroundThumbnailer";

	private static final String NOTIFICATION_NAME_SHUTDOWN = "shutdown";

	private PXApplicationConfiguration _configuration;
	private PXFtpServer _ftpServer;
	private final Map _jobs = Collections.synchronizedMap( new HashMap());

	/**
	 * equivalent to PXApplicationServlet.getInstance, but properly typed
	 */
	public static PXApplication getApplication()
	{
		return (PXApplication) PXApplicationServlet.getInstance();
	}

	public PXApplicationConfiguration getConfiguration()
	{
		if (_configuration == null)
		{
			_configuration = PXApplicationConfiguration.getInstance();
			_configuration.setApplication( this);
		}
		return _configuration;
	}

	/**
	 * this is the hook for all application-wide initialization stuff
	 */
	public void init(ServletConfig config_) throws ServletException
	{
		PXLogConfiguration.configure();
		Context.init(config_);
		
		LOG.info(Context.getDescription());
		
		PXObjectStore anObjectStore = null;

		try
		{
			super.init( config_);

			PXApplicationConfiguration aConfiguration = this.getConfiguration();

			anObjectStore = PXObjectStore.getInstance();
			anObjectStore.setup( aConfiguration.getDatabasePath());

			anObjectStore.viewWillOpen();

			PXFilePath anImageRoot = aConfiguration.getImageRoot();

			if (anImageRoot != null)
			{
				PXAlbumManager anAlbumManager = PXAlbumManager.getInstance();
				anAlbumManager.setAlbumRoot( anImageRoot.getFile());
			}

			SZNotification.Center.defaultCenter().addObserver(
				this,
				BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME,
				null);
			SZNotification.Center.defaultCenter().addObserver(
				this,
				AdvancedConfiguration.DID_CHANGE_NOTIFICATION_NAME,
				null);

			File aTempUploadDir = aConfiguration.getTempUploadDirectory();
			if (aTempUploadDir != null)
			{
				if (!aTempUploadDir.exists())
				{
					aTempUploadDir.mkdirs();
				}

				DefaultMultipartDecoder.getSharedInstance().setRepositoryPath(
					aTempUploadDir.getAbsolutePath());
			}

			DefaultMultipartDecoder.getSharedInstance().setMaxSize(
				PXApplicationConstants.MAX_UPLOAD_SIZE);

			// set up PXImageService for container specific hacks
			if(Context.TOMCAT_5 || Context.JETTY_4)
			{
				PXImageService.setDecodeParameters(true);
			}
			else
			{
				PXImageService.setDecodeParameters(false);				
			}
			
			try
			{
				this.getFtpServer().startServer();
				this.checkBackgroundThumbnailer();
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}

			if (aConfiguration.isPasswordResetRequested())
			{
				PXUserAccount.unconfigureAdminAccount();
			}
		}
		catch (ServletException e)
		{
			throw e;
		}
		catch (Exception e)
		{
			throw new ServletException( e);
		}
		finally
		{
			if (anObjectStore != null)
			{
				try
				{
					anObjectStore.viewHasClosed();
				}
				catch (PXObjectStoreException e)
				{
					LOG.warn( null, e);
				}
			}
		}
	}
   
	public PXFtpServer getFtpServer()
	{
		if (_ftpServer == null)
		{
			_ftpServer = new PXFtpServer(
				"PXApplicationFtpServer",
				PXApplicationFtpConnectionDelegate.getInstance(),
				this.getConfiguration().getFtpPort().intValue());
		}
		return _ftpServer;
	}

	/**
	 * Aligns the PXJob.status of the BackgroundThumbnailer with the currently
	 * configured value
	 */
	private void checkBackgroundThumbnailer()
	{
		try
		{
			PXJob aThumbnailerJob = this.getJob( BACKGROUND_THUMBNAILER_JOB_KEY);

			if (this.getConfiguration().getBackgroundThumbnailingEnabled().booleanValue())
			{
				if ((aThumbnailerJob == null)
					|| (aThumbnailerJob.getStatus() == PXJob.ABORTED))
				{
					File theAlbumRoot = PXAlbumManager.getInstance().getAlbumRoot();

					aThumbnailerJob = PXApplicationThumbnailer.createBackgroundThumbnailerJobForPath( theAlbumRoot);
					this.addJob( BACKGROUND_THUMBNAILER_JOB_KEY, aThumbnailerJob);
				}

				if (aThumbnailerJob != null)
				{

					if (aThumbnailerJob.getStatus() == PXJob.NOT_STARTED)
					{
						aThumbnailerJob.start();
						Thread.sleep( 100);
					}

					if ((aThumbnailerJob.getStatus() == PXJob.SUSPENDED)
						|| (aThumbnailerJob.getStatus() == PXJob.RUNNING))
					{
						// suspend the job for a bit while UI is active
						aThumbnailerJob.suspend( PXApplicationConstants.THUMBNAILER_ACTIVITY_PAUSE);
					}
					else
					{
						// how did we get in this state?
						LOG.warn( "invalid status: " + aThumbnailerJob.getStatus());
					}
				}
			}
			else
			{
				if (aThumbnailerJob != null)
				{
					PXJob.Status aJobStatus = aThumbnailerJob.getStatus();

					if ((aJobStatus == PXJob.RUNNING)
						|| (aJobStatus == PXJob.SUSPENDED))
					{
						aThumbnailerJob.stop();
					}
					this.removeJob( BACKGROUND_THUMBNAILER_JOB_KEY);
				}
			}
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	public PXJob getJob(Object key)
	{
		return (PXJob) _jobs.get( key);
	}

	public void addJob(Object key, PXJob job)
	{
		_jobs.put( key, job);
	}

	public PXJob removeJob(Object key)
	{
		return (PXJob) _jobs.remove( key);
	}

	public void service(HttpServletRequest request, HttpServletResponse response)
		throws ServletException, IOException
	{
		String aRequestDescription = PXServletUtility.getRequestDescription( request);

		LOG.debug( "servicing request " + aRequestDescription);

		this.checkBackgroundThumbnailer();

		super.service( request, response);

		LOG.debug( "done servicing request " + aRequestDescription);
	}

	/**
	 * @see org.pixory.pxfoundation.SZNotification.Observer#notify(SZNotification)
	 */
	public void notify(SZNotification aNotification)
	{
		if (aNotification != null)
		{
			String aNotificationName = aNotification.name();

			if (aNotificationName.equals( BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME))
			{
				LOG.debug( "basic configuration changed");

				PXFilePath anImageRoot = this.getConfiguration().getImageRoot();
				if (anImageRoot != null)
				{
					PXAlbumManager anAlbumManager = PXAlbumManager.getInstance();
					anAlbumManager.setAlbumRoot( anImageRoot.getFile());
				}
			}
			else if (aNotificationName.equals( AdvancedConfiguration.DID_CHANGE_NOTIFICATION_NAME))
			{
				LOG.debug( "advanced configuration changed");
				this.checkBackgroundThumbnailer();
			}
		}
	}

	/**
	 * The user wants to shut down pixory. So we send a shutdown notification,
	 * which is picked up by the servlet container to stop the Jetty HTTP server.
	 */
	public void shutdown()
	{
		SZNotification.Center defaultCenter = SZNotification.Center.defaultCenter();

		if (defaultCenter != null)
		{
			SZNotification notification = new SZNotification(
				NOTIFICATION_NAME_SHUTDOWN,
				null,
				null);

			defaultCenter.postNotification( notification);
		}

		PXObjectStore.getInstance().teardown();

		this.getFtpServer().stopServer();

	}

	public static class Context extends Object
	{
		public static boolean JETTY;
		public static boolean JETTY_4;
		public static boolean JETTY_5;
		public static boolean TOMCAT;
		public static boolean TOMCAT_4;
		public static boolean TOMCAT_5;
		public static boolean UNKNOWN;
	
		private Context()
		{
		}
		
		public static void init(ServletConfig servletConfig_)
		{
			ServletContext servletContext = servletConfig_.getServletContext();
			String serverInfo = servletContext.getServerInfo();
			boolean matched = false;
			
			if( serverInfo != null)
			{
				String[] components = StringUtils.split(serverInfo, "/");
				if( (components != null) && (components.length == 2))
				{
					String serverName = components[0].toLowerCase();
					String versionNumber = StringUtils.trimToNull(components[1]);
					
					if( StringUtils.contains(serverName, "jetty"))
					{
						matched = true;
						JETTY = true;
						if( versionNumber != null)
						{
							if( versionNumber.startsWith("4"))
							{
								JETTY_4 = true;
							}
							else if( versionNumber.startsWith("5"))
							{
								JETTY_5 = true;
							}
						}
					}
					else if( StringUtils.contains(serverName, "tomcat"))
					{
						matched = true;
						TOMCAT = true;
						if( versionNumber != null)
						{
							if( versionNumber.startsWith("4"))
							{
								TOMCAT_4 = true;
							}
							else if( versionNumber.startsWith("5"))
							{
								TOMCAT_5 = true;
							}
						}
					}
				}
			}
			
			if( ! matched)
			{
				UNKNOWN = true;
			}
			
		}
		
		public static String getDescription()
		{
			ToStringBuilder builder = new ToStringBuilder(Context.class);
			
			builder.append("JETTY", JETTY);
			builder.append("JETTY_4", JETTY_4);
			builder.append("JETTY_5", JETTY_5);
			builder.append("TOMCAT", TOMCAT);
			builder.append("TOMCAT_4", TOMCAT_4);
			builder.append("TOMCAT_5", TOMCAT_5);
			builder.append("UNKNOWN", UNKNOWN);

			return builder.toString();
		}
	}
}