// $Id: ImageRotationSelectionModel.java,v 1.1 2004/11/23 04:10:37 jpanico Exp $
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
package org.pixory.pxapplication.classes;

import java.util.Locale;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStringBundle;

import org.pixory.pxtapestry.PXEnumeratedSelectionModel;

import org.pixory.pxmodel.types.ImageRotation;

public class ImageRotationSelectionModel extends PXEnumeratedSelectionModel
{
	private static final Log LOG = LogFactory.getLog( ImageRotationSelectionModel.class);

	private static final String[] LABEL_KEYS = {
		"deg-0-label",
		"deg-90-label",
		"deg-180-label",
		"deg-270-label" };

	private static final Object[] OPTIONS = {
		ImageRotation.ROTATE_0,
		ImageRotation.ROTATE_90,
		ImageRotation.ROTATE_180,
		ImageRotation.ROTATE_270 };

	public static ImageRotationSelectionModel createModel(Locale locale_)
	{
		ImageRotationSelectionModel createModel = null;

		if (locale_ != null)
		{
			PXStringBundle strings = getStrings( locale_);
			if (strings != null)
			{
				String[] labels = new String[LABEL_KEYS.length];
				for (int i = 0; i < labels.length; i++)
				{
					labels[i] = strings.getString( LABEL_KEYS[i]);
				}

				createModel = new ImageRotationSelectionModel( labels, OPTIONS);
			}
		}
		return createModel;
	}

	private ImageRotationSelectionModel(String[] labels_, Object[] options_)
	{
		super( labels_, options_);
	}

	private static PXStringBundle getStrings(Locale locale_)
	{
		return PXStringBundle.getBundle(
			ImageRotationSelectionModel.class,
			locale_);
	}
}