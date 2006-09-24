// $Id: PXApplicationConfiguration.java,v 1.4 2006/08/29 18:44:37 tsapul Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.pixory.pxfoundation.PXBooleanUtility;
import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxmodel.PXSettings;

import javax.servlet.ServletContext;
import java.io.File;


/**
 * This class finds and holds application-wide configuration information. Most
 * of these values come from PXConfiguration or from System properties. This
 * class is meant to be a receiver of requests for configuration values, not an
 * active disseminator (message originator) to other parts of the application.
 * Active propagation of values originating here will be carried out by
 * PXApplication instance.
 *  
 */
public class PXApplicationConfiguration
{
	private static final Log LOG = LogFactory.getLog( PXApplicationConfiguration.class);

	private static final String DEFAULT_DATABASE_PATH_SUFFIX = ".pixory/data/pixory";
	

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

    private String _databasePath = DEFAULT_DATABASE_PATH_SUFFIX;

    public String getDatabasePath() {
        return _databasePath;
    }

    public void setDatabasePath(String _databasePath) {
        this._databasePath = _databasePath;
    }


	private File _tempUploadDirectory;
	private Boolean _isStandalone;

	/** 'user'for this application under which the preference settings are store
	 *   this value is the same during lifetime of the application. 
	 */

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

	public PXApplication getApplication()
	{
		return _application;
	}

	void setApplication(PXApplication application)
	{
		_application = application;
	}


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
        if (this.getImageRoot()==null){
            return false;
        }
        return true;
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


    public Integer getWanPort()
	{
		Integer getWanPort = null;
		Boolean aMaskWanPort = PXSettings.getSettings().getMaskWanPort();

		if (aMaskWanPort.booleanValue() == false)
		{
			getWanPort = PXSettings.getSettings().getServletPort();
		}

		return getWanPort;
	}

    /**
	 *
	 * @return the imageRoot
	 */
	public PXFilePath getImageRoot()
	{

        PXFilePath imageRoot = null;
        String imageFolder = PXSettings.getSettings().getImageDirectory();
        if (imageFolder != null)
		{
		     imageRoot = new PXFilePath(imageFolder);
		}
		return imageRoot;
	}

    

}