// $Id: ViewerAlbumPage.java,v 1.5 2004/11/17 21:52:23 jpanico Exp $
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

package org.pixory.pxapplication.pages.viewer;

import java.io.File;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.PageRedirectException;
import org.apache.tapestry.callback.ICallback;

import org.pixory.pximage.PXImage;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.PXAlbumFace;
import org.pixory.pxmodel.PXAlbumManager;
import org.pixory.pxmodel.PXPerson;
import org.pixory.pxmodel.PXPhoto;
import org.pixory.pxmodel.PXShareMethod;
import org.pixory.pxmodel.PXUserAccount;

import org.pixory.pxapplication.PXApplicationVisit;
import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.components.PXAlbumPage;
import org.pixory.pxapplication.components.PXAlbumPageCallback;
import org.pixory.pxapplication.components.PXAlbumPageService;
import org.pixory.pxapplication.pages.ApplicationPage;
import org.pixory.pxapplication.pages.Message;

/**
 * The base class for all Viewer pages that are in the context of a single Album
 */
public abstract class ViewerAlbumPage extends ApplicationPage implements
	PXAlbumPage
{
	private static final Log LOG = LogFactory.getLog( ViewerAlbumPage.class);

	public static final int FULL_IMAGE_SIZE = -1;

	/**
	 * anyone can access these pages
	 */
	private static final PXUserAccount.Type[] ACCESS_TYPES = null;

	private String _albumId;
	private PXAlbumContent _albumContent;
	private PXAlbumFace _albumFace;
	private PXPhoto _photo;
	private PXImage _pageImage;

	private int _pageNumber;
	private boolean _hasCheckedPageImage;

	/**
	 * if a photo_ is supplied, and a non-private display number in the album
	 * can't be found for it, then return null.
	 */
	public static String getUrlForPage(
		String pageName_,
		PXAlbumContent album_,
		PXPhoto photo_,
		IRequestCycle cycle_)
	{
		String getUrl = null;

		if ((pageName_ != null) && (album_ != null))
		{
			Integer pageNumber = null;

			if (photo_ != null)
			{
				int displayNumber = album_.getNonPrivateDisplayNumber( photo_);

				pageNumber = new Integer( displayNumber);
			}

			if ((pageNumber == null) || (pageNumber.intValue() != -1))
			{
				getUrl = PXAlbumPageService.constructUrl(
					cycle_,
					null,
					pageName_,
					null,
					album_.getId(),
					pageNumber,
					false);
			}
		}
		return getUrl;
	}

	public void activateAlbumPage(
		String albumId_,
		Integer albumPageNumber_,
		IRequestCycle cycle_)
	{
		LOG.debug( "cycle: " + cycle_);

		this.setAlbumId( albumId_);

		if (albumPageNumber_ != null)
		{
			this.setPageNumber( albumPageNumber_.intValue());
		}
	}

	public void validate(IRequestCycle cycle)
	{
		super.validate( cycle);

		boolean anAllowAccess = false;
		PXAlbumFace anAlbumFace = this.getAlbumFace();

		LOG.debug( "anAlbumFace: " + anAlbumFace);

		if (anAlbumFace != null)
		{
			PXPerson aUser = null;
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

			LOG.debug( "aVisit: " + aVisit);

			if (aVisit != null)
			{
				aUser = aVisit.getUser();
			}

			LOG.debug( "anUserAccount: " + aUser);

			if (anAlbumFace.isAccessibleTo( aUser))
			{
				anAllowAccess = true;
			}
		}
		else
		{
			PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();
			if ((aVisit != null) && (aVisit instanceof PXComposerVisit))
			{
				anAllowAccess = true;
			}
		}

		if (!anAllowAccess)
		{
			LOG.debug( "do not allow access");

			String aRedirectPageName = "Message";
			Message aRedirectPage = (Message) cycle.getPage( aRedirectPageName);

			LOG.debug( "anAlbumFace: " + anAlbumFace);
			LOG.debug( "shareMethod: " + anAlbumFace.getShareMethod());

			if ((anAlbumFace != null)
				&& (PXShareMethod.LIST.equals( anAlbumFace.getShareMethod())))
			{
				aRedirectPage.setMessageSelector( Message.ALBUM_LOGIN_REQUIRED_MESSAGE);

				ICallback callback = new PXAlbumPageCallback(
					this,
					cycle.getServiceParameters());
				PXApplicationVisit aVisit = (PXApplicationVisit) this.getVisit();

				LOG.debug( "installing callback: " + callback + " into visit: "
					+ aVisit);

				aVisit.setCallback( callback);
			}
			else
			{
				aRedirectPage.setMessageSelector( Message.ALBUM_ACCESS_DENIED_MESSAGE);
			}

			throw new PageRedirectException( null, this, null, aRedirectPageName);
		}
		// make sure the album is actually there on fs
		else
		{
			if (this.getAlbumContent() == null)
			{

				String aRedirectPageName = "Message";
				IRequestCycle aCycle = this.getRequestCycle();
				Message aRedirectPage = (Message) aCycle.getPage( aRedirectPageName);

				aRedirectPage.setMessageSelector( Message.VIEWER_EXCEPTION_MESSAGE);

				throw new PageRedirectException(
					null,
					this,
					null,
					aRedirectPageName);

			}

		}
	}

	public String getAlbumId()
	{
		return _albumId;
	}

	public void setAlbumId(String albumId)
	{
		_albumId = albumId;
	}

	public PXUserAccount.Type[] getAccessTypes()
	{
		return ACCESS_TYPES;
	}

	public PXAlbumContent getAlbumContent()
	{
		if (_albumContent == null)
		{
			String anAlbumId = null;

			try
			{
				anAlbumId = this.getAlbumId();

				if (anAlbumId != null)
				{
					_albumContent = PXAlbumManager.getInstance().lockAlbumContentForId(
						anAlbumId);

					if (_albumContent == null)
					{
						LOG.warn( "could not find AlbumContent for id: " + anAlbumId);
					}
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _albumContent;
	}

	public PXAlbumFace getAlbumFace()
	{
		if (_albumFace == null)
		{
			String anAlbumId = this.getAlbumId();

			LOG.debug( "anAlbumId: " + anAlbumId);

			if (anAlbumId != null)
			{
				_albumFace = PXAlbumManager.getInstance().getStoredAlbumForId(
					anAlbumId);
				LOG.debug( "_albumFace: " + _albumFace);
			}
		}
		return _albumFace;
	}

	public int getPageNumber()
	{
		return _pageNumber;
	}

	public void setPageNumber(int value)
	{
		_pageNumber = value;
	}

	public PXPhoto getPhoto()
	{
		if (_photo == null)
		{
			try
			{
				PXAlbumContent anAlbumContent = this.getAlbumContent();

				if (anAlbumContent != null)
				{
					int aPageNumber = this.getPageNumber();

					_photo = anAlbumContent.getNonPrivatePhotoAt( aPageNumber);
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _photo;
	}

	/**
	 * this is a template method; return value > 0 indicates a thumbnail. A
	 * return of FULL_IMAGE_SIZE indicates no scaling
	 */
	public abstract int getPageImageSize();

	public PXImage getPageImage()
	{
		if ((_pageImage == null) && (_hasCheckedPageImage == false))
		{
			try
			{
				PXPhoto aPhoto = this.getPhoto();

				if (aPhoto != null)
				{
					int aPageImageSize = this.getPageImageSize();
					File anImageFile = null;

					if (aPageImageSize == FULL_IMAGE_SIZE)
					{
						_pageImage = aPhoto.getImage();
					}
					else if (aPageImageSize > 0)
					{
						_pageImage = aPhoto.getThumbnail( aPageImageSize);
					}
				}
			}
			catch (Exception anException)
			{
				LOG.debug( anException);
			}

			_hasCheckedPageImage = true;
		}
		return _pageImage;
	}

	public boolean getHasPageImage()
	{
		boolean getHasPageImage = false;

		if (this.getPageImage() != null)
		{
			getHasPageImage = true;
		}
		return getHasPageImage;
	}

	public int getPageImageWidth()
	{
		int getPageImageWidth = -1;

		try
		{
			PXImage anImage = this.getPageImage();

			if (anImage != null)
			{
				getPageImageWidth = anImage.getWidth();
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
		return getPageImageWidth;
	}

	public void detach()
	{
		if (_pageImage != null)
		{
			_pageImage.close();
		}

		if (_albumContent != null)
		{
			PXAlbumManager.getInstance().releaseAlbumContent( _albumContent);
		}

		_albumId = null;
		_albumContent = null;
		_albumFace = null;
		_photo = null;
		_pageImage = null;

		_hasCheckedPageImage = false;
		_pageNumber = 0;

		super.detach();
	}
}