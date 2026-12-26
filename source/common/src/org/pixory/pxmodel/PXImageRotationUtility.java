// $Id: PXImageRotationUtility.java,v 1.1 2004/11/23 03:47:06 jpanico Exp $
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

package org.pixory.pxmodel;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStringUtility;

import org.pixory.pximage.PXImageRotator;

import org.pixory.pxmodel.types.ImageRotation;

/**
 * I would like to have this functionality directly on ImageRotation, but this
 * version of JAXB is not flexible enough to allow me to do that and also use
 * automatic code generation from the binding schemea
 */
public final class PXImageRotationUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXImageRotationUtility.class);

	private PXImageRotationUtility()
	{
	}

	public static PXImageRotator.RotateType getRotateTypeForImageRotation(
		ImageRotation imageRotation)
	{
		PXImageRotator.RotateType getRotateType = null;

		if (imageRotation != null)
		{
			String aRotationString = imageRotation.toString();

			aRotationString = PXStringUtility.removePrefix(
				aRotationString,
				"rotate_");

			getRotateType = PXImageRotator.RotateType.fromString( aRotationString);
		}

		return getRotateType;
	}
}