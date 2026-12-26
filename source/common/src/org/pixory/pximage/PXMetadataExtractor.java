// $Id: PXMetadataExtractor.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

import java.awt.image.ColorModel;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;

import lizard.tiff.Header;
import lizard.tiff.IFD;
import lizard.tiff.IFDEntry;
import lizard.tiff.Tiff;
import lizard.util.MemoryFileInputFilter;

import com.sun.imageio.plugins.jpeg.JPEG;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import org.pixory.pxfoundation.PXArrayUtility;
import org.pixory.pxfoundation.PXDomUtility;

import org.pixory.pxnet.PXMIMEUtility;

import org.pixory.pximage.PXExifAttribute.PXExifAttributeValue;

/**
 * N.B. this class is not Thread safe
 */
class PXMetadataExtractor extends Object
{
	private static final Log LOG = LogFactory.getLog( PXMetadataExtractor.class);

	private static ExtractorImplementation _basicExtractor = new PXBasicMetadataExtractor();
	/**
	 * lookup of extended Extractor for given image MIME subtype
	 */
	private static HashMap _extendedExtractorMap;

	private PXMetadataExtractor()
	{
	}

	// setup the extendedExtractorMap
	static
	{
		_extendedExtractorMap = new HashMap( 4);

		_extendedExtractorMap.put( "jpeg", new PXJpegExtendedMetadataExtractor());
	}

	static LinkedHashMap extractMetadata(PXFileImage image_)
		throws PXImageException
	{
		LinkedHashMap extractMetadata = null;

		if (image_ != null)
		{
			List extractors = getExtractorsForImage( image_);
			if ((extractors != null) && (!extractors.isEmpty()))
			{
				extractMetadata = new LinkedHashMap();

				Iterator extractorIterator = extractors.iterator();
				while (extractorIterator.hasNext())
				{
					ExtractorImplementation extractor = (ExtractorImplementation) extractorIterator.next();

					extractor.extractMetadata( image_, extractMetadata);
				}
			}
		}
		return extractMetadata;
	}

	private static List getExtractorsForImage(PXFileImage image_)
	{
		List getExtractorsForImage = null;

		if (image_ != null)
		{
			getExtractorsForImage = new ArrayList();
			getExtractorsForImage.add( getBasicExtractor());
			getExtractorsForImage.add( getExtendedExtractor( image_));

		}
		return getExtractorsForImage;
	}

	/**
	 * basic extractor is the same for all images and is guaranteed to exist
	 */
	private static ExtractorImplementation getBasicExtractor()
	{
		return _basicExtractor;
	}

	private static ExtractorImplementation getExtendedExtractor(
		PXFileImage image_)
	{
		ExtractorImplementation getExtendedExtractor = null;

		if (image_ != null)
		{
			try
			{
				String mimeType = image_.getMIMEType();
				String mimeSubtype = PXMIMEUtility.getSubType( mimeType);

				if (mimeSubtype != null)
				{
					getExtendedExtractor = (ExtractorImplementation) _extendedExtractorMap.get( mimeSubtype);
				}
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
			}
		}
		return getExtendedExtractor;
	}

	private static interface ExtractorImplementation
	{
		public void extractMetadata(PXFileImage image_, LinkedHashMap storage_)
			throws PXImageException;
	}

	private static class PXBasicMetadataExtractor extends Object implements
		ExtractorImplementation
	{
		private static final Log LOG = LogFactory.getLog( PXBasicMetadataExtractor.class);

		private PXBasicMetadataExtractor()
		{
		}

		public void extractMetadata(PXFileImage image_, LinkedHashMap storage_)
			throws PXImageException
		{
			if ((image_ != null) && (storage_ != null))
			{
				try
				{
					File imageFile = image_.getFile();
					if (imageFile != null)
					{
						long aLastModified = imageFile.lastModified();
						Date aLastDate = new Date( aLastModified);
						String aDateString = PXImageMetadata.printDate( aLastDate);

						storage_.put(
							PXImageMetadata.BASIC_FILE_DATE_KEY,
							aDateString);
					}
					else
					{
						LOG.warn( "no file for image: " + image_);
					}
				}
				catch (Exception e)
				{
					if (!(e instanceof PXImageException))
					{
						e = new PXImageException( e);
					}
					throw (PXImageException) e;
				}

				try
				{
					ImageReader aReader = image_.getImageReader();

					if (aReader != null)
					{
						int aWidth = aReader.getWidth( 0);
						int aHeight = aReader.getHeight( 0);

						storage_.put(
							PXImageMetadata.BASIC_FORMAT_KEY,
							aReader.getFormatName());
						storage_.put(
							PXImageMetadata.BASIC_WIDTH_KEY,
							Integer.toString( aWidth));
						storage_.put(
							PXImageMetadata.BASIC_HEIGHT_KEY,
							Integer.toString( aHeight));

						ImageTypeSpecifier anImageTypeSpecifier = (ImageTypeSpecifier) aReader.getImageTypes(
							0).next();
						if (anImageTypeSpecifier != null)
						{
							ColorModel aColorModel = anImageTypeSpecifier.getColorModel();
							int[] aComponentSizeArray = aColorModel.getComponentSize();
							int aTotalBits = 0;
							for (int i = 0; i < aComponentSizeArray.length; i++)
							{
								aTotalBits += aComponentSizeArray[i];
							}

							storage_.put(
								PXImageMetadata.BASIC_COLOR_BITS_KEY,
								Integer.toString( aTotalBits));
							// this one is sort of a joke, because in reality it
							// depends on how the bits are packed
							// but it's a first approximation
							int anUncompressedSize = (aWidth * aHeight * aTotalBits) / 8;
							storage_.put(
								PXImageMetadata.BASIC_UNCOMPRESSED_SIZE_KEY,
								Integer.toString( anUncompressedSize));
						}
						else
						{
							LOG.warn( "no raw ImageType from reader: " + aReader);
						}
						// XXX fix me!!
						storage_.put(
							PXImageMetadata.BASIC_PAGES_KEY,
							Integer.toString( 1));

						ImageInputStream anImageInputStream = (ImageInputStream) aReader.getInput();
						storage_.put(
							PXImageMetadata.BASIC_FILE_SIZE_KEY,
							Long.toString( anImageInputStream.length()));

					}
					else
					{
						LOG.warn( "no ImageReader for image: " + image_);
					}
				}
				catch (Exception e)
				{
					if (!(e instanceof PXImageException))
					{
						e = new PXImageException( e);
					}
					throw (PXImageException) e;
				}
				finally
				{
					image_.close();
				}
			}
		}
	}

	/**
	 * extracs Exif data from Exif type jpeg
	 */
	private static class PXJpegExtendedMetadataExtractor extends Object
		implements ExtractorImplementation
	{
		private static final Log LOG = LogFactory.getLog( PXJpegExtendedMetadataExtractor.class);

		/**
		 * jpeg specified marker for 'marker segment application 1' is where
		 * standard Exif data is stored
		 */
		public static final String APP1_MARKER_ATTRIBUTE_VALUE = Integer.toString( JPEG.APP1);
		public static final String MARKER_ATTRIBUTE_NAME = "MarkerTag";
		public static final Map APP1_ATTRIBUTE_MAP = new HashMap();
		public static final byte[] EXIF_HEADER_BYTES = "Exif\0\0".getBytes();
		public static final int EXIF_IFD_POINTER_TAG = 34665;

		static
		{
			APP1_ATTRIBUTE_MAP.put(
				MARKER_ATTRIBUTE_NAME,
				APP1_MARKER_ATTRIBUTE_VALUE);
		}

		public void extractMetadata(PXFileImage image_, LinkedHashMap storage_)
			throws PXImageException
		{
			if (image_ != null)
			{
				try
				{
					ImageReader anImageReader = image_.getImageReader();
					byte[] someExifBytes = extractExifTiffData( anImageReader);

					if (someExifBytes != null)
					{
						IFD aBaselineIFD = getBaselineTiffIFD( someExifBytes);

						if (aBaselineIFD != null)
						{
							LOG.debug( "aBaseline IFD: " + aBaselineIFD);

							int anExifIFDPointer = aBaselineIFD.GetFieldValue( EXIF_IFD_POINTER_TAG);
							LOG.debug( "Exif IFD should be at offset: "
								+ anExifIFDPointer);
							IFD anExifIFD = getExifIFD(
								someExifBytes,
								anExifIFDPointer);
							LOG.debug( "Exif IFD: " + anExifIFD);

							extractAttributeValues( aBaselineIFD, storage_);
							extractAttributeValues( anExifIFD, storage_);
						}
						else
						{
							LOG.debug( "no baseline TIFF IFD found");
						}
					}
					else
					{
						LOG.debug( "no exif bytes found in: " + image_);
					}

				}
				catch (Exception e)
				{
					if (!(e instanceof PXImageException))
					{
						e = new PXImageException( e);
					}
					throw (PXImageException) e;
				}
				finally
				{
					image_.close();
				}

			}
		}

		/**
		 * @return checks APP1 segment for the presence of Exif header. If it
		 *         finds one, strips off the Exif header and returns the remaining
		 *         Exif TIFF bytes
		 */
		private static byte[] extractExifTiffData(ImageReader imageReader)
			throws PXImageException
		{
			byte[] extractExif = null;

			if (imageReader != null)
			{
				try
				{
					IIOMetadata aMetaData = imageReader.getImageMetadata( 0);
					Node aRootNode = aMetaData.getAsTree( aMetaData.getNativeMetadataFormatName());
					Element aMarkerSequenceElement = PXDomUtility.getElementByTagName(
						(Element) aRootNode,
						"markerSequence");
					List someApp1Elements = PXDomUtility.getChildrenElementsWithAttributes(
						aMarkerSequenceElement,
						APP1_ATTRIBUTE_MAP);

					if (someApp1Elements != null)
					{
						LOG.debug( "found " + someApp1Elements.size()
							+ " APP1 marker segments");
						// there should really only be 1-- extended Exif information
						// goes in APP2, but we won't deal with that
						IIOMetadataNode anApp1Element = (IIOMetadataNode) someApp1Elements.get( 0);
						byte[] someData = (byte[]) anApp1Element.getUserObject();
						if (someData != null)
						{
							byte[] aDataHead = PXArrayUtility.subarray( someData, 0, 6);

							if (Arrays.equals( aDataHead, EXIF_HEADER_BYTES))
							{
								// cut out the header so have only straight TIFF data
								// left
								LOG.debug( "found Exif header");
								extractExif = PXArrayUtility.subarray(
									someData,
									EXIF_HEADER_BYTES.length,
									someData.length);
							}
							else
							{
								LOG.debug( "no Exif header");
							}

						}
						else
						{
							LOG.debug( "no UserObject");
						}
					}
					else
					{
						LOG.debug( "found no" + " APP1 marker segments");
					}
				}
				catch (Exception e)
				{
					throw new PXImageException( e);
				}
			}
			return extractExif;
		}

		private static IFD getBaselineTiffIFD(byte[] tiffData)
			throws PXImageException
		{
			IFD getBaseline = null;

			if (tiffData != null)
			{
				try
				{
					Tiff aTiff = new Tiff();

					aTiff.read( tiffData);

					getBaseline = aTiff.getIFD( 0);
				}
				catch (Exception e)
				{
					throw new PXImageException( e);
				}
			}
			return getBaseline;
		}

		private static IFD getExifIFD(byte[] tiffData, int exifOffset)
			throws PXImageException
		{
			IFD getExifIFD = null;

			if ((tiffData != null) && (exifOffset < tiffData.length))
			{
				try
				{
					MemoryFileInputFilter anInput = new MemoryFileInputFilter(
						tiffData);
					Header aTiffHeader = new Header();

					aTiffHeader.read( anInput);

					LOG.debug( "aTiffHeader: " + aTiffHeader);

					anInput.seek( exifOffset);

					getExifIFD = new IFD();
					getExifIFD.read( anInput);

					anInput.close();
				}
				catch (Exception e)
				{
					throw new PXImageException( e);
				}
			}
			return getExifIFD;
		}

		/**
		 * converts each entry in the supplied ifd to an ExifAttributeValue and
		 * places the key value pair into the supplied targetMap
		 */
		private static void extractAttributeValues(
			IFD ifd,
			LinkedHashMap targetMap)
		{
			if ((ifd != null) && (targetMap != null))
			{
				IFDEntry[] someEntries = ifd.getEntries();
				if (someEntries != null)
				{
					for (int i = 0; i < someEntries.length; i++)
					{

						PXExifAttributeValue anAttributeValue = PXExifAttribute.getAttributeValue( someEntries[i]);
						if (anAttributeValue != null)
						{

							targetMap.put(
								anAttributeValue.attributeName,
								anAttributeValue.attributeValue);
						}
						else
						{
							LOG.debug( "no AttributeValue found for IFDEntry: "
								+ someEntries[i]);
						}
					}
				}
			}
		}
	}
}