// $Id: PXApplicationConfiguration.java,v 1.3 2006/01/20 10:53:20 tsapul Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.

package org.pixory.pxapplication;

import java.io.File;

import javax.servlet.ServletContext;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXBooleanUtility;
import org.pixory.pxfoundation.PXConfiguration;
import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXPathUtility;
import org.pixory.pxfoundation.SZNotification;

import org.pixory.pxmodel.PXConfigurationAttribute;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.pages.composer.BasicConfiguration;

/**
 * This class finds and holds application-wide configuration information. Most
 * of these values come from PXConfiguration or from System properties. This
 * class is meant to be a receiver of requests for configuration values, not an
 * active disseminator (message originator) to other parts of the application.
 * Active propagation of values originating here will be carried out by
 * PXApplication instance.
 *  
 */
public class PXApplicationConfiguration  implements	SZNotification.Observer
{
	private static final Log LOG = LogFactory.getLog( PXApplicationConfiguration.class);

	/** 'domain' for this application in the PXConfiguration system */
	private static final String CONFIGURATION_DOMAIN = "pixory";

	private static final String CONFIGURED_SERVLET_PORT_KEY = "servletPort";
	/** the user http requests/responses use this port */
	private static final int DEFAULT_SERVLET_PORT = 8081;

	/**
	 * key is used to look for System property (e.g. command line) for servlet
	 * port port
	 */
	private static final String PROPERTY_SERVLET_PORT_KEY = "servlet.port";

	private static final String FTP_PORT_KEY = "ftpPort";
	private static final int DEFAULT_FTP_PORT = 9091;

	private static final String SMTP_HOST_KEY = "smtpHost";
	private static final String SMTP_AUTH_KEY = "smtpAuthenticate";
	private static final boolean DEFAULT_SMTP_AUTH = false;
	private static final String SMTP_AUTH_USERNAME_KEY = "smtpUsername";
	private static final String SMTP_AUTH_PASSWORD_KEY = "smtpPassword";

	private static final String WAN_HOSTNAME_KEY = "wanHostname";
	/**
	 * specifies if URLs vended to the wan (invites, album URLs) should have port
	 * stripped off. Useful if dynamic dns provides port mapping
	 */
	private static final String MASK_WAN_PORT_KEY = "maskWanPort";
	private static final boolean DEFAULT_MASK_WAN_PORT = false;

	/**
	 * Is access to any Composer page permitted from outside the lan
	 */
	private static final String ALLOW_COMPOSER_WAN_LOGIN_KEY = "allowComposerWanLogin";
	private static final boolean DEFAULT_ALLOW_COMPOSER_WAN_LOGIN = false;

	private static final String ENABLE_BACKGROUND_THUMBNAILING_KEY = "enableBackgroundThumbnailing";
	private static final boolean DEFAULT_ENABLE_BACKGROUND_THUMBNAILING = true;

	private static final String USER_HOME_KEY = "user.home";
	private static final String DEFAULT_DATABASE_PATH_SUFFIX = ".pixory/data/pixory";
	

	/**
	 * PXConfiguration key
	 */
	private static final String DATABASE_PATH_KEY = "databasePath";

	/**
	 * Sytem property flags whether we are running in development mode or
	 * deployment mode; development mode implies that the web application will be
	 * run from an open directory structure, whereas deployment mode indicates
	 * that web application will be run from a war in lib dir
	 */
//	private static final String RUN_DEVELOPMENT_FLAG_KEY = "run.development";

	/**
	 * a key to a System property that could be set on the command line; when
	 * property is 'true', application composer pages can be reached without
	 * logging in
	 */
	private static final String LOGIN_DISABLED_KEY = "login.disabled";
	/**
	 * a key to a System property that could be set on the command line; when
	 * property is 'true', application vends raw Tapestry exception pages (good
	 * for development). When 'false', pages.ComposerException is vended
	 */
	private static final String EXCEPTION_DISPLAY_ENABLED_KEY = "exception.display.enabled";

//	private static final String BROWSER_LAUNCH_ENABLED_KEY = "browser.launch";
//	private static final Boolean DEFAULT_BROWSER_LAUNCH_ENABLED = Boolean.TRUE;

	/**
	 * a key to a System property that could be set on the command line; when
	 * property is 'true', PXApplication will 'unconfigure' the admin user
	 * account, so that the user will be thrown into the BasicConfiguration
	 * screen on startup. This supports password reset for lost passwords
	 */
	private static final String PASSWORD_RESET_KEY = "password.reset";

	/**
	 * a key to a System property that could be set on the command line; when
	 * property is 'true', the application will allow wan initializations
	 * (configuration for the very first time). The default is false.
	 */
	private static final String WAN_INITIALIZATION_ENABLED_KEY = "wan.initialization.enabled";
	private static final Boolean DEFAULT_WAN_INITIALIZATION_ENABLED = Boolean.FALSE;

	/**
	 * this is used as a ServletContext 'attribute' key, for the purpose of
	 * indirectly signalling into the Servlet itself
	 */
	private static final String CONTAINER_RUN_TYPE_KEY = "containerRunType";
	private static final String CONTAINER_RUN_TYPE_STANDALONE = "standalone";

	private static PXApplicationConfiguration _instance;

	private PXApplication _application;
	private Boolean _isLoginDisabled;
	private Boolean _isExceptionDisplayEnabled;
	//private Boolean _isBrowserLaunchEnabled;
	private String _defaultDatabasePath;
	private File _tempUploadDirectory;
	private Boolean _isStandalone;
	private PXFilePath _imageRoot;
	
	/** 'user'for this application under which the preference settings are store
	 *   this value is the same during lifetime of the application. 
	 */
	private String _userInstance = null;  
	

	private PXApplicationConfiguration()
	{
		super();

		SZNotification.Center.defaultCenter().addObserver(
			this,
			BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME,
			null);
	}

	public static PXApplicationConfiguration getInstance()
	{
		if (_instance == null)
		{
			_instance = new PXApplicationConfiguration();
		}
		return _instance;
	}

	public PXApplication getApplication()
	{
		return _application;
	}

	void setApplication(PXApplication application)
	{
		_application = application;
	}

	/**
	 * the port as reported by the PXConfiguration system, which might not be the
	 * same as the port the servlet is actually running on if the configuration
	 * has changed since the application was last restarted
	 */
	public Integer getConfiguredServletPort()
	{
		int aPort = PXConfiguration.getInt(
			CONFIGURED_SERVLET_PORT_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			DEFAULT_SERVLET_PORT);
		return new Integer( aPort);
	}

	/**
	 * changes set by calls to this method will not take effect until the
	 * application (servlet) is restarted
	 */
	public void setConfiguredServletPort(Integer port)
	{
		if (port != null)
		{
			PXConfiguration.putInt(
				CONFIGURED_SERVLET_PORT_KEY,
				port.intValue(),
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove(
				CONFIGURED_SERVLET_PORT_KEY,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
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

	public Integer getFtpPort()
	{
		int aPort = PXConfiguration.getInt(
			FTP_PORT_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			DEFAULT_FTP_PORT);

		return new Integer( aPort);
	}

	/**
	 * changes set by calls to this method will not take effect until the
	 * application is restarted
	 */
	public void setFtpPort(Integer port)
	{
		if (port != null)
		{
			PXConfiguration.putInt(
				FTP_PORT_KEY,
				port.intValue(),
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove( FTP_PORT_KEY, getUserInstance(), CONFIGURATION_DOMAIN);
		}
	}

	public String getSmtpHost()
	{
		return PXConfiguration.getString(
			SMTP_HOST_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			null);
	}

	public void setSmtpHost(String smtpHost)
	{
		if (smtpHost != null)
		{
			PXConfiguration.putString(
				SMTP_HOST_KEY,
				smtpHost,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove( SMTP_HOST_KEY, getUserInstance(), CONFIGURATION_DOMAIN);
		}
	}

	/**
	 * should application as mail client request SMTP authentication
	 */
	public Boolean getSmtpAuth()
	{
		boolean auth = PXConfiguration.getBoolean(
			SMTP_AUTH_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			DEFAULT_SMTP_AUTH);
		return new Boolean( auth);
	}

	public void setSmtpAuth(Boolean auth)
	{
		if (auth != null)
		{
			PXConfiguration.putBoolean(
				SMTP_AUTH_KEY,
				auth.booleanValue(),
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove( SMTP_AUTH_KEY, getUserInstance(), CONFIGURATION_DOMAIN);
		}
	}

	public String getSmtpAuthUsername()
	{
		return PXConfiguration.getString(
			SMTP_AUTH_USERNAME_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			null);
	}

	public void setSmtpAuthUsername(String smtpAuthUsername)
	{
		if (smtpAuthUsername != null)
		{
			PXConfiguration.putString(
				SMTP_AUTH_USERNAME_KEY,
				smtpAuthUsername,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove(
				SMTP_AUTH_USERNAME_KEY,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
	}

	public String getSmtpAuthPassword()
	{
		return PXConfiguration.getString(
			SMTP_AUTH_PASSWORD_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			null);
	}

	public void setSmtpAuthPassword(String smtpAuthPassword)
	{
		if (smtpAuthPassword != null)
		{
			PXConfiguration.putString(
				SMTP_AUTH_PASSWORD_KEY,
				smtpAuthPassword,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove(
				SMTP_AUTH_PASSWORD_KEY,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
	}

	public String getWanHostname()
	{
		return PXConfiguration.getString(
			WAN_HOSTNAME_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			null);
	}

	public void setWanHostname(String wanHostname)
	{
		if (wanHostname != null)
		{
			PXConfiguration.putString(
				WAN_HOSTNAME_KEY,
				wanHostname,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove( WAN_HOSTNAME_KEY, getUserInstance(), CONFIGURATION_DOMAIN);
		}
	}

	public Boolean getMaskWanPort()
	{
		boolean mask = PXConfiguration.getBoolean(
			MASK_WAN_PORT_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			DEFAULT_MASK_WAN_PORT);
		return new Boolean( mask);
	}

	public void setMaskWanPort(Boolean mask)
	{
		if (mask != null)
		{
			PXConfiguration.putBoolean(
				MASK_WAN_PORT_KEY,
				mask.booleanValue(),
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove( MASK_WAN_PORT_KEY, getUserInstance(), CONFIGURATION_DOMAIN);
		}
	}

	public Integer getWanPort()
	{
		Integer getWanPort = null;
		Boolean aMaskWanPort = this.getMaskWanPort();

		if (aMaskWanPort.booleanValue() == false)
		{
			getWanPort = this.getServletPort();
		}

		return getWanPort;
	}

	public Boolean getBackgroundThumbnailingEnabled()
	{
		boolean enable = PXConfiguration.getBoolean(
			ENABLE_BACKGROUND_THUMBNAILING_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			DEFAULT_ENABLE_BACKGROUND_THUMBNAILING);
		return new Boolean( enable);
	}

	public void setBackgroundThumbnailingEnabled(Boolean enable)
	{
		if (enable != null)
		{
			PXConfiguration.putBoolean(
				ENABLE_BACKGROUND_THUMBNAILING_KEY,
				enable.booleanValue(),
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove(
				ENABLE_BACKGROUND_THUMBNAILING_KEY,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
	}

	public Boolean getAllowComposerWanLogin()
	{
		boolean allow = PXConfiguration.getBoolean(
			ALLOW_COMPOSER_WAN_LOGIN_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			DEFAULT_ALLOW_COMPOSER_WAN_LOGIN);
		return new Boolean( allow);
	}

	public void setAllowComposerWanLogin(Boolean allowComposerWanLogin)
	{
		if (allowComposerWanLogin != null)
		{
			PXConfiguration.putBoolean(
				ALLOW_COMPOSER_WAN_LOGIN_KEY,
				allowComposerWanLogin.booleanValue(),
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove(
				ALLOW_COMPOSER_WAN_LOGIN_KEY,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
	}

	public String getDatabasePath()
	{
		return PXConfiguration.getString(
			DATABASE_PATH_KEY,
			getUserInstance(),
			CONFIGURATION_DOMAIN,
			getDefaultDatabasePath());
	}

	public void setDatabasePath(String databasePath)
	{
		if (databasePath != null)
		{
			PXConfiguration.putString(
				DATABASE_PATH_KEY,
				databasePath,
				getUserInstance(),
				CONFIGURATION_DOMAIN);
		}
		else
		{
			PXConfiguration.remove( DATABASE_PATH_KEY, getUserInstance(), CONFIGURATION_DOMAIN);
		}
	}

//	public boolean isRunDevelopment()
//	{
//		return Boolean.getBoolean( RUN_DEVELOPMENT_FLAG_KEY);
//	}
    public boolean isLoginDisabled()
    {
        if (_isLoginDisabled == null)
        {
            String aLoginDisabledString = System.getProperty( LOGIN_DISABLED_KEY);
            if ((aLoginDisabledString != null)
                && (aLoginDisabledString.equalsIgnoreCase( "true")))
            {
                _isLoginDisabled = Boolean.TRUE;
                LOG.info( "login is disabled");
            }
            else
            {
                _isLoginDisabled = Boolean.FALSE;
                LOG.info( "login is enabled");
            }
        }
        return _isLoginDisabled.booleanValue();
    }

	public boolean isExceptionDisplayEnabled()
	{
		if (_isExceptionDisplayEnabled == null)
		{
			String aDisplayEnabledString = System.getProperty( EXCEPTION_DISPLAY_ENABLED_KEY);
			if ((aDisplayEnabledString != null)
				&& (aDisplayEnabledString.equalsIgnoreCase( "true")))
			{
				_isExceptionDisplayEnabled = Boolean.TRUE;
				LOG.info( "exception display is enabled");
			}
			else
			{
				_isExceptionDisplayEnabled = Boolean.FALSE;
				LOG.info( "exception display is disabled");
			}
		}
		return _isExceptionDisplayEnabled.booleanValue();
	}

//	public boolean isBrowserLaunchEnabled()
//	{
//		if (_isBrowserLaunchEnabled == null)
//		{
//			_isBrowserLaunchEnabled = DEFAULT_BROWSER_LAUNCH_ENABLED;
//
//			String aLaunchEnabledString = System.getProperty( BROWSER_LAUNCH_ENABLED_KEY);
//			if (aLaunchEnabledString != null)
//			{
//				_isBrowserLaunchEnabled = Boolean.valueOf( aLaunchEnabledString);
//			}
//
//			if (_isBrowserLaunchEnabled.booleanValue() == true)
//			{
//				LOG.info( "browser launch is enabled");
//			}
//			else
//			{
//				LOG.info( "browser launch is disabled");
//			}
//		}
//		return _isBrowserLaunchEnabled.booleanValue();
//	}
    public boolean isWanInitializationEnabled()
    {
        return PXBooleanUtility.getBoolean(
            WAN_INITIALIZATION_ENABLED_KEY,
            DEFAULT_WAN_INITIALIZATION_ENABLED.booleanValue());
    }

	public boolean isPasswordResetRequested()
	{
		return Boolean.getBoolean( PASSWORD_RESET_KEY);
	}

	/**
	 * @return true if application is running in an embedded Jetty based
	 *         ServletContainer. false if running in an external app server.
	 */
	public boolean isStandalone()
	{
		if (_isStandalone == null)
		{
			PXApplication anApplication = this.getApplication();

			if (anApplication != null)
			{
				ServletContext aServletContext = this.getApplication().getServletContext();

				String aRunTypeValue = (String) aServletContext.getAttribute( CONTAINER_RUN_TYPE_KEY);

				if ((aRunTypeValue != null)
					&& (aRunTypeValue.equals( CONTAINER_RUN_TYPE_STANDALONE)))
				{
					_isStandalone = Boolean.TRUE;
				}
				else
				{
					_isStandalone = Boolean.FALSE;
				}

				LOG.info( _isStandalone);
			}
			else
			{
				String aMessage = "must setApplication before calling this method";
				throw new IllegalStateException( aMessage);
			}
		}
		return _isStandalone.booleanValue();
	}

	/**
	 * @return true if the user has completed mandatory application configuration
	 *         (BasicConfiguration)
	 */
	public boolean isConfigured()
	{
		return PXUserAccount.existsConfiguredAdminAccount().booleanValue();
	}

	private String getDefaultDatabasePath()
	{
		if (_defaultDatabasePath == null)
		{
			String aHomeDir = System.getProperty( USER_HOME_KEY);
			String aPath = aHomeDir + File.separator
				+ DEFAULT_DATABASE_PATH_SUFFIX;

			_defaultDatabasePath = PXPathUtility.pathByNormalizingSeparators( aPath);
		}
		return _defaultDatabasePath;
	}

	public File getTempUploadDirectory()
	{
		if (_tempUploadDirectory == null)
		{
			PXFilePath aRoot = this.getImageRoot();
			if (aRoot != null)
			{
				File aRootFile = aRoot.getFile();

				_tempUploadDirectory = new File( aRootFile, ".pixory/tmp");
			}
		}
		return _tempUploadDirectory;
	}

	/**
	 * imageRoot is a slightly funny configuration value right now. It's a per
	 * userAccount configuration value, but we also assume as a convenience that
	 * there is only 1 composer account, the admin account, which configures the
	 * application wide imageRoot. The application wide imageRoot is needed for
	 * things like background thumbnailing
	 * 
	 * @return the imageRoot configured by the adminAccount
	 */
	public PXFilePath getImageRoot()
	{
		if (_imageRoot == null)
		{
			if (PXUserAccount.existsConfiguredAdminAccount().booleanValue())
			{
				PXUserAccount anAdminAccount = PXUserAccount.getAdminAccount();
				String anImageRoot = (String) anAdminAccount.getConfiguration( PXConfigurationAttribute.IMAGE_ROOT);

				if (anImageRoot != null)
				{
					_imageRoot = new PXFilePath( anImageRoot);
				}
			}
		}
		return _imageRoot;
	}

	/**
	 * @see org.pixory.pxfoundation.SZNotification.Observer#notify(SZNotification)
	 */
	public void notify(SZNotification aNotification)
	{
		if (aNotification.name().equals(
			BasicConfiguration.DID_CHANGE_NOTIFICATION_NAME))
		{
			LOG.debug( "configuration changed");

			_imageRoot = null;
		}
	}

	public String getUserInstance() {
		return _userInstance;
	}

	public void setUserInstance(String instance) {
		_userInstance = instance;
	}

}