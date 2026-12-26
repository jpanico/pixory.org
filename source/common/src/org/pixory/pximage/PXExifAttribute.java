// $Id: PXExifAttribute.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

import java.util.HashMap;
import java.util.Map;

import lizard.tiff.IFDEntry;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * instance describes a single EXIF attribute, that is Exif TIFF tag and
 * associated value. Class can format EXIF attributes to human readable form
 */
public class PXExifAttribute extends Object
{
	private static final Log LOG = LogFactory.getLog( PXExifAttribute.class);

	/** corresponds to TIFF types 1,3,4,9 */
	public static final byte INTEGER_TYPE = 1;
	/** corresponds to TIFF types 2 */
	public static final byte ASCII_TYPE = 2;
	/** corresponds to TIFF types 5,10 */
	public static final byte RATIONAL_TYPE = 3;
	/** corresponds to TIFF types 7 */
	public static final byte UNDEFINED_TYPE = 4;

	private static Map _attributeMap;

	private int _tag;
	private String _tagName;
	private String _tagDescription;
	private byte _type;
	private byte _count;

	/** keys in this Map should be type Integer, values type String */
	private Map _valueDescriptionMap;

	private PXExifAttribute(
		int tag,
		String tagName,
		String tagDescription,
		byte type,
		byte count,
		Map valueDescriptionMap)
	{
		_tag = tag;
		_tagName = tagName;
		_tagDescription = tagDescription;
		_type = type;
		_count = count;
		_valueDescriptionMap = valueDescriptionMap;
	}

	public int getTag()
	{
		return _tag;
	}

	public static PXExifAttributeValue getAttributeValue(IFDEntry entry)
	{
		PXExifAttributeValue getAttributeValue = null;
		if (entry != null)
		{
			try
			{
				int aTagValue = entry.getTag().Value();
				Integer anAttributeKey = new Integer( aTagValue);
				PXExifAttribute anAttribute = (PXExifAttribute) _attributeMap.get( anAttributeKey);

				if (anAttribute != null)
				{
					LOG.debug( "found ExifAttribute: " + anAttribute
						+ " for IFDEntry: " + entry);
					getAttributeValue = anAttribute.getValue( entry);
				}
				else
				{
					LOG.debug( "found no ExifAttribute for IFDEntry tag: "
						+ aTagValue);
				}
			}
			catch (Exception anException)
			{
				LOG.warn( null, anException);
			}
		}
		return getAttributeValue;
	}

	private PXExifAttributeValue getValue(IFDEntry entry)
	{
		PXExifAttributeValue getValue = null;

		if (entry != null)
		{
			String anAttributeValue = null;
			switch (_type)
			{
				case ASCII_TYPE:
					anAttributeValue = entry.getProcessedValue().toString();
				break;
				case RATIONAL_TYPE:
					anAttributeValue = entry.getProcessedValue().toString();
				break;
				case INTEGER_TYPE:
					if (_valueDescriptionMap != null)
					{
						Long aValue = (Long) entry.getProcessedValue();
						Integer aKey = new Integer( aValue.intValue());

						anAttributeValue = (String) _valueDescriptionMap.get( aKey);
						if (anAttributeValue == null)
						{
							LOG.warn( "woops, no attributeValue found in "
								+ "valueDescriptionMap for key: " + aKey);
						}
					}
					else
					{
						anAttributeValue = entry.getProcessedValue().toString();
					}
				break;
				case UNDEFINED_TYPE:
					LOG.debug( "Undefined type will not be handled "
						+ " for ifd entry: " + entry);
				break;
				default:
					LOG.warn( "Unrecognized exif attribute type " + _type);
				break;
			}

			if (anAttributeValue != null)
			{
				getValue = new PXExifAttributeValue();
				getValue.attributeName = _tagDescription;
				getValue.attributeValue = anAttributeValue;
			}
		}
		return getValue;
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXExifAttribute)
		{
			PXExifAttribute anAttribute = (PXExifAttribute) object;

			if (_tag == anAttribute.getTag())
			{
				equals = true;
			}
		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		hashCode = 37 * hashCode + _tag;

		return hashCode;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer( "PXExifAttribute@");

		toStringBuffer.append( "[");
		toStringBuffer.append( "tagName=");
		toStringBuffer.append( _tagName);
		toStringBuffer.append( ", tagDescription=");
		toStringBuffer.append( _tagDescription);
		toStringBuffer.append( ", type=");
		toStringBuffer.append( _type);
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

	public static class PXExifAttributeValue extends Object
	{
		private static final Log LOG = LogFactory.getLog( PXExifAttributeValue.class);

		public String attributeName;
		public String attributeValue;

		public boolean equals(Object object)
		{
			boolean equals = false;

			if (this == object)
			{
				equals = true;
			}
			else if (object instanceof PXExifAttributeValue)
			{
				PXExifAttributeValue aValue = (PXExifAttributeValue) object;

				equals = (attributeName == null ? aValue.attributeName == null
					: attributeName.equals( aValue.attributeName))
					&& (attributeValue == null ? aValue.attributeValue == null
						: attributeValue.equals( aValue.attributeValue));

			}
			return equals;
		}

		public int hashCode()
		{
			int hashCode = 17;

			hashCode = 37 * hashCode
				+ (attributeName != null ? attributeName.hashCode() : 0);
			hashCode = 37 * hashCode
				+ (attributeValue != null ? attributeValue.hashCode() : 0);

			return hashCode;
		}

		public String toString()
		{
			StringBuffer toStringBuffer = new StringBuffer(
				"PXExifAttributeValue@");

			toStringBuffer.append( "[");
			toStringBuffer.append( attributeName);
			toStringBuffer.append( ",");
			toStringBuffer.append( attributeValue);
			toStringBuffer.append( "]");

			return toStringBuffer.toString();
		}

	}

	/**
	 * sets up the attribute list (Map). N.B. we do not register attributes for
	 * any tags that have TIFF type "undefined", because we don't know how to
	 * handle them
	 */
	static
	{
		HashMap aValueDescriptionMap = null;

		_attributeMap = new HashMap();

		// these are standard TIFF attributes which are incorporated into Exif
		// A. tags relating to image data structure
		registerAttribute(
			256,
			"ImageWidth",
			PXImageMetadata.EXTENDED_WIDTH_KEY,
			INTEGER_TYPE,
			1,
			null);

		registerAttribute(
			257,
			"ImageLength",
			PXImageMetadata.EXTENDED_HEIGHT_KEY,
			INTEGER_TYPE,
			1,
			null);

		registerAttribute(
			258,
			"BitsPerSample",
			PXImageMetadata.EXTENDED_DEPTH_KEY,
			INTEGER_TYPE,
			3,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "uncompressed");
		aValueDescriptionMap.put( new Integer( 6), "JPEG compression");
		registerAttribute(
			259,
			"Compression",
			PXImageMetadata.EXTENDED_COMPRESSION_METHOD_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 2), "RGB");
		aValueDescriptionMap.put( new Integer( 6), "YCbCr");
		registerAttribute(
			262,
			"PhotometricInterpretation",
			PXImageMetadata.EXTENDED_PIXEL_COMPOSITION_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "upper left");
		aValueDescriptionMap.put( new Integer( 2), "upper right");
		aValueDescriptionMap.put( new Integer( 3), "lower right");
		aValueDescriptionMap.put( new Integer( 4), "lower left");
		aValueDescriptionMap.put( new Integer( 5), "left upper");
		aValueDescriptionMap.put( new Integer( 6), "right upper");
		aValueDescriptionMap.put( new Integer( 7), "right lower");
		aValueDescriptionMap.put( new Integer( 8), "left lower");
		registerAttribute(
			274,
			"Orientation",
			PXImageMetadata.EXTENDED_ORIENTATION_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		registerAttribute(
			277,
			"SamplesPerPixel",
			PXImageMetadata.EXTENDED_SAMPLES_PER_PIXEL_KEY,
			INTEGER_TYPE,
			1,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "chunky format");
		aValueDescriptionMap.put( new Integer( 2), "planar format");
		registerAttribute(
			284,
			"PlanarConfiguration",
			PXImageMetadata.EXTENDED_PLANAR_CONFIGURATION_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		/** this is wrong until we use all count shorts */
		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "YCbCr4:2:2");
		aValueDescriptionMap.put( new Integer( 2), "YCbCr4:2:0");
		registerAttribute(
			530,
			"YCbCrSubSampling",
			PXImageMetadata.EXTENDED_YCBCRSUBSAMPLING_KEY,
			INTEGER_TYPE,
			2,
			aValueDescriptionMap);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "centered");
		aValueDescriptionMap.put( new Integer( 2), "co-sited");
		registerAttribute(
			531,
			"YCbCrPositioning",
			PXImageMetadata.EXTENDED_YCBCRPOSITIONING_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		registerAttribute(
			282,
			"XResolution",
			PXImageMetadata.EXTENDED_X_RESOLUTION_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			283,
			"YResolution",
			PXImageMetadata.EXTENDED_Y_RESOLUTION_KEY,
			RATIONAL_TYPE,
			1,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 2), "inches");
		aValueDescriptionMap.put( new Integer( 3), "centimeters");
		registerAttribute(
			296,
			"ResolutionUnit",
			PXImageMetadata.EXTENDED_RESOLUTION_UNIT_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		// D. other tags
		registerAttribute(
			306,
			"DateTime",
			PXImageMetadata.EXTENDED_DATETIME_KEY,
			ASCII_TYPE,
			20,
			null);

		registerAttribute(
			270,
			"ImageDescription",
			PXImageMetadata.EXTENDED_IMAGE_DESCRIPTION_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			271,
			"Make",
			PXImageMetadata.EXTENDED_MAKE_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			272,
			"Model",
			PXImageMetadata.EXTENDED_MODEL_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			305,
			"Software",
			PXImageMetadata.EXTENDED_SOFTWARE_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			315,
			"Artist",
			PXImageMetadata.EXTENDED_ARTIST_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			3432,
			"Copyright",
			PXImageMetadata.EXTENDED_COPYRIGHT_KEY,
			ASCII_TYPE,
			1,
			null);

		// Exif specific Attributes
		// B. Tag relating to Image Data characteristics
		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "sRGB");
		aValueDescriptionMap.put( new Integer( 0xFFFF), "Uncalibrated");
		registerAttribute(
			40961,
			"ColorSpace",
			PXImageMetadata.EXTENDED_COLORSPACE_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		// C. Tags relating to image configuration
		registerAttribute(
			37122,
			"CompressedBitsPerPixel",
			PXImageMetadata.EXTENDED_COMPRESSED_BITS_PER_PIXEL_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			40962,
			"PixelXDimension",
			PXImageMetadata.EXTENDED_PIXEL_X_DIMENSION_KEY,
			INTEGER_TYPE,
			1,
			null);

		registerAttribute(
			40963,
			"PixelYDimension",
			PXImageMetadata.EXTENDED_PIXEL_Y_DIMENSION_KEY,
			INTEGER_TYPE,
			1,
			null);

		// F. Tags relating to date and time
		registerAttribute(
			36867,
			"DateTimeOriginal",
			PXImageMetadata.EXTENDED_DATETIME_ORIGINAL_KEY,
			ASCII_TYPE,
			20,
			null);

		registerAttribute(
			36868,
			"DateTimeDigitized",
			PXImageMetadata.EXTENDED_DATETIME_DIGITIZED_KEY,
			ASCII_TYPE,
			20,
			null);

		registerAttribute(
			37520,
			"SubSecTime",
			PXImageMetadata.EXTENDED_SUB_SEC_TIME_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			37521,
			"SubSecTimeOriginal",
			PXImageMetadata.EXTENDED_SUB_SEC_TIME_ORIGINAL_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			37522,
			"SubSecTimeDigitized",
			PXImageMetadata.EXTENDED_SUB_SEC_TIME_DIGITIZED_KEY,
			ASCII_TYPE,
			1,
			null);

		// G. Tags relating to picture taking conditions
		registerAttribute(
			33434,
			"ExposureTime",
			PXImageMetadata.EXTENDED_EXPOSURE_TIME_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			33437,
			"FNumber",
			PXImageMetadata.EXTENDED_FNUMBER_KEY,
			RATIONAL_TYPE,
			1,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 0), "Not defined");
		aValueDescriptionMap.put( new Integer( 1), "Manual");
		aValueDescriptionMap.put( new Integer( 2), "Normal program");
		aValueDescriptionMap.put( new Integer( 3), "Aperture priority");
		aValueDescriptionMap.put( new Integer( 4), "Shutter priority");
		aValueDescriptionMap.put( new Integer( 5), "Creative program");
		aValueDescriptionMap.put( new Integer( 6), "Action program");
		aValueDescriptionMap.put( new Integer( 7), "Portrait mode");
		aValueDescriptionMap.put( new Integer( 8), "Landscape mode");
		registerAttribute(
			34850,
			"ExposureProgram",
			PXImageMetadata.EXTENDED_EXPOSURE_PROGRAM_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		registerAttribute(
			34852,
			"SpectralSensitivity",
			PXImageMetadata.EXTENDED_SPECTRAL_SENSITIVITY_KEY,
			ASCII_TYPE,
			1,
			null);

		registerAttribute(
			34855,
			"ISOSpeedRating",
			PXImageMetadata.EXTENDED_ISO_SPEED_RATING_KEY,
			INTEGER_TYPE,
			1,
			null);

		registerAttribute(
			37377,
			"ShutterSpeed",
			PXImageMetadata.EXTENDED_SHUTTER_SPEED_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			37378,
			"Aperture",
			PXImageMetadata.EXTENDED_APERTURE_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			37379,
			"Brightness",
			PXImageMetadata.EXTENDED_BRIGHTNESS_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			37380,
			"ExposureBias",
			PXImageMetadata.EXTENDED_EXPOSURE_BIAS_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			37381,
			"MaxAperture",
			PXImageMetadata.EXTENDED_MAX_APERTURE_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			37382,
			"SubjectDistance",
			PXImageMetadata.EXTENDED_SUBJECT_DISTANCE_KEY,
			RATIONAL_TYPE,
			1,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 0), "unknown");
		aValueDescriptionMap.put( new Integer( 1), "Average");
		aValueDescriptionMap.put( new Integer( 2), "CenterWeightedAverage");
		aValueDescriptionMap.put( new Integer( 3), "Spot");
		aValueDescriptionMap.put( new Integer( 4), "MultiSpot");
		aValueDescriptionMap.put( new Integer( 5), "Pattern");
		aValueDescriptionMap.put( new Integer( 6), "Partial");
		registerAttribute(
			37383,
			"MeteringMode",
			PXImageMetadata.EXTENDED_METERING_MODE_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 0), "unknown");
		aValueDescriptionMap.put( new Integer( 1), "Daylight");
		aValueDescriptionMap.put( new Integer( 2), "Flourescent");
		aValueDescriptionMap.put( new Integer( 3), "Tungsten");
		aValueDescriptionMap.put( new Integer( 17), "Standard light A");
		aValueDescriptionMap.put( new Integer( 18), "Standard light B");
		aValueDescriptionMap.put( new Integer( 19), "Standard light C");
		aValueDescriptionMap.put( new Integer( 20), "D55");
		aValueDescriptionMap.put( new Integer( 21), "D65");
		aValueDescriptionMap.put( new Integer( 22), "D75");
		registerAttribute(
			37384,
			"LightSource",
			PXImageMetadata.EXTENDED_LIGHT_SOURCE_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 0), "Flash did not fire");
		aValueDescriptionMap.put( new Integer( 1), "Flash fired");
		aValueDescriptionMap.put(
			new Integer( 5),
			"Strobe return light not detected");
		aValueDescriptionMap.put( new Integer( 7), "Strobe return light detected");
		registerAttribute(
			37385,
			"Flash",
			PXImageMetadata.EXTENDED_FLASH_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		registerAttribute(
			37386,
			"FocalLength",
			PXImageMetadata.EXTENDED_FOCAL_LENGTH_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			41483,
			"FlashEnergy",
			PXImageMetadata.EXTENDED_FLASH_ENERGY_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			41486,
			"FocalPlaneXResolution",
			PXImageMetadata.EXTENDED_FOCAL_PLANE_X_RESOLUTION_KEY,
			RATIONAL_TYPE,
			1,
			null);

		registerAttribute(
			41487,
			"FocalPlaneYResolution",
			PXImageMetadata.EXTENDED_FOCAL_PLANE_Y_RESOLUTION_KEY,
			RATIONAL_TYPE,
			1,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 2), "inches");
		aValueDescriptionMap.put( new Integer( 3), "centimeters");
		registerAttribute(
			41488,
			"FocalPlaneResolutionUnit",
			PXImageMetadata.EXTENDED_FOCAL_PLANE_RESOLUTION_UNIT_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);

		registerAttribute(
			41492,
			"SubjectLocation",
			PXImageMetadata.EXTENDED_SUBJECT_LOCATION_KEY,
			INTEGER_TYPE,
			2,
			null);

		registerAttribute(
			41493,
			"ExposureIndex",
			PXImageMetadata.EXTENDED_EXPOSURE_INDEX_KEY,
			RATIONAL_TYPE,
			1,
			null);

		aValueDescriptionMap = new HashMap();
		aValueDescriptionMap.put( new Integer( 1), "Not defined");
		aValueDescriptionMap.put( new Integer( 2), "One-chip color area sensor");
		aValueDescriptionMap.put( new Integer( 3), "Two-chip color area sensor");
		aValueDescriptionMap.put( new Integer( 4), "Three-chip color area sensor");
		aValueDescriptionMap.put( new Integer( 5), "Color sequential area sensor");
		aValueDescriptionMap.put( new Integer( 7), "Trilinear sensor");
		aValueDescriptionMap.put(
			new Integer( 8),
			"Color sequential linear sensor");
		registerAttribute(
			41495,
			"SensingMethod",
			PXImageMetadata.EXTENDED_SENSING_METHOD_KEY,
			INTEGER_TYPE,
			1,
			aValueDescriptionMap);
	}

	private static void registerAttribute(
		int tag,
		String tagName,
		String tagDescription,
		byte type,
		int count,
		Map valueDescriptionMap)
	{
		PXExifAttribute anAttribute = new PXExifAttribute(
			tag,
			tagName,
			tagDescription,
			type,
			(byte) count,
			valueDescriptionMap);

		Integer anAttributeKey = new Integer( tag);

		_attributeMap.put( anAttributeKey, anAttribute);

	}
}