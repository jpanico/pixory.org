// $Id: ServletContainer.java,v 1.6 2004/11/17 23:27:06 jpanico Exp $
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
	/** to SocketListener; ms; */
	private static final int CONNECTION_MAX_STOP_TIME = 10000;
	/** to SocketListener; */
	private static final int CONNECTION_MAX_THREADS = 15;
	/** to SocketListener; */
	private static final int CONNECTION_MIN_THREADS = 5;

	private static final String NOTIFICATION_NAME_SHUTDOWN = "shutdown";

	private static Server _server;
	private static ServletContainer _instance;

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

	public static void main(String args[])
	{
		PXLogConfiguration.configure();
		
		boolean aShouldTerminate = false;
		ServletContainer aContainer = null;

		try
		{
			PXApplicationInstaller.ensureInstalled();

			// try to figure out why this PXDeMultiExceptionLog statement doesn't
			// work
			LOG.info( "starting jetty Servlet container");

			aContainer = ServletContainer.getInstance();

			//aContainer.configureJettyCodeLogging();
			//aContainer.configureHttpRequestLogging();
			aContainer.registerObserver();

			try
			{
				aContainer.startServer();
			}
			catch (Exception anException)
			{
				if (anException instanceof MultiException)
				{
					anException = ((MultiException) anException).getException( 0);
				}

				if ((anException instanceof BindException)
					&& (!PXApplicationConfiguration.getInstance().isRunDevelopment()))
				{
					String aMessage = "It appears that an instance of Pixory is already running!"
						+ " Cannot start new instance";
					LOG.warn( aMessage);
					System.err.println( aMessage);

					aShouldTerminate = true;
				}
				else
				{
					throw anException;
				}
			}

			if (aContainer != null)
			{
				aContainer.ensureBrowserLaunch();
			}
		}
		catch (Throwable t)
		{
			LOG.error( null, t);
		}

		if (aShouldTerminate)
		{
			aContainer.terminateServer();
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
				String aLaunchUrl = this.getLaunchUrl();
				if (aLaunchUrl != null)
				{
					String aMessage = "Launching browser with URL: " + aLaunchUrl;
					LOG.debug( aMessage);

					BrowserLauncher.openURL( aLaunchUrl);
				}
				else
				{
					String aMessage = "Could not determine launch URL";
					LOG.warn( aMessage);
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
		Integer aServletPort = PXApplicationConfiguration.getInstance().getServletPort();

		return "http://127.0.0.1:" + aServletPort
			+ "/pixory/pxapplication?service=page/AlbumBrowser";
	}

	public Server getServer() throws Exception
	{
		if (_server == null)
		{
			PXApplicationConfiguration aConfiguration = PXApplicationConfiguration.getInstance();

			int aPort = aConfiguration.getServletPort().intValue();
			InetAddrPort aSocketPort = new InetAddrPort( aPort);
			SocketListener aListener = new SocketListener( aSocketPort);
			String anApplicationPath = "lib/" + WEB_ARCHIVE_NAME;

			if (aConfiguration.isRunDevelopment())
			{
				anApplicationPath = "../pxapplication";
			}

			aListener.setLingerTimeSecs( CONNECTION_LINGER_TIME);
			aListener.setMaxIdleTimeMs( CONNECTION_MAX_IDLE_TIME);
			aListener.setMaxStopTimeMs( CONNECTION_MAX_STOP_TIME);
			aListener.setMaxThreads( CONNECTION_MAX_THREADS);
			aListener.setMinThreads( CONNECTION_MIN_THREADS);

			_server = new Server();
			_server.addListener( aListener);

			WebApplicationContext anApplicationContext = _server.addWebApplication(
				APPLICATION_CONTEXT_PATH,
				anApplicationPath);
			ServletHandler aHandler = anApplicationContext.getServletHandler();

			aHandler.addServlet( "/", "org.pixory.pxapplication.PXDefaultServlet");
			ServletContext aServletContext = aHandler.getServletContext();

			if (aServletContext != null)
			{
				aServletContext.setAttribute(
					CONTAINER_RUN_TYPE_KEY,
					CONTAINER_RUN_TYPE_STANDALONE);
			}
			else
			{
				LOG.warn( "could not acquire ServletContext");
			}

			HttpContext aContext = _server.addContext( "/");

			aContext.addHandler( new RedirectHandler( DEFAULT_SERVLET_PATH));
		}
		return _server;
	}

	private void startServer() throws Exception
	{
		Server aServer = getServer();

		if (aServer != null)
		{
			aServer.start();
		}
	}

	private void stopServer() throws Exception
	{
		Server aServer = getServer();

		if (aServer != null)
		{
			aServer.stop();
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
			Server aServer = getServer();

			if (aServer != null)
			{
				aServer.stop();
			}

			Thread.sleep( 7000);
		}
		catch (Exception e)
		{
		}

		System.exit( 0);
	}

	//	private void configureJettyCodeLogging()
	//	{
	//		Class theJettyLogSinkClazz = PXJettyLogSink.Log.class;
	//		PXJettyLogSink aSink = new PXJettyLogSink(
	//			theJettyLogSinkClazz,
	//			PXDeMultiExceptionLog.DEBUG);
	//		Log.instance().add( aSink);
	//
	//		Logger aJettyLogger = Logger.getLogger( theJettyLogSinkClazz);
	//
	//		if (aJettyLogger != null)
	//		{
	//			Level aLevel = aJettyLogger.getLevel();
	//
	//			if (aLevel != null)
	//			{
	//				if (Level.DEBUG.isGreaterOrEqual( aLevel))
	//				{
	//					Code.setDebug( true);
	//
	//					if (aLevel == Level.DEBUG)
	//					{
	//						Code.setVerbose( 0);
	//					}
	//					else if (aLevel instanceof PXJettyLogLevel)
	//					{
	//						if (((PXJettyLogLevel) aLevel) == PXJettyLogLevel.TRACE)
	//						{
	//							Code.setVerbose( 1);
	//						}
	//						else if (((PXJettyLogLevel) aLevel) == PXJettyLogLevel.OBSESS)
	//						{
	//							Code.setVerbose( 2);
	//						}
	//					}
	//				}
	//			}
	//		}
	//	}

	//	public void configureHttpRequestLogging() throws Exception
	//	{
	//		Server aServer = getServer();
	//
	//		if (aServer != null)
	//		{
	//			PXRequestLog aRequestLog = new PXRequestLog(
	//				PXDeMultiExceptionLog.DEBUG);
	//
	//			aServer.setRequestLog( aRequestLog);
	//		}
	//	}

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
			String pathInContext,
			String pathParams,
			HttpRequest request,
			HttpResponse response) throws HttpException, IOException
		{
			LOG.info( "handling pathInContext: " + pathInContext + " pathParams: "
				+ pathParams);

			StringBuffer aNewUrl = request.getRootURL().append( _redirectPath);

			response.setField( HttpFields.__Location, aNewUrl.toString());
			response.setStatus( HttpResponse.__302_Moved_Temporarily);
			// shouldn't really need this. Workaround for bug Greg introduced
			response.commit();

			request.setHandled( true);
		}
	}
}