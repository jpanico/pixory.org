// $Id: PXImageMetadata.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pximage;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;

import org.apache.commons.lang.Validate;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStringBundle;

/**
 * XXX we could use some caching here
 */
public class PXImageMetadata extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageMetadata.class);

	private static final String BASIC_METADATA_KEY_PREFIX = "basic";
	private static final String EXTENDED_METADATA_KEY_PREFIX = "exif";

	// these are the basic metadata keys that are common to all files
	// they can easily be determined for an image type by the ImageIO
	public static final String BASIC_FILE_DATE_KEY = BASIC_METADATA_KEY_PREFIX
		+ "." + "FileDate";
	public static final String BASIC_FORMAT_KEY = BASIC_METADATA_KEY_PREFIX
		+ "." + "Format";
	public static final String BASIC_WIDTH_KEY = BASIC_METADATA_KEY_PREFIX + "."
		+ "Width";
	public static final String BASIC_HEIGHT_KEY = BASIC_METADATA_KEY_PREFIX
		+ "." + "Height";
	public static final String BASIC_COLOR_BITS_KEY = BASIC_METADATA_KEY_PREFIX
		+ "." + "ColorBits";
	public static final String BASIC_PAGES_KEY = BASIC_METADATA_KEY_PREFIX + "."
		+ "Pages";
	public static final String BASIC_FILE_SIZE_KEY = BASIC_METADATA_KEY_PREFIX
		+ "." + "FileSize";
	public static final String BASIC_UNCOMPRESSED_SIZE_KEY = BASIC_METADATA_KEY_PREFIX
		+ "." + "ExpandedSize";

	// these are metadata keys that are specific to a particular image type
	// they cannot be determined using ImageIO-- each different extended metadata
	// type requires a special processing library
	public static final String EXTENDED_WIDTH_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ImageWidth";
	public static final String EXTENDED_HEIGHT_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ImageLength";
	public static final String EXTENDED_DEPTH_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "BitsPerSample";
	public static final String EXTENDED_COMPRESSION_METHOD_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Compression";
	public static final String EXTENDED_PIXEL_COMPOSITION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "PhotometricInterpretation";
	public static final String EXTENDED_ORIENTATION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Orientation";
	public static final String EXTENDED_SAMPLES_PER_PIXEL_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SamplesPerPixel";
	public static final String EXTENDED_PLANAR_CONFIGURATION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "PlanarConfiguration";
	public static final String EXTENDED_YCBCRSUBSAMPLING_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "YCbCrSubSampling";
	public static final String EXTENDED_YCBCRPOSITIONING_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "YCbCrPositioning";
	public static final String EXTENDED_X_RESOLUTION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "XResolution";
	public static final String EXTENDED_Y_RESOLUTION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "YResolution";
	public static final String EXTENDED_RESOLUTION_UNIT_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ResolutionUnit";
	public static final String EXTENDED_DATETIME_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "DateTime";
	public static final String EXTENDED_IMAGE_DESCRIPTION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ImageDescription";
	public static final String EXTENDED_MAKE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Make";
	public static final String EXTENDED_MODEL_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Model";
	public static final String EXTENDED_SOFTWARE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Software";
	public static final String EXTENDED_ARTIST_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Artist";
	public static final String EXTENDED_COPYRIGHT_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Copyright";
	public static final String EXTENDED_COLORSPACE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ColorSpace";
	public static final String EXTENDED_COMPRESSED_BITS_PER_PIXEL_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "CompressedBitsPerPixel";
	public static final String EXTENDED_PIXEL_X_DIMENSION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "PixelXDimension";
	public static final String EXTENDED_PIXEL_Y_DIMENSION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "PixelYDimension";
	public static final String EXTENDED_DATETIME_ORIGINAL_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "DateTimeOriginal";
	public static final String EXTENDED_DATETIME_DIGITIZED_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "DateTimeDigitized";
	public static final String EXTENDED_SUB_SEC_TIME_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SubSecTime";
	public static final String EXTENDED_SUB_SEC_TIME_ORIGINAL_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SubSecTimeOriginal";
	public static final String EXTENDED_SUB_SEC_TIME_DIGITIZED_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SubSecTimeDigitized";
	public static final String EXTENDED_EXPOSURE_TIME_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ExposureTime";
	public static final String EXTENDED_FNUMBER_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "FNumber";
	public static final String EXTENDED_EXPOSURE_PROGRAM_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ExposureProgram";
	public static final String EXTENDED_SPECTRAL_SENSITIVITY_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SpectralSensitivity";
	public static final String EXTENDED_ISO_SPEED_RATING_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ISOSpeedRating";
	public static final String EXTENDED_SHUTTER_SPEED_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ShutterSpeed";
	public static final String EXTENDED_APERTURE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Aperture";
	public static final String EXTENDED_BRIGHTNESS_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Brightness";
	public static final String EXTENDED_EXPOSURE_BIAS_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ExposureBias";
	public static final String EXTENDED_MAX_APERTURE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "MaxAperture";
	public static final String EXTENDED_SUBJECT_DISTANCE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SubjectDistance";
	public static final String EXTENDED_METERING_MODE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "MeteringMode";
	public static final String EXTENDED_LIGHT_SOURCE_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "LightSource";
	public static final String EXTENDED_FLASH_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "Flash";
	public static final String EXTENDED_FOCAL_LENGTH_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "FocalLength";
	public static final String EXTENDED_FLASH_ENERGY_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "FlashEnergy";
	public static final String EXTENDED_FOCAL_PLANE_X_RESOLUTION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "FocalPlaneXResolution";
	public static final String EXTENDED_FOCAL_PLANE_Y_RESOLUTION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "FocalPlaneYResolution";
	public static final String EXTENDED_FOCAL_PLANE_RESOLUTION_UNIT_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "FocalPlaneResolutionUnit";
	public static final String EXTENDED_SUBJECT_LOCATION_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SubjectLocation";
	public static final String EXTENDED_EXPOSURE_INDEX_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "ExposureIndex";
	public static final String EXTENDED_SENSING_METHOD_KEY = EXTENDED_METADATA_KEY_PREFIX
		+ "." + "SensingMethod";

	// XXX-- works for Exif for now
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat(
		"yyyy:MM:dd HH:mm:ss");

	/**
	 * right now, it's just Exif
	 */
	private static final String[] EXTENDED_METADATA_DATE_KEYS = {
		EXTENDED_DATETIME_KEY,
		EXTENDED_DATETIME_ORIGINAL_KEY,
		EXTENDED_DATETIME_DIGITIZED_KEY };

	private LinkedHashMap _entries;
	private Boolean _hasExif;

	private PXImageMetadata(LinkedHashMap entries_)
	{
		_entries = entries_;
	}

	public static PXImageMetadata extractMetadata(PXFileImage image_)
		throws PXImageException
	{
		PXImageMetadata extractMetadata = null;

		if (image_ != null)
		{
			LinkedHashMap metadataEntries = PXMetadataExtractor.extractMetadata( image_);

			extractMetadata = new PXImageMetadata( metadataEntries);
		}
		return extractMetadata;
	}

	public static Date parseDate(String dateString_)
	{
		Date parseDate = null;

		if (dateString_ != null)
		{
			try
			{
				parseDate = (Date) DATE_FORMAT.parseObject( dateString_);
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return parseDate;
	}

	public static String printDate(Date date_)
	{
		String printDate = null;

		if (date_ != null)
		{
			printDate = DATE_FORMAT.format( date_);
		}
		return printDate;
	}

	/**
	 * @return a new LinkedHashMap, which preserves the order of the entries. The
	 *         keys and values are localized Strings
	 */
	public LinkedHashMap getBasicDisplayMap(Locale locale_)
	{
		return createLocalizedMap( _entries, locale_, BASIC_METADATA_KEY_PREFIX);
	}

	/**
	 * @return a new LinkedHashMap, which preserves the order of the entries. The
	 *         keys and values are localized Strings
	 */
	public LinkedHashMap getExtendedDisplayMap(Locale locale_)
	{
		return createLocalizedMap(
			_entries,
			locale_,
			EXTENDED_METADATA_KEY_PREFIX);
	}

	public String getLocalizedKey(String rawKey_, Locale locale_)
	{
		String getLocalizedKey = rawKey_;

		if (rawKey_ != null)
		{
			PXStringBundle localizedStrings = getStringBundle( locale_);

			if (localizedStrings != null)
			{
				getLocalizedKey = localizedStrings.getString( rawKey_);
			}
		}
		return getLocalizedKey;
	}

	/**
	 * @return values are not currently localizable, so this is the only way to
	 *         retrieve values
	 */
	public String getValue(String rawKey_)
	{
		String getValue = null;

		if ((rawKey_ != null) && (_entries != null))
		{
			getValue = (String) _entries.get( rawKey_);
		}
		return getValue;
	}

	public Date getDateFromExtendedMetadata()
	{
		Date getDateFrom = null;

		if (_entries != null)
		{
			for (int i = 0; i < EXTENDED_METADATA_DATE_KEYS.length; i++)
			{
				String dateString = (String) _entries.get( EXTENDED_METADATA_DATE_KEYS[i]);
				if (dateString != null)
				{
					getDateFrom = parseDate( dateString);
					break;
				}
			}
		}
		return getDateFrom;
	}

	/**
	 * HACK Alert! take a shortcut because we only have EXIF right now
	 */
	public Boolean hasExif()
	{
		if (_hasExif == null)
		{
			_hasExif = Boolean.FALSE;

			if (_entries != null)
			{
				Set keySet = _entries.keySet();
				if (keySet != null)
				{
					Iterator keyIterator = keySet.iterator();
					while (keyIterator.hasNext())
					{
						String key = (String) keyIterator.next();
						if (key.startsWith( EXTENDED_METADATA_KEY_PREFIX))
						{
							_hasExif = Boolean.TRUE;
							break;
						}
					}
				}
			}
		}
		return _hasExif;
	}

	public String toString()
	{
		ToStringBuilder builder = new ToStringBuilder( this);

		builder.append( "_entries", _entries);

		return builder.toString();
	}

	private static PXStringBundle getStringBundle(Locale locale_)
	{
		Validate.notNull( locale_);

		PXStringBundle getStringBundle = null;

		try
		{
			getStringBundle = PXStringBundle.getBundle(
				PXImageMetadata.class,
				locale_);
		}
		catch (MissingResourceException e)
		{
			LOG.warn( null, e);
		}

		return getStringBundle;
	}

	/**
	 * @return filters out any entries that don't match keyPrefix; localizes the
	 *         key, preserving the raw value.
	 */
	private static LinkedHashMap createLocalizedMap(
		LinkedHashMap rawEntries_,
		Locale locale_,
		String keyPrefix_)
	{
		Validate.notNull( rawEntries_);
		Validate.notNull( locale_);
		Validate.notNull( keyPrefix_);

		LinkedHashMap createLocalizedMap = null;
		PXStringBundle stringBundle = getStringBundle( locale_);

		if (stringBundle != null)
		{
			Set entrySet = rawEntries_.entrySet();
			if (entrySet != null)
			{
				Iterator entryIterator = entrySet.iterator();
				createLocalizedMap = new LinkedHashMap( rawEntries_.size());

				while (entryIterator.hasNext())
				{
					Map.Entry entry = (Map.Entry) entryIterator.next();
					String key = (String) entry.getKey();

					if (key.startsWith( keyPrefix_))
					{
						String localizedKey = stringBundle.getString( key);

						if (localizedKey == null)
						{
							// this is just a way of indicating that the key has been
							// processed by this method
							localizedKey = "(" + key + ")";
						}
						createLocalizedMap.put( localizedKey, entry.getValue());
					}
				}
			}
		}
		return createLocalizedMap;
	}
}