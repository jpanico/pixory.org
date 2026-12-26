// $Id: PXApplicationConstants.java,v 1.2 2004/12/20 16:38:12 jpanico Exp $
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

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Properties;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * some of this stuff could be configurable
 */
public class PXApplicationConstants extends Object
{
	private static final Log LOG = LogFactory.getLog( PXApplicationConstants.class);

	public static final SimpleDateFormat PRESENTATION_DATE_FORMAT = new SimpleDateFormat(
		"yyyy:MM:dd HH:mm:ss");

	public static final int ALBUM_INVITATION_IMAGE_SIZE = 300;

	public static final int DOWNLOAD_WINDOW_HEIGHT = 200;
	public static final int DOWNLOAD_WINDOW_WIDTH = 300;
	public static final String DOWNLOAD_WINDOW_NAME = "_download_window_";

	public static final int IMAGE_METADATA_WINDOW_HEIGHT = 600;
	public static final int IMAGE_METADATA_WINDOW_WIDTH = 350;
	public static final String IMAGE_METADATA_WINDOW_NAME = "_image_metadata_window_";

	/**
	 * the browser window that pops out to hold the AboutPanel
	 */
	public static final int ABOUT_PANEL_HEIGHT = 500;
	public static final int ABOUT_PANEL_WIDTH = 500;
	public static final String ABOUT_PANEL_NAME = "_about_window_";

	/**
	 * the browser window that pops out to hold the SendCredentials page
	 */
	public static final int SEND_CREDENTIALS_PAGE_HEIGHT = 250;
	public static final int SEND_CREDENTIALS_PAGE_WIDTH = 500;
	public static final String SEND_CREDENTIALS_PAGE_NAME = "_send_credentials_window_";

	/**
	 * the browser window that pops out when you click on the pixory website link
	 * in the footer
	 */
	public static final int WEBSITE_WINDOW_HEIGHT = 800;
	public static final int WEBSITE_WINDOW_WIDTH = 600;
	public static final String WEBSITE_WINDOW_NAME = "_pixory_";

	public static final int MIN_USERNAME_LENGTH = 4;
	public static final int MIN_PASSWORD_LENGTH = 4;

	public static final int MAX_UPLOAD_SIZE = 150000000;

	public static final int EMAIL_INVITATION_IMAGE_SIZE = 400;

	public static final int ALBUM_COVER_EDITOR_IMAGE_SIZE = 150;
	public static final int ALBUM_PAGE_EDITOR_IMAGE_SIZE = 150;

	public static final int MIN_ALBUM_POPOUT_WINDOW_HEIGHT = 300;
	public static final int ALBUM_POPOUT_WINDOW_HEIGHT_MARGIN = 100;
	public static final int MIN_ALBUM_POPOUT_WINDOW_WIDTH = 300;
	public static final int ALBUM_POPOUT_WINDOW_WIDTH_MARGIN = 60;
	public static final String ALBUM_POPOUT_WINDOW_NAME = "_album_window_";

	public static final String FTP_POPOUT_WINDOW_NAME = "_ftp_window_";
	public static final int FTP_POPOUT_WINDOW_HEIGHT = 400;
	public static final int FTP_POPOUT_WINDOW_WIDTH = 500;

	public static final String CONTACT_SELECTOR_WINDOW_NAME = "_contact_selector_window_";
	public static final int CONTACT_SELECTOR_WINDOW_HEIGHT = 600;
	public static final int CONTACT_SELECTOR_WINDOW_WIDTH = 450;
	public static final int CONTACT_SELECTOR_NUM_COLUMNS = 2;

	public static final int LIGHTBOX_THUMBNAIL_SIZE = 75;
	public static final int LIGHTBOX_NUM_ROWS = 4;
	public static final int LIGHTBOX_NUM_COLUMNS = 5;

	public static final int HOME_THUMBNAIL_SIZE = 150;

	// this is essentially a guess at the thickness of the window scrollbars
	public static final int FULLPHOTO_POPOUT_WINDOW_MARGIN = 20;
	/**
	 * used when can't figure out what size window should be-- which should only
	 * happen when there is an error
	 */
	public static final int MIN_FULLPHOTO_POPOUT_WINDOW_SIZE = 200;
	public static final String FULLPHOTO_POPOUT_WINDOW_NAME = "_full_photo_window_";

	/**
	 * how long the background thumbnailer pauses after UI activity
	 */
	static final long THUMBNAILER_ACTIVITY_PAUSE = 180000;

	private static final String DEFAULT_DISTRIBUTION_VERSION = "unknown";
	private static final String DEFAULT_DISTRIBUTION_VERSION_DATE = "unknown";
	private static final String DEFAULT_DISTRIBUTION_CONTACT = "unknown";
	private static final String DEFAULT_DISTRIBUTION_URL = "url";

	private static final String DISTRIBUTION_PROPERTIES_PATH = "org/pixory/pxapplication/dist.properties";
	private static final String DISTRIBUTION_VERSION_MAJOR_KEY = "version.major";
	private static final String DISTRIBUTION_VERSION_MINOR_KEY = "version.minor";
	private static final String DISTRIBUTION_VERSION_MICRO_KEY = "version.micro";
	private static final String DISTRIBUTION_VERSION_DATE_KEY = "version.date";
	private static final String DISTRIBUTION_CONTACT_KEY = "contact.address";
	private static final String DISTRIBUTION_URL_KEY = "url";

	private static Properties _distributionProperties;
	private static String _distributionVersionMajor;
	private static String _distributionVersionMinor;
	private static String _distributionVersionMicro;
	private static String _distributionVersionString;
	private static String _distributionVersionDate;
	private static String _distributionContact;
	private static String _distributionUrl;

	private PXApplicationConstants()
	{
	}

	public static String getDistributionVersionString()
	{
		if (_distributionVersionString == null)
		{
			StringBuffer aBuffer = new StringBuffer();

			aBuffer.append( getDistributionVersionMajor());
			aBuffer.append( ".");
			aBuffer.append( getDistributionVersionMinor());
			aBuffer.append( ".");
			aBuffer.append( getDistributionVersionMicro());

			_distributionVersionString = aBuffer.toString();
		}
		return _distributionVersionString;
	}

	public static String getDistributionVersionMajor()
	{
		if (_distributionVersionMajor == null)
		{
			Properties someDistributionProperties = getDistributionProperties();
			if (someDistributionProperties != null)
			{
				_distributionVersionMajor = someDistributionProperties.getProperty(
					DISTRIBUTION_VERSION_MAJOR_KEY,
					DEFAULT_DISTRIBUTION_VERSION);
			}
		}
		return _distributionVersionMajor;
	}

	public static String getDistributionVersionMinor()
	{
		if (_distributionVersionMinor == null)
		{
			Properties someDistributionProperties = getDistributionProperties();
			if (someDistributionProperties != null)
			{
				_distributionVersionMinor = someDistributionProperties.getProperty(
					DISTRIBUTION_VERSION_MINOR_KEY,
					DEFAULT_DISTRIBUTION_VERSION);
			}
		}
		return _distributionVersionMinor;
	}

	public static String getDistributionVersionMicro()
	{
		if (_distributionVersionMicro == null)
		{
			Properties someDistributionProperties = getDistributionProperties();
			if (someDistributionProperties != null)
			{
				_distributionVersionMicro = someDistributionProperties.getProperty(
					DISTRIBUTION_VERSION_MICRO_KEY,
					DEFAULT_DISTRIBUTION_VERSION);
			}
		}
		return _distributionVersionMicro;
	}

	public static String getDistributionVersionDate()
	{
		if (_distributionVersionDate == null)
		{
			Properties someDistributionProperties = getDistributionProperties();
			if (someDistributionProperties != null)
			{
				_distributionVersionDate = someDistributionProperties.getProperty(
					DISTRIBUTION_VERSION_DATE_KEY,
					DEFAULT_DISTRIBUTION_VERSION_DATE);
			}
		}
		return _distributionVersionDate;
	}

	public static String getDistributionContact()
	{
		if (_distributionContact == null)
		{
			Properties someDistributionProperties = getDistributionProperties();
			if (someDistributionProperties != null)
			{
				_distributionContact = someDistributionProperties.getProperty(
					DISTRIBUTION_CONTACT_KEY,
					DEFAULT_DISTRIBUTION_CONTACT);
			}
		}
		return _distributionContact;
	}

	public static String getDistributionUrl()
	{
		if (_distributionUrl == null)
		{
			Properties someDistributionProperties = getDistributionProperties();
			if (someDistributionProperties != null)
			{
				_distributionUrl = someDistributionProperties.getProperty(
					DISTRIBUTION_URL_KEY,
					DEFAULT_DISTRIBUTION_URL);
			}
		}
		return _distributionUrl;
	}

	public static String getBugReportAddress()
	{
		return getDistributionContact();
	}

	private static Properties getDistributionProperties()
	{
		if (_distributionProperties == null)
		{

			Class thisClass = PXApplicationConstants.class;

			try
			{
				ClassLoader aClassLoader = thisClass.getClassLoader();
				InputStream aDistPropertiesStream = aClassLoader.getResourceAsStream( DISTRIBUTION_PROPERTIES_PATH);

				_distributionProperties = new Properties();
				_distributionProperties.load( aDistPropertiesStream);

			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _distributionProperties;
	}

}