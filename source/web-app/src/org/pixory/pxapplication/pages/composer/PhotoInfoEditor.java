// $Id: PhotoInfoEditor.java,v 1.1 2004/11/23 04:10:19 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.util.Date;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.form.IPropertySelectionModel;

import org.pixory.pxfoundation.PXDateUtility;

import org.pixory.pxtapestry.PXListTraversorDelegate;

import org.pixory.pximage.PXFileImage;
import org.pixory.pximage.PXImageMetadata;

import org.pixory.pxmodel.PXPhoto;

import org.pixory.pxapplication.classes.ImageRotationSelectionModel;

public class PhotoInfoEditor extends PhotoComposerPage implements
	PXListTraversorDelegate
{
	private static final Log LOG = LogFactory.getLog( PhotoInfoEditor.class);

	public static final String RADIO_SELECTED_FILE_VALUE = "file";
	public static final String RADIO_SELECTED_META_VALUE = "meta";
	public static final String RADIO_SELECTED_OTHER_VALUE = "other";

	private PXImageMetadata _imageMetadata;
	private String _radioSelectedValue;
	private Date _imageDate;
	private IPropertySelectionModel _imageRotationModel;

	public IPropertySelectionModel getImageRotationModel()
	{
		if (_imageRotationModel == null)
		{
			_imageRotationModel = ImageRotationSelectionModel.createModel( this.getLocale());
		}
		return _imageRotationModel;
	}

	public Date getImageDate()
	{
		if (_imageDate == null)
		{
			PXPhoto aPhoto = this.getPhoto();
			if (aPhoto != null)
			{
				_imageDate = aPhoto.getImageDate();
			}
		}
		return _imageDate;
	}

	public void setImageDate(Date imageDate)
	{
		_imageDate = imageDate;
	}

	/**
	 * this listener method is triggered by a button press/link follow by the
	 * user
	 */
	public void submitForm(IRequestCycle cycle)
	{
		PXPhoto aPhoto = this.getPhoto();

		if (aPhoto != null)
		{
			try
			{
				if (_radioSelectedValue != null)
				{
					if (_radioSelectedValue.equals( RADIO_SELECTED_FILE_VALUE))
					{
						aPhoto.setImageDateFromFile( true);
					}
					else if (_radioSelectedValue.equals( RADIO_SELECTED_META_VALUE))
					{
						aPhoto.setImageDateFromMetadata( true);
					}
					else if (_radioSelectedValue.equals( RADIO_SELECTED_OTHER_VALUE))
					{
						String aValidationFailure = this.validateFormValues( cycle);

						if (aValidationFailure == null)
						{
							if (_imageDate != null)
							{
								aPhoto.setExternalImageDate( _imageDate);
							}
						}
						else
						{
							// XXX for now just fail silently; fix this in future
						}
					}

					aPhoto.getAlbumContent().save();
				}
			}
			catch (Exception anException)
			{
				LOG.debug( anException);
			}
		}
	}

	public PXImageMetadata getImageMetadata()
	{
		if (_imageMetadata == null)
		{
			try
			{
				PXPhoto aPhoto = this.getPhoto();

				if (aPhoto != null)
				{
					_imageMetadata = aPhoto.getImageMetadata();
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _imageMetadata;
	}

	public Map getBasicMetadata()
	{
		Map getBasicMetadata = null;
		PXImageMetadata metadata = this.getImageMetadata();

		if (metadata != null)
		{
			getBasicMetadata = metadata.getBasicDisplayMap( this.getLocale());
		}
		return getBasicMetadata;
	}

	public Map getExtendedMetadata()
	{
		Map getExtendedMetadata = null;
		PXImageMetadata metadata = this.getImageMetadata();

		if (metadata != null)
		{
			getExtendedMetadata = metadata.getExtendedDisplayMap( this.getLocale());
		}
		return getExtendedMetadata;
	}

	public boolean getHasMetaDate()
	{
		boolean getHasMetaDate = false;

		try
		{
			PXImageMetadata someMetadata = this.getImageMetadata();

			if (someMetadata != null)
			{
				Date aMetaDate = someMetadata.getDateFromExtendedMetadata();
				if (aMetaDate != null)
				{
					getHasMetaDate = true;
				}
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
		return getHasMetaDate;
	}

	/**
	 * XXX this method is piercing the facade of the PXPhoto by making judgements
	 * about internals of that class (sort of). This logic should be moved inside
	 * PXPhoto
	 */
	public String getRadioSelectedValue()
	{
		if (_radioSelectedValue == null)
		{
			try
			{
				PXPhoto aPhoto = this.getPhoto();
				PXFileImage anImage = aPhoto.getSourceImage();

				if ((aPhoto != null) && (anImage != null))
				{
					Date anImageDate = aPhoto.getImageDate();
					if (anImageDate != null)
					{
						Date aFileDate = anImage.getFileDate();
						if (PXDateUtility.equalsWithinSecond( anImageDate, aFileDate))
						{
							_radioSelectedValue = RADIO_SELECTED_FILE_VALUE;
						}
						else
						{
							Date aMetadataDate = aPhoto.getMetadataDate();
							if (PXDateUtility.equalsWithinSecond(
								anImageDate,
								aMetadataDate))
							{
								_radioSelectedValue = RADIO_SELECTED_META_VALUE;
							}
							else
							{
								_radioSelectedValue = RADIO_SELECTED_OTHER_VALUE;
							}
						}
					}
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return _radioSelectedValue;
	}

	public void setRadioSelectedValue(String value)
	{
		_radioSelectedValue = value;
	}

	public void detach()
	{
		_imageMetadata = null;
		_radioSelectedValue = null;
		_imageDate = null;

		super.detach();
	}
}