// $Id: PXImageShrinker.java,v 1.4 2004/11/17 21:52:22 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pximage;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ColorModel;
import java.awt.image.ComponentColorModel;
import java.awt.image.ConvolveOp;
import java.awt.image.IndexColorModel;
import java.awt.image.Kernel;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.stream.ImageInputStream;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public class PXImageShrinker extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageShrinker.class);

	public static final int MAX_SHRUNK_IMAGE_SIZE = 1000;

	/**
	 * the maximum size at which an image can be read from file. If the image on
	 * on the file is larger, it will be subsampled
	 */
	private static final int MAX_READ_SIZE = 2000;
	/** applies to the scaling op in shrinkIntoSubimage */
	private static final int DEFAULT_INTERPOLATION_TYPE = AffineTransformOp.TYPE_BILINEAR;
	/** we are willing to wait up to a minute for a buffer */
	private static final long BUFFER_ACQUISITION_TIMEOUT = 60000;

	private static final float NINTH = 1.0f / 9.0f;
	private static final float[] BOX_MATRIX = {
		NINTH,
		NINTH,
		NINTH,
		NINTH,
		NINTH,
		NINTH,
		NINTH,
		NINTH,
		NINTH };

	private static final Kernel BOX_KERNEL = new Kernel( 3, 3, BOX_MATRIX);
	private static final BufferedImageOp BOX_BLUR_OP = new ConvolveOp(
		BOX_KERNEL,
		ConvolveOp.EDGE_NO_OP,
		null);

	private static final float[] GAUSSIAN3_MATRIX = {
		0.055f,
		0.120f,
		0.055f,
		0.120f,
		0.300f,
		0.120f,
		0.055f,
		0.120f,
		0.055f };

	private static final Kernel GAUSSIAN3_KERNEL = new Kernel(
		3,
		3,
		GAUSSIAN3_MATRIX);
	private static final BufferedImageOp GAUSSIAN3_BLUR_OP = new ConvolveOp(
		GAUSSIAN3_KERNEL,
		ConvolveOp.EDGE_NO_OP,
		null);

	private static PXImageShrinker _instance = new PXImageShrinker();

	private PXImageShrinker()
	{
	}

	public static PXImageShrinker getInstance()
	{
		return _instance;
	}

	/**
	 * Will only scale down-- not up. The aspect ratio is maintained
	 */
	public static Dimension getThumbnailDimension(
		int sourceHeight,
		int sourceWidth,
		int thumbnailSize)
	{
		Dimension getThumbnailDimension = null;

		if ((sourceHeight > 0) && (sourceWidth > 0) && (thumbnailSize > 0))
		{
			int aMaxDimension = Math.max( sourceWidth, sourceHeight);
			double aScaleFactor = ((double) thumbnailSize) / aMaxDimension;

			aScaleFactor = Math.min( aScaleFactor, 1);

			int aScaledHeight = (int) (sourceHeight * aScaleFactor);
			int aScaledWidth = (int) (sourceWidth * aScaleFactor);

			getThumbnailDimension = new Dimension( aScaledWidth, aScaledHeight);
		}
		return getThumbnailDimension;
	}

	private static BufferedImage readImage(
		File imageFile,
		int finalSize,
		PXBufferedImageSet readBufferSet) throws PXImageException
	{
		BufferedImage readImage = null;
		ImageReader anImageReader = null;

		try
		{
			anImageReader = PXImageReaderUtility.getImageReader( imageFile);

			LOG.debug( "anImageReader: " + anImageReader);
			if (anImageReader != null)
			{
				int aSourceWidth = anImageReader.getWidth( 0);
				int aSourceHeight = anImageReader.getHeight( 0);
				ImageReadParam aReadParam = getSubsamplingReadParam(
					aSourceWidth,
					aSourceHeight,
					finalSize);

				LOG.debug( "aReadParam: " + aReadParam);

				Rectangle aReadRegion = PXImageReaderUtility.getDestinationRegion(
					aReadParam,
					aSourceWidth,
					aSourceHeight,
					null);
				int aReadSize = Math.max( aReadRegion.width, aReadRegion.height);

				LOG.debug( "aReadRegion: " + aReadRegion);
				LOG.debug( "aReadSize: " + aReadSize);

				ImageTypeSpecifier aTypeSpecifier = (ImageTypeSpecifier) anImageReader.getImageTypes(
					0).next();
				LOG.debug( "aTypeSpecifier: " + aTypeSpecifier);

				BufferedImage aReadBuffer = readBufferSet.imageForTypeSpecifier( aTypeSpecifier);

				if (aReadBuffer != null)
				{
					aReadParam.setDestination( aReadBuffer);

					anImageReader.read( 0, aReadParam);

					readImage = aReadBuffer.getSubimage(
						0,
						0,
						aReadRegion.width,
						aReadRegion.height);
				}
				else
				{
					String aMessage = "could not acquire readBuffer for typeSpecifier: "
						+ aTypeSpecifier + " from bufferSet: " + readBufferSet;
					LOG.warn( aMessage);
				}
			}
			else
			{
				String aMessage = "could not get ImageReader for file: "
					+ imageFile;
				LOG.warn( aMessage);
			}
		}
		catch (Exception e)
		{
			LOG.warn( null, e);

			if (!(e instanceof PXImageException))
			{
				e = new PXImageException( e);
			}
			throw (PXImageException) e;
		}
		finally
		{
			// now cleanup all resources used
			if (anImageReader != null)
			{
				ImageInputStream anInputStream = (ImageInputStream) anImageReader.getInput();
				if (anInputStream != null)
				{
					try
					{
						anInputStream.close();
					}
					catch (Exception anException)
					{
						// oh well
						LOG.warn( null, anException);
					}
				}
				else
				{
					LOG.warn( "ImageInputStream from reader was null");
				}

				anImageReader.dispose();
			}
		}
		return readImage;
	}

	/**
	 * determines the source subsampling period, and sets it into a newly created
	 * ImageReadParam
	 */
	private static ImageReadParam getSubsamplingReadParam(
		int sourceWidth,
		int sourceHeight,
		int finalSize) throws IOException
	{
		ImageReadParam getSubsamplingReadParam = null;

		if ((sourceWidth > 0) && (sourceHeight > 0) && (finalSize > 0))
		{
			int aSourceSubsamplingPeriod = 1;
			int aSourceSize = Math.max( sourceWidth, sourceHeight);

			LOG.debug( "aSourceSize: " + aSourceSize);
			getSubsamplingReadParam = new ImageReadParam();

			// if source must be shrunk, explore possiblity of subsampling
			if (aSourceSize > finalSize)
			{
				int aTargetSampledSize = (int) (2.5 * finalSize);

				aTargetSampledSize = Math.min( aTargetSampledSize, MAX_READ_SIZE);

				if (aTargetSampledSize < aSourceSize)
				{
					// N.B. we take the truncated result, which results in a smaller
					// subsampling period, in order to err on the side of quality
					aSourceSubsamplingPeriod = aSourceSize / aTargetSampledSize;
					// But this might get us into trouble with large images that
					// take us over maxSampledSize, so make one final
					// check by probing what the outcome will be
					getSubsamplingReadParam.setSourceSubsampling(
						aSourceSubsamplingPeriod,
						aSourceSubsamplingPeriod,
						0,
						0);
					Rectangle aProbeRegion = PXImageReaderUtility.getDestinationRegion(
						getSubsamplingReadParam,
						sourceWidth,
						sourceHeight,
						null);
					int aProbeSize = Math.max(
						aProbeRegion.width,
						aProbeRegion.height);

					//bump down the sampling to ensure the image will fix in
					// MaxSampledSize
					if (aProbeSize > MAX_READ_SIZE)
					{
						aSourceSubsamplingPeriod++;
					}
				}
			}

			LOG.debug( "aSourceSubsamplingPeriod: " + aSourceSubsamplingPeriod);

			getSubsamplingReadParam.setSourceSubsampling(
				aSourceSubsamplingPeriod,
				aSourceSubsamplingPeriod,
				0,
				0);
		}
		return getSubsamplingReadParam;
	}

	/**
	 * single pass, guassian filter
	 */
	private static BufferedImage shrinkIntoSubimage(
		BufferedImage sourceImage,
		int finalSize,
		BufferedImage destinationBuffer) throws PXImageException
	{
		BufferedImage shrinkIntoSubimage = null;

		LOG.debug( "sourceImage: " + sourceImage + " finalSize: " + finalSize
			+ " destinationBuffer: " + destinationBuffer);

		if ((sourceImage != null) && (destinationBuffer != null)
			&& (finalSize > 0))
		{
			ImageTypeSpecifier aTypeSpecifier = new ImageTypeSpecifier(
				sourceImage);
			int aSourceSize = PXBufferedImageUtility.getMaxDimension( sourceImage);

			if (aSourceSize > (2 * finalSize))
			{
				ColorModel aColorModel = aTypeSpecifier.getColorModel();
				// you can only convolve ComponentColorModels (at least you can't
				// convolve IndexColorModel), so fall forward on quality for
				// models not handled
				if (aColorModel instanceof ComponentColorModel)
				{
					BufferedImage aDestinationHolder = sourceImage;
					sourceImage = blurIntoSubImage( sourceImage, destinationBuffer);
					destinationBuffer = aDestinationHolder;
				}
			}

			if (shrinkIntoSubimage == null)
			{
				shrinkIntoSubimage = scaleIntoSubimage(
					sourceImage,
					finalSize,
					destinationBuffer,
					AffineTransformOp.TYPE_BILINEAR);
			}

		}
		return shrinkIntoSubimage;
	}

	/**
	 * atomic scale operation WAKE UP! The contract of this method is subtle for
	 * reasons of performance. The client passes in a BufferedImage that acts as
	 * the destination for the shrunk Image. This method returns a BufferedImage
	 * which is a *subimage* (or a view) of that parameter -- they share the same
	 * DataBuffer (storage)
	 */
	private static BufferedImage scaleIntoSubimage(
		BufferedImage sourceImage,
		int finalSize,
		BufferedImage destinationBuffer,
		int interpolationType) throws PXImageException
	{
		BufferedImage scaleIntoSubimage = null;

		if ((sourceImage != null) && (destinationBuffer != null)
			&& (finalSize > 0))
		{
			try
			{
				int aSourceSize = PXBufferedImageUtility.getMaxDimension( sourceImage);

				double aScaleFactor = ((double) (finalSize + 1)) / aSourceSize;

				AffineTransform aScaleTransform = AffineTransform.getScaleInstance(
					aScaleFactor,
					aScaleFactor);
				ColorModel aSourceColorModel = sourceImage.getColorModel();
				int anInterpolationType = interpolationType;

				if (aSourceColorModel instanceof IndexColorModel)
				{
					anInterpolationType = AffineTransformOp.TYPE_NEAREST_NEIGHBOR;
				}

				AffineTransformOp aScaleOp = new AffineTransformOp(
					aScaleTransform,
					anInterpolationType);

				LOG.debug( "aScaleFactor: " + aScaleFactor
					+ " anInterpolationType: " + anInterpolationType);

				aScaleOp.filter( sourceImage, destinationBuffer);

				Rectangle aDestinationRegion = aScaleOp.getBounds2D( sourceImage).getBounds();

				LOG.debug( "aDestinationRegion: " + aDestinationRegion);

				scaleIntoSubimage = destinationBuffer.getSubimage(
					aDestinationRegion.x,
					aDestinationRegion.y,
					aDestinationRegion.width - 1,
					aDestinationRegion.height - 1);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);

				if (!(e instanceof PXImageException))
				{
					e = new PXImageException( e);
				}

				throw (PXImageException) e;
			}
		}
		return scaleIntoSubimage;
	}

	private static BufferedImage blurIntoSubImage(
		BufferedImage sourceImage,
		BufferedImage destinationImage)
	{
		BufferedImage blurIntoSubImage = null;

		if ((sourceImage != null) && (destinationImage != null))
		{
			int aSourceWidth = sourceImage.getWidth();
			int aSourceHeight = sourceImage.getHeight();

			if ((destinationImage.getWidth() >= aSourceWidth)
				&& (destinationImage.getHeight() >= aSourceHeight))
			{
				blurIntoSubImage = destinationImage.getSubimage(
					0,
					0,
					aSourceWidth,
					aSourceHeight);
				LOG.debug( "GAUSSIAN3_BLUR_OP");
				GAUSSIAN3_BLUR_OP.filter( sourceImage, blurIntoSubImage);
			}
			else
			{
				String aMessage = "destinationImage must be at least as large as the source";
				throw new IllegalArgumentException( aMessage);
			}
		}
		else
		{
			String aMessage = "blurIntoSubImage does not accept null args";
			throw new IllegalArgumentException( aMessage);
		}

		return blurIntoSubImage;
	}

	/**
	 * @return the destination File on success, null on failure
	 */
	public synchronized File shrinkImage(
		File targetImageFile,
		File destinationImageFile,
		int finalSize) throws PXImageException
	{
		File shrinkImage = null;

		LOG.debug( "targetImageFile: " + targetImageFile + "destinationFile: "
			+ destinationImageFile + " finalSize: " + finalSize);

		if ((targetImageFile == null) || (destinationImageFile == null))
		{
			String aMessage = "PXImageShrinker.shrinkImage() does not accept null args";

			throw new IllegalArgumentException( aMessage);
		}

		if (finalSize <= 0)
		{
			String aMessage = "PXImageShrinker.shrinkImage() requested finalSize must be > 0";

			throw new IllegalArgumentException( aMessage);
		}

		if (finalSize > MAX_SHRUNK_IMAGE_SIZE)
		{
			String aMessage = "PXImageShrinker.shrinkImage() requested finalSize exceeds MAX_SHRUNK_IMAGE_SIZE";

			throw new IllegalArgumentException( aMessage);
		}

		if (finalSize > PXImageBufferPool.BUFFER_SIZE)
		{
			String aMessage = "PXImageShrinker.shrinkImage() requested image size is larger than available buffers";

			throw new IllegalArgumentException( aMessage);
		}

		PXImageBufferPool aBufferPool = PXImageBufferPool.getInstance();
		PXBufferedImageSet[] someBuffers = null;

		try
		{
			// acquire all the buffers we are going to need
			int aRequiredBufferCount = 2;

			someBuffers = aBufferPool.getBuffers(
				aRequiredBufferCount,
				BUFFER_ACQUISITION_TIMEOUT);

			if (someBuffers != null)
			{

				BufferedImage aShrunkImage = readImage(
					targetImageFile,
					finalSize,
					someBuffers[0]);

				if (aShrunkImage != null)
				{
					// XXX debugging only
					//	File anOutFile = PXFileUtility.addSuffix(targetImageFile,
					// "_dbg_");
					//	PXImageWriterUtility.write(aShrunkImage, "jpg", anOutFile);

					// requires further shrinkage ?
					if ((aShrunkImage.getWidth() > finalSize)
						|| (aShrunkImage.getHeight() > finalSize))
					{
						ImageTypeSpecifier aTypeSpecifier = new ImageTypeSpecifier(
							aShrunkImage);
						BufferedImage aDestinationBuffer = someBuffers[1].imageForTypeSpecifier( aTypeSpecifier);

						aShrunkImage = PXImageShrinker.shrinkIntoSubimage(
							aShrunkImage,
							finalSize,
							aDestinationBuffer);
					}
				}
				else
				{
					LOG.warn( "could not read image");
				}

				if (aShrunkImage != null)
				{
					if (PXImageWriterUtility.write(
						aShrunkImage,
						"jpg",
						destinationImageFile))
					{
						// signal sucess
						shrinkImage = destinationImageFile;
					}
				}

			}
			else
			{
				String aMessage = "Could not acquire required buffer number: "
					+ aRequiredBufferCount + " withint timeout period: "
					+ BUFFER_ACQUISITION_TIMEOUT;
				LOG.warn( aMessage);
			}

		}
		catch (Exception e)
		{
			LOG.warn( null, e);

			if (!(e instanceof PXImageException))
			{
				e = new PXImageException( e);
			}
			throw (PXImageException) e;
		}
		finally
		{
			if (someBuffers != null)
			{
				aBufferPool.returnBuffers( someBuffers);
			}
		}
		return shrinkImage;
	}

}