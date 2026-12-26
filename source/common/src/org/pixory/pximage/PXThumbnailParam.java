package org.pixory.pximage;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXObjectUtility;

/**
 * prescriptive information for how a thumbnail should be generated. This class
 * is immutable
 */
public class PXThumbnailParam extends Object
{
	private static final Log LOG = LogFactory.getLog( PXThumbnailParam.class);

	private final int _size;
	private final PXImageRotator.RotateType _rotation;

	public PXThumbnailParam(int size, PXImageRotator.RotateType rotation)
	{
		_size = size;

		if (rotation != null)
		{
			_rotation = rotation;
		}
		else
		{
			_rotation = PXImageRotator.ROTATE_0;
		}
	}

	/**
	 * Returns the _rotation.
	 * 
	 * @return PXImageRotator.RotateType
	 */
	public PXImageRotator.RotateType getRotation()
	{
		return _rotation;
	}

	/**
	 * Returns the _size.
	 * 
	 * @return int
	 */
	public int getSize()
	{
		return _size;
	}

	public boolean equals(Object object)
	{
		boolean equals = false;

		if (this == object)
		{
			equals = true;
		}
		else if (object instanceof PXThumbnailParam)
		{
			PXThumbnailParam aParam = (PXThumbnailParam) object;
			int aSize = aParam.getSize();

			equals = ((_size == aSize) && (_rotation == aParam.getRotation()));

		}
		return equals;
	}

	public int hashCode()
	{
		int hashCode = 17;

		hashCode = 37 * hashCode + _size;
		hashCode = 37 * hashCode + (_rotation == null ? 0 : _rotation.hashCode());

		return hashCode;
	}

	public String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
		toStringBuffer.append( "[");
		toStringBuffer.append( "size=");
		toStringBuffer.append( _size);
		toStringBuffer.append( "rotation=");
		toStringBuffer.append( _rotation);
		toStringBuffer.append( "]");

		return toStringBuffer.toString();
	}

}