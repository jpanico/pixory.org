// $Id: ViewerHome.java,v 1.3 2004/11/30 21:51:06 jpanico Exp $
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

package org.pixory.pxapplication.pages.viewer;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.apache.commons.collections.comparators.ComparableComparator;
import org.apache.commons.collections.comparators.ReverseComparator;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IExternalPage;
import org.apache.tapestry.IRequestCycle;

import org.pixory.pxfoundation.PXKeyValueUtility;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbum;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplicationConstants;
import org.pixory.pxapplication.PXApplicationEngine;
import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.pages.ApplicationPage;

public class ViewerHome extends ApplicationPage implements IExternalPage

{
	private static final Log LOG = LogFactory.getLog( ViewerHome.class);

	public static final String PAGE_NAME = "Home";

	private static final String PUBLIC_ALBUMS_MESSAGE_KEY = "public-albums";
	private static final String BY_MESSAGE_KEY = "by";
	private static final String ALBUMS_FOR_MESSAGE_KEY = "albums-for-you";
	private static final String FROM_MESSAGE_KEY = "from";
	private static final String DATE_FORMAT_PATTERN_KEY = "date-format-pattern";
	
	private static final int NUM_GRID_COLUMNS = 4;

	private DateFormat _dateFormat;
	private Boolean _isAnonymous;
	private Map _yearAlbumMap;
	/** a List of Integer */
	private List _years;
	/** pushed by the Foreach */
	private Integer _year;
	private List _currentYearAlbums;
	private PXAlbum _album;
	/** keep track of for closing */
	private PXImage _previousThumbnail;

	public void activateExternalPage(Object[] parameters, IRequestCycle cycle)
	{
	}

	public DateFormat getAlbumDateFormat()
	{
		if (_dateFormat == null)
		{
			String dateFormatPattern = this.getMessage(DATE_FORMAT_PATTERN_KEY);
			
			_dateFormat = new SimpleDateFormat(dateFormatPattern);
		}
		return _dateFormat;
	}

	/**
	 * do we know who the Viewer is
	 */
	public Boolean getIsAnonymous()
	{
		if (_isAnonymous == null)
		{
			_isAnonymous = Boolean.TRUE;

			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

			if (aVisit != null)
			{
				_isAnonymous = new Boolean( !aVisit.getVisitorIsLoggedIn());
			}
		}
		return _isAnonymous;
	}

	public String getOwnerName()
	{
		String getOwnerName = null;
		PXUserAccount anAccount = PXUserAccount.getAdminAccount();

		if (anAccount != null)
		{
			PXPerson aPerson = anAccount.getPerson();
			if (aPerson != null)
			{
				getOwnerName = StringUtils.trimToNull( aPerson.getName());
			}
		}
		return getOwnerName;
	}

	public String getTitle()
	{
		String getTitle = null;

		Boolean anIsAnonymous = this.getIsAnonymous();
		if (anIsAnonymous.booleanValue())
		{
			StringBuffer aBuffer = new StringBuffer();
			String publicAlbumsString = this.getMessage( PUBLIC_ALBUMS_MESSAGE_KEY);

			aBuffer.append( publicAlbumsString);

			String anOwnerName = this.getOwnerName();
			if (anOwnerName != null)
			{
				String byString = this.getMessage( BY_MESSAGE_KEY);
				aBuffer.append( " " + byString + " " + anOwnerName);
			}

			getTitle = aBuffer.toString();
		}
		else
		{
			StringBuffer aBuffer = new StringBuffer();
			String albumsForString = this.getMessage( ALBUMS_FOR_MESSAGE_KEY);

			aBuffer.append( albumsForString);

			String anOwnerName = this.getOwnerName();
			if (anOwnerName != null)
			{
				String fromString = this.getMessage( FROM_MESSAGE_KEY);
				aBuffer.append( " " + fromString + " " + anOwnerName);
			}

			getTitle = aBuffer.toString();
		}
		return getTitle;
	}

	public boolean getShowLoginLink()
	{
		boolean getShowLoginLink = false;
		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

		if (aVisit != null)
		{
			if (!aVisit.getVisitorIsLoggedIn())
			{
				getShowLoginLink = true;
			}
		}
		return getShowLoginLink;
	}

	public String getViewerName()
	{
		String getViewerName = null;

		PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

		if (aVisit != null)
		{
			getViewerName = aVisit.getUsername();
		}

		return getViewerName;
	}

	public boolean getHasNoAlbums()
	{
		boolean getHasNoAlbums = false;
		Map anAlbumMap = this.getYearAlbumMap();

		if ((anAlbumMap == null) || (anAlbumMap.isEmpty()))
		{
			getHasNoAlbums = true;
		}
		return getHasNoAlbums;
	}

	public List getYears()
	{
		if (_years == null)
		{
			Map anAlbumMap = this.getYearAlbumMap();
			if ((anAlbumMap != null) && (!anAlbumMap.isEmpty()))
			{
				_years = new ArrayList( anAlbumMap.keySet());
			}
		}
		return _years;
	}

	public Integer getYear()
	{
		return _year;
	}

	public void setYear(Integer year)
	{
		_year = year;
		_currentYearAlbums = null;
	}

	public List getCurrentYearAlbums()
	{
		if (_currentYearAlbums == null)
		{
			if (_year != null)
			{
				Map anAlbumMap = this.getYearAlbumMap();
				if (anAlbumMap != null)
				{
					Collection anAlbumSet = (Collection) anAlbumMap.get( _year);
					if (anAlbumSet != null)
					{
						_currentYearAlbums = new ArrayList( anAlbumSet);
					}
				}
			}
		}
		return _currentYearAlbums;
	}

	public int getCurrentYearNumColumns()
	{
		return NUM_GRID_COLUMNS;
	}

	public int getCurrentYearNumRows()
	{
		int getCurrentYearNumRows = 0;
		List someAlbums = this.getCurrentYearAlbums();
		if ((someAlbums != null) && (someAlbums.size() > 0))
		{
			int anAlbumCount = someAlbums.size();
			getCurrentYearNumRows = anAlbumCount / NUM_GRID_COLUMNS;
			if (anAlbumCount % NUM_GRID_COLUMNS > 0)
			{
				getCurrentYearNumRows++;
			}
		}
		return getCurrentYearNumRows;
	}

	public PXAlbum getAlbum()
	{
		return _album;
	}

	public void setAlbum(PXAlbum album)
	{
		_album = album;
	}

	public String getCurrentAlbumId()
	{
		String getCurrentAlbumId = null;

		if (_album != null)
		{
			getCurrentAlbumId = _album.getId();
		}
		return getCurrentAlbumId;
	}

	public PXImage getAlbumThumbnail()
	{
		PXImage getAlbumThumbnail = null;

		if (_album != null)
		{
			getAlbumThumbnail = _album.getCoverThumbnail( PXApplicationConstants.HOME_THUMBNAIL_SIZE);

			if (_previousThumbnail != null)
			{
				_previousThumbnail.close();
			}
			_previousThumbnail = getAlbumThumbnail;
		}
		return getAlbumThumbnail;
	}

	/** doesn't apply here, this needs to get refactored */
	public int getPageImageSize()
	{
		return -1;
	}

	/**
	 * action method
	 */
	public void logout(IRequestCycle cycle_)
	{
		PXApplicationEngine anEngine = (PXApplicationEngine) cycle_.getEngine();

		anEngine.logout( cycle_);
	}

	private Map getYearAlbumMap()
	{
		if (_yearAlbumMap == null)
		{
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

			if (aVisit != null)
			{
				List someHomeAlbums = aVisit.getHomeAlbums();
				if (someHomeAlbums != null)
				{
					_yearAlbumMap = PXKeyValueUtility.objectsGroupedByValueForKey(
						someHomeAlbums,
						"startYear",
						new ReverseComparator( ComparableComparator.getInstance() ),
						PXAlbum.StartDateComparator.getInstance());
				}
			}
		}
		return _yearAlbumMap;
	}

	public void detach()
	{
		_isAnonymous = null;
		_yearAlbumMap = null;
		_years = null;
		_year = null;
		_currentYearAlbums = null;
		_album = null;

		if (_previousThumbnail != null)
		{
			_previousThumbnail.close();
			_previousThumbnail = null;
		}

		super.detach();
	}
}