// $Id: ServletContainer.java,v 1.1 2004/11/23 04:10:37 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.

import java.io.File;
import java.io.IOException;
import java.net.BindException;

import javax.servlet.ServletContext;

import org.apache.commons.lang.SystemUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.mortbay.http.HttpContext;
import org.mortbay.http.HttpException;
import org.mortbay.http.HttpFields;
import org.mortbay.http.HttpRequest;
import org.mortbay.http.HttpResponse;
import org.mortbay.http.SocketListener;
import org.mortbay.http.handler.AbstractHttpHandler;
import org.mortbay.jetty.Server;
import org.mortbay.jetty.servlet.ServletHandler;
import org.mortbay.jetty.servlet.WebApplicationContext;
import org.mortbay.util.InetAddrPort;
import org.mortbay.util.MultiException;

import org.pixory.pxfoundation.PXConfiguration;
import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXLogConfiguration;
import org.pixory.pxfoundation.SZNotification;
import org.pixory.pxfoundation.SZNotification.Center;
import org.pixory.pxfoundation.SZNotification.Observer;

import org.pixory.pxnet.BrowserLauncher;

/**
 * Configures and launches the ServletContainer that Tapestry sits in.
 */
public class ServletContainer extends Object implements Observer
{
	private static final Log LOG = LogFactory.getLog( ServletContainer.class);

	/** for ServletContext mapping */
	private static final String APPLICATION_CONTEXT_PATH = "/pixory";
	/**
	 * the path to redirect to in case the url cannot be mapped to a
	 * Servlet/Application Context
	 */
	private static final String DEFAULT_SERVLET_PATH = APPLICATION_CONTEXT_PATH
		+ "/pxapplication";

	private static final String WEB_ARCHIVE_NAME = "pxapplication.war";

	/**
	 * this is used as a ServletContext 'attribute' key, for the purpose of
	 * indirectly signalling into the Servlet itself
	 */
	private static final String CONTAINER_RUN_TYPE_KEY = "containerRunType";
	private static final String CONTAINER_RUN_TYPE_STANDALONE = "standalone";

	/** to SocketListener; secs; -1 is no linger */
	private static final int CONNECTION_LINGER_TIME = -1;
	/** to SocketListener; ms; */
	private static final int CONNECTION_MAX_IDLE_TIME = 300000;
	private static final int CONNECTION_MAX_THREADS = 15;
	/** to SocketListener; */
	private static final int CONNECTION_MIN_THREADS = 5;

	private static final String NOTIFICATION_NAME_SHUTDOWN = "shutdown";
	
	private static ServletContainer _instance;

	private Server _server;
	
	private ServletContainer()
	{
	}

	public static ServletContainer getInstance()
	{
		if (_instance == null)
		{
			_instance = new ServletContainer();
		}

		return _instance;
	}

	public static void main(String[] args_)
	{
		PXLogConfiguration.configure();
		
		boolean shouldTerminate = false;
		ServletContainer container = null;

		try
		{
			PXApplicationInstaller.ensureInstalled();

			LOG.info( "starting jetty Servlet container");

			container = ServletContainer.getInstance();
			container.registerObserver();

			try
			{
				container.startServer();
			}
			catch (Exception e)
			{
				if (e instanceof MultiException)
				{
					e = ((MultiException) e).getException( 0);
				}

				if ((e instanceof BindException)
					&& (!PXApplicationConfiguration.getInstance().isRunDevelopment()))
				{
					String message = "It appears that an instance of Pixory is already running!\nCannot start new instance!";

					LOG.warn( message);
					System.err.println( message);

					shouldTerminate = true;
				}
				else
				{
					throw e;
				}
			}

			if (container != null)
			{
				container.ensureBrowserLaunch();
			}
		}
		catch (Throwable t)
		{
			LOG.error( null, t);
		}

		if (shouldTerminate)
		{
			container.terminateServer();
		}
	}

	/**
	 * launches web browser, if it's called for.
	 */
	private void ensureBrowserLaunch()
	{
		if (PXApplicationConfiguration.getInstance().isBrowserLaunchEnabled())
		{
			try
			{
				String launchUrl = this.getLaunchUrl();
				if (launchUrl != null)
				{
					String message = "Launching browser with URL: " + launchUrl;
					LOG.debug( message);

					BrowserLauncher.openURL( launchUrl);
				}
				else
				{
					String message = "Could not determine launch URL";
					LOG.warn( message);
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
	}

	private String getLaunchUrl()
	{
		Integer servletPort = PXApplicationConfiguration.getInstance().getServletPort();

		return "http://127.0.0.1:" + servletPort
			+ "/pixory/pxapplication?service=page/AlbumBrowser";
	}

	public Server getServer() throws Exception
	{
		if (_server == null)
		{
			PXApplicationConfiguration configuration = PXApplicationConfiguration.getInstance();

			int port = configuration.getServletPort().intValue();
			InetAddrPort socketPort = new InetAddrPort( port);
			SocketListener listener = new SocketListener( socketPort);
			String applicationPath = "lib/" + WEB_ARCHIVE_NAME;

			LOG.debug("listener: " + listener);
			
			if (configuration.isRunDevelopment())
			{
				applicationPath = ".";
				
				LOG.debug("applicationPath: " + new File(".").getAbsolutePath());
			}

			listener.setLingerTimeSecs( CONNECTION_LINGER_TIME);
			listener.setMaxIdleTimeMs( CONNECTION_MAX_IDLE_TIME);
			listener.setMaxThreads( CONNECTION_MAX_THREADS);
			listener.setMinThreads( CONNECTION_MIN_THREADS);

			_server = new Server();
			_server.addListener( listener);

			WebApplicationContext applicationContext = _server.addWebApplication(
				APPLICATION_CONTEXT_PATH,
				applicationPath);
			applicationContext.setDefaultsDescriptor(null);
			
			ServletHandler handler = applicationContext.getServletHandler();

			handler.addServlet( "/", "org.pixory.pxapplication.PXDefaultServlet");
			ServletContext servletContext = handler.getServletContext();

			if (servletContext != null)
			{
				servletContext.setAttribute(
					CONTAINER_RUN_TYPE_KEY,
					CONTAINER_RUN_TYPE_STANDALONE);
			}
			else
			{
				LOG.warn( "could not acquire ServletContext");
			}

			HttpContext context = _server.addContext( "/");

			context.addHandler( new RedirectHandler( DEFAULT_SERVLET_PATH));
		}
		return _server;
	}

	private void startServer() throws Exception
	{
		Server server = getServer();

		if (server != null)
		{
			server.start();
		}
	}

	private void stopServer() throws Exception
	{
		Server server = getServer();

		if (server != null)
		{
			server.stop();
		}
	}

	/**
	 * this is a hard termination; it goes through the motions of a graceful
	 * stop, but then kills the VM for good measure; used in rare cases where
	 * there is some possiblity that some non-daemon thread somewhere in the
	 * system can't be stopped
	 */
	private void terminateServer()
	{
		try
		{
			Server server = getServer();

			if (server != null)
			{
				server.stop();
			}

			Thread.sleep( 7000);
		}
		catch (Exception e)
		{
		}

		System.exit( 0);
	}

	/**
	 * Register this instance of ServletContainer with SZNotification. We are
	 * interested in receiving Server shutdown notifications.
	 *  
	 */
	private void registerObserver()
	{
		Center defaultCenter = Center.defaultCenter();

		if (defaultCenter != null)
		{
			defaultCenter.addObserver( this, NOTIFICATION_NAME_SHUTDOWN, null);
		}
	}

	/**
	 * Implementation of the SZNotification.Observer interface. This method is
	 * called when a notification occurs.
	 * 
	 * @param notification_
	 *           the received notification
	 *  
	 */
	public void notify(SZNotification notification_)
	{
		LOG.info( "received notification: " + notification_);

		if (notification_ != null)
		{
			if (notification_.name().equals( NOTIFICATION_NAME_SHUTDOWN))
			{
				LOG.info( "received shutdown notification, starting shutdown thread");

				new ShutdownThread().start();
			}
		}
	}

	private static class PXApplicationInstaller extends Object
	{
		private static final Log LOG = LogFactory.getLog( PXApplicationInstaller.class);

		private static final String INSTALL_SOURCE_DIR_NAME = "install";

		private PXApplicationInstaller()
		{
			super();
		}

		private static void ensureInstalled()
		{
			if ((!PXApplicationConfiguration.getInstance().isIntalled())
				&& (SystemUtils.IS_OS_MAC_OSX) )
			{
				//install the log configuration file to the user's Library folder
				File aCurrentDir = PXFileUtility.getCurrentDirectory();
				File aSourceDir = new File( aCurrentDir, INSTALL_SOURCE_DIR_NAME);

				if (aSourceDir.exists())
				{
					File aConfigFile = new File(
						aSourceDir,
						PXLogConfiguration.CONFIGURATION_FILE_NAME);
					if (aConfigFile.exists())
					{
						File anAppLibraryDir = PXFileUtility.getApplicationLibraryDirectory();
						File aLogDir = new File(
							anAppLibraryDir,
							PXLogConfiguration.CONFIGURATION_DIR_NAME);
						if (!aLogDir.exists())
						{
							aLogDir.mkdirs();
						}
						File aDestinationFile = new File(
							aLogDir,
							PXLogConfiguration.CONFIGURATION_FILE_NAME);

						try
						{
							PXFileUtility.copyFile( aConfigFile, aDestinationFile);
							PXApplicationConfiguration.getInstance().setInstalled(
								true);
						}
						catch (Exception e)
						{
							e.printStackTrace();
						}

					}
					else
					{
						System.out.println( "warning: couldn't find source file: "
							+ aConfigFile);
					}
				}
				else
				{
					System.out.println( "warning: couldn't find source dir: "
						+ aSourceDir);
				}
			}
		}
	}

	/**
	 * ServletContainer needs to reference a couple of ApplicationConfiguration
	 * values, but that class lives in the .war, which is not accessible to the
	 * container. The immediate solution is to clone the small subset of
	 * ApplicationConfiguration into this class
	 * 
	 * See pxapplication.PXApplicationConfiguration for javadocs
	 *  
	 */
	private static class PXApplicationConfiguration extends Object
	{
		private static final Log LOG = LogFactory.getLog( PXApplicationConfiguration.class);

		private static final String CONFIGURATION_DOMAIN = "pixory";
		private static final String INSTALLED_KEY = "installed";
		private static final String CONFIGURED_SERVLET_PORT_KEY = "servletPort";
		private static final int DEFAULT_SERVLET_PORT = 8081;
		private static final String PROPERTY_SERVLET_PORT_KEY = "servlet.port";
		private static final String RUN_DEVELOPMENT_FLAG_KEY = "run.development";
		private static final String BROWSER_LAUNCH_ENABLED_KEY = "browser.launch";
		private static final Boolean DEFAULT_BROWSER_LAUNCH_ENABLED = Boolean.TRUE;

		private static PXApplicationConfiguration _instance;

		private Boolean _isBrowserLaunchEnabled;

		private PXApplicationConfiguration()
		{
			super();
		}

		public static PXApplicationConfiguration getInstance()
		{
			if (_instance == null)
			{
				_instance = new PXApplicationConfiguration();
			}
			return _instance;
		}

		/**
		 * one-time installation tasks, since we don't have an installer
		 */
		public boolean isIntalled()
		{
			return PXConfiguration.getBoolean(
				INSTALLED_KEY,
				null,
				CONFIGURATION_DOMAIN,
				false);
		}

		public void setInstalled(boolean installed)
		{
			PXConfiguration.putBoolean(
				INSTALLED_KEY,
				installed,
				null,
				CONFIGURATION_DOMAIN);
		}

		public Integer getConfiguredServletPort()
		{
			int aPort = PXConfiguration.getInt(
				CONFIGURED_SERVLET_PORT_KEY,
				null,
				CONFIGURATION_DOMAIN,
				DEFAULT_SERVLET_PORT);
			return new Integer( aPort);
		}

		public Integer getPropertyServletPort()
		{
			return Integer.getInteger( PROPERTY_SERVLET_PORT_KEY);
		}

		public Integer getServletPort()
		{
			Integer getServletPort = this.getPropertyServletPort();

			if (getServletPort == null)
			{
				getServletPort = this.getConfiguredServletPort();
			}
			return getServletPort;
		}

		public boolean isRunDevelopment()
		{
			return Boolean.getBoolean( RUN_DEVELOPMENT_FLAG_KEY);
		}

		public boolean isBrowserLaunchEnabled()
		{
			if (_isBrowserLaunchEnabled == null)
			{
				_isBrowserLaunchEnabled = DEFAULT_BROWSER_LAUNCH_ENABLED;

				String aLaunchEnabledString = System.getProperty( BROWSER_LAUNCH_ENABLED_KEY);
				if (aLaunchEnabledString != null)
				{
					_isBrowserLaunchEnabled = Boolean.valueOf( aLaunchEnabledString);
				}

				if (_isBrowserLaunchEnabled.booleanValue() == true)
				{
					LOG.info( "browser launch is enabled");
				}
				else
				{
					LOG.info( "browser launch is disabled");
				}
			}
			return _isBrowserLaunchEnabled.booleanValue();
		}
	}

	/**
	 * Inner class used for stopping the Jetty server. This needs to be done in a
	 * separate thread so that the current request cycle can finish.
	 *  
	 */
	private class ShutdownThread extends Thread
	{

		public void run()
		{
			try
			{
				ServletContainer.this.stopServer();
			}
			catch (Throwable t)
			{
				LOG.error( null, t);
			}
		}
	}

	public static class RedirectHandler extends AbstractHttpHandler
	{
		private static final Log LOG = LogFactory.getLog( RedirectHandler.class);

		private String _redirectPath;

		public RedirectHandler(String redirectPath)
		{
			_redirectPath = redirectPath;
		}

		public void handle(
			String pathInContext_,
			String pathParams_,
			HttpRequest request_,
			HttpResponse response_) throws HttpException, IOException
		{
			LOG.info( "handling pathInContext: " + pathInContext_ + " pathParams: "
				+ pathParams_);

			StringBuffer aNewUrl = request_.getRootURL().append( _redirectPath);

			response_.setField( HttpFields.__Location, aNewUrl.toString());
			response_.setStatus( HttpResponse.__302_Moved_Temporarily);
			// shouldn't really need this. Workaround for bug Greg introduced
			response_.commit();

			request_.setHandled( true);
		}
	}
}