// $Id: PXApplication.java,v 1.6 2005/02/05 02:29:41 jpanico Exp $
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
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.multipart.DefaultMultipartDecoder;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.PXLogConfiguration;
import org.pixory.pxfoundation.PXPathUtility;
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
	private static final String NOTIFICATION_NAME_STOP_ACCEPTING = "stop-accepting";
	
	//datalocation is the Servlet config paramater
	private static final String PIXORY_HOME = "pixory_home";
	
	//instance is the Servlet config parameter
	private static final String USER_INSTANCE = "user_instance";

	private PXApplicationConfiguration _configuration;
	private PXFtpServer _ftpServer;
	private final Map _jobs = Collections.synchronizedMap( new HashMap());
	private HttpServletRequest _stopAfterRequest;
	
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

		Context.init(config_);

		PXObjectStore anObjectStore = null;

		try
		{
			super.init( config_);
	        //	fetch Pixory home. For databse and logging.
			String dataloc = getInitParameter(PIXORY_HOME);
			PXLogConfiguration.configure(dataloc);
			LOG.info(Context.getDescription());
			PXApplicationConfiguration aConfiguration = this.getConfiguration();
			
			// fetch the instance under which some settings are stored in the Preferences.
			String instance = getInitParameter(USER_INSTANCE);
			if (instance!=null && !instance.equals(""))
			{	
			   aConfiguration.setUserInstance(instance);
			} 
			
			String aPath = dataloc + File.separator	+ "data" + File.separator + "pixory";

		    String databasePath = PXPathUtility.pathByNormalizingSeparators(aPath);
		    
			
			if (dataloc!=null && !dataloc.equals(""))
			{	
			   aConfiguration.setDatabasePath(databasePath);
			}   
			
			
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

			File tempUploadDir = aConfiguration.getTempUploadDirectory();
			if (tempUploadDir != null)
			{
				if (!tempUploadDir.exists())
				{
					tempUploadDir.mkdirs();
				}

				DefaultMultipartDecoder.getSharedInstance().setRepositoryPath(
					tempUploadDir.getAbsolutePath());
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

	public void service(HttpServletRequest request_, HttpServletResponse response_)
		throws ServletException, IOException
	{
		String aRequestDescription = PXServletUtility.getRequestDescription( request_);

		LOG.debug( "servicing request " + aRequestDescription);

		this.checkBackgroundThumbnailer();

		super.service( request_, response_);

		LOG.debug( "done servicing request " + aRequestDescription);
		
		if((_stopAfterRequest != null) && (_stopAfterRequest == request_))
		{
			LOG.debug("_stopAfterRequest matches current request");
			
			this.stop();
		}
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
	 * The user wants to shut down standalone pixory. Shutdown is a two-stage proces.
	 * In the first stage, the app server stops accepting connections, but will continue
	 * to service already accepted requests. This allows the RequestCycle that is calling
	 * this method to finish. This method also sets a flag that tells the main processing
	 * loop to call the second stage of the shutdown after it has serviced the request in cycle_.  
	 */
	public void shutdown(IRequestCycle cycle_)
	{		
		_stopAfterRequest = cycle_.getRequestContext().getRequest();
	}

	private void stop()
	{
		LOG.debug("stopping application");
		
		PXObjectStore.getInstance().teardown();

		this.getFtpServer().stopServer();
		
		SZNotification.Center defaultCenter = SZNotification.Center.defaultCenter();

		if (defaultCenter != null)
		{
			// tell the ServletContainer shutdown
			SZNotification notification = new SZNotification(
				NOTIFICATION_NAME_SHUTDOWN,
				null,
				null);

			defaultCenter.postNotification( notification);
		}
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